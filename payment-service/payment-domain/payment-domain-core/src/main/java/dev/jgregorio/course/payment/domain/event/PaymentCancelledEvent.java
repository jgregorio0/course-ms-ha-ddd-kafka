package dev.jgregorio.course.payment.domain.event;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.payment.domain.entity.Payment;

import java.time.ZonedDateTime;
import java.util.Collections;

public class PaymentCancelledEvent extends PaymentEvent {

    private final DomainEventPublisher publisher;

    public PaymentCancelledEvent(Payment payment, ZonedDateTime createdAt, DomainEventPublisher publisher) {
        super(payment, createdAt, Collections.emptyList());
        this.publisher = publisher;
    }

    @Override
    public void fire() {
        publisher.publish(this);
    }
}
