package dev.jgregorio.course.order.service.domain.application.ports.out.repository;

import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.saga.SagaStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApprovalOutboxRepository {

    OrderApprovalOutboxMessage save(OrderApprovalOutboxMessage message);

    Optional<List<OrderApprovalOutboxMessage>> findAllByTypeAndOutboxStatusAndSagaStatus(String type, OutboxStatus outboxStatus, SagaStatus... sagaStatus);

    Optional<OrderApprovalOutboxMessage> findByTypeAndSagaIdAndSagaStatus(String type, UUID sagaId, SagaStatus... sagaStatus);

    void deleteByTypeAndOutboxStatusAndSagaStatus(String type, OutboxStatus outboxStatus, SagaStatus... sagaStatus);
}
