package com.rafaelnunes.subscription.presentation.controller;

import com.rafaelnunes.subscription.application.dto.SubscriptionPlanResponse;
import com.rafaelnunes.subscription.application.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/plans")
@RequiredArgsConstructor
public class PlanController {
    private final PlanService planService;

    @GetMapping
    public List<SubscriptionPlanResponse> listPlans() {
        return planService.listActivePlans();
    }
}
