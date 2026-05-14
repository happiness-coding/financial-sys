package com.company.apps.access.domain.model;

public record RawIso20022Message(String value) {
    private static final String PACS_008_BUSINESS_ELEMENT = "FIToFICstmrCdtTrf";

    public RawIso20022Message {
        value = RequiredText.normalize(value, "rawMessage is required");
    }

    public static RawIso20022Message pacs008(String value) {
        RawIso20022Message message = new RawIso20022Message(value);
        message.requireMessageType(PaymentMessageType.PACS_008);
        return message;
    }

    public void requireMessageType(PaymentMessageType expectedType) {
        if (expectedType == PaymentMessageType.PACS_008 && !value.contains(PACS_008_BUSINESS_ELEMENT)) {
            throw new InvalidInboundPaymentMessageException(
                    "rawMessage does not look like a pacs.008 FIToFICstmrCdtTrf payload"
            );
        }
    }
}
