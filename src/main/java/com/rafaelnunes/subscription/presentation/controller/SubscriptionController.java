package com.rafaelnunes.subscription.presentation.controller;

import com.rafaelnunes.subscription.application.dto.CreateSubscriptionRequest;
import com.rafaelnunes.subscription.application.dto.SubscriptionResponse;
import com.rafaelnunes.subscription.application.service.SubscriptionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/subscriptions")
@RequiredArgsConstructor
public class SubscriptionController {
    private final SubscriptionService subscriptionService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse create(@Valid @RequestBody CreateSubscriptionRequest request) {
        return subscriptionService.create(request);
    }

    @GetMapping("/current")
    public SubscriptionResponse current(@RequestParam @NotBlank String companyId) {
        return subscriptionService.getCurrent(companyId);
    }
}
