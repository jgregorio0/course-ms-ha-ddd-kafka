package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.dto.message.RestaurantApprovalResponse;
import dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.restaurant.approval.RestaurantApprovalResponseMessageListener;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static dev.jgregorio.course.order.service.domain.core.domain.entity.Order.FAILURE_MESSAGE_DELIMITER;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class RestaurantApprovalResponseMessageListenerImpl implements RestaurantApprovalResponseMessageListener {

    private final OrderApprovalSaga orderApprovalSaga;

    @Override
    public void approved(RestaurantApprovalResponse response) {
        orderApprovalSaga.process(response);
        log.info("Order [{}] approved", response.getOrderId());
    }

    @Override
    public void rejected(RestaurantApprovalResponse response) {
        OrderCancelledEvent event = orderApprovalSaga.rollback(response);
        log.info("Order [{}] rejected with failures [{}]",
                response.getOrderId(),
                String.join(FAILURE_MESSAGE_DELIMITER, response.getFailures()));
        event.fire();
    }
}
