package com.rafaelnunes.subscription.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Payment(
        String id,
        String subscriptionId,
        String externalPaymentId,
        BigDecimal amount,
        PaymentStatus status,
        PaymentMethod method,
        Instant dueDate,
        Instant paidAt,
        Instant createdAt,
        Instant updatedAt
) {
}
