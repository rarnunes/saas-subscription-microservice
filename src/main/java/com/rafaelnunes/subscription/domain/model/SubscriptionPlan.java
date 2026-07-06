package com.rafaelnunes.subscription.domain.model;

import java.math.BigDecimal;

public record SubscriptionPlan(
        String id,
        String code,
        String name,
        BillingCycle billingCycle,
        BigDecimal price,
        int trialDays,
        boolean active
) {
}
