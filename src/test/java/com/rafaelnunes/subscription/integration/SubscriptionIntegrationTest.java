package com.rafaelnunes.subscription.integration;

import com.rafaelnunes.subscription.application.dto.CreateSubscriptionRequest;
import com.rafaelnunes.subscription.domain.port.SubscriptionPlanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.MongoDBContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@Testcontainers
@SpringBootTest(webEnvironment = RANDOM_PORT)
class SubscriptionIntegrationTest {
    @Container
    static MongoDBContainer mongoDBContainer = new MongoDBContainer("mongo:7");

    @DynamicPropertySource
    static void mongoProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.mongodb.uri", mongoDBContainer::getReplicaSetUrl);
    }

    @LocalServerPort
    int port;

    @Autowired
    TestRestTemplate restTemplate;

    @Autowired
    SubscriptionPlanRepository planRepository;

    @Test
    void seedsPlansAndCreatesSubscriptionThroughHttp() {
        assertThat(planRepository.existsByCode("TRIAL")).isTrue();
        assertThat(planRepository.existsByCode("MONTHLY")).isTrue();

        var createResponse = restTemplate.postForEntity(
                "http://localhost:" + port + "/api/subscriptions",
                new CreateSubscriptionRequest("company-integration", "TRIAL"),
                String.class
        );

        assertThat(createResponse.getStatusCode().value()).isEqualTo(201);
        assertThat(createResponse.getBody()).contains("company-integration", "TRIAL_ACTIVE");
    }
}
