package dev.jgregorio.course.order.messaging.publisher.kafka;

import dev.jgregorio.course.kafka.order.avro.model.PaymentRequestAvroModel;
import dev.jgregorio.course.kafka.producer.KafkaMessageHelper;
import dev.jgregorio.course.kafka.producer.service.KafkaProducer;
import dev.jgregorio.course.order.messaging.mapper.OrderMessagingDataMapper;
import dev.jgregorio.course.order.service.domain.application.config.OrderServiceConfigData;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentEventPayload;
import dev.jgregorio.course.order.service.domain.application.outbox.model.payment.OrderPaymentOutboxMessage;
import dev.jgregorio.course.order.service.domain.application.ports.out.message.publisher.payment.PaymentRequestMessagePublisher;
import dev.jgregorio.course.outbox.OutboxStatus;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.function.BiConsumer;

@Slf4j
@Component
@AllArgsConstructor
public class OrderPaymentEventKafkaPublisher implements PaymentRequestMessagePublisher {

    private final OrderMessagingDataMapper mapper;
    private final KafkaProducer<String, PaymentRequestAvroModel> producer;
    private final OrderServiceConfigData configData;
    private final KafkaMessageHelper helper;

    @Override
    public void publish(OrderPaymentOutboxMessage message, BiConsumer<OrderPaymentOutboxMessage, OutboxStatus> callback) {
        OrderPaymentEventPayload payload = helper.mapPayload(message.getPayload(), OrderPaymentEventPayload.class);
        String sagaId = message.getSagaId().toString();
        log.info("Received OrderPaymentOutboxMessage for order [{}] and saga id [{}]",
                payload.getOrderId(),
                sagaId);
        try {
            PaymentRequestAvroModel model = mapper
                    .orderPaymentEventPayloadToPaymentRequestAvroModel(sagaId, payload);
            producer.send(
                    configData.getPaymentRequestTopicName(),
                    sagaId,
                    model,
                    helper.getCallback(
                            configData.getPaymentRequestTopicName(),
                            model,
                            message,
                            callback,
                            sagaId,
                            model.getClass().getName()));
            log.info("OrderPaymentEventPayload sent to kafka for order [{}] and saga id [{}]",
                    payload.getOrderId(),
                    sagaId);
        } catch (Exception e) {
            log.error("OrderPaymentEventPayload could not be sent to kafka for order [{}] and saga id [{}]",
                    payload.getOrderId(),
                    sagaId,
                    e);
        }

    }
}
