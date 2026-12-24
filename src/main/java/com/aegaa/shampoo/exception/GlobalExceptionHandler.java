package com.aegaa.shampoo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for all @ExceptionHandler methods across the application.
 * Returns JSON error responses with an appropriate HTTP status code.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(CartEmptyException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String,Object> handleCartEmpty(CartEmptyException ex, HttpServletRequest request) {
        Map<String,Object> body = new HashMap<>();
        body.put("status", "error");
        body.put("message", ex.getMessage());
        body.put("path", request.getRequestURI());
        return body;
    }

    @ExceptionHandler(OrderNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String,Object> handleOrderNotFound(OrderNotFoundException ex, HttpServletRequest request) {
        Map<String,Object> body = new HashMap<>();
        body.put("status", "not_found");
        body.put("message", ex.getMessage());
        body.put("path", request.getRequestURI());
        return body;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String,Object> handleGeneric(Exception ex, HttpServletRequest request) {
        Map<String,Object> body = new HashMap<>();
        body.put("status", "error");
        body.put("message", "An unexpected error occurred: " + ex.getMessage());
        body.put("path", request.getRequestURI());
        return body;
    }
}