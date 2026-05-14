package com.company.apps.access.domain.event;

import com.company.apps.common.event.DomainEvent;

import java.time.Instant;

public record CoreBankPaymentMessageReceivedEvent(
        String eventId,
        String correlationId,
        Instant occurredAt,
        String workflowId,
        String coreBankId,
        String messageId,
        String messageType
) implements DomainEvent {}
