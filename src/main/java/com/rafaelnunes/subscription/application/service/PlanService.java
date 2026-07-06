package com.rafaelnunes.subscription.application.service;

import com.rafaelnunes.subscription.application.dto.SubscriptionPlanResponse;
import com.rafaelnunes.subscription.domain.port.SubscriptionPlanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanService {
    private final SubscriptionPlanRepository planRepository;

    public List<SubscriptionPlanResponse> listActivePlans() {
        return planRepository.findAllActive()
                .stream()
                .map(SubscriptionPlanResponse::from)
                .toList();
    }
}
