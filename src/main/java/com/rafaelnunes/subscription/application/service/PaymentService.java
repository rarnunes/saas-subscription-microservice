package com.rafaelnunes.subscription.application.service;

import com.rafaelnunes.subscription.application.dto.PaymentResponse;
import com.rafaelnunes.subscription.application.dto.PaymentWebhookRequest;
import com.rafaelnunes.subscription.application.dto.WebhookResponse;
import com.rafaelnunes.subscription.domain.model.DomainEvent;
import com.rafaelnunes.subscription.domain.model.Payment;
import com.rafaelnunes.subscription.domain.model.PaymentMethod;
import com.rafaelnunes.subscription.domain.model.PaymentStatus;
import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.WebhookEvent;
import com.rafaelnunes.subscription.domain.port.DomainEventPublisher;
import com.rafaelnunes.subscription.domain.port.PaymentRepository;
import com.rafaelnunes.subscription.domain.port.SubscriptionRepository;
import com.rafaelnunes.subscription.domain.port.WebhookEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PaymentService {
    private final PaymentRepository paymentRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final WebhookEventRepository webhookEventRepository;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    public List<PaymentResponse> listBySubscriptionId(String subscriptionId) {
        return paymentRepository.findBySubscriptionId(subscriptionId)
                .stream()
                .map(PaymentResponse::from)
                .toList();
    }

    public WebhookResponse handleWebhook(PaymentWebhookRequest request) {
        if (webhookEventRepository.existsByEventId(request.eventId())) {
            return new WebhookResponse(request.eventId(), false);
        }

        Instant now = clock.instant();
        Payment payment = upsertPayment(request, now);
        updateSubscriptionStatus(payment, now);
        WebhookEvent event = new WebhookEvent(
                null,
                request.eventId(),
                request.type(),
                request.externalPaymentId(),
                request.payload() == null ? Map.of() : request.payload(),
                now,
                true
        );
        webhookEventRepository.save(event);
        eventPublisher.publish(DomainEvent.of("payment.webhook_processed", payment.id()));
        return new WebhookResponse(request.eventId(), true);
    }

    private Payment upsertPayment(PaymentWebhookRequest request, Instant now) {
        Payment existing = paymentRepository.findByExternalPaymentId(request.externalPaymentId()).orElse(null);
        String subscriptionId = existing != null ? existing.subscriptionId() : request.subscriptionId();
        if (subscriptionId == null || subscriptionId.isBlank()) {
            throw new BusinessRuleException("subscriptionId is required for new payments");
        }

        Payment payment = new Payment(
                existing == null ? null : existing.id(),
                subscriptionId,
                request.externalPaymentId(),
                request.amount() == null && existing != null ? existing.amount() : request.amount(),
                request.status(),
                existing == null ? PaymentMethod.CREDIT_CARD : existing.method(),
                existing == null ? now : existing.dueDate(),
                request.status() == PaymentStatus.RECEIVED ? now : (existing == null ? null : existing.paidAt()),
                existing == null ? now : existing.createdAt(),
                now
        );
        return paymentRepository.save(payment);
    }

    private void updateSubscriptionStatus(Payment payment, Instant now) {
        Subscription subscription = subscriptionRepository.findById(payment.subscriptionId())
                .orElseThrow(() -> new NotFoundException("Subscription not found for payment"));

        if (payment.status() == PaymentStatus.RECEIVED) {
            subscriptionRepository.save(subscription.markActive(now));
            eventPublisher.publish(DomainEvent.of("subscription.payment_received", subscription.id()));
        } else if (payment.status() == PaymentStatus.OVERDUE) {
            subscriptionRepository.save(subscription.markPastDue(now));
            eventPublisher.publish(DomainEvent.of("subscription.payment_overdue", subscription.id()));
        }
    }
}
