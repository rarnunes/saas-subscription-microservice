package com.rafaelnunes.subscription.application.dto;

public record WebhookResponse(String eventId, boolean processed) {
}
