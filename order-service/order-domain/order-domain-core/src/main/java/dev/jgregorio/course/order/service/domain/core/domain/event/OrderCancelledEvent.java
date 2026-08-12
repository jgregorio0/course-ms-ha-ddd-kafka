package dev.jgregorio.course.order.service.domain.core.domain.event;

import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;

import java.time.ZonedDateTime;

public class OrderCancelledEvent extends OrderEvent {

    public OrderCancelledEvent(Order order, ZonedDateTime createdAt) {
        super(order, createdAt);
    }
}
