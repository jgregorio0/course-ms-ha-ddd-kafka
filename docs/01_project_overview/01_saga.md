# SAGA Pattern

The SAGA Pattern is an architectural pattern.
Used in distributed systems when a single business process spans across
multiple services, each with its own isolated database.
It solves the problem of maintaining data consistency across
multiple databases in a microservices architecture without using traditional distributed transactions.

1. Define Services: Create mock services (OrderService, PaymentService, InventoryService) that perform actions and
   provide compensating (rollback) methods.
2. Implement Orchestrator: Create a central OrderSagaOrchestrator to run each step in order.
3. Handle Rollback (Compensations): Keep a history of completed steps. If a step fails, loop backward through the
   executed steps to trigger compensation methods.

## Choreography vs Orchestration

| Feature                       | Choreography                           | Orchestration                          |
|-------------------------------|----------------------------------------|----------------------------------------|
| **Control**                   | Decentralized (Autonomous services)    | Centralized (Saga Coordinator)         |
| **Communication**             | Event Publish/Subscribe                | Direct Command/Reply or Events         |
| **Coupling**                  | Loose (services only know events)      | Moderate (orchestrator knows services) |
| **Complexity**                | High for complex workflows             | Low to moderate for complex workflows  |
| **State Management**          | Distributed across all services        | Managed by Orchestrator                |
| **Debugging & Observability** | Difficult (distributed logging needed) | Easy (single state machine log)        |
| **Best For**                  | 2?4 simple steps                       | 4+ steps, complex branching/retries    |

Use Choreography if:

- Your workflow has 2 to 3 straightforward steps (e.g., User Sign-up ? Send Welcome Email ? Audit Log).
- You prioritize max autonomy and minimal infrastructure overhead.

Use Orchestration if:

- Your business workflow has many steps, conditional branches, or complex rollback paths (e.g., E-commerce Checkout,
  Booking Systems).
- You already use a workflow framework like Temporal, AWS Step Functions, or MassTransit.
- You need centralized auditing and status tracking for support teams.

