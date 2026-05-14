package com.company.apps.access.application.service;

import com.company.apps.access.application.dto.ReceivePacs008PaymentRequest;
import com.company.apps.access.application.dto.ReceivePaymentMessageResponse;
import com.company.apps.access.domain.event.CoreBankPaymentMessageReceivedEvent;
import com.company.apps.access.domain.model.CoreBankId;
import com.company.apps.access.domain.model.DuplicateInboundMessageException;
import com.company.apps.access.domain.model.InboundPaymentMessage;
import com.company.apps.access.domain.model.PaymentMessageId;
import com.company.apps.access.domain.model.PaymentMessageType;
import com.company.apps.access.domain.model.RawIso20022Message;
import com.company.apps.access.domain.repository.InboundPaymentMessageRepository;
import com.company.apps.common.event.DomainEventPublisher;
import com.company.apps.common.logging.CorrelationContext;
import com.company.apps.common.logging.LogContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Service
public class Pacs008InboundPaymentService {
    private static final Logger log = LoggerFactory.getLogger(Pacs008InboundPaymentService.class);

    private final InboundPaymentMessageRepository repository;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    @Autowired
    public Pacs008InboundPaymentService(InboundPaymentMessageRepository repository, DomainEventPublisher eventPublisher) {
        this(repository, eventPublisher, Clock.systemUTC());
    }

    Pacs008InboundPaymentService(
            InboundPaymentMessageRepository repository,
            DomainEventPublisher eventPublisher,
            Clock clock
    ) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Transactional
    public ReceivePaymentMessageResponse receive(ReceivePacs008PaymentRequest request) {
        try (LogContext ignored = LogContext.with(
                "module", "access-manager",
                "operation", "receivePacs008",
                "coreBankId", request.coreBankId(),
                "messageId", request.messageId(),
                "messageType", PaymentMessageType.PACS_008.isoCode()
        )) {
            CoreBankId coreBankId = CoreBankId.of(request.coreBankId());
            PaymentMessageId messageId = PaymentMessageId.of(request.messageId());
            RawIso20022Message rawMessage = RawIso20022Message.pacs008(request.rawMessage());

            repository.findByCoreBankIdAndMessageId(coreBankId, messageId)
                    .ifPresent(existing -> {
                        throw new DuplicateInboundMessageException(
                                "Inbound pacs.008 message already exists for coreBankId=%s messageId=%s"
                                        .formatted(coreBankId.value(), messageId.value())
                        );
                    });

            Instant receivedAt = Instant.now(clock);
            InboundPaymentMessage message = InboundPaymentMessage.receivePacs008(
                    coreBankId,
                    messageId,
                    rawMessage,
                    receivedAt
            );

            repository.save(message);
            String eventId = UUID.randomUUID().toString();
            try (LogContext acceptedContext = LogContext.with(
                    "logCode", "AWM-ACCESS-INBOUND-001",
                    "eventId", eventId,
                    "workflowId", message.workflowId(),
                    "status", message.status()
            )) {
                log.info("Core banking pacs.008 accepted for processing");
            }
            eventPublisher.publish(new CoreBankPaymentMessageReceivedEvent(
                    eventId,
                    CorrelationContext.currentCorrelationId(),
                    receivedAt,
                    message.workflowId(),
                    message.coreBankId().value(),
                    message.messageId().value(),
                    message.messageType().isoCode()
            ));

            return new ReceivePaymentMessageResponse(
                    message.workflowId(),
                    message.messageId().value(),
                    message.messageType().isoCode(),
                    message.status().name(),
                    message.receivedAt()
            );
        }
    }
}
