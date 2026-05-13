package com.company.apps.access.application.handler;

import com.company.apps.access.application.command.SubmitPaymentInstructionCommand;
import com.company.apps.access.domain.event.PaymentInstructionReceivedEvent;
import com.company.apps.access.domain.model.CoreBankPaymentInstruction;
import com.company.apps.access.domain.model.PaymentMessageType;
import com.company.apps.access.domain.repository.PaymentInstructionRepository;
import com.company.apps.common.event.DomainEvent;
import com.company.apps.common.event.DomainEventPublisher;
import com.company.apps.common.logging.CorrelationIds;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class SubmitPaymentInstructionHandlerTest {

    @Test
    void savesInstructionAndPublishesReceivedEvent() {
        RecordingPaymentInstructionRepository repository = new RecordingPaymentInstructionRepository();
        RecordingDomainEventPublisher eventPublisher = new RecordingDomainEventPublisher();
        SubmitPaymentInstructionHandler handler = new SubmitPaymentInstructionHandler(repository, eventPublisher);

        MDC.put(CorrelationIds.MDC_KEY, "corr-001");
        try {
            var response = handler.handle(new SubmitPaymentInstructionCommand(
                    "core-bank-a",
                    "MSG-20260513-0001",
                    PaymentMessageType.PACS_008,
                    "<FIToFICstmrCdtTrf/>"
            ));

            assertThat(response.workflowId()).startsWith("wf-");
            assertThat(response.messageId()).isEqualTo("MSG-20260513-0001");
            assertThat(response.status()).isEqualTo("RECEIVED");

            CoreBankPaymentInstruction saved = repository.saved.get();
            assertThat(saved.workflowId()).isEqualTo(response.workflowId());
            assertThat(saved.messageType()).isEqualTo(PaymentMessageType.PACS_008);

            PaymentInstructionReceivedEvent event = (PaymentInstructionReceivedEvent) eventPublisher.published.get();
            assertThat(event.correlationId()).isEqualTo("corr-001");
            assertThat(event.workflowId()).isEqualTo(response.workflowId());
            assertThat(event.messageId()).isEqualTo("MSG-20260513-0001");
            assertThat(event.messageType()).isEqualTo("PACS_008");
        } finally {
            MDC.clear();
        }
    }

    private static final class RecordingPaymentInstructionRepository implements PaymentInstructionRepository {
        private final AtomicReference<CoreBankPaymentInstruction> saved = new AtomicReference<>();

        @Override
        public Optional<CoreBankPaymentInstruction> findByWorkflowId(String workflowId) {
            return Optional.ofNullable(saved.get()).filter(instruction -> instruction.workflowId().equals(workflowId));
        }

        @Override
        public CoreBankPaymentInstruction save(CoreBankPaymentInstruction instruction) {
            saved.set(instruction);
            return instruction;
        }
    }

    private static final class RecordingDomainEventPublisher implements DomainEventPublisher {
        private final AtomicReference<DomainEvent> published = new AtomicReference<>();

        @Override
        public void publish(DomainEvent event) {
            published.set(event);
        }
    }
}
