package dev.jgregorio.course.restaurant.infrastructure.message.listener;

import debezium.order.restaurant_approval_outbox.Envelope;
import debezium.order.restaurant_approval_outbox.Value;
import dev.jgregorio.course.common.messaging.DebeziumOp;
import dev.jgregorio.course.kafka.consumer.service.KafkaConsumer;
import dev.jgregorio.course.kafka.order.avro.model.RestaurantOrderStatus;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.restaurant.domain.application.exception.RestaurantNotFoundException;
import dev.jgregorio.course.restaurant.domain.application.outbox.model.order.OrderApprovalEventPayload;
import dev.jgregorio.course.restaurant.domain.application.port.in.RestaurantApprovalRequestMessageListener;
import dev.jgregorio.course.restaurant.infrastructure.message.mapper.RestaurantMessagingDataMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.util.PSQLState;
import org.springframework.dao.DataAccessException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Predicate;

@Slf4j
@Component
@AllArgsConstructor
public class OrderApprovalKafkaListener implements KafkaConsumer<Envelope> {

    private final RestaurantApprovalRequestMessageListener listener;
    private final RestaurantMessagingDataMapper mapper;
    private final KafkaMessageHelper helper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.restaurant-approval-consumer-group-id}",
            topics = "${restaurant-service.restaurant-approval-request-topic-name}")
    public void receive(
            @Payload List<Envelope> messages,
            @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
            @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
            @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("Received [{}] payment response messages",
                messages.stream().filter(isCreated()).count());

        messages.stream()
                .filter(isCreated())
                .forEach(message -> {
                    Value after = message.getAfter();
                    OrderApprovalEventPayload payload = helper.mapPayload(after.getPayload(), OrderApprovalEventPayload.class);
                    try {
                        if (isApproval(payload)) {
                            log.info("Processing approval for order [{}]", payload.getOrderId());
                            listener.approve(mapper.toRestaurantApproval(after, payload));
                        }
                    } catch (DataAccessException e) {
                        SQLException sqlException = (SQLException) e.getRootCause();
                        if (sqlException != null && sqlException.getSQLState() != null && PSQLState.UNIQUE_VIOLATION.getState().equals(sqlException.getSQLState())) {
                            // NOTE prevent unique violation throwing an exception.
                            // Other thread has processed the message already. Kafka should not process the message again.
                            log.warn("Optimistic locking failed for order id [{}]", payload.getOrderId());
                        } else {
                            throw e;
                        }
                    } catch (RestaurantNotFoundException e) {
                        // NOTE prevent Restaurant not found throwing an exception. This message cannot be processed.
                        log.error("Restaurant not found for order id [{}]", payload.getOrderId());
                    }
                });
    }

    private static boolean isApproval(OrderApprovalEventPayload payload) {
        return RestaurantOrderStatus.PAID.name().equals(payload.getRestaurantOrderStatus());
    }

    private static Predicate<Envelope> isCreated() {
        return e -> e.getBefore() == null && DebeziumOp.CREATE.getValue().equals(e.getOp());
    }
}
