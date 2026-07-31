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
