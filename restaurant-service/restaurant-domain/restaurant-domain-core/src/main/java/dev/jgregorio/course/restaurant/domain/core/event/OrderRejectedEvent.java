package dev.jgregorio.course.restaurant.domain.core.event;

import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;

import java.time.ZonedDateTime;
import java.util.List;


public class OrderRejectedEvent extends OrderApprovalEvent {

    public OrderRejectedEvent(OrderApproval orderApproval,
                              RestaurantId restaurantId,
                              List<String> failures,
                              ZonedDateTime created) {
        super(orderApproval, restaurantId, failures, created);
    }
}
