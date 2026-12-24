package com.aegaa.shampoo.exception;

/** Exception thrown when an order is not found for the given ID. */
public class OrderNotFoundException extends ApiException {
    public OrderNotFoundException(long orderId) {
        super("Order with ID " + orderId + " not found", 404);
    }
}