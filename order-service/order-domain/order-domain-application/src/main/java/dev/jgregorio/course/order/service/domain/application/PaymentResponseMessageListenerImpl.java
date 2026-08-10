package dev.jgregorio.course.order.service.domain.application;

import dev.jgregorio.course.order.service.domain.application.dto.message.PaymentResponse;
import dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.payment.PaymentResponseMessageListener;
import dev.jgregorio.course.order.service.domain.core.domain.event.OrderPaidEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import static dev.jgregorio.course.order.service.domain.core.domain.entity.Order.FAILURE_MESSAGE_DELIMITER;

@Slf4j
@Service
@Validated
@AllArgsConstructor
public class PaymentResponseMessageListenerImpl implements PaymentResponseMessageListener {

    private final OrderPaymentSaga orderPaymentSaga;

    @Override
    public void completed(PaymentResponse response) {
        OrderPaidEvent event = orderPaymentSaga.process(response);
        log.info("Payment OrderPaidEvent for order [{}]", response.getOrderId());
        event.fire();
    }

    @Override
    public void cancelled(PaymentResponse response) {
        orderPaymentSaga.rollback(response);
        log.info("Payment OrderPaymentSaga rollback for order [{}] with failures",
                response.getOrderId(),
                String.join(FAILURE_MESSAGE_DELIMITER, response.getFailures()));
    }
}
