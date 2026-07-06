package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.domain.model.SubscriptionPlan;
import com.rafaelnunes.subscription.domain.port.SubscriptionPlanRepository;
import com.rafaelnunes.subscription.infrastructure.mongo.document.SubscriptionPlanDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoSubscriptionPlanRepository implements SubscriptionPlanRepository {
    private final SpringDataSubscriptionPlanRepository repository;

    @Override
    public SubscriptionPlan save(SubscriptionPlan plan) {
        return repository.save(SubscriptionPlanDocument.fromDomain(plan)).toDomain();
    }

    @Override
    public List<SubscriptionPlan> findAllActive() {
        return repository.findByActiveTrue().stream().map(SubscriptionPlanDocument::toDomain).toList();
    }

    @Override
    public Optional<SubscriptionPlan> findByCode(String code) {
        return repository.findByCode(code).map(SubscriptionPlanDocument::toDomain);
    }

    @Override
    public boolean existsByCode(String code) {
        return repository.existsByCode(code);
    }
}
