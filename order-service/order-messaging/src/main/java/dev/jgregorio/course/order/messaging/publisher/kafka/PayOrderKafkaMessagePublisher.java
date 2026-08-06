package dev.jgregorio.course.order.messaging.publisher.kafka;

import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalRequestAvroModel;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.config.OrderServiceConfigData;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.restaurant.approval.OrderPaidRestaurantRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static dev.jgregorio.course.order.messaging.publisher.kafka.OrderKafkaMessageHelper.getCallback;

@Slf4j
@Component
@AllArgsConstructor
public class PayOrderKafkaMessagePublisher implements OrderPaidRestaurantRequestMessagePublisher {

    private final OrderMessagingDataMapper mapper;
    private final OrderServiceConfigData configData;
    private final KafkaProducer<String, RestaurantApprovalRequestAvroModel> producer;

    @Override
    public void publish(OrderPaidEvent event) {
        String orderId = event.getOrder().getId().getValue().toString();
        log.info("Received OrderPaidEvent for order [{}]", orderId);
        try {
            RestaurantApprovalRequestAvroModel model = mapper.orderPaidEventToRestaurantApprovalRequestAvroModel(event);
            producer.send(
                    configData.getRestaurantApprovalRequestTopicName(),
                    orderId,
                    model,
                    getCallback(configData.getRestaurantApprovalResponseTopicName(), model, orderId, model.getClass().getName())
            );
            log.info("Sent OrderPaidEvent for order [{}]", orderId);
        } catch (Exception e) {
            log.error("Error while sending OrderPaidEvent message to kafka for order id [{}]", orderId, e);
        }

    }
}
