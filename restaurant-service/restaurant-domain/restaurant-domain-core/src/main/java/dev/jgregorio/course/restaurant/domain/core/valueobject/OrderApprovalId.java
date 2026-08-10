package dev.jgregorio.course.restaurant.domain.core.valueobject;

import dev.jgregorio.course.common.domain.valueobject.BaseId;

import java.util.UUID;

public class OrderApprovalId extends BaseId<UUID> {
    public OrderApprovalId(UUID value) {
        super(value);
    }
}
