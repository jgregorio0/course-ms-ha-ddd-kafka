package dev.jgregorio.course.payment.domain.valueobject;

import dev.jgregorio.course.common.domain.valueobject.BaseId;

import java.util.UUID;

public class CreditHistoryId extends BaseId<UUID> {
    public CreditHistoryId(UUID value) {
        super(value);
    }
}
