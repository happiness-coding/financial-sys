package com.company.apps.access.domain.model;

public enum PaymentMessageType {
    PACS_008("pacs.008"),
    PACS_009("pacs.009");

    private final String isoCode;

    PaymentMessageType(String isoCode) {
        this.isoCode = isoCode;
    }

    public String isoCode() {
        return isoCode;
    }
}
