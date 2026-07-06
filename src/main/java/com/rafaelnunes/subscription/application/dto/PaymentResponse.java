package com.rafaelnunes.subscription.application.dto;

import com.rafaelnunes.subscription.domain.model.Payment;
import com.rafaelnunes.subscription.domain.model.PaymentMethod;
import com.rafaelnunes.subscription.domain.model.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record PaymentResponse(
        String id,
        String subscriptionId,
        String externalPaymentId,
        BigDecimal amount,
        PaymentStatus status,
        PaymentMethod method,
        Instant dueDate,
        Instant paidAt
) {
    public static PaymentResponse from(Payment payment) {
        return new PaymentResponse(
                payment.id(),
                payment.subscriptionId(),
                payment.externalPaymentId(),
                payment.amount(),
                payment.status(),
                payment.method(),
                payment.dueDate(),
                payment.paidAt()
        );
    }
}
