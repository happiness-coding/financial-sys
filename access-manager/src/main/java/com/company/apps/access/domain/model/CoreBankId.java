package com.company.apps.access.domain.model;

public record CoreBankId(String value) {
    private static final int MAX_LENGTH = 64;

    public CoreBankId {
        value = RequiredText.normalize(value, "coreBankId is required");
        if (value.length() > MAX_LENGTH) {
            throw new InvalidInboundPaymentMessageException("coreBankId must not exceed " + MAX_LENGTH + " characters");
        }
    }

    public static CoreBankId of(String value) {
        return new CoreBankId(value);
    }
}
