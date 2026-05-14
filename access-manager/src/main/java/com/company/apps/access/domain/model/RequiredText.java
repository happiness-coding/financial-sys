package com.company.apps.access.domain.model;

final class RequiredText {
    private RequiredText() {}

    static String normalize(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new InvalidInboundPaymentMessageException(message);
        }
        return value.trim();
    }
}
