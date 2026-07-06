package com.rafaelnunes.subscription.presentation.controller;

import com.rafaelnunes.subscription.application.dto.ExpireTrialsResponse;
import com.rafaelnunes.subscription.application.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {
    private final SubscriptionService subscriptionService;

    @PostMapping("/expire-trials")
    public ExpireTrialsResponse expireTrials() {
        return subscriptionService.expireTrials();
    }
}
