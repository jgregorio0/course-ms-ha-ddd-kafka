package dev.jgregorio.course.order.service.domain.core.domain.exception;

import dev.jgregorio.course.common.domain.exception.DomainException;

public class OrderNotFoundException extends DomainException {

    public OrderNotFoundException(String message) {
        super(message);
    }

    public OrderNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
