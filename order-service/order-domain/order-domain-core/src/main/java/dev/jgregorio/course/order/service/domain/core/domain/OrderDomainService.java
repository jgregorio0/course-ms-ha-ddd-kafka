package dev.jgregorio.course.order.service.domain.core.domain;

import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Restaurant;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;

import java.util.List;

public interface OrderDomainService {

    OrderCreatedEvent initiate(Order order, Restaurant restaurant);

    OrderPaidEvent pay(Order order);

    void approve(Order order);

    OrderCancelledEvent cancelPayment(Order order, List<String> failures);

    void cancel(Order order, List<String> failures);

}
