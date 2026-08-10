package dev.jgregorio.course.payment.domain.application.ports.out.message.publisher;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.payment.domain.event.PaymentCancelledEvent;
import dev.jgregorio.course.payment.domain.event.PaymentCompletedEvent;

public interface PaymentCancelledMessagePublisher extends DomainEventPublisher<PaymentCancelledEvent> {
}
