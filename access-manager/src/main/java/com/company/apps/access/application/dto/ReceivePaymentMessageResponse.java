package com.company.apps.access.application.dto;

import java.time.Instant;

public record ReceivePaymentMessageResponse(
        String workflowId,
        String messageId,
        String messageType,
        String status,
        Instant acceptedAt
) {}
