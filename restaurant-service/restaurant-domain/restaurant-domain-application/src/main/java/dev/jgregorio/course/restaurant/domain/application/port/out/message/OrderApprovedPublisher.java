package dev.jgregorio.course.restaurant.domain.application.port.out.message;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovedEvent;

public interface OrderApprovedPublisher extends DomainEventPublisher<OrderApprovedEvent> {
}
