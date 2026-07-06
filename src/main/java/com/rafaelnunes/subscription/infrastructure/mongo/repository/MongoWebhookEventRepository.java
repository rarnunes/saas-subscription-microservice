package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.domain.model.WebhookEvent;
import com.rafaelnunes.subscription.domain.port.WebhookEventRepository;
import com.rafaelnunes.subscription.infrastructure.mongo.document.WebhookEventDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class MongoWebhookEventRepository implements WebhookEventRepository {
    private final SpringDataWebhookEventRepository repository;

    @Override
    public WebhookEvent save(WebhookEvent event) {
        return repository.save(WebhookEventDocument.fromDomain(event)).toDomain();
    }

    @Override
    public boolean existsByEventId(String eventId) {
        return repository.existsByEventId(eventId);
    }
}
