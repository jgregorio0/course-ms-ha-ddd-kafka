package dev.jgregorio.course.payment.application.ports.out.message.publisher;

import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.application.outbox.model.OrderOutboxMessage;

import java.util.function.BiConsumer;

public interface PaymentResponseMessagePublisher {
    void publish(OrderOutboxMessage message, BiConsumer<OrderOutboxMessage, OutboxStatus> callback);
}
