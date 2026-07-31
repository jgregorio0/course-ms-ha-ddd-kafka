# CQRS Pattern

Command Query Responsibility Segregation (CQRS) is an architectural design pattern. It solves the problem of scale
systems with both:

- Commands: Operations that mutate state (Create, Update, Delete). Commands do not return data.
- And Queries: Operations that retrieve data (Read). Queries do not mutate state.

Because of

- Asymmetric Read/Write Workloads
- Asymmetric Data Requirements
- Concurrency and Lock Contention

When high-volume read traffic and high-volume write operations hit the same database tables simultaneously, row/table
locking degrades throughput and causes latency spikes or timeouts.
