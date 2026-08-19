package dev.jgregorio.course.payment.infrastructure.messaging.mapper;

import debezium.order.payment_outbox.Value;
import dev.jgregorio.course.common.domain.valueobject.PaymentOrderStatus;
import dev.jgregorio.course.payment.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.application.outbox.model.OrderPaymentEventPayload;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class PaymentMessagingDataMapper {

    public PaymentRequest toPaymentRequest(Value after, OrderPaymentEventPayload payload) {
        return PaymentRequest.builder()
                .id(after.getId())
                .sagaId(after.getSagaId())
                .customerId(payload.getCustomerId())
                .orderId(payload.getOrderId())
                .price(payload.getPrice())
                .createdAt(Instant.parse(after.getCreatedAt()))
                .status(PaymentOrderStatus.valueOf(payload.getPaymentOrderStatus()))
                .build();
    }
}
