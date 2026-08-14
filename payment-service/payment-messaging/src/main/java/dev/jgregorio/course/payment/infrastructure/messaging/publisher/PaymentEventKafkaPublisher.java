package dev.jgregorio.course.payment.infrastructure.messaging.publisher;

import dev.jgregorio.course.kafka.order.avro.model.PaymentResponseAvroModel;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.application.config.PaymentServiceConfigData;
import dev.jgregorio.course.payment.application.outbox.model.OrderEventPayload;
import dev.jgregorio.course.payment.application.outbox.model.OrderOutboxMessage;
import dev.jgregorio.course.payment.application.ports.out.message.publisher.PaymentResponseMessagePublisher;
import dev.jgregorio.course.payment.exception.PaymentNotFoundException;
import dev.jgregorio.course.payment.infrastructure.messaging.mapper.PaymentMessagingDataMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.postgresql.util.PSQLState;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import java.sql.SQLException;
import java.util.function.BiConsumer;

@Slf4j
@Component
@AllArgsConstructor
public class PaymentEventKafkaPublisher implements PaymentResponseMessagePublisher {

    private final PaymentMessagingDataMapper mapper;
    private final KafkaProducer<String, PaymentResponseAvroModel> producer;
    private final PaymentServiceConfigData configData;
    private final KafkaMessageHelper helper;

    @Override
    public void publish(OrderOutboxMessage message, BiConsumer<OrderOutboxMessage, OutboxStatus> callback) {
        OrderEventPayload payload = helper.mapPayload(message.getPayload(), OrderEventPayload.class);
        String sagaId = message.getSagaId().toString();
        log.info("Publishing OrderOutboxMessage for order [{}] and saga id [{}]", payload.getOrderId(), sagaId);
        try {
            PaymentResponseAvroModel model = mapper.orderEventPayloadToPaymentResponseAvroModel(sagaId, payload);
            producer.send(
                    configData.getPaymentResponseTopicName(),
                    sagaId,
                    model,
                    helper.getCallback(
                            configData.getPaymentResponseTopicName(),
                            model,
                            message,
                            callback,
                            payload.getOrderId(),
                            model.getClass().getName()));
        } catch (DataAccessException e) {
            SQLException sqlException = (SQLException) e.getRootCause();
            if (sqlException != null && sqlException.getSQLState() != null && PSQLState.UNIQUE_VIOLATION.getState().equals(sqlException.getSQLState())) {
                // NOTE prevent unique violation throwing an exception.
                // Other thread has processed the message already. Kafka should not process the message again.
                log.warn("Optimistic locking failed for order id [{}]", payload.getOrderId());
            } else {
                throw e;
            }
        } catch (PaymentNotFoundException e) {
            // NOTE prevent payment not found throwing an exception. This message cannot be processed.
            log.error("Payment not found for order id [{}]", payload.getOrderId());
        }
    }
}
