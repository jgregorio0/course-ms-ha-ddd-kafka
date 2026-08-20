# Domain-driven design

Domain-Driven Design (DDD) is a methodology that focuses on aligning software design with the business domain model.

## Pros

- Ubiquitous Language: Eliminates the risk of features being built incorrectly due to misinterpretation.
- Core business isolated: Value delivered increase due to easy and safe updates.
- Modular Bounded Contexts: Teams can work on their respective domains independently.

## Cons

- Upfront technical investment.
- Increase complexity.

# Strategic

* Strategic Design: Focuses on the high-level architecture, defining the domain, subdomains, bounded contexts, and
  context maps. It helps establish boundaries and understand how different contexts integrate and communicate with each
  other.

# Tactical

* Tactical Design: Focuses on the implementation details within a single Bounded Context.

# Definitions

1. Entities:
    - Have identity that persists over time, even if its state changes (e.g., a User or an Order).
2. Value Objects:
    - Immutable objects defined purely by their attributes rather than an identity (e.g., an Address or Money).
3. Aggregates:
    - Are a group of related Entities and Value Objects.
    - Enforce consistency.
    - Coordinate all state-altering operations.
    - Use data store constraints and optimistic locking.
4. Aggregate Root (AR):
    - The primary Entity within an Aggregate that acts as the sole entry point for external communication.
    - Should have pure, side-effect-free functions.
5. Domain Events:
    - Announce important business changes (e.g., OrderPlaced, PaymentFailed).
    - Decouple different domains.
    - Run in a different transaction than the event publishers, ensuring eventual consistency.
6. Domain Services:
    - Logic that belongs to the core business domain but doesn't naturally fit inside a single Entity or Value Object.
    - Can communicate with other domain services.
    - Cannot be reached from outside.
7. Application Services:
    - Orchestrate what sits outside the domain core (acting as Primary Ports).
    - Handle application workflow, validations, mappings, transactions, and security without containing core business
      logic.
