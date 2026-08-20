# Hexagonal architecture

Isolate the business logic in core domain.

## Pros

- Domain Isolation: High testability and maintainability
- Framework Independence
- Parallel Development: diff teams can work on core and external adapters simultaneously

## Cons

- Increased Complexity: Introduces many interfaces, mapping layers, and files.
- Data Mapping Duplication

## Ports (Interfaces)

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

## Adapters (Implementations)

An **Adapter** is a concrete implementation that translates interactions between the external world and the domain
ports.

1. **Primary (Inbound / Driving) Adapters:**

    - Convert external triggers (HTTP requests, CLI commands, gRPC calls, MQ messages) into calls to the core's *
      *Primary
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
