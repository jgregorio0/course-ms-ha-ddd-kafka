# Domain-driven design

1. Entities: Objects with a unique identity that persists over time, even if their attributes change (e.g., a User or an
   Order).
2. Value Objects: Immutable objects defined purely by their attributes rather than an identity (e.g., an Address or
   Money).
3. Aggregates: A cluster of Entities and Value Objects bound together by an Aggregate Root to enforce consistency and
   business invariants.
4. Domain Services: Logic that belongs to the core business domain but doesn't naturally fit inside a single Entity or
   Value Object.
5. Application Services: Orchestrators that sit outside the domain core (acting as Primary Ports). They handle
   application workflow, validations, mappings, transactions, and security without containing core business logic.
6. Domain Events: Record of something meaningful that happened within the domain (e.g., OrderPlaced, PaymentFailed).
