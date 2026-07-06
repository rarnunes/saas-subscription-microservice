package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.infrastructure.mongo.document.PaymentDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface SpringDataPaymentRepository extends MongoRepository<PaymentDocument, String> {
    Optional<PaymentDocument> findByExternalPaymentId(String externalPaymentId);

    List<PaymentDocument> findBySubscriptionIdOrderByCreatedAtDesc(String subscriptionId);
}
