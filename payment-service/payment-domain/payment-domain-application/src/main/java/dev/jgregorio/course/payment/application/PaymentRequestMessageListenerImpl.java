package dev.jgregorio.course.payment.application;

import dev.jgregorio.course.payment.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.application.ports.in.message.listener.PaymentRequestMessageListener;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class PaymentRequestMessageListenerImpl implements PaymentRequestMessageListener {

    private final PaymentRequestHelper helper;

    @Override
    public void completePayment(PaymentRequest request) {
        helper.persistPayment(request);
        log.info("Payment completed for order [{}]", request.getOrderId());
    }

    @Override
    public void cancelPayment(PaymentRequest request) {
        helper.persistCancelPayment(request);
        log.info("Payment cancelled for order [{}]", request.getOrderId());
    }

}
