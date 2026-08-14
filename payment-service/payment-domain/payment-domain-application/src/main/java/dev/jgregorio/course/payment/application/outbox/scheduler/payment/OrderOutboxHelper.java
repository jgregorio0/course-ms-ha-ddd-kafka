package dev.jgregorio.course.payment.application.outbox.scheduler.payment;

import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.application.outbox.model.OrderEventPayload;
import dev.jgregorio.course.payment.application.outbox.model.OrderOutboxMessage;
import dev.jgregorio.course.payment.application.ports.out.repository.OrderOutboxRepository;
import dev.jgregorio.course.payment.exception.PaymentDomainException;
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
public class OrderOutboxHelper {

    private final OrderOutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public Optional<List<OrderOutboxMessage>> getMessages(OutboxStatus outboxStatus) {
        return repository.findAllByTypeAndOutboxStatus(ORDER_SAGA_NAME, outboxStatus);
    }

    @Transactional(readOnly = true)
    public Optional<OrderOutboxMessage> getCompletedMessage(UUID sagaId, PaymentStatus paymentStatus) {
        return repository.findByTypeAndSagaIdAndPaymentStatusAndOutboxStatus(
                ORDER_SAGA_NAME,
                sagaId,
                paymentStatus,
                OutboxStatus.COMPLETED);
    }

    @Transactional
    public void save(OrderOutboxMessage message) {
        OrderOutboxMessage saved = repository.save(message);
        if (saved == null) {
            String errorMessage = String.format("Could not save OrderOutboxMessage with id [%s]", message.getId().toString());
            log.error(errorMessage);
            throw new PaymentDomainException(errorMessage);
        }
        log.info("OrderOutboxMessage saved with id [{}]", message.getId());
    }

    @Transactional
    public void deleteMessages(OutboxStatus outboxStatus) {
        repository.deleteByTypeAndOutboxStatus(ORDER_SAGA_NAME, outboxStatus);
    }

    @Transactional
    public void save(OrderEventPayload payload,
                     PaymentStatus paymentStatus,
                     OutboxStatus outboxStatus,
                     UUID sagaId) {
        save(OrderOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(payload.getCreatedAt())
                .type(ORDER_SAGA_NAME)
                .payload(orderEventPayloadToString(payload))
                .paymentStatus(paymentStatus)
                .outboxStatus(outboxStatus)
                .build());
    }

    private String orderEventPayloadToString(OrderEventPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            String message = String.format("Could not map OrderEventPayload to String for order [%s]", payload.getOrderId());
            log.error(message, e);
            throw new PaymentDomainException(message, e);
        }
    }

    @Transactional
    public void updateOutboxStatus(OrderOutboxMessage message, OutboxStatus outboxStatus) {
        message.setOutboxStatus(outboxStatus);
        save(message);
        log.info("OrderOutboxMessage [{}] is updated with status [{}]", message.getId(), outboxStatus);
    }
}
