package dev.jgregorio.course.order.messaging.listener.kafka;

import debezium.payment.order_outbox.Envelope;
import debezium.payment.order_outbox.Value;
import dev.jgregorio.course.common.messaging.DebeziumOp;
import dev.jgregorio.course.kafka.consumer.service.KafkaConsumer;
import dev.jgregorio.course.kafka.order.avro.model.PaymentStatus;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.PaymentOrderEventPayload;
import dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.payment.PaymentResponseMessageListener;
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
public class PaymentResponseKafkaListener implements KafkaConsumer<Envelope> {

    private final PaymentResponseMessageListener listener;
    private final OrderMessagingDataMapper mapper;
    private final KafkaMessageHelper helper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.payment-consumer-group-id}",
            topics = "${order-service.payment-response-topic-name}")
    public void receive(@Payload List<Envelope> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("Received [{}] payment response messages",
                messages.stream().filter(isCreated()).count());

        messages.stream()
                .filter(isCreated())
                .forEach(message -> {
                    log.info("Incoming message in PaymentResponseKafkaListener [{}]", message);
                    Value after = message.getAfter();
                    PaymentOrderEventPayload payload = helper
                            .mapPayload(after.getPayload(), PaymentOrderEventPayload.class);
                    try {
                        if (isCompletion(payload)) {
                            log.info("Processing successful payment for order id [{}]", payload.getOrderId());
                            listener.completed(mapper.toPaymentResponse(after, payload));
                        } else if (isCancellation(payload)) {
                            log.info("Processing unsuccessful payment for order id [{}] and messages [{}]",
                                    payload.getOrderId(),
                                    String.join(FAILURE_MESSAGE_DELIMITER, payload.getFailures()));
                            listener.cancelled(mapper.toPaymentResponse(after, payload));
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

    private static boolean isCancellation(PaymentOrderEventPayload payload) {
        return PaymentStatus.CANCELLED.name().equals(payload.getPaymentStatus())
                || PaymentStatus.FAILED.name().equals(payload.getPaymentStatus());
    }

    private static boolean isCompletion(PaymentOrderEventPayload payload) {
        return PaymentStatus.COMPLETED.name().equals(payload.getPaymentStatus());
    }

    private static Predicate<Envelope> isCreated() {
        return e -> e.getBefore() == null && DebeziumOp.CREATE.getValue().equals(e.getOp());
    }
}
