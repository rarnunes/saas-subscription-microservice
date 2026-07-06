package com.rafaelnunes.subscription.domain.model;

import java.time.Instant;

public record Subscription(
        String id,
        String companyId,
        String planId,
        SubscriptionStatus status,
        Instant trialEndsAt,
        Instant currentPeriodEndsAt,
        Instant createdAt,
        Instant updatedAt
) {
    public boolean trialExpired(Instant now) {
        return status == SubscriptionStatus.TRIAL_ACTIVE
                && trialEndsAt != null
                && trialEndsAt.isBefore(now);
    }

    public Subscription expire(Instant now) {
        return new Subscription(id, companyId, planId, SubscriptionStatus.EXPIRED, trialEndsAt, currentPeriodEndsAt, createdAt, now);
    }

    public Subscription markActive(Instant now) {
        return new Subscription(id, companyId, planId, SubscriptionStatus.ACTIVE, trialEndsAt, currentPeriodEndsAt, createdAt, now);
    }

    public Subscription markPastDue(Instant now) {
        return new Subscription(id, companyId, planId, SubscriptionStatus.PAST_DUE, trialEndsAt, currentPeriodEndsAt, createdAt, now);
    }
}
