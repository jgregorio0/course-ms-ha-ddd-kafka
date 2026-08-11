package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderCommand;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderResponse;
import dev.jgregorio.course.order.service.domain.application.mapper.OrderDataMapper;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCreatedPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@AllArgsConstructor
public class OrderCreateCommandHandler {

    private final OrderCreateHelper orderCreateHelper;
    private final OrderDataMapper orderDataMapper;
    private final OrderCreatedPaymentRequestMessagePublisher orderCreatedPaymentRequestMessagePublisher;


    public CreateOrderResponse create(CreateOrderCommand command) {
        OrderCreatedEvent event = orderCreateHelper.persistOrder(command);
        log.info("Order with id [{}] persisted", event.getOrder().getId().getValue());
        orderCreatedPaymentRequestMessagePublisher.publish(event);
        return orderDataMapper.orderToCreateOrderResponse(event.getOrder(), "Order created successfully");
    }
}
