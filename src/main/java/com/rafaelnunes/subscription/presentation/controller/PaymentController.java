package com.rafaelnunes.subscription.presentation.controller;

import com.rafaelnunes.subscription.application.dto.PaymentResponse;
import com.rafaelnunes.subscription.application.service.PaymentService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @GetMapping
    public List<PaymentResponse> listBySubscription(@RequestParam @NotBlank String subscriptionId) {
        return paymentService.listBySubscriptionId(subscriptionId);
    }
}
