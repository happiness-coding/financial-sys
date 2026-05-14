package com.company.apps.access.application.dto;

public record ReceivePacs008PaymentRequest(
        String coreBankId,
        String messageId,
        String rawMessage
) {}
