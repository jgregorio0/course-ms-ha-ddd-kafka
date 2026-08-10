package dev.jgregorio.course.restaurant.domain.core.entity;

import dev.jgregorio.course.common.domain.entity.BaseEntity;
import dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus;
import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.common.domain.valueobject.RestaurantId;
import dev.jgregorio.course.restaurant.domain.core.valueobject.OrderApprovalId;
import lombok.Builder;
import lombok.Getter;

@Getter
public class OrderApproval extends BaseEntity<OrderApprovalId> {

    private final RestaurantId restaurantId;
    private final OrderId orderId;
    private final OrderApprovalStatus status;

    @Builder
    public OrderApproval(OrderApprovalId id, RestaurantId restaurantId, OrderId orderId, OrderApprovalStatus status) {
        setId(id);
        this.restaurantId = restaurantId;
        this.orderId = orderId;
        this.status = status;
    }

}
