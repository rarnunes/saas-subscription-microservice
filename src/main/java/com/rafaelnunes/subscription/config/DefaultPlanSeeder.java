package com.rafaelnunes.subscription.config;

import com.rafaelnunes.subscription.domain.model.BillingCycle;
import com.rafaelnunes.subscription.domain.model.SubscriptionPlan;
import com.rafaelnunes.subscription.domain.port.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DefaultPlanSeeder implements CommandLineRunner {
    private final SubscriptionPlanRepository planRepository;

    @Override
    public void run(String... args) {
        List<SubscriptionPlan> plans = List.of(
                new SubscriptionPlan(null, "TRIAL", "Trial", BillingCycle.TRIAL, BigDecimal.ZERO, 14, true),
                new SubscriptionPlan(null, "MONTHLY", "Monthly", BillingCycle.MONTHLY, new BigDecimal("49.90"), 0, true),
                new SubscriptionPlan(null, "SEMIANNUAL", "Semiannual", BillingCycle.SEMIANNUAL, new BigDecimal("269.40"), 0, true),
                new SubscriptionPlan(null, "ANNUAL", "Annual", BillingCycle.ANNUAL, new BigDecimal("478.80"), 0, true)
        );

        plans.stream()
                .filter(plan -> !planRepository.existsByCode(plan.code()))
                .forEach(planRepository::save);
    }
}
