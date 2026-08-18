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

## Kafka

```shell
cd infrastructure/kafka
docker compose build debezium
docker compose up -d
```

Check Kafka cluster status in http://localhost:9095/.

## Postgres

```shell
cd infrastructure/postgres
docker compose up -d
```

Access pgadmin in http://localhost:5433/ using user `admin@admin.com` and password `admin`.

## Debezium connector for Postgres

Create Debezium connector for Postgres and Kafka

```shell
cd infrastructure/kafka/debezium

curl -i -X POST -H "Content-Type: application/json" ^
--data @order_payment_outbox_connector.json ^
http://localhost:8083/connectors

curl -i -X POST -H "Content-Type: application/json" ^
--data @order_restaurant_approval_outbox_connector.json ^
http://localhost:8083/connectors

curl -i -X POST -H "Content-Type: application/json" ^
--data @payment_order_outbox_connector.json ^
http://localhost:8083/connectors

curl -i -X POST -H "Content-Type: application/json" ^
--data @restaurant_order_outbox_connector.json ^
http://localhost:8083/connectors

curl -i -X GET -H "Content-Type: application/json" ^
http://localhost:8083/connectors

```

## Services

### Order service

```shell
cd order-service/order-container
mvn spring-boot:run
```

### Payment service

```shell
cd payment-service/payment-container
mvn spring-boot:run
```

### Restaurant service

```shell
cd restaurant-service/restaurant-container
mvn spring-boot:run
```

### Customer service

```shell
cd customer-service
mvn spring-boot:run
```

## Send order flow

1. Create customers
   [post_customer.md](customer-service/customer-application/src/test/resources/post_customer.md)
2. Create orders
   [post_order.md](order-service/order-application/src/test/resources/order/creation/post_order.md)
