package com.rafaelnunes.subscription.domain.port;

import com.rafaelnunes.subscription.domain.model.DomainEvent;

public interface DomainEventPublisher {
    void publish(DomainEvent event);
}
