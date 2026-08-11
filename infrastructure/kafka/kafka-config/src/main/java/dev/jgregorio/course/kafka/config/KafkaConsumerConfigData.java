package dev.jgregorio.course.kafka.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Data
@Configuration
@ConfigurationProperties(prefix = "kafka-consumer-config")
public class KafkaConsumerConfigData {
    private String keyDeserializerClass;
    private String valueDeserializerClass;
    private String consumerGroupId;
    private String autoOffsetReset;
    private String specificAvroReader;
    private Boolean batchListener;
    private Boolean autoStartup;
    private Integer concurrencyLevel;
    private Integer sessionTimeoutMs;
    private Integer maxPollIntervalMs;
    private Integer maxPollRecords;
    private Integer pollTimeoutMs;
}
