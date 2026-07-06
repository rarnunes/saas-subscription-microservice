package com.rafaelnunes.subscription.application.service;

import com.rafaelnunes.subscription.application.dto.PaymentWebhookRequest;
import com.rafaelnunes.subscription.domain.model.DomainEvent;
import com.rafaelnunes.subscription.domain.model.Payment;
import com.rafaelnunes.subscription.domain.model.PaymentStatus;
import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;
import com.rafaelnunes.subscription.domain.model.WebhookEvent;
import com.rafaelnunes.subscription.domain.port.DomainEventPublisher;
import com.rafaelnunes.subscription.domain.port.PaymentRepository;
import com.rafaelnunes.subscription.domain.port.SubscriptionRepository;
import com.rafaelnunes.subscription.domain.port.WebhookEventRepository;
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

class PaymentServiceTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);
    private final InMemoryPaymentRepository paymentRepository = new InMemoryPaymentRepository();
    private final InMemorySubscriptionRepository subscriptionRepository = new InMemorySubscriptionRepository();
    private final InMemoryWebhookRepository webhookRepository = new InMemoryWebhookRepository();
    private final CapturingEventPublisher eventPublisher = new CapturingEventPublisher();
    private final PaymentService service = new PaymentService(paymentRepository, subscriptionRepository, webhookRepository, eventPublisher, clock);

    @Test
    void processesPaymentReceivedWebhookAndActivatesSubscription() {
        subscriptionRepository.save(new Subscription("sub-1", "company-1", "plan-1", SubscriptionStatus.PAST_DUE,
                null, null, clock.instant(), clock.instant()));

        var response = service.handleWebhook(new PaymentWebhookRequest(
                "evt-1",
                "payment.received",
                "pay-1",
                PaymentStatus.RECEIVED,
                "sub-1",
                new BigDecimal("49.90"),
                null
        ));

        assertThat(response.processed()).isTrue();
        assertThat(paymentRepository.findByExternalPaymentId("pay-1")).get().extracting(Payment::status).isEqualTo(PaymentStatus.RECEIVED);
        assertThat(subscriptionRepository.findById("sub-1")).get().extracting(Subscription::status).isEqualTo(SubscriptionStatus.ACTIVE);
        assertThat(eventPublisher.events).extracting(DomainEvent::name)
                .contains("payment.webhook_processed", "subscription.payment_received");
    }

    @Test
    void ignoresDuplicateWebhookEvent() {
        webhookRepository.save(new WebhookEvent("webhook-1", "evt-1", "payment.received", "pay-1", null, clock.instant(), true));

        var response = service.handleWebhook(new PaymentWebhookRequest(
                "evt-1",
                "payment.received",
                "pay-1",
                PaymentStatus.RECEIVED,
                "sub-1",
                BigDecimal.TEN,
                null
        ));

        assertThat(response.processed()).isFalse();
        assertThat(paymentRepository.findByExternalPaymentId("pay-1")).isEmpty();
    }

    private static class InMemoryPaymentRepository implements PaymentRepository {
        private final List<Payment> payments = new ArrayList<>();

        @Override
        public Payment save(Payment payment) {
            Payment withId = payment.id() == null
                    ? new Payment(UUID.randomUUID().toString(), payment.subscriptionId(), payment.externalPaymentId(), payment.amount(),
                    payment.status(), payment.method(), payment.dueDate(), payment.paidAt(), payment.createdAt(), payment.updatedAt())
                    : payment;
            payments.removeIf(existing -> existing.id().equals(withId.id()));
            payments.add(withId);
            return withId;
        }

        @Override
        public Optional<Payment> findByExternalPaymentId(String externalPaymentId) {
            return payments.stream().filter(payment -> payment.externalPaymentId().equals(externalPaymentId)).findFirst();
        }

        @Override
        public List<Payment> findBySubscriptionId(String subscriptionId) {
            return payments.stream().filter(payment -> payment.subscriptionId().equals(subscriptionId)).toList();
        }
    }

    private static class InMemorySubscriptionRepository implements SubscriptionRepository {
        private final List<Subscription> subscriptions = new ArrayList<>();

        @Override
        public Subscription save(Subscription subscription) {
            subscriptions.removeIf(existing -> existing.id().equals(subscription.id()));
            subscriptions.add(subscription);
            return subscription;
        }

        @Override
        public Optional<Subscription> findCurrentByCompanyId(String companyId) {
            return subscriptions.stream().filter(subscription -> subscription.companyId().equals(companyId)).findFirst();
        }

        @Override
        public Optional<Subscription> findById(String id) {
            return subscriptions.stream().filter(subscription -> subscription.id().equals(id)).findFirst();
        }

        @Override
        public List<Subscription> findByStatusAndTrialEndsAtBefore(SubscriptionStatus status, Instant now) {
            return List.of();
        }
    }

    private static class InMemoryWebhookRepository implements WebhookEventRepository {
        private final List<WebhookEvent> events = new ArrayList<>();

        @Override
        public WebhookEvent save(WebhookEvent event) {
            events.add(event);
            return event;
        }

        @Override
        public boolean existsByEventId(String eventId) {
            return events.stream().anyMatch(event -> event.eventId().equals(eventId));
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
