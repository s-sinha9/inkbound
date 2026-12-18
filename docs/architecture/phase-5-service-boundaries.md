# Phase 5: Microservice Service Boundaries

## Goal

Evolve InkBound from the existing Spring Boot monolith into independently runnable services through incremental extraction. Keep the monolith runnable during the migration.

## Service ownership

| Service | Owns |
|---|---|
| Product Service | Product catalog metadata: name, description, price, category |
| Inventory Service | Stock levels, inventory reservations, and releases |
| Customer Service | Customer profile and identity/authentication |
| Order Service | Cart, order lifecycle, and order-time order items |
| Payment Service | Payment attempts, payment records, and payment outcomes |
| Notification Service | Notification delivery and delivery cartStatus |

## Architecture rules

1. Each service owns its database and schema.
2. A service must not read or write another service's database directly.
3. No JPA entity relationship crosses a service boundary.
4. Cross-service communication will use service APIs in Module 19.
5. The existing monolith remains runnable while services are extracted incrementally.
6. Order items store the product ID and a snapshot of product name and price at order time; they do not reference a Product Service JPA entity.
7. Product catalog metadata and inventory stock are separate responsibilities. Product Service owns catalog data; Inventory Service owns stock and reservation state.

## Initial decomposition

The first extraction is Product Service, which will own catalog operations and product metadata. Inventory stock will be separated from the current Product entity as part of the service-boundary migration.

Planned services:

- Product Service
- Inventory Service
- Customer Service
- Order Service
- Payment Service
- Notification Service

## Migration approach

1. Establish service boundaries and ownership.
2. Extract Product Service as an independently runnable Spring Boot application.
3. Introduce inter-service communication, service discovery, and fault-tolerance patterns in Module 19.
4. Introduce the API Gateway in Module 20.
5. Keep event-driven messaging and Kafka for the subsequent event-driven architecture phase.

## Module scope

Phase 5 consists of:

- Module 18: Service Decomposition — DDD, bounded contexts, and service ownership.
- Module 19: Inter-Service Communication — REST, OpenFeign, circuit breaker, service discovery, and fault tolerance.
- Module 20: API Gateway — routing, authentication, and rate limiting.
