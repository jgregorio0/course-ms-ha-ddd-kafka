# Outbox Pattern

The Outbox Pattern is an architectural pattern. Used in distributed systems (especially microservices) to ensure
reliable messaging. It solves a classic problem: How do you update a database AND publish an event to a message broker
(like Kafka or RabbitMQ) atomically without using two-phase commits?

1. Transaction Boundary: Save the order and insert a new row into the outbox table in a single database transaction.
   Either both succeed, or both roll back.
2. Asynchronous Publisher (Relay): A background worker periodically queries the outbox table for unsent events.
3. Publish & Update: The worker sends the event to the message queue. Once acknowledged, it marks the event as processed
   (or deletes it).

# Understanding the Outbox Pattern

1. Comprehending the Dual Write Challenge in Distributed Transactions

   The dual write challenge arises when maintaining consistency between two different systems. For example, updating
   business data within a database while simultaneously publishing an event. Both operations need to occur concurrently;
   failure to do so may result in inconsistencies if one operation succeeds and the other fails.

2. Managing Consistent Operations Between Local Database and Event Publishing

   The Outbox pattern addresses this challenge by introducing an outbox table within the database that manages the event
   publishing process. Business data and outbox records are updated within a single transaction, ensuring data
   consistency.

3. Ensuring Idempotency and Addressing Potential Solutions

   To maintain idempotency, outbox records can include unique identifiers and status fields. When processing an event,
   the
   system first verifies if a corresponding outbox record with a 'completed' status exists for the given ID. This
   prevents
   duplication when events are retried or inadvertently processed multiple times.

4. Resolving Concurrency Issues Using the Outbox Pattern

   Concurrency issues may occur when multiple threads process the same event simultaneously. Implementing optimistic
   locking with the JPA @Version annotation on the outbox table can help. If multiple processes attempt to update the
   same
   record, the version mismatch will trigger an exception, preventing conflicting updates. Additionally, creating unique
   constraints on the combination of ID and status can help prevent duplicate outbox records.

# Change Data Capture (CDC)

- Use push instead of pull
- Push into target source (Kafka) by reading Transaction Logs
- Transaction Log: data change control (Insert / update / delete)
- Postgres Transaction Log is called Write Ahead Log (WAL)
- Faster, near real-time with low overhead
- Debezium