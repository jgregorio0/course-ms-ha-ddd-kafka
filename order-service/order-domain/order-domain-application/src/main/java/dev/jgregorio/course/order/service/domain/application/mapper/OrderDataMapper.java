package dev.jgregorio.course.order.service.domain.application.mapper;

import dev.jgregorio.course.common.domain.valueobject.*;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderCommand;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderResponse;
import dev.jgregorio.course.order.service.domain.application.dto.create.OrderAddress;
import dev.jgregorio.course.order.service.domain.application.dto.message.CustomerModel;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderResponse;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentEventPayload;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalEventPayload;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalEventProduct;
import dev.jgregorio.course.order.service.domain.core.domain.entity.*;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.StreetAddress;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class OrderDataMapper {

    public Restaurant createOrderCommandToRestaurant(CreateOrderCommand command) {
        return new Restaurant(
                new RestaurantId(command.getRestaurantId()),
                command.getItems().stream()
                        .map(orderItem -> new Product(new ProductId(orderItem.getProductId())))
                        .toList());
    }

    public Order createOrderCommandToOrder(CreateOrderCommand command) {
        return Order.builder()
                .customerId(new CustomerId(command.getCustomerId()))
                .restaurantId(new RestaurantId(command.getRestaurantId()))
                .deliveryAddress(orderAddressToStreetAddress(command.getAddress()))
                .price(new Money(command.getPrice()))
                .items(orderItemsToOrderItemEntities(command.getItems()))
                .build();
    }

    private List<OrderItem> orderItemsToOrderItemEntities(@NotNull List<dev.jgregorio.course.order.service.domain.application.dto.create.OrderItem> items) {
        return items.stream()
                .map(orderItem -> OrderItem.builder()
                        .product(new Product(new ProductId(orderItem.getProductId())))
                        .price(new Money(orderItem.getPrice()))
                        .quantity(orderItem.getQuantity())
                        .subTotal(new Money(orderItem.getSubTotal()))
                        .build())
                .toList();
    }

    private StreetAddress orderAddressToStreetAddress(@NotNull OrderAddress address) {
        return new StreetAddress(UUID.randomUUID(), address.getStreet(), address.getPostalCode(), address.getCity());
    }

    public CreateOrderResponse orderToCreateOrderResponse(Order order, String message) {
        return CreateOrderResponse.builder()
                .orderTrackingId(order.getTrackingId().getValue())
                .status(order.getStatus())
                .message(message)
                .build();
    }

    public TrackOrderResponse orderToTrackOrderResponse(Order order) {
        return TrackOrderResponse.builder()
                .orderTrackingId(order.getTrackingId().getValue())
                .status(order.getStatus())
                .failures(order.getFailures())
                .build();
    }

    public OrderPaymentEventPayload orderCreatedEventToOrderPaymentEventPayload(OrderCreatedEvent event) {
        return OrderPaymentEventPayload.builder()
                .customerId(event.getOrder().getCustomerId().getValue().toString())
                .orderId(event.getOrder().getId().getValue().toString())
                .price(event.getOrder().getPrice().getAmount())
                .createdAt(event.getCreatedAt())
                .paymentOrderStatus(PaymentOrderStatus.PENDING.name())
                .build();
    }

    public OrderApprovalEventPayload orderPaidToOrderApprovalEventPayload(OrderPaidEvent event) {
        return OrderApprovalEventPayload.builder()
                .orderId(event.getOrder().getId().getValue().toString())
                .restaurantId(event.getOrder().getRestaurantId().getValue().toString())
                .restaurantOrderStatus(OrderStatus.PAID.name())
                .products(orderItemsToOrderApprovalEventProducts(event.getOrder().getItems()))
                .price(event.getOrder().getPrice().getAmount())
                .createdAt(event.getCreatedAt())
                .build();
    }

    private static List<OrderApprovalEventProduct> orderItemsToOrderApprovalEventProducts(List<OrderItem> orderItems) {
        return orderItems.stream()
                .map(item ->
                        OrderApprovalEventProduct.builder()
                                .id(item.getProduct().getId().getValue().toString())
                                .quantity(item.getQuantity())
                                .build())
                .toList();
    }

    public OrderPaymentEventPayload orderCancelledEventToOrderPaymentEventPayload(
            OrderCancelledEvent event) {
        return OrderPaymentEventPayload.builder()
                .customerId(event.getOrder().getCustomerId().getValue().toString())
                .orderId(event.getOrder().getId().getValue().toString())
                .price(event.getOrder().getPrice().getAmount())
                .createdAt(event.getCreatedAt())
                .paymentOrderStatus(PaymentOrderStatus.CANCELLED.name())
                .build();
    }


    public Customer toCustomer(
            CustomerModel model) {
        return new Customer(
                new CustomerId(UUID.fromString(model.getId())),
                model.getUsername(),
                model.getFistName(),
                model.getLastName());
    }
}
