package dev.jgregorio.course.order.service.domain.core.domain.exception;

import dev.jgregorio.course.common.domain.exception.DomainException;

public class OrderDomainException extends DomainException {

    public OrderDomainException(String message) {
        super(message);
    }

    public OrderDomainException(String message, Throwable cause) {
        super(message, cause);
    }
}
