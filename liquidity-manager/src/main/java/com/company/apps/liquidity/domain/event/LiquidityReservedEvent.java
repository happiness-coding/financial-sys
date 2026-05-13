package com.company.apps.liquidity.domain.event;

import com.company.apps.common.event.DomainEvent;

import java.math.BigDecimal;
import java.time.Instant;

public record LiquidityReservedEvent(
        String eventId,
        String correlationId,
        Instant occurredAt,
        String accountId,
        BigDecimal amount,
        String currency
) implements DomainEvent {}
