package dev.jgregorio.course.restaurant.infrastructure.message.mapper;


import debezium.order.restaurant_approval_outbox.Value;
import dev.jgregorio.course.common.domain.valueobject.ProductId;
import dev.jgregorio.course.common.domain.valueobject.RestaurantOrderStatus;
import dev.jgregorio.course.kafka.order.avro.model.OrderApprovalStatus;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalRequestAvroModel;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalResponseAvroModel;
import dev.jgregorio.course.restaurant.domain.application.dto.RestaurantApprovalRequest;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.order.OrderApprovalEventPayload;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderEventPayload;
import dev.jgregorio.course.restaurant.domain.core.entity.Product;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovedEvent;
import dev.jgregorio.course.restaurant.domain.core.event.OrderRejectedEvent;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class RestaurantMessagingDataMapper {
    public RestaurantApprovalResponseAvroModel
    orderApprovedEventToRestaurantApprovalResponseAvroModel(OrderApprovedEvent event) {
        return RestaurantApprovalResponseAvroModel.newBuilder()
                .setId(UUID.randomUUID())
                .setSagaId(UUID.randomUUID())
                .setOrderId(event.getOrderApproval().getOrderId().getValue())
                .setRestaurantId(event.getRestaurantId().getValue())
                .setCreatedAt(event.getCreatedAt().toInstant())
                .setOrderApprovalStatus(OrderApprovalStatus
                        .valueOf(event.getOrderApproval().getStatus().name()))
                .setFailureMessages(event.getFailures())
                .build();
    }

    public RestaurantApprovalResponseAvroModel
    orderRejectedEventToRestaurantApprovalResponseAvroModel(OrderRejectedEvent event) {
        return RestaurantApprovalResponseAvroModel.newBuilder()
                .setId(UUID.randomUUID())
                .setSagaId(UUID.randomUUID())
                .setOrderId(event.getOrderApproval().getOrderId().getValue())
                .setRestaurantId(event.getRestaurantId().getValue())
                .setCreatedAt(event.getCreatedAt().toInstant())
                .setOrderApprovalStatus(OrderApprovalStatus.valueOf(event.
                        getOrderApproval().getStatus().name()))
                .setFailureMessages(event.getFailures())
                .build();
    }

    public RestaurantApprovalRequest
    restaurantApprovalRequestAvroModelToRestaurantApproval(RestaurantApprovalRequestAvroModel
                                                                   model) {
        return RestaurantApprovalRequest.builder()
                .id(model.getId().toString())
                .sagaId(model.getSagaId().toString())
                .restaurantId(model.getRestaurantId().toString())
                .orderId(model.getOrderId().toString())
                .status(RestaurantOrderStatus.valueOf(model
                        .getRestaurantOrderStatus().name()))
                .products(model.getProducts()
                        .stream().map(avroModel ->
                                Product.builder()
                                        .id(new ProductId(UUID.fromString(avroModel.getId())))
                                        .quantity(avroModel.getQuantity())
                                        .build())
                        .collect(Collectors.toList()))
                .price(model.getPrice())
                .createdAt(model.getCreatedAt())
                .build();
    }

    public RestaurantApprovalResponseAvroModel orderEventPayloadToRestaurantApprovalResponseAvroModel(String sagaId, OrderEventPayload payload) {
        return RestaurantApprovalResponseAvroModel.newBuilder()
                .setId(UUID.randomUUID())
                .setSagaId(UUID.fromString(sagaId))
                .setRestaurantId(UUID.fromString(payload.getRestaurantId()))
                .setOrderId(UUID.fromString(payload.getOrderId()))
                .setCreatedAt(payload.getCreatedAt().toInstant())
                .setOrderApprovalStatus(OrderApprovalStatus.valueOf(payload.getOrderApprovalStatus()))
                .setFailureMessages(payload.getFailures())
                .build();
    }

    public RestaurantApprovalRequest toRestaurantApproval(Value after, OrderApprovalEventPayload payload) {
        return RestaurantApprovalRequest.builder()
                .id(after.getId())
                .sagaId(after.getSagaId())
                .restaurantId(payload.getRestaurantId())
                .orderId(payload.getOrderId())
                .status(RestaurantOrderStatus.valueOf(payload.getRestaurantOrderStatus()))
                .products(payload.getProducts()
                        .stream().map(avropayload ->
                                Product.builder()
                                        .id(new ProductId(UUID.fromString(avropayload.getId())))
                                        .quantity(avropayload.getQuantity())
                                        .build())
                        .collect(Collectors.toList()))
                .price(payload.getPrice())
                .createdAt(Instant.parse(after.getCreatedAt()))
                .build();
    }
}
