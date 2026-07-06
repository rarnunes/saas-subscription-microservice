package com.rafaelnunes.subscription.domain.model;

import java.time.Instant;
import java.util.Map;

public record WebhookEvent(
        String id,
        String eventId,
        String type,
        String externalPaymentId,
        Map<String, Object> payload,
        Instant receivedAt,
        boolean processed
) {
}
