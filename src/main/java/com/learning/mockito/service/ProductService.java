package com.learning.mockito.service;

import com.learning.mockito.entity.Product;
import com.learning.mockito.exception.InsufficientStockException;
import com.learning.mockito.exception.ProductNotFoundException;
import com.learning.mockito.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Product business logic.
 * This is where we'll demonstrate various Mockito testing patterns.
 */
@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;
    private final PriceCalculationService priceCalculationService;
    private final InventoryNotificationService notificationService;

    @Autowired
    public ProductService(ProductRepository productRepository,
                         PriceCalculationService priceCalculationService,
                         InventoryNotificationService notificationService) {
        this.productRepository = productRepository;
        this.priceCalculationService = priceCalculationService;
        this.notificationService = notificationService;
    }

    /**
     * Create a new product
     */
    public Product createProduct(Product product) {
        validateProduct(product);
        return productRepository.save(product);
    }

    /**
     * Get product by ID
     */
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * Get all products
     */
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    /**
     * Get products by category
     */
    @Transactional(readOnly = true)
    public List<Product> getProductsByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be null or empty");
        }
        return productRepository.findByCategory(category);
    }

    /**
     * Get only active products
     */
    @Transactional(readOnly = true)
    public List<Product> getActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    /**
     * Update product
     */
    public Product updateProduct(Long id, Product updatedProduct) {
        Product existingProduct = getProductById(id);
        
        existingProduct.setName(updatedProduct.getName());
        existingProduct.setDescription(updatedProduct.getDescription());
        existingProduct.setPrice(updatedProduct.getPrice());
        existingProduct.setQuantity(updatedProduct.getQuantity());
        existingProduct.setCategory(updatedProduct.getCategory());
        existingProduct.setActive(updatedProduct.getActive());
        
        return productRepository.save(existingProduct);
    }

    /**
     * Delete product
     */
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    /**
     * Purchase product - demonstrates complex business logic with multiple dependencies
     */
    public void purchaseProduct(Long productId, int quantity) {
        // Fetch the product
        Product product = getProductById(productId);
        
        // Check if product is active
        if (!product.getActive()) {
            throw new IllegalStateException("Product is not active");
        }
        
        // Check stock availability
        if (!product.isInStock() || product.getQuantity() < quantity) {
            throw new InsufficientStockException(
                "Insufficient stock for product: " + product.getName());
        }
        
        // Reduce quantity
        product.reduceQuantity(quantity);
        productRepository.save(product);
        
        // Send notification if stock is low
        if (product.getQuantity() < 10) {
            notificationService.notifyLowStock(product);
        }
    }

    /**
     * Apply discount to product
     */
    public Product applyDiscount(Long productId, double discountPercentage) {
        if (discountPercentage < 0 || discountPercentage > 100) {
            throw new IllegalArgumentException("Discount percentage must be between 0 and 100");
        }
        
        Product product = getProductById(productId);
        double newPrice = priceCalculationService.calculateDiscountedPrice(
            product.getPrice(), discountPercentage);
        
        product.setPrice(newPrice);
        return productRepository.save(product);
    }

    /**
     * Calculate total inventory value
     */
    @Transactional(readOnly = true)
    public double calculateTotalInventoryValue() {
        List<Product> products = productRepository.findAll();
        return products.stream()
            .mapToDouble(Product::calculateTotalValue)
            .sum();
    }

    /**
     * Get expensive products (price > threshold)
     */
    @Transactional(readOnly = true)
    public List<Product> getExpensiveProducts(double priceThreshold) {
        return productRepository.findAll().stream()
            .filter(p -> p.getPrice() > priceThreshold)
            .collect(Collectors.toList());
    }

    /**
     * Restock product
     */
    public Product restockProduct(Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }
        
        Product product = getProductById(productId);
        product.increaseQuantity(quantity);
        return productRepository.save(product);
    }

    /**
     * Deactivate product
     */
    public void deactivateProduct(Long productId) {
        Product product = getProductById(productId);
        product.setActive(false);
        productRepository.save(product);
    }

    /**
     * Activate product
     */
    public void activateProduct(Long productId) {
        Product product = getProductById(productId);
        product.setActive(true);
        productRepository.save(product);
    }

    // Private helper methods
    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (product.getPrice() == null || product.getPrice() < 0) {
            throw new IllegalArgumentException("Product price must be non-negative");
        }
        if (product.getQuantity() == null || product.getQuantity() < 0) {
            throw new IllegalArgumentException("Product quantity must be non-negative");
        }
    }
}
