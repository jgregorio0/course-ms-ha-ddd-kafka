package dev.jgregorio.course.restaurant.infrastructure.message.listener;

import dev.jgregorio.course.kafka.consumer.service.KafkaConsumer;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalRequestAvroModel;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantOrderStatus;
import dev.jgregorio.course.restaurant.domain.application.port.in.RestaurantApprovalRequestMessageListener;
import dev.jgregorio.course.restaurant.infrastructure.message.mapper.RestaurantMessagingDataMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@AllArgsConstructor
public class OrderApprovalKafkaListener implements KafkaConsumer<RestaurantApprovalRequestAvroModel> {

    private final RestaurantApprovalRequestMessageListener listener;
    private final RestaurantMessagingDataMapper mapper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.restaurant-approval-consumer-group-id}",
            topics = "${restaurant-service.restaurant-approval-request-topic-name}")
    public void receive(
            @Payload List<RestaurantApprovalRequestAvroModel> messages,
            @Header List<String> keys,
            @Header List<Integer> partitions,
            @Header List<Long> offsets) {
        log.info("[{}] number of messages received for keys [{}], partitions [{}], offsets [{}]", messages.size(), keys, partitions, offsets);
        messages.forEach(message -> {
            if (message.getRestaurantOrderStatus().equals(RestaurantOrderStatus.PAID)) {
                log.info("Processing approval for order [{}]", message.getOrderId());
                listener.approve(mapper.restaurantApprovalRequestAvroModelToRestaurantApproval(message));
            }
        });
    }
}
