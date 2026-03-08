package com.oms.order.model;

/**
 * Lifecycle states of an order.
 *
 * Flow:  PENDING → PROCESSING → COMPLETED
 *                            ↘ FAILED
 *        PENDING → CANCELLED  (before processing starts)
 */
public enum OrderStatus {
    PENDING,        // just created, waiting in queue
    PROCESSING,     // currently being handled by a worker thread
    COMPLETED,      // successfully fulfilled
    FAILED,         // processing encountered an error
    CANCELLED       // cancelled by user before processing
}
