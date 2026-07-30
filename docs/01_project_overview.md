# Project overview

## Diagram

```mermaid
graph LR
%% Subgrafo HTTP Client
    subgraph HTTP_Client["HTTP Client / Postman"]
        Client["Postman"]
    end

%% Subgrafo Customer Service
    subgraph Customer_Service["Customer Service"]
        CS_Core["Materialized View<br/>CQRS & Messaging"]
        CS_DB[("Local database")]
        CS_Core --> CS_DB
    end

%% Subgrafo Order Service (SAGA Coordinator)
    subgraph Order_Service["Order Service (SAGA Coordinator)"]
        OS_BL["Business Logic"]
        OS_API["REST API"]
        OS_MSG["Messaging"]
        OS_DA["Data Access"]
        OS_DB[("Local database")]
        OS_DA -->|" 1, 7, 13 "| OS_DB
    end

%% Subgrafo KAFKA
    subgraph KAFKA["KAFKA"]
        T_PRQ["payment-request-topic"]
        T_PRS["payment-response-topic"]
        T_RRQ["restaurant-approval-request-topic"]
        T_RRS["restaurant-approval-response-topic"]
    end

%% Subgrafo Payment Service
    subgraph Payment_Service["Payment Service"]
        PS_BL["Business Logic"]
        PS_MSG["Messaging"]
        PS_DA["Data Access"]
        PS_DB[("Local database")]
        PS_DA -->|" 4 "| PS_DB
    end

%% Subgrafo Restaurant Service
    subgraph Restaurant_Service["Restaurant Service"]
        RS_BL["Business Logic"]
        RS_MSG["Messaging"]
        RS_DA["Data Access"]
        RS_DB[("Local database")]
        RS_DA -->|" 10 "| RS_DB
    end

%% Interacciones HTTP & Customer
    Client -->|" HTTP POST<br/>Order Food Json Request "| Order_Service
    Client -->|" HTTP GET<br/>Query Order Status "| Order_Service
    Customer_Service -->|" provides customer data "| Order_Service
%% Flujos del SAGA via Kafka
    Order_Service -->|" 2 "| T_PRQ
    T_PRQ -->|" 3 "| Payment_Service
    Payment_Service -->|" 5 "| T_PRS
    T_PRS -->|" 6 "| Order_Service
    Order_Service -->|" 8 "| T_RRQ
    T_RRQ -->|" 9 "| Restaurant_Service
    Restaurant_Service -->|" 11 "| T_RRS
    T_RRS -->|" 12 "| Order_Service

```

## Component Breakdown

* **HTTP Client / Postman:** The external interface initiating client interactions (placing orders and polling order
  status via REST).
* **Order Service (SAGA Coordinator):** The central orchestrator responsible for managing the order lifecycle.
    * **Layers:** REST API (controllers), Business Logic (SAGA orchestrator), Messaging (Kafka producers/consumers),
      Data Access (repository layer).
    * **Database:** Isolated local database storing state transitions.
* **Customer Service:** Maintains customer profiles and utilizes **CQRS & Materialized Views** to provide fast,
  decoupled read data to the Order Service.
* **Apache Kafka Message Broker:** Handles asynchronous event delivery across four dedicated topics:
    * `payment-request-topic` & `payment-response-topic`
    * `restaurant-approval-request-topic` & `restaurant-approval-response-topic`
* **Payment Service:** Encapsulates payment domain logic, listens for payment commands, and maintains its own
  transactional database state.
* **Restaurant Service:** Encapsulates restaurant availability and order approval logic, maintaining its own database
  state.

## Execution Flow (Step-by-Step SAGA Sequence)

### Phase 1: Order Creation

* **Client Request:** The HTTP Client sends an `HTTP POST` request with order details to the **Order Service**.
* **Step 1:** The **Order Service** validates the request, fetches necessary customer information from the **Customer
  Service**, and persists the initial order state (`PENDING`) into its local database.

### Phase 2: Payment Processing SAGA

* **Step 2:** **Order Service** publishes a `PaymentRequestEvent` to the `payment-request-topic`.
* **Step 3:** **Payment Service** consumes the event from `payment-request-topic`.
* **Step 4:** **Payment Service** processes the transaction (e.g., charging card/credits) and updates its local
  database.
* **Step 5:** **Payment Service** publishes a `PaymentResponseEvent` to `payment-response-topic`.
* **Step 6:** **Order Service** consumes the payment response from `payment-response-topic`.
* **Step 7:** **Order Service** updates the order status in its local database based on the payment result (e.g.,
  `PAID`).

### Phase 3: Restaurant Approval SAGA

* **Step 8:** **Order Service** publishes an `ApprovalRequestEvent` to `restaurant-approval-request-topic`.
* **Step 9:** **Restaurant Service** consumes the event from `restaurant-approval-request-topic`.
* **Step 10:** **Restaurant Service** verifies item availability with the restaurant and persists the status in its
  local database.
