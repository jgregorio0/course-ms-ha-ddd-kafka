package dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.repository;

import dev.jgregorio.course.common.domain.valueobject.OrderApprovalStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.entity.OrderOutboxEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ApprovalOutboxJpaRepository extends JpaRepository<OrderOutboxEntity, UUID> {

    Optional<OrderOutboxEntity> findByTypeAndSagaIdAndOutboxStatus(
            String type,
            UUID sagaId,
            OutboxStatus outboxStatus);

    Optional<List<OrderOutboxEntity>> findAllByTypeAndOutboxStatus(String type, OutboxStatus outboxStatus);


    void deleteByTypeAndOutboxStatus(String type, OutboxStatus outboxStatus);

}
