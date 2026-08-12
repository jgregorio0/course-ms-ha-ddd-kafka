package dev.jgregorio.course.order.data.access.outbox.restaurantapproval.entity;


import dev.jgregorio.course.common.domain.valueobject.OrderStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.saga.SagaStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.ZonedDateTime;
import java.util.UUID;

@Table(name = "restaurant_approval_outbox")
@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ApprovalOutboxEntity {

    @Id
    @EqualsAndHashCode.Include
    private UUID id;
    private UUID sagaId;
    private ZonedDateTime createdAt;
    private ZonedDateTime processedAt;
    private String type;
    private String payload;
    @Enumerated(EnumType.STRING)
    private SagaStatus sagaStatus;
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;
    @Enumerated(EnumType.STRING)
    private OutboxStatus outboxStatus;
    @Version
    private int version;

}

