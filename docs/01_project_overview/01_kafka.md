# Apache Kafka

# Definition

Apache Kafka is a distributed event-streaming platform designed to handle large-scale, real-time data feeds.

# How it works

It uses a publish-subscribe model where

1. Producers send messages to Topics.
2. Brokers store incoming messages sequentially in log files on disk within their assigned partition.
3. Consumers subscribe to Topics and pull data from specific partitions.
4. Consumers track their progress by committing their current Offset back to Kafka.

# PROS

- Decoupling Systems: Service are independent, they communicate through Kafka.
- Real-Time Responsiveness: Instant reaction to user actions.
- Horizontal Scalability: Kafka scales horizontally, preventing major rewrites down the road.
- Data Replayability: Kafka stores historical event data so we can re-run and rebuild our metrics without losing
  customer history.

# CONS

- High Operational Complexity:  Setting up, tuning, and maintaining a Kafka cluster.
- No Native Individual Message Tracking: If a specific message in the middle fails, handling it requires custom code
  implementation.
- Steep Learning Curve for Developers: Writing reliable consumer logic requires mastering complex concepts like consumer
  groups, rebalancing, offset committing, idempotency, and partition keys.

# Characteristics

- Publish-Subscribe (Pub/Sub) Model: Producers write data to topics; Consumers read from topics independently.
- Durability & Persistence: Events are written to disk and replicated across nodes, ensuring data isn't lost even if a
  server fails.
- High Throughput: Designed to process millions of messages per second with very low latency.
- Distributed Architecture: Runs as a cluster of machines (brokers) that scale seamlessly.

# Definitions

- Cluster: Multiple Kafka brokers.
- Brokers: Individual servers that form a Kafka cluster. They handle message storage, retrieval, and replication.
- Topics: Logical categories or feeds used to group related events (e.g., `user-activity`, `payment-processed`).
- Partitions: Sub-divisions of a topic distributed across brokers. Partitions enable horizontal scaling and parallel
  processing.
- Offsets: Sequential sequence IDs assigned to each record within a partition, ensuring deterministic message ordering
  per partition.
- Producers & Consumers: Client applications that publish (write) and consume (read) messages from topics.

# Concurrency issues

## Long Processing Time & max.poll.interval.ms Exceeded

1. Consumer Thread 1 polls a batch of messages, including CancelSaga-123.
2. While helper.persistCancelPayment is executing database calls for the batch, the processing takes longer than
   max.poll.interval.ms.
3. The Kafka coordinator assumes Thread 1 is dead/hung and triggers a consumer rebalance.
4. Partition ownership shifts, and Consumer Thread 2 polls the uncommitted batch containing CancelSaga-123.
5. Thread 1 finishes its delayed database execution at the exact same time Thread 2 begins processing the redelivered
   message.

## Network Splits, GC Pauses, or Uncommitted Offsets on Crash

1. Thread 1 reads CancelSaga-123 and starts processing.
2. Thread 1 suffers a long Stop-The-World Garbage Collection (GC) pause or a transient network disruption before it can
   commit offsets for the batch.
3. The broker considers Thread 1 inactive, reassigns the partition to Thread 2, and redelivers the message.
4. Thread 1 wakes up from the pause and continues execution concurrently with Thread 2.

## Upstream Producer Retries (Duplicate Messages with Same Payload)

1. An upstream payment/order service publishes a cancel request for sagaId: 123.
2. Due to a network delay, the producer does not receive the broker's acknowledgment in time and retries, sending a
   second message with sagaId: 123.
3. If these messages end up assigned across rebalances or published during partition re-keying, two consumer threads
   pick up identical cancel requests simultaneously.

## Solutions

To safely handle duplicate concurrent executions, you can implement one of these patterns:

1. Database Unique Constraints (Idempotent Insertion): Maintain a saga_id primary key or unique index on your payment
   cancellation/outbox table. The second thread will throw a DataIntegrityViolationException / duplicate key error and
   fail harmlessly.
2. Pessimistic Locking (SELECT ... FOR UPDATE): Lock the underlying Order or Payment row by ID before executing the
   cancel logic so the second thread blocks until the first completes its state transition.
3. State Machine Guard: Ensure your state transition is conditional (e.g., UPDATE payment SET status = 'CANCELLED' WHERE
   saga_id = :id AND status = 'PENDING'). If zero rows are updated by the second thread, skip processing.
