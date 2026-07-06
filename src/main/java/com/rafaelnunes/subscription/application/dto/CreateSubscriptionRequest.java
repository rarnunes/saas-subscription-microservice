package com.rafaelnunes.subscription.application.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateSubscriptionRequest(
        @NotBlank String companyId,
        @NotBlank String planCode
) {
}
