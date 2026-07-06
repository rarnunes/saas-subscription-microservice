package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.domain.model.SubscriptionStatus;
import com.rafaelnunes.subscription.infrastructure.mongo.document.SubscriptionDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SpringDataSubscriptionRepository extends MongoRepository<SubscriptionDocument, String> {
    Optional<SubscriptionDocument> findFirstByCompanyIdAndStatusInOrderByCreatedAtDesc(String companyId, List<SubscriptionStatus> statuses);

    List<SubscriptionDocument> findByStatusAndTrialEndsAtBefore(SubscriptionStatus status, Instant now);
}
