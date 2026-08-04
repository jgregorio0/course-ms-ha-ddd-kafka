# Apache Kafka

Apache Kafka is a distributed event-streaming platform designed to handle large-scale, real-time data feeds.

- It acts as a high-throughput, fault-tolerant message broker
- that lets different systems publish, store, and consume streams of records asynchronously.

PROS

- Decoupling Systems: Service are independent, they communicate through Kafka.
- Real-Time Responsiveness: Instant reaction to user actions .
- Infinite Scalability: Kafka scales horizontally, preventing major rewrites down the road.
- Data Replayability: Kafka stores historical event data so we can re-run and rebuild our metrics without losing
  customer history.

CONS

- High Operational Complexity:  Setting up, tuning, and maintaining a Kafka cluster.
- Overkill for Low-Volume/Simple Use Cases: Kafka adds unnecessary hardware overhead and maintenance burden for simple
  cases.
- No Native Individual Message Tracking: If a specific message in the middle fails, handling it requires custom code
  implementation.
- Steep Learning Curve for Developers: Writing reliable consumer logic requires mastering complex concepts like consumer
  groups, rebalancing, offset
  committing, idempotency, and partition keys.

# Characteristics

- Publish-Subscribe (Pub/Sub) Model: Producers write data to topics; Consumers read from topics independently.
- Durability & Persistence: Events are written to disk and replicated across nodes, ensuring data isn't lost even if a
  server fails.
- High Throughput: Designed to process millions of messages per second with very low latency.
- Distributed Architecture: Runs as a cluster of machines (brokers) that scale seamlessly.
