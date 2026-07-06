package com.rafaelnunes.subscription.presentation.controller;

import com.rafaelnunes.subscription.application.dto.PaymentWebhookRequest;
import com.rafaelnunes.subscription.application.dto.WebhookResponse;
import com.rafaelnunes.subscription.application.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks/payments")
@RequiredArgsConstructor
public class WebhookController {
    private final PaymentService paymentService;

    @PostMapping
    public WebhookResponse receive(@Valid @RequestBody PaymentWebhookRequest request) {
        return paymentService.handleWebhook(request);
    }
}
