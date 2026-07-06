package com.rafaelnunes.subscription.infrastructure.mongo.document;

import com.rafaelnunes.subscription.domain.model.WebhookEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("webhook_events")
public class WebhookEventDocument {
    @Id
    private String id;
    @Indexed(unique = true)
    private String eventId;
    private String type;
    private String externalPaymentId;
    private Map<String, Object> payload;
    private Instant receivedAt;
    private boolean processed;

    public static WebhookEventDocument fromDomain(WebhookEvent event) {
        return new WebhookEventDocument(
                event.id(),
                event.eventId(),
                event.type(),
                event.externalPaymentId(),
                event.payload(),
                event.receivedAt(),
                event.processed()
        );
    }

    public WebhookEvent toDomain() {
        return new WebhookEvent(id, eventId, type, externalPaymentId, payload, receivedAt, processed);
    }
}
