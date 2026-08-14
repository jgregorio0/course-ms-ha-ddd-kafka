package dev.jgregorio.course.restaurant.domain.application.exception;

import dev.jgregorio.course.common.domain.exception.DomainException;

public class RestaurantNotFoundException extends DomainException {
    public RestaurantNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public RestaurantNotFoundException(String message) {
        super(message);
    }
}
