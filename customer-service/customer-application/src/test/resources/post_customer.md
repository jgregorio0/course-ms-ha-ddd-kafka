1. Create customer user_1

    ```shell
    curl -X POST http://localhost:8184/customers ^
    -H "Content-Type: application/json" ^
    -d @post_customers_user1.json
    ```
2. Create customer user_2

    ```shell
    curl -X POST http://localhost:8184/customers ^
    -H "Content-Type: application/json" ^
    -d @post_customers_user2.json
    ```
