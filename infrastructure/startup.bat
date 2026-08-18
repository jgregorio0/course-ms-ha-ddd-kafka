@echo off
rem ===================================================================
rem Script: startup.bat
rem Purpose: Start Docker containers, wait for Debezium, register connectors
rem ===================================================================

echo Composing kafka and postgres...

rem Start Docker containers in detached mode using multiple compose files
docker compose build debezium
docker compose -f kafka/docker-compose.yml -f postgres/docker-compose.yml up -d

echo.
echo Waiting for Debezium to be ready on http://localhost:8083...

:check_debezium
rem Fetch HTTP status code into a temporary file
curl -s -o nul -w "%%{http_code}" http://localhost:8083 > temp_status.txt 2>nul

rem Read the status code from the file into a variable
set /p HTTP_CODE=<temp_status.txt

rem Clean up the temporary file
if exist temp_status.txt del temp_status.txt

rem Validate the HTTP response code
if "%HTTP_CODE%"=="200" (
    echo Debezium is UP and running! (HTTP 200)
    goto create_connectors
) else (
    echo Debezium is not running yet (HTTP %HTTP_CODE%). Retrying in 2 seconds...
    timeout /t 2 /nobreak > nul
    goto check_debezium
)

:create_connectors
echo.
echo Creating Debezium connectors...

curl -i -X POST -H "Content-Type: application/json" --data "@kafka/debezium/order_payment_outbox_connector.json" http://localhost:8083/connectors
curl -i -X POST -H "Content-Type: application/json" --data "@kafka/debezium/order_restaurant_approval_outbox_connector.json" http://localhost:8083/connectors
curl -i -X POST -H "Content-Type: application/json" --data "@kafka/debezium/payment_order_outbox_connector.json" http://localhost:8083/connectors
curl -i -X POST -H "Content-Type: application/json" --data "@kafka/debezium/restaurant_order_outbox_connector.json" http://localhost:8083/connectors

echo.
echo Startup completed successfully!
pause