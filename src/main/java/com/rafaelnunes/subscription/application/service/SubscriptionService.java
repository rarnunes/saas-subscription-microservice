package com.rafaelnunes.subscription.application.service;

import com.rafaelnunes.subscription.application.dto.CreateSubscriptionRequest;
import com.rafaelnunes.subscription.application.dto.ExpireTrialsResponse;
import com.rafaelnunes.subscription.application.dto.SubscriptionResponse;
import com.rafaelnunes.subscription.domain.model.BillingCycle;
import com.rafaelnunes.subscription.domain.model.DomainEvent;
import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.SubscriptionPlan;
import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;
import com.rafaelnunes.subscription.domain.port.DomainEventPublisher;
import com.rafaelnunes.subscription.domain.port.SubscriptionPlanRepository;
import com.rafaelnunes.subscription.domain.port.SubscriptionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class SubscriptionService {
    private final SubscriptionPlanRepository planRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    public SubscriptionResponse create(CreateSubscriptionRequest request) {
        subscriptionRepository.findCurrentByCompanyId(request.companyId())
                .ifPresent(subscription -> {
                    throw new BusinessRuleException("Company already has a current subscription");
                });

        SubscriptionPlan plan = planRepository.findByCode(request.planCode())
                .orElseThrow(() -> new NotFoundException("Subscription plan not found"));

        Instant now = clock.instant();
        boolean trial = plan.billingCycle() == BillingCycle.TRIAL;
        Subscription subscription = new Subscription(
                null,
                request.companyId(),
                plan.id(),
                trial ? SubscriptionStatus.TRIAL_ACTIVE : SubscriptionStatus.ACTIVE,
                trial ? now.plus(plan.trialDays(), ChronoUnit.DAYS) : null,
                trial ? null : calculatePeriodEnd(now, plan.billingCycle()),
                now,
                now
        );

        Subscription saved = subscriptionRepository.save(subscription);
        eventPublisher.publish(DomainEvent.of("subscription.created", saved.id()));
        return SubscriptionResponse.from(saved);
    }

    public SubscriptionResponse getCurrent(String companyId) {
        return subscriptionRepository.findCurrentByCompanyId(companyId)
                .map(SubscriptionResponse::from)
                .orElseThrow(() -> new NotFoundException("Current subscription not found"));
    }

    public ExpireTrialsResponse expireTrials() {
        Instant now = clock.instant();
        int expired = subscriptionRepository.findByStatusAndTrialEndsAtBefore(SubscriptionStatus.TRIAL_ACTIVE, now)
                .stream()
                .filter(subscription -> subscription.trialExpired(now))
                .map(subscription -> subscription.expire(now))
                .map(subscriptionRepository::save)
                .peek(subscription -> eventPublisher.publish(DomainEvent.of("subscription.trial_expired", subscription.id())))
                .toList()
                .size();

        return new ExpireTrialsResponse(expired);
    }

    private Instant calculatePeriodEnd(Instant now, BillingCycle cycle) {
        return switch (cycle) {
            case MONTHLY -> now.plus(30, ChronoUnit.DAYS);
            case SEMIANNUAL -> now.plus(180, ChronoUnit.DAYS);
            case ANNUAL -> now.plus(365, ChronoUnit.DAYS);
            case TRIAL -> null;
        };
    }
}
