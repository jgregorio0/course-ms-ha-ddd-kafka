package dev.jgregorio.course.payment.event;

import dev.jgregorio.course.payment.entity.Payment;

import java.time.ZonedDateTime;
import java.util.List;

public class PaymentFailedEvent extends PaymentEvent {

    public PaymentFailedEvent(Payment payment, ZonedDateTime createdAt, List<String> failures) {
        super(payment, createdAt, failures);
    }
}
