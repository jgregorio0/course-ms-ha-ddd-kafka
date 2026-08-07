package dev.jgregorio.course.payment.domain.event;

import dev.jgregorio.course.payment.domain.entity.Payment;

import java.time.ZonedDateTime;
import java.util.List;

public class PaymentCompletedEvent extends PaymentEvent {

    public PaymentCompletedEvent(Payment payment, ZonedDateTime createdAt, List<String> failures) {
        super(payment, createdAt, failures);
    }
}
