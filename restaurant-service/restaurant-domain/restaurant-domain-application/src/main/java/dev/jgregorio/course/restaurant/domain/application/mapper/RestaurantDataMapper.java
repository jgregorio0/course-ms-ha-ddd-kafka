package dev.jgregorio.course.restaurant.domain.application.mapper;

import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.application.dto.RestaurantApprovalRequest;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderEventPayload;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderDetail;
import dev.jgregorio.course.restaurant.domain.core.entity.Product;
import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovalEvent;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RestaurantDataMapper {

    public Restaurant restaurantApprovalRequestToRestaurant(RestaurantApprovalRequest
                                                                    restaurantApprovalRequest) {
        return Restaurant.builder()
                .id(new RestaurantId(UUID.fromString(restaurantApprovalRequest.getRestaurantId())))
                .orderDetail(OrderDetail.builder()
                        .id(new OrderId(UUID.fromString(restaurantApprovalRequest.getOrderId())))
                        .products(restaurantApprovalRequest.getProducts().stream().map(
                                        product -> Product.builder()
                                                .id(product.getId())
                                                .quantity(product.getQuantity())
                                                .build())
                                .collect(Collectors.toList()))
                        .totalAmount(new Money(restaurantApprovalRequest.getPrice()))
                        .status(OrderStatus.valueOf(restaurantApprovalRequest.getStatus().name()))
                        .build())
                .build();
    }

    public OrderEventPayload orderApprovalEventToApprovalEventPayload(OrderApprovalEvent event) {
        return OrderEventPayload.builder()
                .orderId(event.getOrderApproval().getOrderId().getValue().toString())
                .restaurantId(event.getOrderApproval().getRestaurantId().getValue().toString())
                .createdAt(event.getCreatedAt())
                .orderApprovalStatus(event.getOrderApproval().getStatus().name())
                .failures(event.getFailures())
                .build();
    }
}
