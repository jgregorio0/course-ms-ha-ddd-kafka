package dev.jgregorio.course.payment.application;

import dev.jgregorio.course.payment.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.application.exception.PaymentApplicationServiceException;
import dev.jgregorio.course.payment.application.ports.in.message.listener.PaymentRequestMessageListener;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class PaymentRequestMessageListenerImpl implements PaymentRequestMessageListener {
    private final int MAX_EXECUTION = 3;

    private final PaymentRequestHelper helper;

    @Override
    public void completePayment(PaymentRequest request) {
        int execution = 1;
        boolean result;
        do {
            try {
                result = helper.persistCompletePayment(request);
                execution++;
            } catch (OptimisticLockingFailureException e) {
                log.warn("Optimistic locking failure trying to complete payment for order [{}] with message [{}]", request.getOrderId(), e.getMessage());
                result = false;
            }
        } while (!result && execution < MAX_EXECUTION);
        if (!result) {
            String errorMessage = String.format("Could not complete payment for order [%s]", request.getOrderId());
            throw new PaymentApplicationServiceException(errorMessage);
        }
        log.info("Payment completed for order [{}]", request.getOrderId());
    }

    @Override
    public void cancelPayment(PaymentRequest request) {
        int execution = 1;
        boolean result;
        do {
            try {
                result = helper.persistCancelPayment(request);
                execution++;
            } catch (OptimisticLockingFailureException e) {
                log.warn("Optimistic locking failure trying to cancel payment for order [{}] with message [{}]", request.getOrderId(), e.getMessage());
                result = false;
            }
        } while (!result && execution < MAX_EXECUTION);
        if (!result) {
            String errorMessage = String.format("Could not cancel payment for order [%s]", request.getOrderId());
            throw new PaymentApplicationServiceException(errorMessage);
        }
        log.info("Payment cancelled for order [{}]", request.getOrderId());
    }

}
