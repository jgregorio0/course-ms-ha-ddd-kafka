package dev.jgregorio.course.payment.event;

import dev.jgregorio.course.payment.entity.Payment;

import java.time.ZonedDateTime;
import java.util.List;

public class PaymentCompletedEvent extends PaymentEvent {

    public PaymentCompletedEvent(Payment payment, ZonedDateTime createdAt, List<String> failures) {
        super(payment, createdAt, failures);
    }

}
