# Saga Choreography with Spring Boot and Kafka

## 1. Overview

This project demonstrates the Saga Choreography pattern using Spring Boot, Apache Kafka, and PostgreSQL.

The example follows an e-commerce order process involving three services:

- Order Service
- Inventory Service
- Payment Service

Each service owns its own database and communicates with other services through Kafka events.


## 3. Architecture

```mermaid
flowchart TD
    Client --> OS[Order Service]
    OS --> ODB[(Order DB)]

    OS -->|OrderCreated| K1[Kafka]

    K1 --> IS[Inventory Service]
    IS --> IDB[(Inventory DB)]

    IS -->|InventoryReserved| K2[Kafka]
    IS -->|InventoryReservationFailed| K3[Kafka]

    K2 --> PS[Payment Service]
    PS --> PDB[(Payment DB)]

    PS -->|PaymentCompleted| K4[Kafka]
    PS -->|PaymentFailed| K5[Kafka]

    K3 --> OS
    K4 --> OS
    K5 --> OS

    OS -->|OrderCancelled| K6[Kafka]
    K6 --> IS
```

There is no central Saga orchestrator. Each service reacts to events and publishes the next event in the process.

## 4. Successful Transaction Flow

1. A customer creates an order.
2. Order Service saves the order with `PENDING` status.
3. Order Service publishes an `OrderCreated` event.
4. Inventory Service consumes the event and checks stock availability.
5. If stock is available, Inventory Service deducts the requested quantity and publishes `InventoryReserved`.
6. Payment Service consumes `InventoryReserved` and processes the payment.
7. If payment succeeds, Payment Service publishes `PaymentCompleted`.
8. Order Service consumes the event and changes the order status to `CONFIRMED`.

## 5. Failed Payment and Compensation Flow

1. A customer creates an order.
2. Order Service saves the order with `PENDING` status and publishes `OrderCreated`.
3. Inventory Service checks stock, deducts the quantity, and publishes `InventoryReserved`.
4. Payment Service processes the payment.
5. If payment fails, Payment Service publishes `PaymentFailed`.
6. Order Service consumes the event and changes the order status to `CANCELLED`.
7. Order Service publishes `OrderCancelled`.
8. Inventory Service consumes the event and restores the previously deducted stock.

This demonstrates the Saga compensation concept: when a later step fails, an earlier completed operation is compensated.

## 6. Kafka Topics and Communication

| Topic | Producer | Consumer |
|---|---|---|
| `order-created` | Order Service | Inventory Service |
| `inventory-reserved` | Inventory Service | Payment Service |
| `inventory-reservation-failed` | Inventory Service | Order Service |
| `payment-completed` | Payment Service | Order Service |
| `payment-failed` | Payment Service | Order Service |
| `order-cancelled` | Order Service | Inventory Service |

Each service maintains its own event DTOs. Services communicate through matching JSON event structures rather than sharing Java classes.

## 7. Database Ownership

Each microservice owns its database.

| Service | Database | Main responsibility |
|---|---|---|
| Order Service | `order_db` | Order information and status |
| Inventory Service | `inventory_db` | Product stock |
| Payment Service | `payment_db` | Payment records and status |

There are no cross-service database transactions.

## 8. Payment Simulation

Payment processing is simulated for learning purposes.

- If the order total is greater than 1000, payment fails.
- Otherwise, payment succeeds.

This is only a demonstration rule, not an integration with a real payment gateway.

## 9. Limitation

We identified a potential race condition in the current inventory implementation.

Example:

- Available stock is 2.
- Customer A requests 2 items.
- Customer B also requests 2 items.
- Both requests may read the available stock before either transaction updates it.
- Both may conclude that sufficient stock is available.

This could result in overselling.

The current implementation does not yet include database-level concurrency control to prevent this scenario.

The current implementation deducts stock immediately and restores it if payment fails. Solution: inventory reservation model

## 10. Current Implementation Status

| Feature | Status |
|---|---|
| Order creation | Implemented |
| Order-created event publishing | Implemented |
| Inventory stock checking | Implemented |
| Inventory deduction | Implemented |
| Inventory reservation failure handling | Implemented |
| Payment processing simulation | Implemented |
| Payment success handling | Implemented |
| Payment failure handling | Implemented |
| Order cancellation | Implemented |
| Inventory compensation | Implemented |
| Basic duplicate payment protection | Implemented |

