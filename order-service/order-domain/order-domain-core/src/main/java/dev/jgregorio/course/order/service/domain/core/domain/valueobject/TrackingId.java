package dev.jgregorio.course.order.service.domain.core.domain.valueobject;

import dev.jgregorio.course.common.domain.valueobject.BaseId;

import java.util.UUID;

public class TrackingId extends BaseId<UUID> {
    public TrackingId(UUID value) {
        super(value);
    }
}
