package dev.jgregorio.course.order.messaging.listener.kafka;

import debezium.order.restaurant_approval_outbox.Envelope;
import debezium.order.restaurant_approval_outbox.Value;
import dev.jgregorio.course.common.messaging.DebeziumOp;
import dev.jgregorio.course.kafka.consumer.service.KafkaConsumer;
import dev.jgregorio.course.kafka.order.avro.model.OrderApprovalStatus;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.outbox.model.restaurant.RestaurantOrderEventPayload;
import dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.restaurant.approval.RestaurantApprovalResponseMessageListener;
import dev.jgregorio.course.order.service.domain.core.domain.exception.OrderNotFoundException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.util.PSQLState;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.List;
import java.util.function.Predicate;

import static dev.jgregorio.course.order.service.domain.core.domain.entity.Order.FAILURE_MESSAGE_DELIMITER;

@Slf4j
@Component
@AllArgsConstructor
public class RestaurantApprovalResponseKafkaListener implements KafkaConsumer<Envelope> {

    private final RestaurantApprovalResponseMessageListener listener;
    private final OrderMessagingDataMapper mapper;
    private final KafkaMessageHelper helper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.restaurant-approval-consumer-group-id}",
            topics = "${order-service.restaurant-approval-response-topic-name}")
    public void receive(@Payload List<Envelope> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("Received [{}] payment response messages",
                messages.stream().filter(isCreated()).count());
        messages.stream()
                .filter(isCreated())
                .forEach(message -> {
                    Value after = message.getAfter();
                    RestaurantOrderEventPayload payload = helper
                            .mapPayload(after.getPayload(), RestaurantOrderEventPayload.class);
                    try {
                        if (isApproval(payload)) {
                            log.info("Processing approval for order id [{}]", payload.getOrderId());
                            listener.approved(mapper.toApprovalResponse(after, payload));
                        } else if (isRejection(payload)) {
                            log.info("Processing rejection for order id [{}] and messages [{}]",
                                    payload.getOrderId(),
                                    String.join(FAILURE_MESSAGE_DELIMITER, payload.getFailures()));
                            listener.rejected(mapper.toApprovalResponse(after, payload));
                        }
                    } catch (OptimisticLockingFailureException e) {
                        // NOTE prevent optimistic locking failure throwing an exception.
                        // Other thread has processed the message already. Kafka should not process the message agan.
                        log.warn("Optimistic locking failed for order id [{}]", payload.getOrderId());
                    } catch (OrderNotFoundException e) {
                        // NOTE prevent order not found throwing an exception. This message cannot be processed.
                        log.error("Order not found for order id [{}]", payload.getOrderId());
                    } catch (DataAccessException e) {
                        SQLException sqlException = (SQLException) e.getRootCause();
                        if (sqlException != null
                                && sqlException.getSQLState() != null
                                && PSQLState.UNIQUE_VIOLATION.getState().equals(sqlException.getSQLState())) {
                            // NOTE prevent unique violation throwing an exception.
                            // Other thread has processed the message already. Kafka should not process the message again.
                            log.warn("Unique violation for order id [{}]", payload.getOrderId());
                        } else {
                            throw e;
                        }
                    }
                });

    }

    private static boolean isRejection(RestaurantOrderEventPayload payload) {
        return OrderApprovalStatus.REJECTED.name().equals(payload.getOrderApprovalStatus());
    }

    private static boolean isApproval(RestaurantOrderEventPayload payload) {
        return OrderApprovalStatus.APPROVED.name().equals(payload.getOrderApprovalStatus());
    }

    private static Predicate<Envelope> isCreated() {
        return e -> e.getBefore() == null && DebeziumOp.CREATE.getValue().equals(e.getOp());
    }
}
