package dev.jgregorio.course.kafka.consumer.service;

import org.apache.avro.specific.SpecificRecordBase;

public interface KafkaSingleConsumer<T extends SpecificRecordBase> {

    void receive(T message, String key, Integer partition, Long offset);
}
