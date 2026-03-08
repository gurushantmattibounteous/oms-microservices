package com.oms.order.exception;

/**
 * Thrown when an order is looked up by ID but not found.
 *
 * Extending RuntimeException means callers don't have to declare or catch it
 * (unchecked exception) - appropriate for "not found" type errors in REST APIs.
 */
public class OrderNotFoundException extends RuntimeException {

    private final String orderId;

    public OrderNotFoundException(String orderId) {
        super("Order not found with ID: " + orderId);
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }
}
