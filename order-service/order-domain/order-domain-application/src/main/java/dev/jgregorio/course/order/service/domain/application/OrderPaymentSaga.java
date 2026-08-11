package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.common.domain.event.EmptyEvent;
import dev.jgregorio.course.order.service.domain.application.dto.message.PaymentResponse;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval.OrderPaidRestaurantRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainService;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;
import dev.jgregorio.course.saga.SagaStep;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@AllArgsConstructor
public class OrderPaymentSaga implements SagaStep<PaymentResponse, OrderPaidEvent, EmptyEvent> {

    private final OrderDomainService service;
    private final OrderSagaHelper sagaHelper;
    private final OrderPaidRestaurantRequestMessagePublisher publisher;

    @Override
    @Transactional
    public OrderPaidEvent process(PaymentResponse data) {
        log.info("Completing payment for order [{}]", data.getOrderId());
        Order order = sagaHelper.findOrder(data.getOrderId());
        OrderPaidEvent event = service.pay(order, publisher);
        sagaHelper.saveOrder(order);
        log.info("Order [{}] is paid", order.getId().getValue().toString());
        return event;
    }

    @Override
    @Transactional
    public EmptyEvent rollback(PaymentResponse data) {
        log.info("Cancelling payment for order [{}]", data.getOrderId());
        Order order = sagaHelper.findOrder(data.getOrderId());
        service.cancel(order, data.getFailures());
        sagaHelper.saveOrder(order);
        return EmptyEvent.INSTANCE;
    }
}
