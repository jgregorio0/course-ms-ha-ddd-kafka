package dev.jgregorio.course.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.jgregorio.course.common.domain.exception.DomainException;
import dev.jgregorio.course.outbox.OutboxStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

@Slf4j
@Component
@AllArgsConstructor
public class KafkaMessageHelper {

    private final ObjectMapper objectMapper;

    public <T> T mapPayload(String payload, Class<T> type) {
        try {
            return objectMapper.readValue(payload, type);
        } catch (JsonProcessingException e) {
            String errorMessage = String.format("Payload string could not be mapped to [%s]", type);
            log.error(errorMessage, e);
            throw new DomainException(errorMessage, e);
        }
    }

    public static <T, U> BiConsumer<SendResult<String, T>, Throwable> getCallback(
            String topic,
            T model,
            U outboxMessage,
            BiConsumer<U, OutboxStatus> outboxCallback,
            String id,
            String modelName) {
        return (result, ex) -> {
            if (ex == null) {
                RecordMetadata metadata = result.getRecordMetadata();
                log.info("Successfully sent message to Kafka for order [{}], topic [{}], partition [{}], offset [{}], timestamp [{}]",
                        id,
                        metadata.topic(),
                        metadata.partition(),
                        metadata.offset(),
                        metadata.timestamp());
                outboxCallback.accept(outboxMessage, OutboxStatus.COMPLETED);
            } else {
                log.error("Error while sending [{}] with message [{}], outbox type [{}] to topic [{}]",
                        modelName,
                        model.toString(),
                        outboxMessage.getClass().getName(),
                        topic,
                        ex);
                outboxCallback.accept(outboxMessage, OutboxStatus.FAILED);
            }
        };
    }
}
