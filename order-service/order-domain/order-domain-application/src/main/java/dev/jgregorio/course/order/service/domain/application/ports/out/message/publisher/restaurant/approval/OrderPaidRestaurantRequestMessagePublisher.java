package dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;

public interface OrderPaidRestaurantRequestMessagePublisher extends DomainEventPublisher<OrderPaidEvent> {
}
