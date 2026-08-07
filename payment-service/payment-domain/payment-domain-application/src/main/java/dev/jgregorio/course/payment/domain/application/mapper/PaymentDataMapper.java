package dev.jgregorio.course.payment.domain.application.mapper;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.payment.domain.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.domain.entity.Payment;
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
}
