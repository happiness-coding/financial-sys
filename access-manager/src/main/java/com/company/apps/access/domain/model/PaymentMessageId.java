package com.company.apps.access.domain.model;

public record PaymentMessageId(String value) {
    private static final int MAX_LENGTH = 35;

    public PaymentMessageId {
        value = RequiredText.normalize(value, "messageId is required");
        if (value.length() > MAX_LENGTH) {
            throw new InvalidInboundPaymentMessageException("messageId must not exceed " + MAX_LENGTH + " characters");
        }
    }

    public static PaymentMessageId of(String value) {
        return new PaymentMessageId(value);
    }
}
