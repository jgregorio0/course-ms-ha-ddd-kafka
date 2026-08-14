package dev.jgregorio.course.customer.infrastructure.messaging.kafka;

import dev.jgregorio.course.customer.application.config.CustomerServiceConfigData;
import dev.jgregorio.course.customer.application.ports.output.message.publisher.CustomerMessagePublisher;
import dev.jgregorio.course.customer.domain.event.CustomerCreatedEvent;
import dev.jgregorio.course.customer.infrastructure.messaging.mapper.CustomerMessagingDataMapper;
import dev.jgregorio.course.kafka.order.avro.model.CustomerAvroModel;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

@Slf4j
@Component
@AllArgsConstructor
public class CustomerCreatedEventKafkaPublisher implements CustomerMessagePublisher {

    private final CustomerMessagingDataMapper mapper;
    private final KafkaProducer<String, CustomerAvroModel> producer;
    private final CustomerServiceConfigData configData;

    @Override
    public void publish(CustomerCreatedEvent customerCreatedEvent) {
        log.info("Sending CustomerCreatedEvent for customer id [{}]",
                customerCreatedEvent.getCustomer().getId().getValue());
        try {
            CustomerAvroModel model = mapper.toCustomerAvroModel(customerCreatedEvent);
            producer.send(
                    configData.getCustomerTopicName(),
                    model.getId().toString(),
                    model,
                    getCallback(
                            configData.getCustomerTopicName(),
                            model));
            log.info("CustomerCreatedEvent sent to kafka for customer id: {}",
                    model.getId());
        } catch (Exception e) {
            log.error("Error while sending CustomerCreatedEvent to kafka for customer id: {}",
                    customerCreatedEvent.getCustomer().getId().getValue(),
                    e);
        }
    }

    private BiConsumer<SendResult<String, CustomerAvroModel>, Throwable> getCallback(
            String topicName, CustomerAvroModel message) {
        return (result, ex) -> {
            if (ex == null) {
                RecordMetadata metadata = result.getRecordMetadata();
                log.info("Sent message with Topic: {}; Partition {}; Offset {}; Timestamp {}, at time {}",
                        metadata.topic(),
                        metadata.partition(),
                        metadata.offset(),
                        metadata.timestamp(),
                        System.nanoTime());
            } else {
                log.error("Error while sending message {} to topic {}", message.toString(), topicName, ex);
            }
        };
    }
}
