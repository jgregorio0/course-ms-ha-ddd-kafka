package dev.jgregorio.course.payment.application.ports.out.repository;

import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.application.outbox.model.OrderOutboxMessage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrderOutboxRepository {

    OrderOutboxMessage save(OrderOutboxMessage message);

    Optional<List<OrderOutboxMessage>> findAllByTypeAndOutboxStatus(
            String type,
            OutboxStatus outboxStatus
    );

    Optional<OrderOutboxMessage> findByTypeAndSagaIdAndPaymentStatusAndOutboxStatus(
            String type,
            UUID sagaId,
            PaymentStatus paymentStatus,
            OutboxStatus outboxStatus
    );

    void deleteByTypeAndOutboxStatus(
            String type,
            OutboxStatus outboxStatus
    );
}
