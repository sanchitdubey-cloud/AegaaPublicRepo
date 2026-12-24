package com.aegaa.shampoo.exception;

/** Exception thrown when the cart is empty and a checkout is attempted. */
public class CartEmptyException extends ApiException {
    public CartEmptyException(String message) {
        super(message, 400);
    }
}