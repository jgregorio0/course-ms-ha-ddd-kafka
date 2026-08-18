package dev.jgregorio.course.order.messaging.mapper;


import debezium.payment.order_outbox.Value;
import dev.jgregorio.course.kafka.order.avro.model.CustomerAvroModel;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalResponseAvroModel;
import dev.jgregorio.course.order.service.domain.application.dto.message.CustomerModel;
import dev.jgregorio.course.order.service.domain.application.dto.message.PaymentResponse;
import dev.jgregorio.course.order.service.domain.application.dto.message.RestaurantApprovalResponse;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.PaymentOrderEventPayload;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.RestaurantOrderEventPayload;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OrderMessagingDataMapper {

    public RestaurantApprovalResponse approvalResponseAvroModelToApprovalResponse(
            RestaurantApprovalResponseAvroModel restaurantApprovalResponseAvroModel) {
        return RestaurantApprovalResponse.builder()
                .id(restaurantApprovalResponseAvroModel.getId().toString())
                .sagaId(restaurantApprovalResponseAvroModel.getSagaId().toString())
                .restaurantId(restaurantApprovalResponseAvroModel.getRestaurantId().toString())
                .orderId(restaurantApprovalResponseAvroModel.getOrderId().toString())
                .createdAt(restaurantApprovalResponseAvroModel.getCreatedAt())
                .status(dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus.valueOf(
                        restaurantApprovalResponseAvroModel.getOrderApprovalStatus().name()))
                .failures(restaurantApprovalResponseAvroModel.getFailureMessages())
                .build();
    }

    public CustomerModel toCustomerModel(CustomerAvroModel model) {
        return CustomerModel.builder()
                .id(model.getId().toString())
                .username(model.getUsername())
                .fistName(model.getFirstName())
                .lastName(model.getLastName())
                .build();
    }

    public PaymentResponse toPaymentResponse(Value after, PaymentOrderEventPayload payload) {
        return PaymentResponse.builder()
                .id(after.getId())
                .sagaId(after.getSagaId())
                .paymentId(payload.getPaymentId())
                .customerId(payload.getCustomerId())
                .orderId(payload.getOrderId())
                .price(payload.getPrice())
                .createdAt(Instant.parse(after.getCreatedAt()))
                .status(dev.jgregorio.course.common.domain.valueobject.PaymentStatus.valueOf(
                        payload.getPaymentStatus()))
                .failures(payload.getFailures())
                .build();
    }

    public RestaurantApprovalResponse toApprovalResponse(
            debezium.order.restaurant_approval_outbox.Value after, RestaurantOrderEventPayload payload) {
        return RestaurantApprovalResponse.builder()
                .id(after.getId())
                .sagaId(after.getSagaId())
                .restaurantId(payload.getRestaurantId())
                .orderId(payload.getOrderId())
                .createdAt(Instant.parse(after.getCreatedAt()))
                .status(dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus.valueOf(
                        payload.getOrderApprovalStatus()))
                .failures(payload.getFailures())
                .build();
    }
}
