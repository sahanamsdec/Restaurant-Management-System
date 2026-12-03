package com.restaurant.reservation.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a request is well-formed but breaks a business rule
 * (overlapping reservation, capacity exceeded, duplicate code, delete blocked, ...).
 */
public class BusinessRuleException extends RuntimeException {

    private final HttpStatus status;

    public BusinessRuleException(String message) {
        this(message, HttpStatus.BAD_REQUEST);
    }

    public BusinessRuleException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
