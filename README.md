Microservices: Clean Architecture, DDD, SAGA, Outbox & Kafka
---

>
Course: [Microservices: Clean Architecture, DDD, SAGA, Outbox & Kafka](https://sngular.udemy.com/course/microservices-clean-architecture-ddd-saga-outbox-kafka-kubernetes/learn/lecture/31152934#overview)

> Code: [food-ordering-system](https://github.com/agelenler/food-ordering-system)

> Infrastructure: [food-ordering-system-infra](https://github.com/agelenler/food-ordering-system-infra)

# Documentation

[00_index.md](docs/00_index.md)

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
