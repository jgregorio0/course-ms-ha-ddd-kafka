package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCreatedPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@AllArgsConstructor
public class OrderCreatedEventApplicationListener {
    private final OrderCreatedPaymentRequestMessagePublisher orderCreatedPaymentRequestMessagePublisher;

    @TransactionalEventListener
    public void onApplicationEvent(OrderCreatedEvent event) {

    }
}
