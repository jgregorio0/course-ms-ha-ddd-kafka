package dev.jgregorio.course.order.data.access.order.adapter;

import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.order.data.access.order.mapper.OrderDataAccessMapper;
import dev.jgregorio.course.order.data.access.order.repository.OrderJpaRepository;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.OrderRepository;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.TrackingId;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class OrderRepositoryAdapter implements OrderRepository {

    private final OrderJpaRepository repository;
    private final OrderDataAccessMapper mapper;

    @Override
    public Order save(Order order) {
        return mapper.orderEntityToOrder(
                repository.save(
                        mapper.orderToOrderEntity(order)));
    }

    @Override
    public Optional<Order> findByTrackingId(TrackingId id) {
        return repository.findByTrackingId(id.getValue())
                .map(mapper::orderEntityToOrder);
    }

    @Override
    public Optional<Order> findById(OrderId id) {
        return repository.findById(id.getValue()).map(mapper::orderEntityToOrder);
    }
}
