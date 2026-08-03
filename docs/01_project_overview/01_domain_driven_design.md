# Domain-driven design

Domain-Driven Design (DDD) is a methodology that focuses on aligning software design with the business domain model.

# Strategic vs Tactical

* Strategic Design: Focuses on the high-level architecture, defining the domain, subdomains, bounded contexts, and
  context maps. It helps establish boundaries and understand how different contexts integrate and communicate with each
  other.
* Tactical Design: Focuses on the implementation details within a single Bounded Context.

# Definitions

1. Entities:
    - Objects with a unique identity that persists over time, even if its state changes (e.g., a User or an
      Order).
2. Value Objects:
    - Immutable objects defined purely by their attributes rather than an identity (e.g., an Address or
      Money).
3. Aggregates:
    - A cluster of Entities and Value Objects bound together by an Aggregate Root.
    - Enforcing consistency and business invariants.
    - It always needs to be in a consistent state.
    - Coordinate all state altering operations.
    - Use data store constraints and optimistic locking.
4. Aggregate Root (AR):
    - The primary Entity within an Aggregate that acts as the sole entry point for external
      communication.
    - It should have pure, side effect free functions.
5. Domain Events:
    - Record of something meaningful that happened within the domain (e.g., OrderPlaced, PaymentFailed).
    - Decouple different domains.
    - They run in different transaction than the event publishers ensuring eventual consistency.
6. Domain Services:
    - Logic that belongs to the core business domain but doesn't naturally fit inside a single Entity or
      Value Object.
    - They can communicate with other domain services.
    - Cannot be reached from outside.
7. Application Services:
    - Orchestrators that sit outside the domain core (acting as Primary Ports).
    - They handle application workflow, validations, mappings, transactions, and security without containing core
      business logic.
