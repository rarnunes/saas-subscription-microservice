package com.rafaelnunes.subscription.application.dto;

import com.rafaelnunes.subscription.domain.model.PaymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.Map;

public record PaymentWebhookRequest(
        @NotBlank String eventId,
        @NotBlank String type,
        @NotBlank String externalPaymentId,
        @NotNull PaymentStatus status,
        String subscriptionId,
        BigDecimal amount,
        Map<String, Object> payload
) {
}
