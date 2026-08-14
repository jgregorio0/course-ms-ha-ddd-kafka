package dev.jgregorio.course.restaurant.domain.core.event;

import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;

import java.time.ZonedDateTime;
import java.util.List;


public class OrderApprovedEvent extends OrderApprovalEvent {

    public OrderApprovedEvent(OrderApproval orderApproval,
                              RestaurantId restaurantId,
                              List<String> failures,
                              ZonedDateTime createdAt) {
        super(orderApproval, restaurantId, failures, createdAt);
    }
}
