# SaaS Subscription Microservice

Production-style SaaS subscription and payment microservice built with Java 21, Spring Boot 3, Maven, MongoDB, Docker Compose, JUnit 5, and Testcontainers.

This is a generic portfolio project inspired by common SaaS subscription workflows. It does not include real company credentials, payment provider secrets, or private business data.

## What This Project Demonstrates

- Clean architecture / hexagonal architecture package separation.
- Domain-centric subscription and payment modeling.
- Application services that hold business rules outside controllers.
- MongoDB persistence through infrastructure adapters.
- DTO validation with Bean Validation.
- Global API error handling.
- Domain events through a publisher abstraction with an in-memory implementation.
- Swagger/OpenAPI documentation.
- Unit tests for business logic.
- MongoDB integration testing with Testcontainers.
- Local infrastructure with Docker Compose.

## Architecture Overview

Base package: `com.rafaelnunes.subscription`

- `domain`: core models, enums, and ports. This layer has no Spring or MongoDB dependency.
- `application`: use cases, DTOs, and application exceptions.
- `infrastructure`: MongoDB documents, Spring Data repositories, adapters, and event publisher implementation.
- `presentation`: REST controllers and global exception handling.
- `config`: framework configuration, OpenAPI metadata, clock bean, and default-plan seeding.

The application layer depends on domain ports. Infrastructure implements those ports. Controllers call application services and never contain business rules.

## Domain Model

Main concepts:

- `SubscriptionPlan`: available commercial plans such as trial, monthly, semiannual, and annual.
- `Subscription`: a company's current access state and billing period.
- `Payment`: payment records received or updated from webhook events.
- `WebhookEvent`: idempotency record for external payment notifications.
- `DomainEvent`: internal event published after important state changes.

Subscription statuses:

- `TRIAL_ACTIVE`
- `ACTIVE`
- `PAST_DUE`
- `BLOCKED`
- `CANCELED`
- `EXPIRED`

Payment statuses:

- `PENDING`
- `RECEIVED`
- `OVERDUE`
- `CANCELED`

Billing cycles:

- `TRIAL`
- `MONTHLY`
- `SEMIANNUAL`
- `ANNUAL`

Payment methods:

- `CREDIT_CARD`
- `PIX`
- `BANK_SLIP`

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/api/plans` | List active subscription plans |
| `POST` | `/api/subscriptions` | Create a subscription |
| `GET` | `/api/subscriptions/current?companyId=` | Get current subscription by company |
| `GET` | `/api/payments?subscriptionId=` | List payments by subscription |
| `POST` | `/api/webhooks/payments` | Receive payment webhook events |
| `POST` | `/api/jobs/expire-trials` | Expire trial subscriptions |

Swagger UI is available at:

```text
http://localhost:8080/swagger-ui.html
```

## How To Run Locally

Requirements:

- Java 21
- Maven
- Docker

Start MongoDB:

```bash
docker compose up -d
```

Run the application:

```bash
mvn spring-boot:run
```

The API starts on:

```text
http://localhost:8080
```

Default plans are seeded on startup:

- `TRIAL`
- `MONTHLY`
- `SEMIANNUAL`
- `ANNUAL`

## How To Run Tests

```bash
mvn test
```

The integration test uses Testcontainers and starts a temporary MongoDB container automatically. Docker must be running.

## Example Requests

List plans:

```bash
curl http://localhost:8080/api/plans
```

Create a trial subscription:

```bash
curl -X POST http://localhost:8080/api/subscriptions \
  -H "Content-Type: application/json" \
  -d '{
    "companyId": "company-123",
    "planCode": "TRIAL"
  }'
```

Get current subscription:

```bash
curl "http://localhost:8080/api/subscriptions/current?companyId=company-123"
```

Receive a payment webhook:

```bash
curl -X POST http://localhost:8080/api/webhooks/payments \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-001",
    "type": "payment.received",
    "externalPaymentId": "pay-001",
    "status": "RECEIVED",
    "subscriptionId": "replace-with-subscription-id",
    "amount": 49.90,
    "payload": {
      "provider": "demo"
    }
  }'
```

List payments:

```bash
curl "http://localhost:8080/api/payments?subscriptionId=replace-with-subscription-id"
```

Expire trial subscriptions:

```bash
curl -X POST http://localhost:8080/api/jobs/expire-trials
```

## Future Improvements

- Add authentication and authorization for internal/job endpoints.
- Add payment provider signature validation.
- Add optimistic locking for concurrent webhook delivery.
- Add outbox pattern for reliable domain event publishing.
- Add pagination for payment and webhook queries.
- Add metrics and tracing.
- Add a CI workflow for build, tests, and Docker image publishing.
