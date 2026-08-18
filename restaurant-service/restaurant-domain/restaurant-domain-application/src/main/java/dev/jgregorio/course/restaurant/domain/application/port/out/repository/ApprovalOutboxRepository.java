package dev.jgregorio.course.restaurant.domain.application.port.out.repository;

import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderOutboxMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApprovalOutboxRepository {

    OrderOutboxMessage save(OrderOutboxMessage orderApproval);

    Optional<OrderOutboxMessage> findByTypeAndSagaIdAndOutboxStatus(
            String type,
            UUID sagaId,
            OutboxStatus outboxStatus);

    Optional<List<OrderOutboxMessage>> findAllByTypeAndOutboxStatus(String type, OutboxStatus outboxStatus);


    void deleteByTypeAndOutboxStatus(String type, OutboxStatus outboxStatus);


}
