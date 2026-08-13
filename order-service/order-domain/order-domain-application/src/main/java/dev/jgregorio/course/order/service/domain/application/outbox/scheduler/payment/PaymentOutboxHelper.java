package dev.jgregorio.course.order.service.domain.application.outbox.scheduler.payment;

import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentEventPayload;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.PaymentOutboxRepository;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderDomainException;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.saga.SagaStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static dev.jgregorio.course.saga.order.SagaConstants.ORDER_SAGA_NAME;

@Slf4j
@Component
@AllArgsConstructor
public class PaymentOutboxHelper {

    private final PaymentOutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public Optional<List<OrderPaymentOutboxMessage>> getMessages(OutboxStatus outboxStatus, SagaStatus... sagaStatus) {
        return repository.findAllByTypeAndOutboxStatusAndSagaStatus(ORDER_SAGA_NAME, outboxStatus, sagaStatus);
    }

    @Transactional(readOnly = true)
    public Optional<OrderPaymentOutboxMessage> getMessage(UUID sagaId, SagaStatus... sagaStatus) {
        return repository.findByTypeAndSagaIdAndSagaStatus(ORDER_SAGA_NAME, sagaId, sagaStatus);
    }

    @Transactional
    public void save(OrderPaymentOutboxMessage message) {
        OrderPaymentOutboxMessage saved = repository.save(message);
        if (saved == null) {
            String errorMessage = String.format("Could not save OrderPaymentOutboxMessage with id [%s]", message.getId().toString());
            log.error(errorMessage);
            throw new OrderDomainException(errorMessage);
        }
        log.info("OrderPaymentOutboxMessage saved with id [{}]", message.getId());
    }

    @Transactional
    public void deleteMessages(OutboxStatus outboxStatus, SagaStatus... sagaStatus) {
        repository.deleteByTypeAndOutboxStatusAndSagaStatus(ORDER_SAGA_NAME, outboxStatus, sagaStatus);
    }

    @Transactional
    public void save(OrderPaymentEventPayload event,
              OrderStatus orderStatus,
              SagaStatus sagaStatus,
              OutboxStatus outboxStatus,
              UUID sagaId) {
        save(OrderPaymentOutboxMessage.builder()
                .id(UUID.randomUUID())
                .type(ORDER_SAGA_NAME)
                .outboxStatus(outboxStatus)
                .sagaStatus(sagaStatus)
                .orderStatus(orderStatus)
                .sagaId(sagaId)
                .createdAt(event.getCreatedAt())
                .payload(orderPaymentEventPayloadToString(event))
                .build());
    }

    private String orderPaymentEventPayloadToString(OrderPaymentEventPayload event) {
        try {
            return objectMapper.writeValueAsString(event);
        } catch (Exception e) {
            String message = String.format("Could not map OrderPaymentEventPayload to String for order [%s]", event.getOrderId());
            log.error(message, e);
            throw new OrderDomainException(message, e);
        }
    }
}
