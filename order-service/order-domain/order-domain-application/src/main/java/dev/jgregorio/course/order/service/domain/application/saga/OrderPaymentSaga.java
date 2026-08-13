package dev.jgregorio.course.order.service.domain.application.saga;

import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.order.service.domain.application.OrderSagaHelper;
import dev.jgregorio.course.order.service.domain.application.dto.message.PaymentResponse;
import dev.jgregorio.course.order.service.domain.application.mapper.OrderDataMapper;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.order.service.domain.core.domain.OrderDomainService;
import dev.jgregorio.course.order.service.domain.core.domain.entity.Order;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;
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
public class OrderPaymentSaga implements SagaStep<PaymentResponse> {

    private final OrderDomainService service;
    private final OrderSagaHelper sagaHelper;
    private final PaymentOutboxHelper paymentOutboxHelper;
    private final ApprovalOutboxHelper approvalOutboxHelper;
    private final OrderSagaHelper orderSagaHelper;
    private final OrderDataMapper orderDataMapper;


    @Override
    @Transactional
    public void process(PaymentResponse response) {
        // NOTE Multiple messages with identical saga IDs may be added to the Kafka topic.
        // To prevent duplicate updates, optimistic locking is implemented via the PaymentOutboxEntity version.
        Optional<OrderPaymentOutboxMessage> messageOpt = paymentOutboxHelper.getMessage(
                UUID.fromString(response.getSagaId()),
                SagaStatus.STARTED);
        if (messageOpt.isEmpty()) {
            log.info("OrderPaymentOutboxMessage with saga id [{}] is already processed", response.getSagaId());
            return;
        }
        OrderPaymentOutboxMessage message = messageOpt.get();
        OrderPaidEvent event = completePayment(response);
        SagaStatus sagaStatus = orderSagaHelper.orderStatusToSagaStatus(event.getOrder().getStatus());
        paymentOutboxHelper.save(updatePaymentOutboxMessage(message, event.getOrder().getStatus(), sagaStatus));
        approvalOutboxHelper.save(
                orderDataMapper.orderPaidToOrderApprovalEventPayload(event),
                event.getOrder().getStatus(),
                sagaStatus,
                OutboxStatus.STARTED,
                UUID.fromString(response.getSagaId()));
    }

    private OrderPaidEvent completePayment(PaymentResponse response) {
        log.info("Completing payment for order [{}]", response.getOrderId());
        Order order = sagaHelper.findOrder(response.getOrderId());
        OrderPaidEvent event = service.pay(order);
        sagaHelper.saveOrder(order);
        log.info("Order [{}] is paid", order.getId().getValue().toString());
        return event;
    }

    private OrderPaymentOutboxMessage updatePaymentOutboxMessage(OrderPaymentOutboxMessage message, OrderStatus orderStatus, SagaStatus sagaStatus) {
        message.setProcessedAt(ZonedDateTime.now(UTC_ZONE));
        message.setOrderStatus(orderStatus);
        message.setSagaStatus(sagaStatus);
        message.setOutboxStatus(OutboxStatus.COMPLETED);
        return message;
    }

    @Override
    @Transactional
    public void rollback(PaymentResponse response) {
        // NOTE Multiple messages with identical saga IDs may be added to the Kafka topic.
        // To prevent duplicate updates, optimistic locking is implemented via the PaymentOutboxEntity version.
        Optional<OrderPaymentOutboxMessage> messageOpt = paymentOutboxHelper.getMessage(
                UUID.fromString(response.getSagaId()),
                getCurrentSagaStatus(response.getStatus()));
        if (messageOpt.isEmpty()) {
            log.info("OrderPaymentOutboxMessage with saga id [{}] is already roll backed", response.getSagaId());
            return;
        }
        OrderPaymentOutboxMessage message = messageOpt.get();
        Order order = cancelOrder(response);
        SagaStatus sagaStatus = orderSagaHelper.orderStatusToSagaStatus(order.getStatus());
        paymentOutboxHelper.save(updatePaymentOutboxMessage(message, order.getStatus(), sagaStatus));
        if (PaymentStatus.CANCELLED == response.getStatus()) {
            approvalOutboxHelper.save(updateApprovalOutboxMessage(response.getSagaId(), order.getStatus(), sagaStatus));
        }
    }

    private OrderApprovalOutboxMessage updateApprovalOutboxMessage(String sagaId, OrderStatus orderStatus, SagaStatus sagaStatus) {
        Optional<OrderApprovalOutboxMessage> messageOpt = approvalOutboxHelper.getMessage(UUID.fromString(sagaId), SagaStatus.COMPENSATING);
        if (messageOpt.isEmpty()) {
            String errorMessage = String.format("OrderApprovalOutboxMessage with saga id [%s] and saga status [%s] not found", sagaId, SagaStatus.COMPENSATING);
            throw new OrderDomainException(errorMessage);
        }
        OrderApprovalOutboxMessage message = messageOpt.get();
        message.setProcessedAt(ZonedDateTime.now(UTC_ZONE));
        message.setOrderStatus(orderStatus);
        message.setSagaStatus(sagaStatus);
        return message;
    }

    private Order cancelOrder(PaymentResponse response) {
        log.info("Cancelling payment for order [{}]", response.getOrderId());
        Order order = sagaHelper.findOrder(response.getOrderId());
        service.cancel(order, response.getFailures());
        sagaHelper.saveOrder(order);
        return order;
    }

    private SagaStatus[] getCurrentSagaStatus(PaymentStatus paymentStatus) {
        return switch (paymentStatus) {
            case COMPLETED -> new SagaStatus[]{SagaStatus.STARTED};
            case CANCELLED -> new SagaStatus[]{SagaStatus.PROCESSING};
            case FAILED -> new SagaStatus[]{SagaStatus.STARTED, SagaStatus.PROCESSING};
        };
    }
}
