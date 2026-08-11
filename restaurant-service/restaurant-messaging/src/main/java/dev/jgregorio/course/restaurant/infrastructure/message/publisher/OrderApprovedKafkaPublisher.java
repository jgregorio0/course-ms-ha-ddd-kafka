package dev.jgregorio.course.restaurant.infrastructure.message.publisher;

import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalResponseAvroModel;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.restaurant.domain.application.config.RestaurantServiceConfigData;
import dev.jgregorio.course.restaurant.domain.application.port.out.message.OrderApprovedPublisher;
import dev.jgregorio.course.restaurant.domain.core.event.OrderApprovedEvent;
import dev.jgregorio.course.restaurant.infrastructure.message.mapper.RestaurantMessagingDataMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static dev.jgregorio.course.kafka.producer.KafkaMessageHelper.getCallback;

@Slf4j
@Component
@AllArgsConstructor
public class OrderApprovedKafkaPublisher implements OrderApprovedPublisher {

    private final RestaurantMessagingDataMapper mapper;
    private final KafkaProducer<String, RestaurantApprovalResponseAvroModel> producer;
    private final RestaurantServiceConfigData configData;

    @Override
    public void publish(OrderApprovedEvent event) {
        String orderId = event.getOrderApproval().getOrderId().getValue().toString();
        log.info("Received OrderApprovedEvent for order [{}]", orderId);
        try {
            RestaurantApprovalResponseAvroModel model = mapper.orderApprovedEventToRestaurantApprovalResponseAvroModel(event);
            producer.send(
                    configData.getRestaurantApprovalResponseTopicName(),
                    orderId,
                    model,
                    getCallback(
                            configData.getRestaurantApprovalResponseTopicName(),
                            model,
                            orderId,
                            model.getClass().getName()));
            log.info("Sent OrderApprovedEvent for order [{}]", orderId);
        } catch (Exception e) {
            log.error("Error while sending OrderApprovedEvent for order [{}]", orderId, e);
        }

    }
}
