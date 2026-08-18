package dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.adapter;


import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderOutboxMessage;
import dev.jgregorio.course.restaurant.domain.application.port.out.repository.ApprovalOutboxRepository;
import dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.entity.OrderOutboxEntity;
import dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.exception.OrderOutboxNotFoundException;
import dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.mapper.ApprovalOutboxDataAccessMapper;
import dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.repository.ApprovalOutboxJpaRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@AllArgsConstructor
public class ApprovalOutboxRepositoryImpl implements ApprovalOutboxRepository {

    private final ApprovalOutboxJpaRepository repository;
    private final ApprovalOutboxDataAccessMapper mapper;

    @Override
    public OrderOutboxMessage save(OrderOutboxMessage orderApproval) {
        return mapper.orderOutboxEntityToApprovalOutboxMessage(
                repository.save(
                        mapper.approvalOutboxMessageToApprovalOutboxEntity(orderApproval)));
    }

    @Override
    public Optional<OrderOutboxMessage> findByTypeAndSagaIdAndOutboxStatus(
            String type,
            UUID sagaId,
            OutboxStatus outboxStatus) {
        return repository.findByTypeAndSagaIdAndOutboxStatus(type,
                        sagaId,
                        outboxStatus)
                .map(mapper::orderOutboxEntityToApprovalOutboxMessage);
    }

    @Override
    public Optional<List<OrderOutboxMessage>> findAllByTypeAndOutboxStatus(String type, OutboxStatus outboxStatus) {
        List<OrderOutboxEntity> entities = repository.findAllByTypeAndOutboxStatus(type, outboxStatus)
                .orElseThrow(() -> {
                    String errorMessage = String.format("Approval outbox cannot be found for saga tye [%s] and outbox status [%s]",
                            type,
                            outboxStatus.name());
                    return new OrderOutboxNotFoundException(errorMessage);
                });
        return Optional.of(entities.stream()
                .map(mapper::orderOutboxEntityToApprovalOutboxMessage)
                .toList());
    }

    @Override
    public void deleteByTypeAndOutboxStatus(String type, OutboxStatus outboxStatus) {
        repository.deleteByTypeAndOutboxStatus(type, outboxStatus);
    }
}
