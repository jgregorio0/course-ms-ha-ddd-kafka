package dev.jgregorio.course.order.service.domain.application.outbox.scheduler.approval;

import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.outbox.OutboxScheduler;
import dev.jgregorio.course.outbox.OutboxStatus;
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
public class ApprovalOutboxCleanerScheduler implements OutboxScheduler {

    private final ApprovalOutboxHelper helper;

    @Override
    @Transactional
    @Scheduled(cron = "@midnight")
    public void processOutboxMessage() {
        Optional<List<OrderApprovalOutboxMessage>> messages = helper.getMessages(
                OutboxStatus.COMPLETED,
                SagaStatus.SUCCEEDED,
                SagaStatus.FAILED,
                SagaStatus.COMPENSATED);
        messages.ifPresent(messageList -> {
            if (messageList.isEmpty()) {
                return;
            }
            log.info("Cleaning up {} OrderPaymentOutboxMessage with payloads [{}]",
                    messageList.size(),
                    joinPayloads(messageList));
            helper.deleteMessages(OutboxStatus.COMPLETED,
                    SagaStatus.SUCCEEDED,
                    SagaStatus.FAILED,
                    SagaStatus.COMPENSATED);
            log.info("Cleaned up {} OrderPaymentOutboxMessage", messageList.size());
        });
    }

    private static String joinPayloads(List<OrderApprovalOutboxMessage> messageList) {
        return messageList.stream()
                .map(OrderApprovalOutboxMessage::getPayload)
                .collect(Collectors.joining("\n"));
    }
}
