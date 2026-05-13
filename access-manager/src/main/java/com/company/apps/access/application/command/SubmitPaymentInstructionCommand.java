package com.company.apps.access.application.command;

import com.company.apps.access.domain.model.PaymentMessageType;

public record SubmitPaymentInstructionCommand(
        String coreBankId,
        String messageId,
        PaymentMessageType messageType,
        String rawMessage
) {}
