package com.rafaelnunes.subscription.application.service;

import com.rafaelnunes.subscription.application.dto.CreateSubscriptionRequest;
import com.rafaelnunes.subscription.domain.model.BillingCycle;
import com.rafaelnunes.subscription.domain.model.DomainEvent;
import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.SubscriptionPlan;
import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;
import com.rafaelnunes.subscription.domain.port.DomainEventPublisher;
import com.rafaelnunes.subscription.domain.port.SubscriptionPlanRepository;
import com.rafaelnunes.subscription.domain.port.SubscriptionRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SubscriptionServiceTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
    private final InMemoryPlanRepository planRepository = new InMemoryPlanRepository();
    private final InMemorySubscriptionRepository subscriptionRepository = new InMemorySubscriptionRepository();
    private final CapturingEventPublisher eventPublisher = new CapturingEventPublisher();
    private final SubscriptionService service = new SubscriptionService(planRepository, subscriptionRepository, eventPublisher, clock);

    @Test
    void createsTrialSubscriptionWithTrialEndDate() {
        planRepository.save(new SubscriptionPlan("plan-trial", "TRIAL", "Trial", BillingCycle.TRIAL, BigDecimal.ZERO, 14, true));

        var response = service.create(new CreateSubscriptionRequest("company-1", "TRIAL"));

        assertThat(response.id()).isNotBlank();
        assertThat(response.status()).isEqualTo(SubscriptionStatus.TRIAL_ACTIVE);
        assertThat(response.trialEndsAt()).isEqualTo(Instant.parse("2026-01-15T00:00:00Z"));
        assertThat(eventPublisher.events).extracting(DomainEvent::name).containsExactly("subscription.created");
    }

    @Test
    void rejectsSecondCurrentSubscriptionForSameCompany() {
        planRepository.save(new SubscriptionPlan("plan-monthly", "MONTHLY", "Monthly", BillingCycle.MONTHLY, BigDecimal.TEN, 0, true));
        service.create(new CreateSubscriptionRequest("company-1", "MONTHLY"));

        assertThatThrownBy(() -> service.create(new CreateSubscriptionRequest("company-1", "MONTHLY")))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessage("Company already has a current subscription");
    }

    @Test
    void expiresOnlyExpiredTrialSubscriptions() {
        subscriptionRepository.save(new Subscription("old-trial", "company-1", "plan-trial", SubscriptionStatus.TRIAL_ACTIVE,
                Instant.parse("2025-12-31T00:00:00Z"), null, clock.instant(), clock.instant()));
        subscriptionRepository.save(new Subscription("future-trial", "company-2", "plan-trial", SubscriptionStatus.TRIAL_ACTIVE,
                Instant.parse("2026-01-02T00:00:00Z"), null, clock.instant(), clock.instant()));

        var response = service.expireTrials();

        assertThat(response.expiredSubscriptions()).isEqualTo(1);
        assertThat(subscriptionRepository.findById("old-trial")).get().extracting(Subscription::status).isEqualTo(SubscriptionStatus.EXPIRED);
        assertThat(subscriptionRepository.findById("future-trial")).get().extracting(Subscription::status).isEqualTo(SubscriptionStatus.TRIAL_ACTIVE);
    }

    private static class InMemoryPlanRepository implements SubscriptionPlanRepository {
        private final List<SubscriptionPlan> plans = new ArrayList<>();

        @Override
        public SubscriptionPlan save(SubscriptionPlan plan) {
            plans.add(plan);
            return plan;
        }

        @Override
        public List<SubscriptionPlan> findAllActive() {
            return plans.stream().filter(SubscriptionPlan::active).toList();
        }

        @Override
        public Optional<SubscriptionPlan> findByCode(String code) {
            return plans.stream().filter(plan -> plan.code().equals(code)).findFirst();
        }

        @Override
        public boolean existsByCode(String code) {
            return plans.stream().anyMatch(plan -> plan.code().equals(code));
        }
    }

    private static class InMemorySubscriptionRepository implements SubscriptionRepository {
        private final List<Subscription> subscriptions = new ArrayList<>();

        @Override
        public Subscription save(Subscription subscription) {
            Subscription withId = subscription.id() == null
                    ? new Subscription(UUID.randomUUID().toString(), subscription.companyId(), subscription.planId(), subscription.status(),
                    subscription.trialEndsAt(), subscription.currentPeriodEndsAt(), subscription.createdAt(), subscription.updatedAt())
                    : subscription;
            subscriptions.removeIf(existing -> existing.id().equals(withId.id()));
            subscriptions.add(withId);
            return withId;
        }

        @Override
        public Optional<Subscription> findCurrentByCompanyId(String companyId) {
            return subscriptions.stream()
                    .filter(subscription -> subscription.companyId().equals(companyId))
                    .filter(subscription -> List.of(SubscriptionStatus.TRIAL_ACTIVE, SubscriptionStatus.ACTIVE, SubscriptionStatus.PAST_DUE, SubscriptionStatus.BLOCKED).contains(subscription.status()))
                    .findFirst();
        }

        @Override
        public Optional<Subscription> findById(String id) {
            return subscriptions.stream().filter(subscription -> subscription.id().equals(id)).findFirst();
        }

        @Override
        public List<Subscription> findByStatusAndTrialEndsAtBefore(SubscriptionStatus status, Instant now) {
            return subscriptions.stream()
                    .filter(subscription -> subscription.status() == status)
                    .filter(subscription -> subscription.trialEndsAt() != null && subscription.trialEndsAt().isBefore(now))
                    .toList();
        }
    }

    private static class CapturingEventPublisher implements DomainEventPublisher {
        private final List<DomainEvent> events = new ArrayList<>();

        @Override
        public void publish(DomainEvent event) {
            events.add(event);
        }
    }
}
