package com.rafaelnunes.subscription.infrastructure.mongo.document;

import com.rafaelnunes.subscription.domain.model.BillingCycle;
import com.rafaelnunes.subscription.domain.model.SubscriptionPlan;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("subscription_plans")
public class SubscriptionPlanDocument {
    @Id
    private String id;
    @Indexed(unique = true)
    private String code;
    private String name;
    private BillingCycle billingCycle;
    private BigDecimal price;
    private int trialDays;
    private boolean active;

    public static SubscriptionPlanDocument fromDomain(SubscriptionPlan plan) {
        return new SubscriptionPlanDocument(plan.id(), plan.code(), plan.name(), plan.billingCycle(), plan.price(), plan.trialDays(), plan.active());
    }

    public SubscriptionPlan toDomain() {
        return new SubscriptionPlan(id, code, name, billingCycle, price, trialDays, active);
    }
}
