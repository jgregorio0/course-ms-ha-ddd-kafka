package dev.jgregorio.course.restaurant.domain.core;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.restaurant.domain.core.entity.Restaurant;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovalEvent;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovedEvent;
import dev.jgregorio.course.restaurant.domain.core.event.OrderRejectedEvent;

import java.util.List;

public interface RestaurantDomainService {

    OrderApprovalEvent approve(Restaurant restaurant,
                                List<String> failures,
                                DomainEventPublisher<OrderApprovedEvent> approvedPublisher,
                                DomainEventPublisher<OrderRejectedEvent> rejectedPublisher);
}
