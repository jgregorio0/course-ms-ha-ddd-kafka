package dev.jgregorio.course.restaurant.domain.application.exception;

import dev.jgregorio.course.common.domain.exception.DomainException;

public class RestaurantApplicationServiceException extends DomainException {
    public RestaurantApplicationServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public RestaurantApplicationServiceException(String message) {
        super(message);
    }
}
