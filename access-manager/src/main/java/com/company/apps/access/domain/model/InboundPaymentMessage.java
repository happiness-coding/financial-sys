package com.company.apps.access.domain.model;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class InboundPaymentMessage {
    private final String workflowId;
    private final CoreBankId coreBankId;
    private final PaymentMessageId messageId;
    private final PaymentMessageType messageType;
    private final RawIso20022Message rawMessage;
    private final Instant receivedAt;
    private final InboundMessageStatus status;

    private InboundPaymentMessage(
            String workflowId,
            CoreBankId coreBankId,
            PaymentMessageId messageId,
            PaymentMessageType messageType,
            RawIso20022Message rawMessage,
            Instant receivedAt,
            InboundMessageStatus status
    ) {
        this.workflowId = RequiredText.normalize(workflowId, "workflowId is required");
        this.coreBankId = Objects.requireNonNull(coreBankId, "coreBankId is required");
        this.messageId = Objects.requireNonNull(messageId, "messageId is required");
        this.messageType = Objects.requireNonNull(messageType, "messageType is required");
        this.rawMessage = Objects.requireNonNull(rawMessage, "rawMessage is required");
        this.receivedAt = Objects.requireNonNull(receivedAt, "receivedAt is required");
        this.status = Objects.requireNonNull(status, "status is required");
    }

    public static InboundPaymentMessage receivePacs008(
            CoreBankId coreBankId,
            PaymentMessageId messageId,
            RawIso20022Message rawMessage,
            Instant receivedAt
    ) {
        rawMessage.requireMessageType(PaymentMessageType.PACS_008);
        return new InboundPaymentMessage(
                "wf-" + UUID.randomUUID(),
                coreBankId,
                messageId,
                PaymentMessageType.PACS_008,
                rawMessage,
                receivedAt,
                InboundMessageStatus.ACCEPTED_FOR_PROCESSING
        );
    }

    public String workflowId() { return workflowId; }
    public CoreBankId coreBankId() { return coreBankId; }
    public PaymentMessageId messageId() { return messageId; }
    public PaymentMessageType messageType() { return messageType; }
    public RawIso20022Message rawMessage() { return rawMessage; }
    public Instant receivedAt() { return receivedAt; }
    public InboundMessageStatus status() { return status; }
}
