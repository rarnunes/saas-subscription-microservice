package com.rafaelnunes.subscription.application.dto;

import com.rafaelnunes.subscription.domain.model.BillingCycle;
import com.rafaelnunes.subscription.domain.model.SubscriptionPlan;

import java.math.BigDecimal;

public record SubscriptionPlanResponse(
        String id,
        String code,
        String name,
        BillingCycle billingCycle,
        BigDecimal price,
        int trialDays
) {
    public static SubscriptionPlanResponse from(SubscriptionPlan plan) {
        return new SubscriptionPlanResponse(
                plan.id(),
                plan.code(),
                plan.name(),
                plan.billingCycle(),
                plan.price(),
                plan.trialDays()
        );
    }
}
