package dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;

public interface OrderCancelledPaymentRequestMessagePublisher extends DomainEventPublisher<OrderCancelledEvent> {
}
