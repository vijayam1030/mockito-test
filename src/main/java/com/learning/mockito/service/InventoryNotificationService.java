package com.learning.mockito.service;

import com.learning.mockito.entity.Product;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Service for sending inventory notifications.
 * Used to demonstrate mocking void methods in tests.
 */
@Service
public class InventoryNotificationService {

    private static final Logger logger = LoggerFactory.getLogger(InventoryNotificationService.class);

    /**
     * Notify when stock is low
     */
    public void notifyLowStock(Product product) {
        logger.info("Low stock notification sent for product: {} (Quantity: {})", 
            product.getName(), product.getQuantity());
        // In real application, this would send email/SMS/etc.
    }

    /**
     * Notify when product is out of stock
     */
    public void notifyOutOfStock(Product product) {
        logger.warn("Out of stock notification sent for product: {}", product.getName());
    }

    /**
     * Notify when product is restocked
     */
    public void notifyRestocked(Product product) {
        logger.info("Restock notification sent for product: {} (Quantity: {})", 
            product.getName(), product.getQuantity());
    }
}
