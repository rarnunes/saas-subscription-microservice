package com.rafaelnunes.subscription.domain.port;

import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SubscriptionRepository {
    Subscription save(Subscription subscription);

    Optional<Subscription> findCurrentByCompanyId(String companyId);

    Optional<Subscription> findById(String id);

    List<Subscription> findByStatusAndTrialEndsAtBefore(SubscriptionStatus status, Instant now);
}
