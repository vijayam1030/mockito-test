package com.learning.mockito.exception;

/**
 * Custom exception for insufficient stock scenarios
 */
public class InsufficientStockException extends RuntimeException {
    
    public InsufficientStockException(String message) {
        super(message);
    }
}
