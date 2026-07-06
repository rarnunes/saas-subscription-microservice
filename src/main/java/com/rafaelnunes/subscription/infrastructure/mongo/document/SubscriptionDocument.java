package com.rafaelnunes.subscription.infrastructure.mongo.document;

import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("subscriptions")
public class SubscriptionDocument {
    @Id
    private String id;
    @Indexed
    private String companyId;
    private String planId;
    private SubscriptionStatus status;
    private Instant trialEndsAt;
    private Instant currentPeriodEndsAt;
    private Instant createdAt;
    private Instant updatedAt;

    public static SubscriptionDocument fromDomain(Subscription subscription) {
        return new SubscriptionDocument(
                subscription.id(),
                subscription.companyId(),
                subscription.planId(),
                subscription.status(),
                subscription.trialEndsAt(),
                subscription.currentPeriodEndsAt(),
                subscription.createdAt(),
                subscription.updatedAt()
        );
    }

    public Subscription toDomain() {
        return new Subscription(id, companyId, planId, status, trialEndsAt, currentPeriodEndsAt, createdAt, updatedAt);
    }
}
