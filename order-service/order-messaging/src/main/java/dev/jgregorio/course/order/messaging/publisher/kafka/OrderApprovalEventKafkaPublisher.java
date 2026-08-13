package dev.jgregorio.course.order.messaging.publisher.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import dev.jgregorio.course.common.domain.exception.DomainException;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalRequestAvroModel;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.config.OrderServiceConfigData;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalEventPayload;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.OrderApprovalOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval.ApprovalRequestMessagePublisher;
import dev.jgregorio.course.outbox.OutboxStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

@Slf4j
@Component
@AllArgsConstructor
public class OrderApprovalEventKafkaPublisher implements ApprovalRequestMessagePublisher {

    private final OrderMessagingDataMapper mapper;
    private final KafkaProducer<String, RestaurantApprovalRequestAvroModel> producer;
    private final OrderServiceConfigData configData;
    private final KafkaMessageHelper helper;

    @Override
    public void publish(OrderApprovalOutboxMessage message, BiConsumer<OrderApprovalOutboxMessage, OutboxStatus> callback) {
        OrderApprovalEventPayload payload = helper.mapPayload(message.getPayload(), OrderApprovalEventPayload.class);
        String sagaId = message.getSagaId().toString();
        log.info("Received OrderApprovalOutboxMessage for order [{}] and saga id [{}]",
                payload.getOrderId(),
                sagaId);
        try {
            RestaurantApprovalRequestAvroModel model = mapper
                    .orderApprovalEventPayloadToRestaurantApprovalRequestAvroModel(sagaId, payload);
            producer.send(
                    configData.getRestaurantApprovalRequestTopicName(),
                    sagaId,
                    model,
                    helper.getCallback(
                            configData.getRestaurantApprovalRequestTopicName(),
                            model,
                            message,
                            callback,
                            sagaId,
                            model.getClass().getName()));
            log.info("OrderApprovalOutboxMessage sent to kafka for order [{}] and saga id [{}]",
                    payload.getOrderId(),
                    sagaId);
        } catch (Exception e) {
            log.error("OrderApprovalOutboxMessage could not be sent to kafka for order [{}] and saga id [{}]",
                    payload.getOrderId(),
                    sagaId,
                    e);
        }
    }
}
