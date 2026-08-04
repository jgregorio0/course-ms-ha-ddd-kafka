package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderQuery;
import dev.jgregorio.course.order.service.domain.application.dto.track.TrackOrderResponse;
import dev.jgregorio.course.order.service.domain.application.mapper.OrderDataMapper;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.OrderRepository;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderNotFoundException;
import dev.jgregorio.course.order.service.domain.core.domain.valueobject.TrackingId;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Slf4j
@Component
@AllArgsConstructor
public class OrderTrackCommandHandler {

    private final OrderDataMapper orderDataMapper;
    private final OrderRepository orderRepository;


    @Transactional(readOnly = true)
    public TrackOrderResponse track(TrackOrderQuery query) {
        Optional<Order> order = orderRepository.findByTrackingId(new TrackingId(query.getOrderTrackingId()));
        if (order.isEmpty()) {
            log.warn("Order with id [{}] not found", query.getOrderTrackingId());
            throw new OrderNotFoundException(String.format("Order with id [%s] not found", query.getOrderTrackingId()));
        }
        return orderDataMapper.orderToTrackOrderResponse(order.get());
    }
}
