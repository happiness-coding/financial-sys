package com.company.apps.access.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CoreBankPaymentInstructionTest {

    @Test
    void receivesPacs008Instruction() {
        CoreBankPaymentInstruction instruction = CoreBankPaymentInstruction.receive(
                "core-bank-a",
                "MSG-20260513-0001",
                PaymentMessageType.PACS_008,
                "<FIToFICstmrCdtTrf/>",
                Instant.parse("2026-05-13T00:00:00Z")
        );

        assertThat(instruction.workflowId()).startsWith("wf-");
        assertThat(instruction.coreBankId()).isEqualTo("core-bank-a");
        assertThat(instruction.messageId()).isEqualTo("MSG-20260513-0001");
        assertThat(instruction.messageType()).isEqualTo(PaymentMessageType.PACS_008);
        assertThat(instruction.status()).isEqualTo(PaymentInstructionStatus.RECEIVED);
    }

    @Test
    void rejectsBlankRawMessage() {
        assertThatThrownBy(() -> CoreBankPaymentInstruction.receive(
                "core-bank-a",
                "MSG-20260513-0001",
                PaymentMessageType.PACS_009,
                " ",
                Instant.parse("2026-05-13T00:00:00Z")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("rawMessage is required");
    }
}
