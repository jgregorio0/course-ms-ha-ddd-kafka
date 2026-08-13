package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderCommand;
import dev.jgregorio.course.order.service.domain.application.dto.create.CreateOrderResponse;
import dev.jgregorio.course.order.service.domain.application.mapper.OrderDataMapper;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.order.service.domain.application.outbox.scheduler.payment.PaymentOutboxHelper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Component
@AllArgsConstructor
public class OrderCreateCommandHandler {

    private final OrderCreateHelper orderCreateHelper;
    private final OrderDataMapper orderDataMapper;
    private final PaymentOutboxHelper outboxHelper;
    private final OrderSagaHelper sagaHelper;

    @Transactional
    public CreateOrderResponse create(CreateOrderCommand command) {
        OrderCreatedEvent event = orderCreateHelper.persistOrder(command);
        log.info("Order with id [{}] persisted", event.getOrder().getId().getValue());
        CreateOrderResponse response = orderDataMapper.orderToCreateOrderResponse(event.getOrder(), "Order created successfully");
        outboxHelper.save(
                orderDataMapper.orderCreatedEventToOrderPaymentEventPayload(event),
                event.getOrder().getStatus(),
                sagaHelper.orderStatusToSagaStatus(event.getOrder().getStatus()),
                OutboxStatus.STARTED,
                UUID.randomUUID());
        log.info("Returning CreateOrderResponse for order [{}]", event.getOrder().getId().getValue().toString());
        return response;
    }
}
