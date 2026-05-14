package com.company.apps.access.domain.model;

public class DuplicateInboundMessageException extends RuntimeException {
    public DuplicateInboundMessageException(String message) {
        super(message);
    }
}
