package com.company.apps.access.infrastructure.persistence;

import com.company.apps.access.domain.model.CoreBankId;
import com.company.apps.access.domain.model.DuplicateInboundMessageException;
import com.company.apps.access.domain.model.InboundPaymentMessage;
import com.company.apps.access.domain.model.PaymentMessageId;
import com.company.apps.access.domain.model.RawIso20022Message;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryInboundPaymentMessageRepositoryTest {

    @Test
    void savesAndFindsInboundMessageByWorkflowIdAndExternalMessageKey() {
        InMemoryInboundPaymentMessageRepository repository = new InMemoryInboundPaymentMessageRepository();
        InboundPaymentMessage message = pacs008("core-bank-a", "MSG-20260515-0001");

        repository.save(message);

        assertThat(repository.findByWorkflowId(message.workflowId())).containsSame(message);
        assertThat(repository.findByCoreBankIdAndMessageId(
                CoreBankId.of("core-bank-a"),
                PaymentMessageId.of("MSG-20260515-0001")
        )).containsSame(message);
    }

    @Test
    void rejectsDuplicateCoreBankMessageKey() {
        InMemoryInboundPaymentMessageRepository repository = new InMemoryInboundPaymentMessageRepository();
        repository.save(pacs008("core-bank-a", "MSG-20260515-0001"));

        assertThatThrownBy(() -> repository.save(pacs008("core-bank-a", "MSG-20260515-0001")))
                .isInstanceOf(DuplicateInboundMessageException.class)
                .hasMessageContaining("already exists");
    }

    private static InboundPaymentMessage pacs008(String coreBankId, String messageId) {
        return InboundPaymentMessage.receivePacs008(
                CoreBankId.of(coreBankId),
                PaymentMessageId.of(messageId),
                RawIso20022Message.pacs008("<Document><FIToFICstmrCdtTrf/></Document>"),
                Instant.parse("2026-05-15T01:02:03Z")
        );
    }
}
