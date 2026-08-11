1. Create order

    ```shell
    curl -X POST http://localhost:8181/orders ^
    -H "Content-Type: application/json" ^
    -d @post_order.json
    ```

2. Create order with order notes should include order preferences

    ```shell
    curl -X POST http://localhost:8181/orders ^
    -H "Content-Type: application/json" ^
    -d @post_order_with_notes.json
    ```
3. Create order with not available product

    ```shell
    curl -X POST http://localhost:8181/orders ^
    -H "Content-Type: application/json" ^
    -d @post_order_with_not_available_product.json
    ```

4. Create order with customer's credit limit been exceeded

    ```shell
    curl -X POST http://localhost:8181/orders ^
    -H "Content-Type: application/json" ^
    -d @post_order_with_customer_credit_exceeded.json
    ```