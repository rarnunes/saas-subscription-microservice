package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.domain.model.Subscription;
import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;
import com.rafaelnunes.subscription.domain.port.SubscriptionRepository;
import com.rafaelnunes.subscription.infrastructure.mongo.document.SubscriptionDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoSubscriptionRepository implements SubscriptionRepository {
    private static final List<SubscriptionStatus> CURRENT_STATUSES = List.of(
            SubscriptionStatus.TRIAL_ACTIVE,
            SubscriptionStatus.ACTIVE,
            SubscriptionStatus.PAST_DUE,
            SubscriptionStatus.BLOCKED
    );

    private final SpringDataSubscriptionRepository repository;

    @Override
    public Subscription save(Subscription subscription) {
        return repository.save(SubscriptionDocument.fromDomain(subscription)).toDomain();
    }

    @Override
    public Optional<Subscription> findCurrentByCompanyId(String companyId) {
        return repository.findFirstByCompanyIdAndStatusInOrderByCreatedAtDesc(companyId, CURRENT_STATUSES)
                .map(SubscriptionDocument::toDomain);
    }

    @Override
    public Optional<Subscription> findById(String id) {
        return repository.findById(id).map(SubscriptionDocument::toDomain);
    }

    @Override
    public List<Subscription> findByStatusAndTrialEndsAtBefore(SubscriptionStatus status, Instant now) {
        return repository.findByStatusAndTrialEndsAtBefore(status, now).stream().map(SubscriptionDocument::toDomain).toList();
    }
}
