Microservices: Clean Architecture, DDD, SAGA, Outbox & Kafka
---

>
Course: [Microservices: Clean Architecture, DDD, SAGA, Outbox & Kafka](https://sngular.udemy.com/course/microservices-clean-architecture-ddd-saga-outbox-kafka-kubernetes/learn/lecture/31152934#overview)

> Code: [food-ordering-system](https://github.com/agelenler/food-ordering-system)

> Infrastructure: [food-ordering-system-infra](https://github.com/agelenler/food-ordering-system-infra)

# Documentation

[00_index.md](docs/00_index.md)

# Required

* Java 25
* Docker

# Startup

1. Kafka

    ```shell
    cd infrastructure/kafka
    docker compose up -d
    ```

   Check Kafka cluster status in http://localhost:9095/.

2. Postgres

    ```shell
    cd infrastructure/postgres
    docker compose up -d
    ```

   Access pgadmin in http://localhost:5433/ using user `admin@admin.com` and password `admin`.

3. Services

    * Order service
      ```shell
      cd order-service/order-container
      mvn spring-boot:run
      ```
    * Payment service
      ```shell
      cd payment-service/payment-container
      mvn spring-boot:run
      ```
      ```
    * Restaurant service
      ```shell
      cd restaurant-service/restaurant-container
      mvn spring-boot:run
      ```
    * Customer service
      ```shell
      cd customer-service
      mvn spring-boot:run
      ```

# Send order flow

1. Create customers
   [post_customer.md](customer-service/customer-application/src/test/resources/post_customer.md)
2. Create orders
   [post_order.md](order-service/order-application/src/test/resources/order/creation/post_order.md)
