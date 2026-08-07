package dev.jgregorio.course.payment.domain;

import dev.jgregorio.course.payment.domain.entity.CreditEntry;
import dev.jgregorio.course.payment.domain.entity.CreditHistory;
import dev.jgregorio.course.payment.domain.entity.Payment;
import dev.jgregorio.course.payment.domain.event.PaymentEvent;

import java.util.List;

public interface PaymentDomainService {

    PaymentEvent initilalize(Payment payment, CreditEntry creditEntry, List<CreditHistory> creditHistories, List<String> failures);

    PaymentEvent cancel(Payment payment, CreditEntry creditEntry, List<CreditHistory> creditHistories, List<String> failures);
}
