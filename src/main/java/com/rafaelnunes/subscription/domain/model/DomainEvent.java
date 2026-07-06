package com.rafaelnunes.subscription.domain.model;

import java.time.Instant;

public record DomainEvent(String name, String aggregateId, Instant occurredAt) {
    public static DomainEvent of(String name, String aggregateId) {
        return new DomainEvent(name, aggregateId, Instant.now());
    }
}
