package com.rafaelnunes.subscription.infrastructure.event;

import com.rafaelnunes.subscription.domain.model.DomainEvent;
import com.rafaelnunes.subscription.domain.port.DomainEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class InMemoryDomainEventPublisher implements DomainEventPublisher {
    private final List<DomainEvent> events = Collections.synchronizedList(new ArrayList<>());

    @Override
    public void publish(DomainEvent event) {
        events.add(event);
        log.info("Domain event published: {}", event);
    }

    public List<DomainEvent> publishedEvents() {
        return List.copyOf(events);
    }
}
