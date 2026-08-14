package dev.jgregorio.course.payment.application.mapper;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.payment.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.application.outbox.model.OrderEventPayload;
import dev.jgregorio.course.payment.entity.Payment;
import dev.jgregorio.course.payment.event.PaymentEvent;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class PaymentDataMapper {

    public Payment paymentRequestModelToPayment(PaymentRequest paymentRequest) {
        return Payment.builder()
                .orderId(new OrderId(UUID.fromString(paymentRequest.getOrderId())))
                .customerId(new CustomerId(UUID.fromString(paymentRequest.getCustomerId())))
                .price(new Money(paymentRequest.getPrice()))
                .build();
    }

    public OrderEventPayload paymentEventToOrderEventPayload(PaymentEvent event) {
        return OrderEventPayload.builder()
                .paymentId(event.getPayment().getId().getValue().toString())
                .customerId(event.getPayment().getCustomerId().getValue().toString())
                .orderId(event.getPayment().getOrderId().getValue().toString())
                .price(event.getPayment().getPrice().getAmount())
                .createdAt(event.getCreatedAt())
                .paymentStatus(event.getPayment().getStatus().name())
                .failures(event.getFailures())
                .build();
    }
}
