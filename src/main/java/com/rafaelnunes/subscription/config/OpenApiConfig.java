package com.rafaelnunes.subscription.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI subscriptionServiceOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("SaaS Subscription Microservice API")
                        .version("v1")
                        .description("Generic SaaS subscription and payment API for portfolio demonstration."));
    }
}
