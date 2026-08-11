package dev.jgregorio.course.restaurant.infrastructure.message.publisher;

import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalResponseAvroModel;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.restaurant.domain.application.config.RestaurantServiceConfigData;
import dev.jgregorio.course.restaurant.domain.application.port.out.message.OrderRejectedPublisher;
import dev.jgregorio.course.restaurant.domain.core.event.OrderRejectedEvent;
import dev.jgregorio.course.restaurant.infrastructure.message.mapper.RestaurantMessagingDataMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static dev.jgregorio.course.kafka.producer.KafkaMessageHelper.getCallback;

@Slf4j
@Component
@AllArgsConstructor
public class OrderRejectedKafkaPublisher implements OrderRejectedPublisher {

    private final RestaurantMessagingDataMapper mapper;
    private final RestaurantServiceConfigData configData;
    private final KafkaProducer<String, RestaurantApprovalResponseAvroModel> producer;

    @Override
    public void publish(OrderRejectedEvent event) {
        String orderId = event.getOrderApproval().getOrderId().getValue().toString();
        log.info("Received OrderRejectedEvent for order [{}]", orderId);
        try {
            RestaurantApprovalResponseAvroModel model = mapper.orderRejectedEventToRestaurantApprovalResponseAvroModel(event);
            producer.send(
                    configData.getRestaurantApprovalResponseTopicName(),
                    orderId,
                    model,
                    getCallback(
                            configData.getRestaurantApprovalResponseTopicName(),
                            model,
                            orderId,
                            model.getClass().getName())
            );
            log.info("Sent OrderRejectedEvent for order [{}]", orderId);
        } catch (Exception e) {
            log.error("Error while sending OrderRejectedEvent for order [{}]", orderId, e);
        }
    }
}
