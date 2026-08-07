1. Create order
    
    ```shell
    curl -X POST http://localhost:8181/orders ^
    -H "Content-Type: application/json" ^
    -d @order-service/order-application/src/test/resources/order/creation/post_order.json
    ```

2. Create order with order notes should include order preferences

    ```shell
    curl -X POST http://localhost:8181/orders ^
    -H "Content-Type: application/json" ^
    -d @order-service/order-application/src/test/resources/order/creation/post_order_with_notes.json
    ```
