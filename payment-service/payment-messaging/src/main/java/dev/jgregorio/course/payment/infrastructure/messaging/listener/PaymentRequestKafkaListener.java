package dev.jgregorio.course.payment.infrastructure.messaging.listener;

import debezium.order.payment_outbox.Envelope;
import debezium.order.payment_outbox.Value;
import dev.jgregorio.course.common.messaging.DebeziumOp;
import dev.jgregorio.course.kafka.consumer.service.KafkaSingleConsumer;
import dev.jgregorio.course.kafka.order.avro.model.PaymentOrderStatus;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.payment.application.exception.PaymentApplicationServiceException;
import dev.jgregorio.course.payment.application.outbox.model.OrderPaymentEventPayload;
import dev.jgregorio.course.payment.application.ports.in.message.listener.PaymentRequestMessageListener;
import dev.jgregorio.course.payment.exception.PaymentNotFoundException;
import dev.jgregorio.course.payment.infrastructure.messaging.mapper.PaymentMessagingDataMapper;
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
import java.util.function.Predicate;

@Slf4j
@Component
@AllArgsConstructor
public class PaymentRequestKafkaListener implements KafkaSingleConsumer<Envelope> {

    private final PaymentRequestMessageListener listener;
    private final PaymentMessagingDataMapper mapper;
    private final KafkaMessageHelper helper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.payment-consumer-group-id}",
            topics = "${payment-service.payment-request-topic-name}")
    public void receive(
            @Payload Envelope message,
            @Header(KafkaHeaders.RECEIVED_KEY) String key,
            @Header(KafkaHeaders.RECEIVED_PARTITION) Integer partition,
            @Header(KafkaHeaders.OFFSET) Long offset) {
        if (isCreated().test(message)) {
            log.info("Payment request received [{}] for key [{}], partition [{}], offset [{}]",
                    message, key, partition, offset);
            Value after = message.getAfter();
            OrderPaymentEventPayload payload = helper.mapPayload(after.getPayload(), OrderPaymentEventPayload.class);
            try {
                if (isCompletion(payload)) {
                    log.info("Processing payment for order [{}]", payload.getOrderId());
                    listener.completePayment(mapper.toPaymentRequest(after, payload));
                } else if (isCancellation(payload)) {
                    log.info("Canceling payment for order [{}]", payload.getOrderId());
                    listener.cancelPayment(mapper.toPaymentRequest(after, payload));
                }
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
            } catch (PaymentNotFoundException e) {
                // NOTE prevent payment not found throwing an exception. This message cannot be processed.
                log.error("Payment not found for order id [{}]", payload.getOrderId());
            } catch (Exception e) {
                String errorMessage = String.format("Unexpected error while processing payment for order [%s]", payload.getOrderId());
                throw new PaymentApplicationServiceException(errorMessage, e);
            }
        }
    }

    private static boolean isCancellation(OrderPaymentEventPayload payload) {
        return PaymentOrderStatus.CANCELLED.name().equals(payload.getPaymentOrderStatus());
    }

    private static boolean isCompletion(OrderPaymentEventPayload payload) {
        return PaymentOrderStatus.PENDING.name().equals(payload.getPaymentOrderStatus());
    }

    private static Predicate<Envelope> isCreated() {
        return e -> e.getBefore() == null && DebeziumOp.CREATE.getValue().equals(e.getOp());
    }
}
