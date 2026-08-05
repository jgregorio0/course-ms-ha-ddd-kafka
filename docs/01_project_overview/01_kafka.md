# Apache Kafka

# Definition

Apache Kafka is a distributed event-streaming platform designed to handle large-scale, real-time data feeds.

# How it works

It uses a publish-subscribe model where 
1. producers write to topics
2. topics are split into partitions
3. partitions are distributed across brokers in a Kafka cluster.

# PROS

- Decoupling Systems: Service are independent, they communicate through Kafka.
- Real-Time Responsiveness: Instant reaction to user actions .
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

# Architecture

- Cluster: Multiple Kafka brokers.
- Brokers: Individual servers that form a Kafka cluster. They handle message storage, retrieval, and replication.
- Topics: Logical categories or feeds used to group related events (e.g., `user-activity`, `payment-processed`).
- Partitions: Sub-divisions of a topic distributed across brokers. Partitions enable horizontal scaling and parallel
  processing.
- Offsets: Sequential sequence IDs assigned to each record within a partition, ensuring deterministic message ordering
  per partition.
- Producers & Consumers: Client applications that publish (write) and consume (read) messages from topics.


