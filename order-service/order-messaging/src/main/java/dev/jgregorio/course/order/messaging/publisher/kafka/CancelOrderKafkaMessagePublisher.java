package dev.jgregorio.course.order.messaging.publisher.kafka;

import dev.jgregorio.course.kafka.order.avro.model.PaymentRequestAvroModel;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.config.OrderServiceConfigData;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCancelledPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.OrderCreatedPaymentRequestMessagePublisher;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCancelledEvent;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderCreatedEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

import static dev.jgregorio.course.order.messaging.publisher.kafka.OrderKafkaMessageHelper.getCallback;

@Slf4j
@Component
@AllArgsConstructor
public class CancelOrderKafkaMessagePublisher implements OrderCancelledPaymentRequestMessagePublisher {

    private final OrderMessagingDataMapper mapper;
    private final OrderServiceConfigData configData;
    private final KafkaProducer<String, PaymentRequestAvroModel> producer;


    @Override
    public void publish(OrderCancelledEvent event) {
        String orderId = event.getOrder().getId().getValue().toString();
        log.info("Received OrderCancelledEvent for order [{}]", orderId);
        try {
            PaymentRequestAvroModel model = mapper.orderCancelledEventToPaymentRequestAvroModel(event);

            producer.send(
                    configData.getPaymentRequestTopicName(),
                    orderId,
                    model,
                    getCallback(configData.getPaymentResponseTopicName(), model, orderId, model.getClass().getName())
            );
            log.info("PaymentRequestAvroModel sent to Kafka for order id [{}]", orderId);
        } catch (Exception e) {
            log.error("Error while sending PaymentRequestAvroModel message to kafka for order id [{}]", orderId, e);
        }
    }
}
