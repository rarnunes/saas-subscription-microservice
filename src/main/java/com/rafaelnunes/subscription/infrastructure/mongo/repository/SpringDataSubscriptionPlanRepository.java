package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.infrastructure.mongo.document.SubscriptionPlanDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataSubscriptionPlanRepository extends MongoRepository<SubscriptionPlanDocument, String> {
    List<SubscriptionPlanDocument> findByActiveTrue();

    Optional<SubscriptionPlanDocument> findByCode(String code);

    boolean existsByCode(String code);
}
