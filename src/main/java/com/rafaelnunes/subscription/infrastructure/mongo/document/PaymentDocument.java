package com.rafaelnunes.subscription.infrastructure.mongo.document;

import com.rafaelnunes.subscription.domain.model.Payment;
import com.rafaelnunes.subscription.domain.model.PaymentMethod;
import com.rafaelnunes.subscription.domain.model.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("payments")
public class PaymentDocument {
    @Id
    private String id;
    @Indexed
    private String subscriptionId;
    @Indexed(unique = true)
    private String externalPaymentId;
    private BigDecimal amount;
    private PaymentStatus status;
    private PaymentMethod method;
    private Instant dueDate;
    private Instant paidAt;
    private Instant createdAt;
    private Instant updatedAt;

    public static PaymentDocument fromDomain(Payment payment) {
        return new PaymentDocument(
                payment.id(),
                payment.subscriptionId(),
                payment.externalPaymentId(),
                payment.amount(),
                payment.status(),
                payment.method(),
                payment.dueDate(),
                payment.paidAt(),
                payment.createdAt(),
                payment.updatedAt()
        );
    }

    public Payment toDomain() {
        return new Payment(id, subscriptionId, externalPaymentId, amount, status, method, dueDate, paidAt, createdAt, updatedAt);
    }
}
