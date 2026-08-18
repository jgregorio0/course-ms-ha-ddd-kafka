package dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.mapper;

import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderOutboxMessage;
import dev.jgregorio.course.restaurant.infrastructure.data.access.outbox.entity.OrderOutboxEntity;
import org.springframework.stereotype.Component;

@Component
public class ApprovalOutboxDataAccessMapper {

    public OrderOutboxEntity approvalOutboxMessageToApprovalOutboxEntity(OrderOutboxMessage model) {
        return OrderOutboxEntity.builder()
                .id(model.getId())
                .sagaId(model.getSagaId())
                .createdAt(model.getCreatedAt())
                .type(model.getType())
                .payload(model.getPayload())
                .approvalStatus(model.getApprovalStatus())
                .outboxStatus(model.getOutboxStatus())
                .version(model.getVersion())
                .build();
    }

    public OrderOutboxMessage orderOutboxEntityToApprovalOutboxMessage(OrderOutboxEntity entity) {
        return OrderOutboxMessage.builder()
                .id(entity.getId())
                .sagaId(entity.getSagaId())
                .createdAt(entity.getCreatedAt())
                .type(entity.getType())
                .payload(entity.getPayload())
                .approvalStatus(entity.getApprovalStatus())
                .outboxStatus(entity.getOutboxStatus())
                .version(entity.getVersion())
                .build();
    }
}
