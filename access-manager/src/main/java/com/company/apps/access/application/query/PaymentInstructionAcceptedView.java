package com.company.apps.access.application.query;

public record PaymentInstructionAcceptedView(
        String workflowId,
        String messageId,
        String status
) {}
