package dev.jgregorio.course.order.messaging.listener.kafka;

import dev.jgregorio.course.kafka.consumer.service.KafkaConsumer;
import dev.jgregorio.course.kafka.order.avro.model.PaymentResponseAvroModel;
import dev.jgregorio.course.kafka.order.avro.model.PaymentStatus;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.payment.PaymentResponseMessageListener;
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
public class PaymentResponseKafkaListener implements KafkaConsumer<PaymentResponseAvroModel> {

    private final PaymentResponseMessageListener listener;
    private final OrderMessagingDataMapper mapper;

    @Override
    @KafkaListener(id = "${kafka-consumer-config.payment-consumer-group-id}",
            topics = "${order-service.payment-response-topic-name}")
    public void receive(@Payload List<PaymentResponseAvroModel> messages,
                        @Header(KafkaHeaders.RECEIVED_KEY) List<String> keys,
                        @Header(KafkaHeaders.RECEIVED_PARTITION) List<Integer> partitions,
                        @Header(KafkaHeaders.OFFSET) List<Long> offsets) {
        log.info("Received [{}] payment response messages with keys [{}], partitions [{}], offsets [{}]",
                messages.size(),
                keys,
                partitions,
                offsets);

        messages.forEach(response -> {
            if (PaymentStatus.COMPLETED == response.getPaymentStatus()) {
                log.info("Processing successful payment for order id [{}]", response.getOrderId());
                listener.completed(mapper.paymentResponseAvroModelToPaymentResponse(response));
            } else if (PaymentStatus.CANCELLED == response.getPaymentStatus()
                    || PaymentStatus.FAILED == response.getPaymentStatus()) {
                log.info("Processing unsuccessful payment for order id [{}] and messages [{}]",
                        response.getOrderId(),
                        String.join(FAILURE_MESSAGE_DELIMITER, response.getFailureMessages()));
                listener.cancelled(mapper.paymentResponseAvroModelToPaymentResponse(response));
            }
        });

    }
}
