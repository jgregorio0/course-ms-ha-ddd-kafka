package dev.jgregorio.course.payment.domain.event;

import dev.jgregorio.course.common.domain.event.DomainEvent;
import dev.jgregorio.course.payment.domain.entity.Payment;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.ZonedDateTime;
import java.util.List;

@AllArgsConstructor
@Getter
public abstract class PaymentEvent implements DomainEvent<Payment> {

    private final Payment payment;
    private final ZonedDateTime createdAt;
    private final List<String> failures;

}
