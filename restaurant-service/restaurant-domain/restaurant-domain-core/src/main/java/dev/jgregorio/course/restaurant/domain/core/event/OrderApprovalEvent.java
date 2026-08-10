package dev.jgregorio.course.restaurant.domain.core.event;

import dev.jgregorio.course.common.domain.event.DomainEvent;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.core.entity.OrderApproval;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;

@AllArgsConstructor
@Getter
public abstract class OrderApprovalEvent implements DomainEvent<OrderApproval> {
    private final OrderApproval orderApproval;
    private final RestaurantId restaurantId;
    private final List<String> failures;
    private final ZonedDateTime createdAt;
}
