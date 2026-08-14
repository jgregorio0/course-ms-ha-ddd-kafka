package dev.jgregorio.course.payment.infrastructure.messaging.listener;

import dev.jgregorio.course.kafka.consumer.service.KafkaConsumer;
import dev.jgregorio.course.kafka.order.avro.model.PaymentOrderStatus;
import dev.jgregorio.course.kafka.order.avro.model.PaymentRequestAvroModel;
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
import java.util.List;

@Slf4j
@Component
@AllArgsConstructor
public class PaymentRequestKafkaListener implements KafkaConsumer<PaymentRequestAvroModel> {

    private final PaymentRequestMessageListener listener;
    private final PaymentMessagingDataMapper mapper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.payment-consumer-group-id}",
            topics = "${payment-service.payment-request-topic-name}")
    public void receive(
            @Payload List<PaymentRequestAvroModel> messages,
            @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
            @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
            @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("{} number of payment requests received for keys [{}], partitions [{}], offsets [{}]",
                messages.size(),
                keys,
                partitions,
                offsets);
        messages.forEach(message -> {
            try {
                if (PaymentOrderStatus.PENDING.equals(message.getPaymentOrderStatus())) {
                    log.info("Processing payment for order [{}]", message.getOrderId());
                    listener.completePayment(mapper.paymentRequestAvroModelToPaymentRequest(message));
                } else if (PaymentOrderStatus.CANCELLED.equals(message.getPaymentOrderStatus())) {
                    log.info("Canceling payment for order [{}]", message.getOrderId());
                    listener.cancelPayment(mapper.paymentRequestAvroModelToPaymentRequest(message));
                }
            } catch (DataAccessException e) {
                SQLException sqlException = (SQLException) e.getRootCause();
                if (sqlException != null && sqlException.getSQLState() != null && PSQLState.UNIQUE_VIOLATION.getState().equals(sqlException.getSQLState())) {
                    // NOTE prevent unique violation throwing an exception.
                    // Other thread has processed the message already. Kafka should not process the message again.
                    log.warn("Optimistic locking failed for order id [{}]", message.getOrderId());
                } else {
                    throw e;
                }
            } catch (PaymentNotFoundException e) {
                // NOTE prevent payment not found throwing an exception. This message cannot be processed.
                log.error("Payment not found for order id [{}]", message.getOrderId());
            }
        });
    }
}
