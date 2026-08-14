package dev.jgregorio.course.restaurant.infrastructure.message.publisher;

import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalResponseAvroModel;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.restaurant.domain.application.config.RestaurantServiceConfigData;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.OrderEventPayload;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.OrderOutboxMessage;
import dev.jgregorio.course.restaurant.domain.application.port.out.message.RestaurantApprovalResponseMessagePublisher;
import dev.jgregorio.course.restaurant.infrastructure.message.mapper.RestaurantMessagingDataMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.function.BiConsumer;

@Slf4j
@Component
@AllArgsConstructor
public class RestaurantApprovalResponseKafkaPublisher implements RestaurantApprovalResponseMessagePublisher {

    private final RestaurantMessagingDataMapper mapper;
    private final RestaurantServiceConfigData configData;
    private final KafkaProducer<String, RestaurantApprovalResponseAvroModel> producer;
    private final KafkaMessageHelper helper;

    @Override
    public void publish(OrderOutboxMessage message, BiConsumer<OrderOutboxMessage, OutboxStatus> callback) {
        OrderEventPayload payload = helper.mapPayload(message.getPayload(), OrderEventPayload.class);
        String sagaId = message.getSagaId().toString();
        log.info("Sending OrderOutboxMessage for order [{}] and saga id [{}]", payload.getOrderId(), sagaId);
        try {
            RestaurantApprovalResponseAvroModel model = mapper.orderEventPayloadToRestaurantApprovalResponseAvroModel(sagaId, payload);
            producer.send(
                    configData.getRestaurantApprovalResponseTopicName(),
                    sagaId,
                    model,
                    helper.getCallback(
                            configData.getRestaurantApprovalResponseTopicName(),
                            model,
                            message,
                            callback,
                            sagaId,
                            model.getClass().getName()));
        } catch (Exception e) {
            log.error("OrderOutboxMessage could not be sent to kafka for order [{}] and saga id [{}]",
                    payload.getOrderId(),
                    sagaId,
                    e);
        }
    }
}
