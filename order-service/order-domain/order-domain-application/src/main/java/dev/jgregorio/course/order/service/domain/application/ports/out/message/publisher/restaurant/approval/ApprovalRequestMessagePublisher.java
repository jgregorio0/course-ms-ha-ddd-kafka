package dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval;

import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.outbox.OutboxStatus;

import java.util.function.BiConsumer;

public interface ApprovalRequestMessagePublisher {

    void publish(OrderApprovalOutboxMessage message, BiConsumer<OrderApprovalOutboxMessage, OutboxStatus> consumer);
}
