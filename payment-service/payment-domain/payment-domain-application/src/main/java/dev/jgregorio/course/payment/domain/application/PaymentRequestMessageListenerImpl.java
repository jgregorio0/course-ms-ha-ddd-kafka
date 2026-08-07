package dev.jgregorio.course.payment.domain.application;

import dev.jgregorio.course.payment.domain.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.domain.application.ports.in.message.listener.PaymentRequestMessageListener;
import dev.jgregorio.course.payment.domain.application.ports.out.message.publisher.PaymentCancelledMessagePublisher;
import dev.jgregorio.course.payment.domain.application.ports.out.message.publisher.PaymentCompletedMessagePublisher;
import dev.jgregorio.course.payment.domain.application.ports.out.message.publisher.PaymentFailedMessagePublisher;
import dev.jgregorio.course.payment.domain.event.PaymentCancelledEvent;
import dev.jgregorio.course.payment.domain.event.PaymentCompletedEvent;
import dev.jgregorio.course.payment.domain.event.PaymentEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class PaymentRequestMessageListenerImpl implements PaymentRequestMessageListener {

    private final PaymentRequestHelper helper;
    private final PaymentCompletedMessagePublisher completedPublisher;
    private final PaymentCancelledMessagePublisher cancelledPublisher;
    private final PaymentFailedMessagePublisher failedPublisher;


    @Override
    public void completePayment(PaymentRequest paymentRequest) {
        PaymentEvent event = helper.persistPayment(paymentRequest);
        fireEvent(event);
    }

    @Override
    public void cancelPayment(PaymentRequest paymentRequest) {
        PaymentEvent event = helper.persistCancelPayment(paymentRequest);
        fireEvent(event);
    }

    private void fireEvent(PaymentEvent event) {
        log.info("Publishing payment event for payment [{}] and order [{}]",
                event.getPayment().getId().getValue(),
                event.getPayment().getOrderId().getValue());
        event.fire();
    }
}
