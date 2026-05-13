package com.company.apps.access.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class CoreBankPaymentInstruction {
    private final String workflowId;
    private final String coreBankId;
    private final String messageId;
    private final PaymentMessageType messageType;
    private final String rawMessage;
    private final Instant receivedAt;
    private final PaymentInstructionStatus status;

    private CoreBankPaymentInstruction(
            String workflowId,
            String coreBankId,
            String messageId,
            PaymentMessageType messageType,
            String rawMessage,
            Instant receivedAt,
            PaymentInstructionStatus status
    ) {
        this.workflowId = requireText(workflowId, "workflowId is required");
        this.coreBankId = requireText(coreBankId, "coreBankId is required");
        this.messageId = requireText(messageId, "messageId is required");
        this.messageType = Objects.requireNonNull(messageType, "messageType is required");
        this.rawMessage = requireText(rawMessage, "rawMessage is required");
        this.receivedAt = Objects.requireNonNull(receivedAt, "receivedAt is required");
        this.status = Objects.requireNonNull(status, "status is required");
    }

    public static CoreBankPaymentInstruction receive(
            String coreBankId,
            String messageId,
            PaymentMessageType messageType,
            String rawMessage,
            Instant receivedAt
    ) {
        return new CoreBankPaymentInstruction(
                "wf-" + UUID.randomUUID(),
                coreBankId,
                messageId,
                messageType,
                rawMessage,
                receivedAt,
                PaymentInstructionStatus.RECEIVED
        );
    }

    public String workflowId() { return workflowId; }
    public String coreBankId() { return coreBankId; }
    public String messageId() { return messageId; }
    public PaymentMessageType messageType() { return messageType; }
    public String rawMessage() { return rawMessage; }
    public Instant receivedAt() { return receivedAt; }
    public PaymentInstructionStatus status() { return status; }

    private static String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
