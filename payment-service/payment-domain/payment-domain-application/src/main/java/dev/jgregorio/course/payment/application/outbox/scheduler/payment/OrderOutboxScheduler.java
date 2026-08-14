package dev.jgregorio.course.payment.application.outbox.scheduler.payment;

import dev.jgregorio.course.outbox.OutboxScheduler;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.application.outbox.model.OrderOutboxMessage;
import dev.jgregorio.course.payment.application.ports.out.message.publisher.PaymentResponseMessagePublisher;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Component
@AllArgsConstructor
public class OrderOutboxScheduler implements OutboxScheduler {

    private final OrderOutboxHelper helper;
    private final PaymentResponseMessagePublisher publisher;

    @Override
    @Transactional
    @Scheduled(fixedRateString = "${payment-service.outbox-scheduler-fixed-rate}",
            initialDelayString = "${payment-service.outbox-scheduler-initial-delay}")
    public void processOutboxMessage() {
        Optional<List<OrderOutboxMessage>> messages = helper.getMessages(OutboxStatus.STARTED);
        messages.ifPresent(messageList -> {
            if (messageList.isEmpty()) {
                return;
            }
            log.info("Sending {} OrderOutboxMessage with ids [{}] to message bus",
                    messageList.size(),
                    getMessageIds(messageList));
            messageList.forEach(message -> {
                publisher.publish(message, helper::updateOutboxStatus);
            });
            log.info("{} OrderOutboxMessage with ids [{}] sent to message bus",
                    messageList.size(),
                    getMessageIds(messageList));
        });
    }

    private static String getMessageIds(List<OrderOutboxMessage> messagesList) {
        return messagesList.stream()
                .map(m -> m.getId().toString())
                .collect(Collectors.joining(","));
    }


}
