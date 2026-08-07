package dev.jgregorio.course.order.data.access.order.mapper;

import dev.jgregorio.course.common.domain.valueobject.*;
import dev.jgregorio.course.order.data.access.order.entity.OrderAddressEntity;
import dev.jgregorio.course.order.data.access.order.entity.OrderEntity;
import dev.jgregorio.course.order.data.access.order.entity.OrderItemEntity;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.entity.OrderItem;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Product;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.OrderItemId;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.StreetAddress;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.TrackingId;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static dev.jgregorio.course.order.service.domain.core.domain.entity.Order.FAILURE_MESSAGE_DELIMITER;

@Component
public class OrderDataAccessMapper {


    public OrderEntity orderToOrderEntity(Order order) {
        OrderEntity orderEntity = OrderEntity.builder()
                .id(order.getId().getValue())
                .customerId(order.getCustomerId().getValue())
                .restaurantId(order.getRestaurantId().getValue())
                .trackingId(order.getTrackingId().getValue())
                .address(deliveryAddressToAddressEntity(order.getDeliveryAddress()))
                .price(order.getPrice().getAmount())
                .preferences(order.getPreferences())
                .items(orderItemsToOrderItemEntities(order.getItems()))
                .failures(failuresListToFailuresString(order))
                .status(order.getStatus())
                .build();
        orderEntity.getAddress().setOrder(orderEntity);
        orderEntity.getItems().forEach(orderItemEntity -> orderItemEntity.setOrder(orderEntity));
        return orderEntity;
    }

    private static String failuresListToFailuresString(Order order) {
        return Optional.ofNullable(order.getFailures())
                .filter(list -> !list.isEmpty())
                .map(list -> String.join(FAILURE_MESSAGE_DELIMITER, list))
                .orElse(null);
    }

    public Order orderEntityToOrder(OrderEntity orderEntity) {
        return Order.builder()
                .orderId(new OrderId(orderEntity.getId()))
                .customerId(new CustomerId(orderEntity.getCustomerId()))
                .restaurantId(new RestaurantId(orderEntity.getRestaurantId()))
                .deliveryAddress(addressEntityToDeliveryAddress(orderEntity.getAddress()))
                .price(new Money(orderEntity.getPrice()))
                .items(orderItemEntitiesToOrderItems(orderEntity.getItems()))
                .trackingId(new TrackingId(orderEntity.getTrackingId()))
                .preferences(orderEntity.getPreferences())
                .status(orderEntity.getStatus())
                .failures(failuresStringToFailuresList(orderEntity))
                .build();
    }

    private static ArrayList<String> failuresStringToFailuresList(OrderEntity orderEntity) {
        return Optional.ofNullable(orderEntity.getFailures())
                .filter(list -> !list.isEmpty())
                .map(list -> new ArrayList<>(Arrays.asList(list
                        .split(FAILURE_MESSAGE_DELIMITER))))
                .orElse(new ArrayList<>());
    }

    private List<OrderItem> orderItemEntitiesToOrderItems(List<OrderItemEntity> items) {
        return items.stream()
                .map(orderItemEntity -> OrderItem.builder()
                        .orderItemId(new OrderItemId(orderItemEntity.getId()))
                        .product(new Product(new ProductId(orderItemEntity.getProductId())))
                        .price(new Money(orderItemEntity.getPrice()))
                        .quantity(orderItemEntity.getQuantity())
                        .subTotal(new Money(orderItemEntity.getSubTotal()))
                        .build())
                .collect(Collectors.toList());
    }


    private StreetAddress addressEntityToDeliveryAddress(OrderAddressEntity address) {
        return new StreetAddress(address.getId(),
                address.getStreet(),
                address.getPostalCode(),
                address.getCity());
    }

    private List<OrderItemEntity> orderItemsToOrderItemEntities(List<OrderItem> items) {
        return items.stream()
                .map(this::orderItemToOrderItemEntity)
                .toList();
    }

    private OrderItemEntity orderItemToOrderItemEntity(OrderItem orderItem) {
        return OrderItemEntity.builder()
                .id(orderItem.getId().getValue())
                .productId(orderItem.getProduct().getId().getValue())
                .price(orderItem.getPrice().getAmount())
                .quantity(orderItem.getQuantity())
                .subTotal(orderItem.getSubTotal().getAmount())
                .build();
    }

    private OrderAddressEntity deliveryAddressToAddressEntity(StreetAddress deliveryAddress) {
        return OrderAddressEntity.builder()
                .id(deliveryAddress.getId())
                .street(deliveryAddress.getStreet())
                .postalCode(deliveryAddress.getPostalCode())
                .city(deliveryAddress.getCity())
                .build();
    }
}
