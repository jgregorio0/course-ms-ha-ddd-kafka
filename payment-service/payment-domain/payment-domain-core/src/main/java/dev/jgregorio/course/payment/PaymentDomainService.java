package dev.jgregorio.course.payment;

import dev.jgregorio.course.payment.entity.CreditEntry;
import dev.jgregorio.course.payment.entity.CreditHistory;
import dev.jgregorio.course.payment.entity.Payment;
import dev.jgregorio.course.payment.event.PaymentEvent;

import java.util.List;

public interface PaymentDomainService {

    PaymentEvent initialize(Payment payment,
                            CreditEntry creditEntry,
                            List<CreditHistory> creditHistories,
                            List<String> failures);

    PaymentEvent cancel(Payment payment,
                        CreditEntry creditEntry,
                        List<CreditHistory> creditHistories,
                        List<String> failures);
}
