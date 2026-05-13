package com.company.apps.common.event;

import java.time.Instant;

public interface DomainEvent {
    String eventId();
    String correlationId();
    Instant occurredAt();
}
