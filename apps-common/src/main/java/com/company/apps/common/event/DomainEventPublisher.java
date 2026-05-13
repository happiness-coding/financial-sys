package com.company.apps.common.event;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
}
