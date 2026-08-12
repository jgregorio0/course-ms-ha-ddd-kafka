package dev.jgregorio.course.outbox.scheduler.approval;

import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.PaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval.ApprovalRequestMessagePublisher;
import dev.jgregorio.course.outbox.OutboxScheduler;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.outbox.scheduler.payment.PaymentOutboxHelper;
import dev.jgregorio.course.saga.SagaStatus;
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
public class ApprovalOutboxScheduler implements OutboxScheduler {

    private final ApprovalOutboxHelper helper;
    private final ApprovalRequestMessagePublisher publisher;

    @Override
    @Transactional
    @Scheduled(fixedRateString = "${order-service.outbox-scheduler-fixed-rate}",
            initialDelayString = "${order-service.outbox-scheduler-initial-delay}")
    public void processOutboxMessage() {
        Optional<List<OrderApprovalOutboxMessage>> messages = helper.getMessages(
                OutboxStatus.STARTED,
                SagaStatus.PROCESSING);
        messages.ifPresent(messageList -> {
            if (messageList.isEmpty()) {
                return;
            }
            log.info("Sending {} OrderApprovalOutboxMessage with ids [{}] to message bus",
                    messageList.size(),
                    getMessageIds(messageList));
            messageList.forEach(message -> {
                publisher.publish(message, this::updateOutboxStatus);
            });
            log.info("{} OrderApprovalOutboxMessage with ids [{}] sent to message bus",
                    messageList.size(),
                    getMessageIds(messageList));
        });
    }

    private static String getMessageIds(List<OrderApprovalOutboxMessage> messageList) {
        return messageList.stream()
                .map(m -> m.getId().toString())
                .collect(Collectors.joining(","));
    }

    private void updateOutboxStatus(OrderApprovalOutboxMessage message, OutboxStatus outboxStatus) {
        message.setOutboxStatus(outboxStatus);
        helper.save(message);
        log.info("OrderApprovalOutboxMessage [{}] is updated with status [{}]", message.getId(), outboxStatus);
    }


}
