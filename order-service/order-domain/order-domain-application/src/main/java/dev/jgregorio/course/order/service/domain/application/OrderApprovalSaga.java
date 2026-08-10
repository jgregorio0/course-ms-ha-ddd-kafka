package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.common.domain.event.EmptyEvent;
import dev.jgregorio.course.order.service.domain.application.dto.message.RestaurantApprovalResponse;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCancelledPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainService;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;
import dev.jgregorio.course.saga.SagaStep;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@AllArgsConstructor
public class OrderApprovalSaga implements SagaStep<RestaurantApprovalResponse, EmptyEvent, OrderCancelledEvent> {

    private final OrderDomainService service;
    private final OrderSagaHelper sagaHelper;
    private final OrderCancelledPaymentRequestMessagePublisher publisher;

    @Override
    @Transactional
    public EmptyEvent process(RestaurantApprovalResponse data) {
        log.info("Approving order [{}]", data.getOrderId());
        Order order = sagaHelper.findOrder(data.getOrderId());
        service.approve(order);
        sagaHelper.saveOrder(order);
        log.info("Order [{}] is approved", order.getId().getValue().toString());
        return EmptyEvent.INSTANCE;
    }

    @Override
    @Transactional
    public OrderCancelledEvent rollback(RestaurantApprovalResponse data) {
        log.info("Cancelling order [{}]", data.getOrderId());
        Order order = sagaHelper.findOrder(data.getOrderId());
        OrderCancelledEvent event = service.cancelPayment(order, data.getFailures(), publisher);
        sagaHelper.saveOrder(order);
        log.info("Order [{}] is cancelled", order.getId().getValue().toString());
        return event;

    }
}
