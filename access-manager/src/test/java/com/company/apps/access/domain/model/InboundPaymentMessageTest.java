package com.company.apps.access.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InboundPaymentMessageTest {

    @Test
    void receivesPacs008Message() {
        InboundPaymentMessage message = InboundPaymentMessage.receivePacs008(
                CoreBankId.of("core-bank-a"),
                PaymentMessageId.of("MSG-20260515-0001"),
                RawIso20022Message.pacs008("<Document><FIToFICstmrCdtTrf/></Document>"),
                Instant.parse("2026-05-15T01:02:03Z")
        );

        assertThat(message.workflowId()).startsWith("wf-");
        assertThat(message.coreBankId().value()).isEqualTo("core-bank-a");
        assertThat(message.messageId().value()).isEqualTo("MSG-20260515-0001");
        assertThat(message.messageType()).isEqualTo(PaymentMessageType.PACS_008);
        assertThat(message.messageType().isoCode()).isEqualTo("pacs.008");
        assertThat(message.status()).isEqualTo(InboundMessageStatus.ACCEPTED_FOR_PROCESSING);
    }

    @Test
    void rejectsPayloadThatDoesNotLookLikePacs008() {
        assertThatThrownBy(() -> RawIso20022Message.pacs008("<Document><FICdtTrf/></Document>"))
                .isInstanceOf(InvalidInboundPaymentMessageException.class)
                .hasMessageContaining("pacs.008");
    }

    @Test
    void rejectsMessageIdLongerThanIsoMax35Text() {
        assertThatThrownBy(() -> PaymentMessageId.of("M".repeat(36)))
                .isInstanceOf(InvalidInboundPaymentMessageException.class)
                .hasMessageContaining("must not exceed 35");
    }
}
