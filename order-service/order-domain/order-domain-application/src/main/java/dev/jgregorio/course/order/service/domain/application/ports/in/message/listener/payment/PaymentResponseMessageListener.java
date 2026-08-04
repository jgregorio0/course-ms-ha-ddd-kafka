package dev.jgregorio.course.order.service.domain.application.ports.in.message.listener.payment;

import dev.jgregorio.course.order.service.domain.application.dto.message.PaymentResponse;
import jakarta.validation.Valid;

public interface PaymentResponseMessageListener {

    void completed(@Valid PaymentResponse response);

    void cancelled(@Valid PaymentResponse response);
}
