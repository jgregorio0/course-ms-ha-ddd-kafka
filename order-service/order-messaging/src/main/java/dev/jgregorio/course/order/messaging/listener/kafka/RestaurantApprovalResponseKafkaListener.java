package dev.jgregorio.course.order.messaging.listener.kafka;

import dev.jgregorio.course.kafka.consumer.service.KafkaConsumer;
import dev.jgregorio.course.kafka.order.avro.model.OrderApprovalStatus;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantApprovalResponseAvroModel;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.restaurant.approval.RestaurantApprovalResponseMessageListener;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.List;

import static dev.jgregorio.course.order.service.domain.core.domain.entity.Order.FAILURE_MESSAGE_DELIMITER;

@Slf4j
@Component
@AllArgsConstructor
public class RestaurantApprovalResponseKafkaListener implements KafkaConsumer<RestaurantApprovalResponseAvroModel> {

    private final RestaurantApprovalResponseMessageListener listener;
    private final OrderMessagingDataMapper mapper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.restaurant-approval-consumer-group-id}",
            topics = "${order-service.restaurant-approval-response-topic-name}")
    public void receive(@Payload List<RestaurantApprovalResponseAvroModel> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("Received [{}] restaurant approval response messages with keys [{}], partitions [{}], offsets [{}]",
                messages.size(),
                keys,
                partitions,
                offsets);

        messages.forEach(response -> {
            if (OrderApprovalStatus.APPROVED == response.getOrderApprovalStatus()) {
                log.info("Processing approval for order id [{}]", response.getOrderId());
                listener.approved(mapper.approvalResponseAvroModelToApprovalResponse(response));
            } else if (OrderApprovalStatus.REJECTED == response.getOrderApprovalStatus()) {
                log.info("Processing rejection for order id [{}] and messages [{}]",
                        response.getOrderId(),
                        String.join(FAILURE_MESSAGE_DELIMITER, response.getFailureMessages()));
                listener.rejected(mapper.approvalResponseAvroModelToApprovalResponse(response));
            }
        });

    }
}
