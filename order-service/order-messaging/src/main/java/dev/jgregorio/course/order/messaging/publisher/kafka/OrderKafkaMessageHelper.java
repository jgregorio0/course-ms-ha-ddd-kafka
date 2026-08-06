package dev.jgregorio.course.order.messaging.publisher.kafka;

import dev.jgregorio.course.kafka.order.avro.model.PaymentRequestAvroModel;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.support.SendResult;

import java.util.function.BiConsumer;

@Slf4j
public class OrderKafkaMessageHelper {

    public static <T> BiConsumer<SendResult<String, T>, Throwable> getCallback(String topic, T model, String id, String modelName) {
        return (result, ex) -> {
            if (ex == null) {
                RecordMetadata metadata = result.getRecordMetadata();
                log.info("Received successful response from Kafka for order id [{}], topic [{}], partition [{}], offset [{}], timestamp [{}]",
                        id,
                        metadata.topic(),
                        metadata.partition(),
                        metadata.offset(),
                        metadata.timestamp());
            } else {
                log.error("Error while sending [{}] message [{}] to topic [{}]", modelName, model.toString(), topic);
            }
        };
    }
}
