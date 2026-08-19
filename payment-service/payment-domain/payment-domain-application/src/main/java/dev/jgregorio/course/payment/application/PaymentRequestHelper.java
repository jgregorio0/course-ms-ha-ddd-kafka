package dev.jgregorio.course.payment.application;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.PaymentDomainService;
import dev.jgregorio.course.payment.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.application.exception.PaymentApplicationServiceException;
import dev.jgregorio.course.payment.application.mapper.PaymentDataMapper;
import dev.jgregorio.course.payment.application.outbox.scheduler.payment.OrderOutboxHelper;
import dev.jgregorio.course.payment.application.ports.out.repository.CreditEntryRepository;
import dev.jgregorio.course.payment.application.ports.out.repository.CreditHistoryRepository;
import dev.jgregorio.course.payment.application.ports.out.repository.PaymentRepository;
import dev.jgregorio.course.payment.entity.CreditEntry;
import dev.jgregorio.course.payment.entity.CreditHistory;
import dev.jgregorio.course.payment.entity.Payment;
import dev.jgregorio.course.payment.event.PaymentEvent;
import dev.jgregorio.course.payment.exception.PaymentNotFoundException;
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
    private final OrderOutboxHelper outboxHelper;

    @Transactional
    public boolean persistCompletePayment(PaymentRequest request) {
        if (isCompleted(request)) {
            log.info("An outbox message for order [{}] and saga id [{}] is already completed",
                    request.getOrderId(),
                    request.getSagaId());
            return true;
        }
        log.info("Received payment request for order {}", request.getOrderId());
        return initializePayment(request);
    }

    private boolean isCompleted(PaymentRequest request) {
        return outboxHelper
                .getCompletedMessage(UUID.fromString(request.getSagaId()), PaymentStatus.COMPLETED)
                .isPresent();
    }

    private boolean initializePayment(PaymentRequest request) {
        Payment payment = mapper.paymentRequestModelToPayment(request);
        CreditEntry creditEntry = getCreditEntry(payment.getCustomerId());
        List<CreditHistory> creditHistories = getCreditHistories(payment.getCustomerId());
        List<String> failures = new ArrayList<>();
        PaymentEvent event = service.initialize(payment, creditEntry, creditHistories, failures);
        return persistIfSucceed(request, failures, creditEntry, payment, creditHistories, event);
    }

    private boolean persistIfSucceed(PaymentRequest request, List<String> failures, CreditEntry creditEntry, Payment payment, List<CreditHistory> creditHistories, PaymentEvent event) {
        boolean isSucceeded = true;
        if (!failures.isEmpty()) {
            Integer version = creditEntry.getVersion();
            creditEntryRepository.detach(creditEntry);
            creditEntry = getCreditEntry(payment.getCustomerId());
            isSucceeded = creditEntry.getVersion() == version;
        }

        if (isSucceeded) {
            persist(payment, creditEntry, creditHistories, failures);
            // NOTE prevent multiple cancel payment processed for multiple threads using unique key constraint.
            outboxHelper.save(
                    mapper.paymentEventToOrderEventPayload(event),
                    event.getPayment().getStatus(),
                    OutboxStatus.STARTED,
                    UUID.fromString(request.getSagaId()));
        }

        return isSucceeded;
    }

    private void persist(Payment payment, CreditEntry creditEntry, List<CreditHistory> creditHistories, List<String> failures) {
        paymentRepository.save(payment);
        if (failures.isEmpty()) {
            creditEntryRepository.save(creditEntry);
            creditHistoryRepository.save(creditHistories.getLast());
        }
    }

    private List<CreditHistory> getCreditHistories(CustomerId customerId) {
        Optional<List<CreditHistory>> histories = creditHistoryRepository.findByCustomerId(customerId);
        if (histories.isEmpty()) {
            String message = String.format("Credit history not found for customer [%s}", customerId);
            log.error(message);
            throw new PaymentApplicationServiceException(message);
        }
        return histories.get();
    }

    private CreditEntry getCreditEntry(CustomerId customerId) {
        Optional<CreditEntry> creditEntry = creditEntryRepository.findByCustomerId(customerId);
        if (creditEntry.isEmpty()) {
            String message = String.format("Credit entry not found for customer [%s}", customerId);
            log.error(message);
            throw new PaymentApplicationServiceException(message);
        }
        return creditEntry.get();
    }


    @Transactional
    public boolean persistCancelPayment(PaymentRequest request) {
        // NOTE prevent multiple cancel payment request for an already canceled order.
        if (isCanceled(request)) {
            log.info("An outbox message for order [{}] and saga id [{}] is already canceled",
                    request.getOrderId(),
                    request.getSagaId());
            return true;
        }
        log.info("Received cancel payment event for order {}", request.getOrderId());
        return cancelPayment(request);
    }

    private boolean isCanceled(PaymentRequest request) {
        return outboxHelper
                .getCompletedMessage(UUID.fromString(request.getSagaId()), PaymentStatus.CANCELLED)
                .isPresent();
    }

    private boolean cancelPayment(PaymentRequest request) {
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(UUID.fromString(request.getOrderId()));
        if (paymentOpt.isEmpty()) {
            String message = String.format("Payment not found for order [%s]", request.getOrderId());
            log.error(message);
            throw new PaymentNotFoundException(message);
        }
        Payment payment = paymentOpt.get();
        CreditEntry creditEntry = getCreditEntry(payment.getCustomerId());
        List<CreditHistory> creditHistories = getCreditHistories(payment.getCustomerId());
        List<String> failures = new ArrayList<>();
        PaymentEvent event = service.cancel(payment, creditEntry, creditHistories, failures);
        return persistIfSucceed(request, failures, creditEntry, payment, creditHistories, event);
    }

}
