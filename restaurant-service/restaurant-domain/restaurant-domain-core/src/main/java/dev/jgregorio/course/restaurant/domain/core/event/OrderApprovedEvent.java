package dev.jgregorio.course.restaurant.domain.core.event;

import dev.jgregorio.course.common.domain.event.DomainEventPublisher;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;

import java.time.ZonedDateTime;
import java.util.List;


public class OrderApprovedEvent extends OrderApprovalEvent {

    private final DomainEventPublisher<OrderApprovedEvent> publisher;

    public OrderApprovedEvent(OrderApproval orderApproval,
                              RestaurantId restaurantId,
                              List<String> failures,
                              ZonedDateTime createdAt,
                              DomainEventPublisher<OrderApprovedEvent> publisher) {
        super(orderApproval, restaurantId, failures, createdAt);
        this.publisher = publisher;
    }

    @Override
    public void fire() {
        publisher.publish(this);
    }
}
