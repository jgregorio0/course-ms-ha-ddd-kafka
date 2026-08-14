package dev.jgregorio.course.payment.application;

import dev.jgregorio.course.common.domain.valueobject.CustomerId;
import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.outbox.OutboxStatus;
import dev.jgregorio.course.payment.PaymentDomainService;
import dev.jgregorio.course.payment.application.dto.PaymentRequest;
import dev.jgregorio.course.payment.application.exception.PaymentApplicationServiceException;
import dev.jgregorio.course.payment.application.mapper.PaymentDataMapper;
import dev.jgregorio.course.payment.application.outbox.model.OrderOutboxMessage;
import dev.jgregorio.course.payment.application.outbox.scheduler.payment.OrderOutboxHelper;
import dev.jgregorio.course.payment.application.ports.out.message.publisher.PaymentResponseMessagePublisher;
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
    private final PaymentResponseMessagePublisher publisher;

    @Transactional
    public void persistPayment(PaymentRequest request) {
        // NOTE prevent multiple payment request for an already completed order.
        // In this case, publish payment response again to improve resiliency.
        Optional<OrderOutboxMessage> messageOpt = outboxHelper
                .getCompletedMessage(UUID.fromString(request.getSagaId()), PaymentStatus.COMPLETED);
        if (messageOpt.isPresent()) {
            publisher.publish(messageOpt.get(), outboxHelper::updateOutboxStatus);
            log.info("An outbox message for order [{}] and saga id [{}] is already completed",
                    request.getOrderId(),
                    request.getSagaId());
            return;
        }
        log.info("Received payment complete event for order {}", request.getOrderId());
        PaymentEvent event = initializePayment(request);
        // NOTE prevent multiple cancel payment processed for multiple threads using unique key constraint.
        // Order outbox is inserted, not updated, so optimistic locking will not affect.
        outboxHelper.save(
                mapper.paymentEventToOrderEventPayload(event),
                event.getPayment().getStatus(),
                OutboxStatus.STARTED,
                UUID.fromString(request.getSagaId()));
    }

    private PaymentEvent initializePayment(PaymentRequest request) {
        Payment payment = mapper.paymentRequestModelToPayment(request);
        CreditEntry creditEntry = getCreditEntry(payment.getCustomerId());
        List<CreditHistory> creditHistories = getCreditHistories(payment.getCustomerId());
        ArrayList<String> failures = new ArrayList<>();
        PaymentEvent event = service.initialize(payment, creditEntry, creditHistories, failures);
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
    public void persistCancelPayment(PaymentRequest request) {
        // NOTE prevent multiple cancel payment request for an already canceled order.
        // In this case, publish cancel response again to improve resiliency.
        Optional<OrderOutboxMessage> messageOpt = outboxHelper
                .getCompletedMessage(UUID.fromString(request.getSagaId()), PaymentStatus.CANCELLED);
        if (messageOpt.isPresent()) {
            publisher.publish(messageOpt.get(), outboxHelper::updateOutboxStatus);
            log.info("An outbox message for order [{}] and saga id [{}] is already canceled",
                    request.getOrderId(),
                    request.getSagaId());
            return;
        }
        log.info("Received cancel payment event for order {}", request.getOrderId());
        PaymentEvent event = cancelPayment(request);
        // NOTE prevent multiple cancel payment processed for multiple threads using unique key constraint.
        // Order outbox is inserted, not updated, so optimistic locking will not affect.
        outboxHelper.save(
                mapper.paymentEventToOrderEventPayload(event),
                event.getPayment().getStatus(),
                OutboxStatus.STARTED,
                UUID.fromString(request.getSagaId()));
    }

    private PaymentEvent cancelPayment(PaymentRequest request) {
        Optional<Payment> paymentOpt = paymentRepository.findByOrderId(UUID.fromString(request.getOrderId()));
        if (paymentOpt.isEmpty()) {
            String message = String.format("Payment not found for order [%s]", request.getOrderId());
            log.error(message);
            throw new PaymentNotFoundException(message);
        }
        Payment payment = paymentOpt.get();
        CreditEntry creditEntry = getCreditEntry(payment.getCustomerId());
        List<CreditHistory> creditHistories = getCreditHistories(payment.getCustomerId());
        ArrayList<String> failures = new ArrayList<>();
        PaymentEvent event = service.cancel(payment, creditEntry, creditHistories, failures);
        persist(payment, creditEntry, creditHistories, failures);
        return event;
    }

}
