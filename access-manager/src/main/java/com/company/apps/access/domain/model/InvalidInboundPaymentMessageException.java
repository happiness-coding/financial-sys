package com.company.apps.access.domain.model;

public class InvalidInboundPaymentMessageException extends RuntimeException {
    public InvalidInboundPaymentMessageException(String message) {
        super(message);
    }
}
