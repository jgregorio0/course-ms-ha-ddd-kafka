package dev.jgregorio.course.kafka.producer.service;

import dev.jgregorio.course.kafka.producer.exception.KafkaProducerException;
import jakarta.annotation.PreDestroy;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.avro.specific.SpecificRecordBase;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

@Slf4j
@Component
@AllArgsConstructor
public class KafkaProducerImpl<K extends Serializable, V extends SpecificRecordBase> implements KafkaProducer<K, V> {

    private final KafkaTemplate<K, V> kafkaTemplate;

    @Override
    public void send(String topic, K key, V value, BiConsumer<SendResult<K, V>, Throwable> callback) {
        log.info("Sending message [{}] to topic [{}]", value, topic);
        try {
            CompletableFuture<SendResult<K, V>> send = kafkaTemplate.send(topic, key, value);
            send.whenComplete(callback);
        } catch (Exception e) {
            log.error("Error on Kafka producer sending message with topic [{}] key [{}], value [{}] and exception [{}]", topic, key, value, e.getMessage());
            throw new KafkaProducerException(String.format("Error on Kafka producer sending message with topic [{}] key [{}], value [{}]", topic, key, value));
        }
    }

    @PreDestroy
    public void close() {
        if (kafkaTemplate != null) {
            log.info("Closing Kafka producer");
            kafkaTemplate.destroy();
        }
    }
}
