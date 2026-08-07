package dev.jgregorio.course.payment.domain.valueobject;

import dev.jgregorio.course.common.domain.valueobject.BaseId;

import java.util.UUID;

public class CreditEntryId extends BaseId<UUID> {
    public CreditEntryId(UUID value) {
        super(value);
    }
}
