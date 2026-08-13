package dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment;

import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentOutboxMessage;
import dev.jgregorio.course.outbox.OutboxStatus;

import java.util.function.BiConsumer;

public interface PaymentRequestMessagePublisher {

    void publish(OrderPaymentOutboxMessage message, BiConsumer<OrderPaymentOutboxMessage, OutboxStatus> callback);
}
