package dev.jgregorio.course.restaurant.domain.core.event;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;

import java.time.ZonedDateTime;
import java.util.List;


public class OrderRejectedEvent extends OrderApprovalEvent {

    private final DomainEventPublisher<OrderRejectedEvent> publisher;

    public OrderRejectedEvent(OrderApproval orderApproval,
                              RestaurantId restaurantId,
                              List<String> failures,
                              ZonedDateTime created,
                              DomainEventPublisher<OrderRejectedEvent> publisher) {
        super(orderApproval, restaurantId, failures, created);
        this.publisher = publisher;
    }

    @Override
    public void fire() {
        publisher.publish(this);
    }
}
