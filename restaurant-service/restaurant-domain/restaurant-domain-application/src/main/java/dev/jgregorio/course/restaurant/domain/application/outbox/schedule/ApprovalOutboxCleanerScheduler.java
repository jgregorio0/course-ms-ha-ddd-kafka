package dev.jgregorio.course.restaurant.domain.application.outbox.schedule;

import dev.jgregorio.course.outbox.OutboxScheduler;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.restaurant.OrderOutboxMessage;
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

    private final OrderOutboxHelper helper;

    @Override
    @Transactional
    @Scheduled(cron = "@midnight")
    public void processOutboxMessage() {
        Optional<List<OrderOutboxMessage>> messagesOpt = helper.getMessages(OutboxStatus.COMPLETED);
        messagesOpt.ifPresent(messages -> {
            if (messages.isEmpty()) {
                return;
            }
            log.info("Cleaning up {} ApprovalOutboxMessage with payloads [{}]",
                    messages.size(),
                    joinPayloads(messages));
            helper.deleteMessages(OutboxStatus.COMPLETED);
            log.info("Cleaned up {} ApprovalOutboxMessage", messages.size());
        });
    }

    private static String joinPayloads(List<OrderOutboxMessage> messageList) {
        return messageList.stream()
                .map(OrderOutboxMessage::getPayload)
                .collect(Collectors.joining("\n"));
    }
}
