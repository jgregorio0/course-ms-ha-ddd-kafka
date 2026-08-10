package dev.jgregorio.course.order.service.domain.application.ports.out.repository;

import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.TrackingId;

import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findByTrackingId(TrackingId id);

    Optional<Order> findById(OrderId id);
}
