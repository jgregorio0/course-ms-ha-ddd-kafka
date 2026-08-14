package dev.jgregorio.course.restaurant.domain.application.port.out.message;

import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.OrderOutboxMessage;

import java.util.function.BiConsumer;

public interface RestaurantApprovalResponseMessagePublisher {
    void publish(OrderOutboxMessage message, BiConsumer<OrderOutboxMessage, OutboxStatus> callback);
}
