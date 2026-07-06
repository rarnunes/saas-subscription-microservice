package com.rafaelnunes.subscription.infrastructure.mongo.repository;

import com.rafaelnunes.subscription.domain.model.Payment;
import com.rafaelnunes.subscription.domain.port.PaymentRepository;
import com.rafaelnunes.subscription.infrastructure.mongo.document.PaymentDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MongoPaymentRepository implements PaymentRepository {
    private final SpringDataPaymentRepository repository;

    @Override
    public Payment save(Payment payment) {
        return repository.save(PaymentDocument.fromDomain(payment)).toDomain();
    }

    @Override
    public Optional<Payment> findByExternalPaymentId(String externalPaymentId) {
        return repository.findByExternalPaymentId(externalPaymentId).map(PaymentDocument::toDomain);
    }

    @Override
    public List<Payment> findBySubscriptionId(String subscriptionId) {
        return repository.findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId).stream().map(PaymentDocument::toDomain).toList();
    }
}
