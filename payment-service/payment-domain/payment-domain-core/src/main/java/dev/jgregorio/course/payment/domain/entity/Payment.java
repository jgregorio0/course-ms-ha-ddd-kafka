package dev.jgregorio.course.payment.domain.entity;

import dev.jgregorio.course.common.domain.entity.AggregateRoot;
import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.payment.domain.valueobject.PaymentId;
import lombok.Builder;
import lombok.Getter;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

@Getter
public class Payment extends AggregateRoot<PaymentId> {

    private final OrderId orderId;
    private final CustomerId customerId;
    private final Money price;

    private PaymentStatus status;
    private ZonedDateTime createdAt;


    @Builder
    public Payment(PaymentId paymentId, OrderId orderId, CustomerId customerId, Money price, PaymentStatus status, ZonedDateTime createdAt) {
        super.setId(paymentId);
        this.orderId = orderId;
        this.customerId = customerId;
        this.price = price;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void initiatePayment() {
        setId(new PaymentId(UUID.randomUUID()));
        createdAt = ZonedDateTime.now(ZoneId.of("UTC"));
    }

    public void validatePayment(List<String> failures) {
        if (price == null || !price.isGreaterThanZero()) {
            failures.add("Price must be greater than zero");
        }
    }

    public void updateStatus(PaymentStatus status) {
        this.status = status;
    }
}

