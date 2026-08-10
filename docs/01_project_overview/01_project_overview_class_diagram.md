# Order Service Domain - Class Diagram

```mermaid
classDiagram
%% --- Value Objects ---
    namespace ValueObjects {
        class BaseId {
            <<abstract>>
        }
        class OrderId {
            - id: UUID
        }
        class CustomerId {
            - id: UUID
        }
        class RestaurantId {
            - id: UUID
        }
        class StreetAddress {
            - id: UUID
            - street: String
            - postalCode: String
            - city: String
        }
        class Money {
            - amount: BigDecimal
        }
        class OrderItemId {
            - id: UUID
        }
        class TrackingId {
            - id: UUID
        }
        class OrderStatus {
            <<enumeration>>
            PENDING
            PAID
            APPROVED
            CANCELLING
            CANCELLED
        }
    }

%% --- Domain Events ---
    namespace Events {
        class DomainEvent {
            <<interface>>
            +fire() void
        }
        class OrderEvent {
            <<abstract>>
            - order: Order
            - createdAt: ZonedDateTime
        }
        class OrderCreatedEvent {
            - publisher: DomainEventPublisher
            + fire() void
        }
        class OrderPaidEvent {
            - publisher: DomainEventPublisher
            + fire() void
        }
        class OrderCancelledEvent {
            - publisher: DomainEventPublisher
            + fire() void
        }
    }

    namespace Publishers {
        class DomainEventPublisher {
            <<interface>>
            +publish() void
        }
        class OrderCreatedPaymentRequestMessagePublisher {
            <<interface>>
            +publish() void
        }
    }

%% Implicit association to the Aggregate
    namespace Entities {
        class Order {
            <<AggregateRoot>>
            - orderId: OrderId
            - customerId: CustomerId
            - restaurantId: RestaurantId
            - deliveryAddress: StreetAddress
            - price: Money
            - items: List<OrderItem>
            - trackingId: TrackingId
            - orderStatus: OrderStatus
            - failureMessages: List<String>
            +validateOrder()
            +initializeOrder()
            +pay()
            +approve()
            +initCancel()
            +cancel()
        }

        class OrderItem {
            - orderItemId: OrderItemId
            - orderId: OrderId
            - product: Product
            - quantity: Integer
            - price: Money
            - subTotal: Money
        }

        class Product {
            - name: String
            - price: Money
        }

        class Restaurant {
            <<AggregateRoot>>
            - restaurantId: RestaurantId
            - products: List<Product>
            - active: Boolean
        }

        class Customer {
            <<AggregateRoot>>
            - customerId: CustomerId
        }
    }

    BaseId <|-- OrderId
    BaseId <|-- CustomerId
    BaseId <|-- RestaurantId
    BaseId <|-- OrderItemId
    BaseId <|-- TrackingId
    DomainEvent <|.. OrderEvent
    OrderEvent <|-- OrderCreatedEvent
    OrderEvent <|-- OrderPaidEvent
    OrderEvent <|-- OrderCancelledEvent

OrderCreatedEvent "1" o-- "1" DomainEventPublisher: publisher
OrderPaidEvent "1" o-- "1" DomainEventPublisher: publisher
OrderCancelledEvent "1" o-- "1" DomainEventPublisher: publisher
OrderEvent "1" *-- "1" Order: order

Order "1" *-- "0:n" OrderItem: items
OrderItem "1" o-- "1" Product: productId
Order "1" o-- "1" Customer: customerId

Restaurant "1" *-- "0:n" Product: products
```

