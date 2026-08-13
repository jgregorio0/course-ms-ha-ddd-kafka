package dev.jgregorio.course.order.service.domain.application.outbox.scheduler.approval;

import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalEventPayload;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.ports.out.repository.ApprovalOutboxRepository;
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
public class ApprovalOutboxHelper {

    private final ApprovalOutboxRepository repository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public Optional<List<OrderApprovalOutboxMessage>> getMessages(OutboxStatus outboxStatus, SagaStatus... sagaStatus) {
        return repository.findAllByTypeAndOutboxStatusAndSagaStatus(ORDER_SAGA_NAME, outboxStatus, sagaStatus);
    }

    @Transactional(readOnly = true)
    public Optional<OrderApprovalOutboxMessage> getMessage(UUID sagaId, SagaStatus... sagaStatus) {
        return repository.findByTypeAndSagaIdAndSagaStatus(ORDER_SAGA_NAME, sagaId, sagaStatus);
    }

    @Transactional
    public void save(OrderApprovalOutboxMessage message) {
        OrderApprovalOutboxMessage saved = repository.save(message);
        if (saved == null) {
            String errorMessage = String.format("Could not save OrderApprovalOutboxMessage with id [%s]", message.getId().toString());
            log.error(errorMessage);
            throw new OrderDomainException(errorMessage);
        }
        log.info("OrderApprovalOutboxMessage saved with id [{}]", message.getId());
    }

    @Transactional
    public void deleteMessages(OutboxStatus outboxStatus, SagaStatus... sagaStatus) {
        repository.deleteByTypeAndOutboxStatusAndSagaStatus(ORDER_SAGA_NAME, outboxStatus, sagaStatus);
    }

    @Transactional
    public void save(OrderApprovalEventPayload payload, OrderStatus orderStatus, SagaStatus sagaStatus, OutboxStatus outboxStatus, UUID sagaId) {
        save(OrderApprovalOutboxMessage.builder()
                .id(UUID.randomUUID())
                .sagaId(sagaId)
                .createdAt(payload.getCreatedAt())
                .type(ORDER_SAGA_NAME)
                .payload(mapOrderApprovalEventPayloadToString(payload))
                .orderStatus(orderStatus)
                .sagaStatus(sagaStatus)
                .outboxStatus(outboxStatus)
                .build());
    }

    private String mapOrderApprovalEventPayloadToString(OrderApprovalEventPayload payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            String message = String.format("Could not map OrderApprovalEventPayload for order [%s]", payload.getOrderId());
            log.error(message, e);
            throw new OrderDomainException(message, e);
        }
    }
}
