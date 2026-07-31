# Outbox Pattern

The Outbox Pattern is an architectural pattern. Used in distributed systems (especially microservices) to ensure
reliable messaging. It solves a classic problem: How do you update a database AND publish an event to a message broker
(like Kafka or RabbitMQ) atomically without using two-phase commits?

1. Transaction Boundary: Save the order and insert a new row into the outbox table in a single database transaction.
   Either both succeed, or both roll back.
2. Asynchronous Publisher (Relay): A background worker periodically queries the outbox table for unsent events.
3. Publish & Update: The worker sends the event to the message queue. Once acknowledged, it marks the event as processed
   (or deletes it).
