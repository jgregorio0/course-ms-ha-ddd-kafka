package dev.jgregorio.course.order.service.domain.core.domain.valueobject;

import dev.jgregorio.course.common.domain.valueobject.BaseId;

public class OrderItemId extends BaseId<Long> {
    public OrderItemId(Long value) {
        super(value);
    }
}
