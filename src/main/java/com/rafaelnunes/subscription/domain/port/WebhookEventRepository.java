package com.rafaelnunes.subscription.domain.port;

import com.rafaelnunes.subscription.domain.model.WebhookEvent;

public interface WebhookEventRepository {
    WebhookEvent save(WebhookEvent event);

    boolean existsByEventId(String eventId);
}
