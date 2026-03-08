package com.oms.order.exception;

/**
 * Thrown when an order request fails business validation.
 * Examples: negative quantity, missing customerId, price <= 0, etc.
 */
public class InvalidOrderException extends RuntimeException {

    public InvalidOrderException(String message) {
        super(message);
    }
}
