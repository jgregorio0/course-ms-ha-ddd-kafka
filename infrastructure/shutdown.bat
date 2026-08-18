@echo off
rem ===================================================================
rem Script: shutdown.bat
rem Purpose: Deletes Kafka connectors and stops Docker containers
rem ===================================================================

echo Deleting connectors...

curl -X DELETE http://localhost:8083/connectors/order-payment-outbox-connector
curl -X DELETE http://localhost:8083/connectors/order-restaurant-approval-outbox-connector
curl -X DELETE http://localhost:8083/connectors/payment-order-outbox-connector
curl -X DELETE http://localhost:8083/connectors/restaurant-order-outbox-connector

echo.
echo Composing down Postgres...

docker compose -f postgres/docker-compose.yml down

echo.
echo Composing down Kafka...

docker compose -f kafka/docker-compose.yml down

echo.
echo Shutdown completed!
pause