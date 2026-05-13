package com.company.apps.access.application.handler;

import com.company.apps.access.application.command.SubmitPaymentInstructionCommand;
import com.company.apps.access.application.query.PaymentInstructionAcceptedView;
import com.company.apps.access.domain.event.PaymentInstructionReceivedEvent;
import com.company.apps.access.domain.model.CoreBankPaymentInstruction;
import com.company.apps.access.domain.repository.PaymentInstructionRepository;
import com.company.apps.common.event.DomainEventPublisher;
import com.company.apps.common.logging.CorrelationContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class SubmitPaymentInstructionHandler {
    private static final Logger log = LoggerFactory.getLogger(SubmitPaymentInstructionHandler.class);

    private final PaymentInstructionRepository repository;
    private final DomainEventPublisher eventPublisher;

    public SubmitPaymentInstructionHandler(PaymentInstructionRepository repository, DomainEventPublisher eventPublisher) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PaymentInstructionAcceptedView handle(SubmitPaymentInstructionCommand command) {
        MDC.put("module", "access-manager");
        try {
            CoreBankPaymentInstruction instruction = CoreBankPaymentInstruction.receive(
                    command.coreBankId(),
                    command.messageId(),
                    command.messageType(),
                    command.rawMessage(),
                    Instant.now()
            );

            repository.save(instruction);
            eventPublisher.publish(new PaymentInstructionReceivedEvent(
                    UUID.randomUUID().toString(),
                    CorrelationContext.currentCorrelationId(),
                    instruction.receivedAt(),
                    instruction.workflowId(),
                    instruction.coreBankId(),
                    instruction.messageId(),
                    instruction.messageType().name()
            ));

            log.info("AWM-ACCESS-PAYMENT-001 Payment instruction accepted workflowId={} messageId={} messageType={}",
                    instruction.workflowId(), instruction.messageId(), instruction.messageType());

            return new PaymentInstructionAcceptedView(
                    instruction.workflowId(),
                    instruction.messageId(),
                    instruction.status().name()
            );
        } finally {
            MDC.remove("module");
        }
    }
}
