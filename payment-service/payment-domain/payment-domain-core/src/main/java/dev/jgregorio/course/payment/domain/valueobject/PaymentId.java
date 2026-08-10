package dev.jgregorio.course.payment.domain.valueobject;

import dev.jgregorio.course.common.domain.valueobject.BaseId;

import java.util.UUID;

public class PaymentId extends BaseId<UUID> {
    public PaymentId(UUID value) {
        super(value);
    }
}
