package dev.jgregorio.course.kafka.producer.service;

import com.google.common.util.concurrent.ListenableFuture;
import org.springframework.kafka.support.SendResult;

import java.io.Serializable;
import java.util.function.BiConsumer;

public interface KafkaProducer<K extends Serializable, V extends Serializable> {

    void send(String topic, K key, V value, BiConsumer<SendResult<K, V>, Throwable> callback);
}
