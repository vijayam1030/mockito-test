package com.learning.mockito.service;

import org.springframework.stereotype.Service;

/**
 * Service for price calculations.
 * Used to demonstrate mocking dependencies in tests.
 */
@Service
public class PriceCalculationService {

    /**
     * Calculate discounted price
     */
    public double calculateDiscountedPrice(double originalPrice, double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        return originalPrice * (1 - discountPercentage / 100);
    }

    /**
     * Calculate price with tax
     */
    public double calculatePriceWithTax(double price, double taxRate) {
        return price * (1 + taxRate);
    }
}
