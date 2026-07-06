package com.rafaelnunes.subscription.domain.port;

import com.rafaelnunes.subscription.domain.model.SubscriptionPlan;

import java.util.List;
import java.util.Optional;

public interface SubscriptionPlanRepository {
    SubscriptionPlan save(SubscriptionPlan plan);

    List<SubscriptionPlan> findAllActive();

    Optional<SubscriptionPlan> findByCode(String code);

    boolean existsByCode(String code);
}
