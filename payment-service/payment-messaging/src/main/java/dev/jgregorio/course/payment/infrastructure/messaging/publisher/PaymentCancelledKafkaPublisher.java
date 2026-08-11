package dev.jgregorio.course.payment.infrastructure.messaging.publisher;

import dev.jgregorio.course.kafka.order.avro.model.PaymentResponseAvroModel;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.payment.domain.application.config.PaymentServiceConfigData;
import dev.jgregorio.course.payment.domain.application.ports.out.message.publisher.PaymentCancelledMessagePublisher;
import dev.jgregorio.course.payment.domain.event.PaymentCancelledEvent;
import dev.jgregorio.course.payment.infrastructure.messaging.mapper.PaymentMessagingDataMapper;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import static dev.jgregorio.course.kafka.producer.KafkaMessageHelper.getCallback;

@Slf4j
@Component
@AllArgsConstructor
public class PaymentCancelledKafkaPublisher implements PaymentCancelledMessagePublisher {

    private final PaymentMessagingDataMapper mapper;
    private final KafkaProducer<String, PaymentResponseAvroModel> producer;
    private final PaymentServiceConfigData configData;

    @Override
    public void publish(PaymentCancelledEvent event) {
        String orderId = event.getPayment().getOrderId().getValue().toString();
        log.info("Received PaymentCancelledEvent for order [{}]", orderId);
        try {
            PaymentResponseAvroModel model = mapper.paymentCancelledEventToPaymentResponseAvroModel(event);
            producer.send(
                    configData.getPaymentResponseTopicName(),
                    orderId,
                    model,
                    getCallback(
                            configData.getPaymentResponseTopicName(),
                            model,
                            orderId,
                            model.getClass().getName()));
            log.info("Sent PaymentCancelledEvent for order [{}]", orderId);
        } catch (Exception e) {
            log.error("Error while sending PaymentCancelledEvent for order [{}]", orderId, e);
        }
    }
}
