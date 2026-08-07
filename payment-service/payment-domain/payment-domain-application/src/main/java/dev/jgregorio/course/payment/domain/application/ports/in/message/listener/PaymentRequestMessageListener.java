package dev.jgregorio.course.payment.domain.application.ports.in.message.listener;

import dev.jgregorio.course.payment.domain.application.dto.PaymentRequest;

public interface PaymentRequestMessageListener {

    void completePayment(PaymentRequest paymentRequest);

    void cancelPayment(PaymentRequest paymentRequest);
}
