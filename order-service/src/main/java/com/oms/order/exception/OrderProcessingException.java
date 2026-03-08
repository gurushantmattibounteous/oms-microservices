package com.oms.order.exception;

/**
 * Thrown when an error occurs during async order processing.
 * For example: a worker thread encounters an unexpected state or rule violation.
 */
public class OrderProcessingException extends RuntimeException {

    private final String orderId;

    public OrderProcessingException(String orderId, String reason) {
        super("Failed to process order [" + orderId + "]: " + reason);
        this.orderId = orderId;
    }

    public OrderProcessingException(String orderId, String reason, Throwable cause) {
        super("Failed to process order [" + orderId + "]: " + reason, cause);
        this.orderId = orderId;
    }

    public String getOrderId() {
        return orderId;
    }
}
