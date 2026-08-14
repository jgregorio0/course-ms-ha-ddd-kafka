package dev.jgregorio.course.order.service.domain.application.outbox.scheduler.payment;

import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.PaymentRequestMessagePublisher;
import dev.jgregorio.course.outbox.OutboxScheduler;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.saga.SagaStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static dev.jgregorio.course.common.domain.DomainConstants.UTC_ZONE;

@Slf4j
@Component
@AllArgsConstructor
public class PaymentOutboxScheduler implements OutboxScheduler {

    private final PaymentOutboxHelper helper;
    private final PaymentRequestMessagePublisher publisher;

    @Override
    @Transactional
    @Scheduled(fixedRateString = "${order-service.outbox-scheduler-fixed-rate}",
            initialDelayString = "${order-service.outbox-scheduler-initial-delay}")
    public void processOutboxMessage() {
        Optional<List<OrderPaymentOutboxMessage>> messages = helper.getMessages(OutboxStatus.STARTED, SagaStatus.STARTED, SagaStatus.COMPENSATING);
        messages.ifPresent(messageList -> {
            if (messageList.isEmpty()) {
                return;
            }
            log.info("Sending {} OrderPaymentOutboxMessage with ids [{}] to message bus",
                    messageList.size(),
                    getMessageIds(messageList));
            messageList.forEach(message -> {
                publisher.publish(message, this::updateOutboxStatus);
            });
            log.info("{} OrderPaymentOutboxMessage with ids [{}] sent to message bus",
                    messageList.size(),
                    getMessageIds(messageList));
        });
    }

    private static String getMessageIds(List<OrderPaymentOutboxMessage> messagesList) {
        return messagesList.stream()
                .map(m -> m.getId().toString())
                .collect(Collectors.joining(","));
    }

    private void updateOutboxStatus(OrderPaymentOutboxMessage message, OutboxStatus outboxStatus) {
        message.setOutboxStatus(outboxStatus);
        message.setProcessedAt(ZonedDateTime.now(UTC_ZONE));
        helper.save(message);
        log.info("OrderPaymentOutboxMessage [{}] is updated with status [{}]", message.getId(), outboxStatus);
    }


}