* **Step 11:** **Restaurant Service** emits an `ApprovalResponseEvent` to `restaurant-approval-response-topic`.
* **Step 12:** **Order Service** consumes the approval result from `restaurant-approval-response-topic`.
* **Step 13:** **Order Service** performs the final state update in its local database (e.g., `APPROVED` or
  `CANCELLED`).

### Phase 4: Order Status Polling

* **Client Query:** The client continuously or periodically queries the **Order Service** via `HTTP GET` to retrieve
  real-time order status updates.

## Hexagonal architecture

### Ports (Interfaces)

A **Port** is an entry or exit point defined by the application core. In object-oriented programming, a port is
represented as an **Interface** or **Abstract Base Class**. Ports define *what* the application can do or needs, without
knowing *how* it is done.

1. **Primary (Inbound / Driving) Ports:**

- Represent the operations that the application exposes to the outside world.
- Define the API or use case interfaces (e.g., `CreateOrderUseCase`, `GetUserProfileUseCase`).
- Called by Primary Adapters.

2. **Secondary (Outbound / Driven) Ports:**

- Represent the capabilities or infrastructure services that the application core requires to fulfill business rules.
- Define data persistence or external integrations (e.g., `UserRepository`, `PaymentGatewayPort`,
  `NotificationServicePort`).
- Implemented by Secondary Adapters.

---

### Adapters (Implementations)

An **Adapter** is a concrete implementation that translates interactions between the external world and the domain
ports.

1. **Primary (Inbound / Driving) Adapters:**

- Convert external triggers (HTTP requests, CLI commands, gRPC calls, MQ messages) into calls to the core's **Primary
  Ports**.
- Examples:
    - A FastAPI / Express.js controller that receives HTTP POST requests and invokes `OrderService.create_order()`.
    - A CLI tool that calls the business logic service.

2. **Secondary (Outbound / Driven) Adapters:**

- Implement the **Secondary Ports** defined by the application core to communicate with external technologies.
- Examples:
    - `PostgresOrderRepository` implementing `OrderRepositoryPort` using SQLAlchemy or raw SQL.
    - `StripePaymentAdapter` implementing `PaymentGatewayPort`.
    - `SendGridEmailAdapter` implementing `NotificationPort`.

## Domain-driven design

1. Entities: Objects with a unique identity that persists over time, even if their attributes change (e.g., a User or an
   Order).
2. Value Objects: Immutable objects defined purely by their attributes rather than an identity (e.g., an Address or
   Money).
3. Aggregates: A cluster of Entities and Value Objects bound together by an Aggregate Root to enforce consistency and
   business invariants.
4. Domain Services: Logic that belongs to the core business domain but doesn't naturally fit inside a single Entity or
   Value Object.
5. Application Services: Orchestrators that sit outside the domain core (acting as Primary Ports). They handle
   application workflow, transactions, and security without containing core business logic.
6. Domain Events: Record of something meaningful that happened within the domain (e.g., OrderPlaced, PaymentFailed).

## ACID

A - Atomicity: The "all or nothing" principle. If a transaction consists of multiple steps, either all steps are
completed successfully or none are. If a single step fails, the database rolls back the transaction to its initial
state.

C - Consistency: Ensures that the database transitions from one valid state to another. All rules, integrity
constraints, and validations defined in the database must be respected.

I - Isolation: Ensures that the concurrent execution of multiple transactions leaves the database in the same state as
if they had been executed sequentially. A transaction in progress should not be affected by another occurring
simultaneously.

D - Durability: Once a transaction is successfully committed, the changes persist permanently (even in the event of a
power outage or server crash).

## SAGA Pattern

The SAGA Pattern is an architectural pattern.
Used in distributed systems when a single business process spans across multiple services, each with its own isolated
database.
It solves the problem of maintaining data consistency across multiple databases in a microservices architecture without
using traditional distributed transactions.

1. Define Services: Create mock services (OrderService, PaymentService, InventoryService) that perform actions and
   provide compensating (rollback) methods.
2. Implement Orchestrator: Create a central OrderSagaOrchestrator to run each step in order.
3. Handle Rollback (Compensations): Keep a history of completed steps. If a step fails, loop backward through the
   executed steps to trigger compensation methods.

## Outbox Pattern

The Outbox Pattern is an architectural pattern.
Used in distributed systems (especially microservices) to ensure reliable messaging.
It solves a classic problem: How do you update a database AND publish an event to a message broker (like Kafka or
RabbitMQ) atomically without using two-phase commits?

1. Transaction Boundary: Save the order and insert a new row into the outbox table in a single database transaction.
   Either both succeed, or both roll back.
2. Asynchronous Publisher (Relay): A background worker periodically queries the outbox table for unsent events.
3. Publish & Update: The worker sends the event to the message queue. Once acknowledged, it marks the event as processed (
or deletes it).

