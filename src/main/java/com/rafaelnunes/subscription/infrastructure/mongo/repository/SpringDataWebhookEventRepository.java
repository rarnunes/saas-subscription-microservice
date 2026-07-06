package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.infrastructure.mongo.document.WebhookEventDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SpringDataWebhookEventRepository extends MongoRepository<WebhookEventDocument, String> {
    boolean existsByEventId(String eventId);
}
