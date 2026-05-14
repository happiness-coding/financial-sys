package com.company.apps.access.application.service;

import com.company.apps.access.application.dto.ReceivePacs008PaymentRequest;
import com.company.apps.access.domain.event.CoreBankPaymentMessageReceivedEvent;
import com.company.apps.access.domain.model.CoreBankId;
import com.company.apps.access.domain.model.DuplicateInboundMessageException;
import com.company.apps.access.domain.model.InboundPaymentMessage;
import com.company.apps.access.domain.model.PaymentMessageId;
import com.company.apps.access.domain.repository.InboundPaymentMessageRepository;
import com.company.apps.common.event.DomainEvent;
import com.company.apps.common.event.DomainEventPublisher;
import com.company.apps.common.logging.CorrelationIds;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class Pacs008InboundPaymentServiceTest {
    private static final Clock FIXED_CLOCK = Clock.fixed(Instant.parse("2026-05-15T01:02:03Z"), ZoneOffset.UTC);

    @Test
    void receivesPacs008MessageAndPublishesEvent() {
        RecordingInboundPaymentMessageRepository repository = new RecordingInboundPaymentMessageRepository();
        RecordingDomainEventPublisher eventPublisher = new RecordingDomainEventPublisher();
        Pacs008InboundPaymentService service = new Pacs008InboundPaymentService(repository, eventPublisher, FIXED_CLOCK);

        MDC.put(CorrelationIds.MDC_KEY, "corr-001");
        try {
            var response = service.receive(new ReceivePacs008PaymentRequest(
                    "core-bank-a",
                    "MSG-20260515-0001",
                    "<Document><FIToFICstmrCdtTrf><GrpHdr/></FIToFICstmrCdtTrf></Document>"
            ));

            assertThat(response.workflowId()).startsWith("wf-");
            assertThat(response.messageId()).isEqualTo("MSG-20260515-0001");
            assertThat(response.messageType()).isEqualTo("pacs.008");
            assertThat(response.status()).isEqualTo("ACCEPTED_FOR_PROCESSING");
            assertThat(response.acceptedAt()).isEqualTo(Instant.parse("2026-05-15T01:02:03Z"));

            InboundPaymentMessage saved = repository.saved.get();
            assertThat(saved.workflowId()).isEqualTo(response.workflowId());
            assertThat(saved.coreBankId().value()).isEqualTo("core-bank-a");

            CoreBankPaymentMessageReceivedEvent event =
                    (CoreBankPaymentMessageReceivedEvent) eventPublisher.published.get();
            assertThat(event.correlationId()).isEqualTo("corr-001");
            assertThat(event.workflowId()).isEqualTo(response.workflowId());
            assertThat(event.messageId()).isEqualTo("MSG-20260515-0001");
            assertThat(event.messageType()).isEqualTo("pacs.008");
        } finally {
            MDC.clear();
        }
    }

    @Test
    void rejectsDuplicateCoreBankMessage() {
        RecordingInboundPaymentMessageRepository repository = new RecordingInboundPaymentMessageRepository();
        RecordingDomainEventPublisher eventPublisher = new RecordingDomainEventPublisher();
        Pacs008InboundPaymentService service = new Pacs008InboundPaymentService(repository, eventPublisher, FIXED_CLOCK);
        ReceivePacs008PaymentRequest request = new ReceivePacs008PaymentRequest(
                "core-bank-a",
                "MSG-20260515-0001",
                "<Document><FIToFICstmrCdtTrf/></Document>"
        );

        service.receive(request);
        eventPublisher.published.set(null);

        assertThatThrownBy(() -> service.receive(request))
                .isInstanceOf(DuplicateInboundMessageException.class)
                .hasMessageContaining("already exists");
        assertThat(eventPublisher.published.get()).isNull();
        assertThat(eventPublisher.publishCount.get()).isEqualTo(1);
    }

    private static final class RecordingInboundPaymentMessageRepository implements InboundPaymentMessageRepository {
        private final AtomicReference<InboundPaymentMessage> saved = new AtomicReference<>();

        @Override
        public Optional<InboundPaymentMessage> findByWorkflowId(String workflowId) {
            return Optional.ofNullable(saved.get()).filter(message -> message.workflowId().equals(workflowId));
        }

        @Override
        public Optional<InboundPaymentMessage> findByCoreBankIdAndMessageId(CoreBankId coreBankId, PaymentMessageId messageId) {
            return Optional.ofNullable(saved.get())
                    .filter(message -> message.coreBankId().equals(coreBankId))
                    .filter(message -> message.messageId().equals(messageId));
        }

        @Override
        public InboundPaymentMessage save(InboundPaymentMessage message) {
            saved.set(message);
            return message;
        }
    }

    private static final class RecordingDomainEventPublisher implements DomainEventPublisher {
        private final AtomicReference<DomainEvent> published = new AtomicReference<>();
        private final AtomicInteger publishCount = new AtomicInteger();

        @Override
        public void publish(DomainEvent event) {
            publishCount.incrementAndGet();
            published.set(event);
        }
    }
}
