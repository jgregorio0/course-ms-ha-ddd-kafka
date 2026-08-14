package dev.jgregorio.course.customer.domain.exception;


import dev.jgregorio.course.common.domain.exception.DomainException;

public class CustomerDomainException extends DomainException {

    public CustomerDomainException(String message) {
        super(message);
    }
}
