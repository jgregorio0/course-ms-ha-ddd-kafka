package dev.jgregorio.course.restaurant.domain.application.outbox.schedule;

import dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderEventPayload;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderOutboxMessage;
import dev.jgregorio.course.restaurant.domain.application.port.out.repository.ApprovalOutboxRepository;
import dev.jgregorio.course.restaurant.domain.core.exception.RestaurantDomainException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static dev.jgregorio.course.common.domain.DomainConstants.UTC_ZONE;
import static dev.jgregorio.course.saga.order.SagaConstants.ORDER_SAGA_NAME;

@Slf4j
@Component
@AllArgsConstructor
public class OrderOutboxHelper {

    private final ApprovalOutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public Optional<List<OrderOutboxMessage>> getMessages(OutboxStatus outboxStatus) {
        return repository.findAllByTypeAndOutboxStatus(ORDER_SAGA_NAME, outboxStatus);
    }

    @Transactional(readOnly = true)
    public Optional<OrderOutboxMessage> getCompletedMessage(UUID sagaId) {
        return repository.findByTypeAndSagaIdAndOutboxStatus(
                ORDER_SAGA_NAME,
                sagaId,
                OutboxStatus.COMPLETED);
    }

    @Transactional
    public void save(OrderOutboxMessage message) {
        OrderOutboxMessage saved = repository.save(message);
        if (saved == null) {
            String errorMessage = String.format("Could not save ApprovalOutboxMessage with id [%s]", message.getId().toString());
            log.error(errorMessage);
            throw new RestaurantDomainException(errorMessage);
        }
        log.info("ApprovalOutboxMessage saved with id [{}]", message.getId());
    }

    @Transactional
    public void deleteMessages(OutboxStatus outboxStatus) {
        repository.deleteByTypeAndOutboxStatus(ORDER_SAGA_NAME, outboxStatus);
    }

    @Transactional
    public void save(OrderEventPayload payload,
                     OrderApprovalStatus orderApprovalStatus,
                     OutboxStatus outboxStatus,
                     UUID sagaId) {
        save(OrderOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(payload.getCreatedAt())
                .type(ORDER_SAGA_NAME)
                .payload(orderEventPayloadToString(payload))
                .approvalStatus(orderApprovalStatus)
                .outboxStatus(outboxStatus)
                .build());
    }

    private String orderEventPayloadToString(OrderEventPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            String message = String.format("Could not map ApprovalEventPayload to String for order [%s]", payload.getOrderId());
            log.error(message, e);
            throw new RestaurantDomainException(message, e);
        }
    }

    @Transactional
    public void updateOutboxStatus(OrderOutboxMessage message, OutboxStatus outboxStatus) {
        message.setOutboxStatus(outboxStatus);
        message.setProcessedAt(ZonedDateTime.now(UTC_ZONE));
        save(message);
        log.info("OrderOutboxMessage [{}] is updated with status [{}]", message.getId(), outboxStatus);
    }
}
