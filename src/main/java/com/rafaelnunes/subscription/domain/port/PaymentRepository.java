package com.rafaelnunes.subscription.domain.port;

import com.rafaelnunes.subscription.domain.model.Payment;

import java.util.List;
import java.util.Optional;

public interface PaymentRepository {
    Payment save(Payment payment);

    Optional<Payment> findByExternalPaymentId(String externalPaymentId);

    List<Payment> findBySubscriptionId(String subscriptionId);
}
