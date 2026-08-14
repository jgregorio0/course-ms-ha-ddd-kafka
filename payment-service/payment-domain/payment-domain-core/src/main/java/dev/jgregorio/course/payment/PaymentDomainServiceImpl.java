package dev.jgregorio.course.payment;

import dev.jgregorio.course.common.domain.valueobject.Money;
import dev.jgregorio.course.common.domain.valueobject.PaymentStatus;
import dev.jgregorio.course.payment.entity.CreditEntry;
import dev.jgregorio.course.payment.entity.CreditHistory;
import dev.jgregorio.course.payment.entity.Payment;
import dev.jgregorio.course.payment.event.PaymentCancelledEvent;
import dev.jgregorio.course.payment.event.PaymentCompletedEvent;
import dev.jgregorio.course.payment.event.PaymentEvent;
import dev.jgregorio.course.payment.event.PaymentFailedEvent;
import dev.jgregorio.course.payment.valueobject.CreditHistoryId;
import dev.jgregorio.course.payment.valueobject.TransactionType;
import lombok.extern.slf4j.Slf4j;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.UUID;

import static dev.jgregorio.course.common.domain.DomainConstants.UTC_ZONE;

@Slf4j
public class PaymentDomainServiceImpl implements PaymentDomainService {

    @Override
    public PaymentEvent initialize(
            Payment payment,
            CreditEntry creditEntry,
            List<CreditHistory> creditHistories,
            List<String> failures
    ) {
        payment.validatePayment(failures);
        payment.initiatePayment();
        validateCreditEntry(payment, creditEntry, failures);
        substractCreditEntry(payment, creditEntry);
        updateCreditHistory(payment, creditHistories, TransactionType.DEBIT);
        validateCreditHistory(creditEntry, creditHistories, failures);

        if (failures.isEmpty()) {
            log.info("Payment initiated for order [{}]", payment.getOrderId());
            payment.updateStatus(PaymentStatus.COMPLETED);
            return new PaymentCompletedEvent(payment, ZonedDateTime.now(UTC_ZONE), failures);
        } else {
            log.warn("Payment initiation failed for order [{}]", payment.getOrderId());
            payment.updateStatus(PaymentStatus.FAILED);
            return new PaymentFailedEvent(payment, ZonedDateTime.now(UTC_ZONE), failures);
        }
    }

    private void validateCreditHistory(CreditEntry creditEntry, List<CreditHistory> creditHistories, List<String> failures) {
        Money totalCreditHistory = getTotalHistoryAmount(creditHistories, TransactionType.CREDIT);
        Money totalDebitHistory = getTotalHistoryAmount(creditHistories, TransactionType.DEBIT);
        if (totalDebitHistory.isGreaterThan(totalCreditHistory)) {
            String message = String.format("Customer [%s] does not have enough credit according to credit history",
                    creditEntry.getCustomerId().getValue().toString());
            log.error(message);
            failures.add(message);
        }
        if (creditEntry.getTotalCreditAmount().equals(totalCreditHistory.substruct(totalDebitHistory))) {
            String message = String.format("Credit history total is not equal to current credit for customer [%s]",
                    creditEntry.getCustomerId().getValue().toString());
            log.error(message);
            failures.add(message);
        }
    }

    private static Money getTotalHistoryAmount(List<CreditHistory> creditHistories, TransactionType debit) {
        return creditHistories.stream()
                .filter(creditHistory -> debit == creditHistory.getType())
                .map(CreditHistory::getAmount)
                .reduce(Money.ZERO, Money::add);
    }

    private void updateCreditHistory(Payment payment, List<CreditHistory> creditHistories, TransactionType transactionType) {
        creditHistories.add(CreditHistory.builder()
                .creditHistoryId(new CreditHistoryId(UUID.randomUUID()))
                .customerId(payment.getCustomerId())
                .amount(payment.getPrice())
                .type(transactionType)
                .build());
    }

    private void substractCreditEntry(Payment payment, CreditEntry creditEntry) {
        creditEntry.subtractCreditAmount(payment.getPrice());
    }

    private void validateCreditEntry(Payment payment, CreditEntry creditEntry, List<String> failures) {
        if (payment.getPrice().isGreaterThan(creditEntry.getTotalCreditAmount())) {
            String message = String.format("Customer [%s] does not have enough credit for payment", payment.getCustomerId().getValue());
            log.error(message);
            failures.add(message);
        }
    }

    @Override
    public PaymentEvent cancel(Payment payment,
                               CreditEntry creditEntry,
                               List<CreditHistory>
                                       creditHistories,
                               List<String> failures
    ) {
        payment.validatePayment(failures);
        addCreditEntry(payment, creditEntry);
        updateCreditHistory(payment, creditHistories, TransactionType.CREDIT);
        if (failures.isEmpty()) {
            log.info("Payment cancelled for order [{}]", payment.getOrderId());
            payment.updateStatus(PaymentStatus.CANCELLED);
            return new PaymentCancelledEvent(payment, ZonedDateTime.now(UTC_ZONE));
        } else {
            log.info("Payment cancellation failed for order [{}]", payment.getOrderId());
            payment.updateStatus(PaymentStatus.FAILED);
            return new PaymentFailedEvent(payment, ZonedDateTime.now(UTC_ZONE), failures);
        }
    }

    private void addCreditEntry(Payment payment, CreditEntry creditEntry) {
        creditEntry.addCreditAmount(payment.getPrice());
    }
}
