package dev.jgregorio.course.order.service.domain.application.saga;

import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.order.service.domain.application.OrderSagaHelper;
import dev.jgregorio.course.order.service.domain.application.dto.message.RestaurantApprovalResponse;
import dev.jgregorio.course.order.service.domain.application.mapper.OrderDataMapper;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainService;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderDomainException;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.order.service.domain.application.outbox.scheduler.approval.ApprovalOutboxHelper;
import dev.jgregorio.course.order.service.domain.application.outbox.scheduler.payment.PaymentOutboxHelper;
import dev.jgregorio.course.saga.SagaStatus;
import dev.jgregorio.course.saga.SagaStep;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.Optional;
import java.util.UUID;

import static dev.jgregorio.course.common.domain.DomainConstants.UTC_ZONE;

@Slf4j
@Component
@AllArgsConstructor
public class OrderApprovalSaga implements SagaStep<RestaurantApprovalResponse> {

    private final OrderDomainService service;
    private final OrderSagaHelper sagaHelper;
    private final PaymentOutboxHelper paymentOutboxHelper;
    private final ApprovalOutboxHelper approvalOutboxHelper;
    private final OrderDataMapper orderDataMapper;


    @Override
    @Transactional
    public void process(RestaurantApprovalResponse response) {
        Optional<OrderApprovalOutboxMessage> messageOpt = approvalOutboxHelper.getMessage(UUID.fromString(response.getSagaId()), SagaStatus.PROCESSING);
        if (messageOpt.isEmpty()) {
            log.info("OrderApprovalOutboxMessage with saga id [{}] is already processed", response.getSagaId());
            return;
        }
        OrderApprovalOutboxMessage message = messageOpt.get();
        Order order = approveOrder(response);
        SagaStatus sagaStatus = sagaHelper.orderStatusToSagaStatus(order.getStatus());
        approvalOutboxHelper.save(updateApprovalOutboxMessage(message, order.getStatus(), sagaStatus));
        paymentOutboxHelper.save(updatePaymentOutboxMessage(response.getSagaId(), order.getStatus(), sagaStatus));
    }

    private OrderPaymentOutboxMessage updatePaymentOutboxMessage(String sagaId, OrderStatus orderStatus, SagaStatus sagaStatus) {
        Optional<OrderPaymentOutboxMessage> messageOpt = paymentOutboxHelper.getMessage(UUID.fromString(sagaId), SagaStatus.PROCESSING);
        if (messageOpt.isEmpty()) {
            String errorMessage = String.format("OrderPaymentOutboxMessage with saga id [%s] and saga status [%s] not found", sagaId, sagaStatus);
            throw new OrderDomainException(errorMessage);
        }
        OrderPaymentOutboxMessage message = messageOpt.get();
        message.setProcessedAt(ZonedDateTime.now(UTC_ZONE));
        message.setOrderStatus(orderStatus);
        message.setSagaStatus(sagaStatus);
        return message;
    }

    private static OrderApprovalOutboxMessage updateApprovalOutboxMessage(
            OrderApprovalOutboxMessage message,
            OrderStatus orderStatus,
            SagaStatus sagaStatus) {
        message.setProcessedAt(ZonedDateTime.now(UTC_ZONE));
        message.setOrderStatus(orderStatus);
        message.setSagaStatus(sagaStatus);
        return message;
    }

    private Order approveOrder(RestaurantApprovalResponse response) {
        log.info("Approving order [{}]", response.getOrderId());
        Order order = sagaHelper.findOrder(response.getOrderId());
        service.approve(order);
        sagaHelper.saveOrder(order);
        log.info("Order [{}] is approved", order.getId().getValue().toString());
        return order;
    }

    @Override
    @Transactional
    public void rollback(RestaurantApprovalResponse response) {
        Optional<OrderApprovalOutboxMessage> messageOpt = approvalOutboxHelper.getMessage(UUID.fromString(response.getSagaId()), SagaStatus.PROCESSING);
        if (messageOpt.isEmpty()) {
            log.info("OrderApprovalOutboxMessage with saga id [{}] is already roll backed", response.getSagaId());
            return;
        }
        OrderApprovalOutboxMessage message = messageOpt.get();
        OrderCancelledEvent event = cancelPayment(response);
        SagaStatus sagaStatus = sagaHelper.orderStatusToSagaStatus(event.getOrder().getStatus());
        approvalOutboxHelper.save(
                updateApprovalOutboxMessage(message, event.getOrder().getStatus(), sagaStatus));
        paymentOutboxHelper.save(
                orderDataMapper.orderCancelledEventToOrderPaymentEventPayload(event),
                event.getOrder().getStatus(),
                sagaStatus,
                OutboxStatus.STARTED,
                UUID.fromString(response.getSagaId()));
        log.info("Order [{}] is cancelling", response.getSagaId());
    }

    private OrderCancelledEvent cancelPayment(RestaurantApprovalResponse response) {
        log.info("Cancelling order [{}]", response.getOrderId());
        Order order = sagaHelper.findOrder(response.getOrderId());
        OrderCancelledEvent event = service.cancelPayment(order, response.getFailures());
        sagaHelper.saveOrder(order);
        log.info("Order [{}] is cancelled", order.getId().getValue().toString());
        return event;
    }
}
