package com.rafaelnunes.subscription.application.dto;

import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;

import java.time.Instant;

public record SubscriptionResponse(
        String id,
        String companyId,
        String planId,
        SubscriptionStatus status,
        Instant trialEndsAt,
        Instant currentPeriodEndsAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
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
}
