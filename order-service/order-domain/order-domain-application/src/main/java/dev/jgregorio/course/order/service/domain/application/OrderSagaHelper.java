package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.common.domain.valueobject.OrderId;
import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.OrderRepository;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderNotFoundException;
import dev.jgregorio.course.saga.SagaStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@AllArgsConstructor
public class OrderSagaHelper {

    private final OrderRepository repository;

    public Order findOrder(String orderId) {
        Optional<Order> found = repository.findById(new OrderId(UUID.fromString(orderId)));
        if (found.isEmpty()) {
            String message = String.format("Order [%s] not found", orderId);
            log.error(message);
            throw new OrderNotFoundException(message);
        }
        return found.get();
    }

    public void saveOrder(Order order) {
        repository.save(order);
    }

    public SagaStatus orderStatusToSagaStatus(OrderStatus orderStatus) {
        switch (orderStatus) {
            case PAID:
                return SagaStatus.PROCESSING;
            case APPROVED:
                return SagaStatus.SUCCEEDED;
            case CANCELLING:
                return SagaStatus.COMPENSATING;
            case CANCELLED:
                return SagaStatus.COMPENSATED;
            default:
                return SagaStatus.STARTED;
        }
    }

}
