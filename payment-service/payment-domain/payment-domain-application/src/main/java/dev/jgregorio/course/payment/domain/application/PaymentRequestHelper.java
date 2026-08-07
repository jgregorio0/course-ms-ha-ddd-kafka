package dev.jgregorio.course.payment.domain.application;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.payment.domain.PaymentDomainService;
import dev.jgregorio.course.payment.domain.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.domain.application.exception.PaymentApplicationServiceException;
import dev.jgregorio.course.payment.domain.application.mapper.PaymentDataMapper;
import dev.jgregorio.course.payment.domain.application.ports.out.message.publisher.PaymentCancelledMessagePublisher;
import dev.jgregorio.course.payment.domain.application.ports.out.message.publisher.PaymentCompletedMessagePublisher;
import dev.jgregorio.course.payment.domain.application.ports.out.message.publisher.PaymentFailedMessagePublisher;
import dev.jgregorio.course.payment.domain.application.ports.out.repository.CreditEntryRepository;
import dev.jgregorio.course.payment.domain.application.ports.out.repository.CreditHistoryRepository;
import dev.jgregorio.course.payment.domain.application.ports.out.repository.PaymentRepository;
import dev.jgregorio.course.payment.domain.entity.CreditEntry;
import dev.jgregorio.course.payment.domain.entity.CreditHistory;
import dev.jgregorio.course.payment.domain.entity.Payment;
import dev.jgregorio.course.payment.domain.event.PaymentEvent;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@AllArgsConstructor
public class PaymentRequestHelper {

    private final PaymentDomainService service;
    private final PaymentDataMapper mapper;
    private final PaymentRepository paymentRepository;
    private final CreditEntryRepository creditEntryRepository;
    private final CreditHistoryRepository creditHistoryRepository;
    private final PaymentCompletedMessagePublisher completedPublisher;
    private final PaymentCancelledMessagePublisher cancelledPublisher;
    private final PaymentFailedMessagePublisher failedPublisher;

    @Transactional
    public PaymentEvent persistPayment(PaymentRequest paymentRequest) {
        log.info("Received payment complete event for order {}", paymentRequest.getOrderId());
        Payment payment = mapper.paymentRequestModelToPayment(paymentRequest);
        CreditEntry creditEntry = getCreditEntry(payment.getCustomerId());
        List<CreditHistory> creditHistories = getCreditHistories(payment.getCustomerId());
        ArrayList<String> failures = new ArrayList<>();
        PaymentEvent event = service.initialize(payment, creditEntry, creditHistories, failures, completedPublisher, failedPublisher);
        persist(payment, creditEntry, creditHistories, failures);
        return event;
    }

    private void persist(Payment payment, CreditEntry creditEntry, List<CreditHistory> creditHistories, ArrayList<String> failures) {
        paymentRepository.save(payment);
        if (failures.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }
    }

    private List<CreditHistory> getCreditHistories(CustomerId customerId) {
        Optional<List<CreditHistory>> histories = creditHistoryRepository.findByCustomerId(customerId.getValue());
        if (histories.isEmpty()) {
            String message = String.format("Credit history not found for customer [%s}", customerId);
            log.error(message);
            throw new PaymentApplicationServiceException(message);
        }
        return histories.get();
    }

    private CreditEntry getCreditEntry(CustomerId customerId) {
        Optional<CreditEntry> creditEntry = creditEntryRepository.findByCustomerId(customerId.getValue());
        if (creditEntry.isEmpty()) {
            String message = String.format("Credit entry not found for customer [%s}", customerId);
            log.error(message);
            throw new PaymentApplicationServiceException(message);
        }
        return creditEntry.get();
    }


    @Transactional
    public PaymentEvent persistCancelPayment(PaymentRequest paymentRequest) {
        log.info("Received cancel payment event for order {}", paymentRequest.getOrderId());
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(UUID.fromString(paymentRequest.getOrderId()));
        if (paymentOpt.isEmpty()) {
            String message = String.format("Payment not found for order [%s]", paymentRequest.getOrderId());
            log.error(message);
            throw new PaymentApplicationServiceException(message);
        }
        Payment payment = paymentOpt.get();
        CreditEntry creditEntry = getCreditEntry(payment.getCustomerId());
        List<CreditHistory> creditHistories = getCreditHistories(payment.getCustomerId());
        ArrayList<String> failures = new ArrayList<>();
        PaymentEvent event = service.cancel(payment, creditEntry, creditHistories, failures, cancelledPublisher, failedPublisher);
        persist(payment, creditEntry, creditHistories, failures);
        return event;
    }

}
