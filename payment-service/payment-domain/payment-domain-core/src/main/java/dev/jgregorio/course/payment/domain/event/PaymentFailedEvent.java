package dev.jgregorio.course.payment.domain.event;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.payment.domain.entity.Payment;

import java.time.ZonedDateTime;
import java.util.List;

public class PaymentFailedEvent extends PaymentEvent {

    private final DomainEventPublisher publisher;

    public PaymentFailedEvent(Payment payment, ZonedDateTime createdAt, List<String> failures, DomainEventPublisher publisher) {
        super(payment, createdAt, failures);
        this.publisher = publisher;
    }

    @Override
    public void fire() {
        publisher.publish(this);
    }
}
