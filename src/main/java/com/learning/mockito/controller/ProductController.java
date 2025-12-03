package com.learning.mockito.controller;

import com.learning.mockito.dto.ApiResponse;
import com.learning.mockito.entity.Product;
import com.learning.mockito.exception.InsufficientStockException;
import com.learning.mockito.exception.ProductNotFoundException;
import com.learning.mockito.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Product operations.
 * Demonstrates Spring MVC 6.1.0 patterns for testing.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    /**
     * Create a new product
     * POST /api/products
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Product>> createProduct(@RequestBody Product product) {
        try {
            Product created = productService.createProduct(product);
            return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Product created successfully", created));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get product by ID
     * GET /api/products/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> getProductById(@PathVariable Long id) {
        try {
            Product product = productService.getProductById(id);
            return ResponseEntity.ok(ApiResponse.success(product));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get all products
     * GET /api/products
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Product>>> getAllProducts() {
        List<Product> products = productService.getAllProducts();
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * Get products by category
     * GET /api/products/category/{category}
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<Product>>> getProductsByCategory(
            @PathVariable String category) {
        try {
            List<Product> products = productService.getProductsByCategory(category);
            return ResponseEntity.ok(ApiResponse.success(products));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get active products
     * GET /api/products/active
     */
    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<Product>>> getActiveProducts() {
        List<Product> products = productService.getActiveProducts();
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * Update product
     * PUT /api/products/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Product>> updateProduct(
            @PathVariable Long id, 
            @RequestBody Product product) {
        try {
            Product updated = productService.updateProduct(id, product);
            return ResponseEntity.ok(ApiResponse.success("Product updated successfully", updated));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Delete product
     * DELETE /api/products/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(ApiResponse.success("Product deleted successfully", null));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Purchase product
     * POST /api/products/{id}/purchase?quantity=5
     */
    @PostMapping("/{id}/purchase")
    public ResponseEntity<ApiResponse<String>> purchaseProduct(
            @PathVariable Long id, 
            @RequestParam int quantity) {
        try {
            productService.purchaseProduct(id, quantity);
            return ResponseEntity.ok(
                ApiResponse.success("Purchase successful", "Quantity: " + quantity));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        } catch (InsufficientStockException | IllegalStateException e) {
            return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Apply discount to product
     * POST /api/products/{id}/discount?percentage=10
     */
    @PostMapping("/{id}/discount")
    public ResponseEntity<ApiResponse<Product>> applyDiscount(
            @PathVariable Long id, 
            @RequestParam double percentage) {
        try {
            Product discounted = productService.applyDiscount(id, percentage);
            return ResponseEntity.ok(
                ApiResponse.success("Discount applied successfully", discounted));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Restock product
     * POST /api/products/{id}/restock?quantity=100
     */
    @PostMapping("/{id}/restock")
    public ResponseEntity<ApiResponse<Product>> restockProduct(
            @PathVariable Long id, 
            @RequestParam int quantity) {
        try {
            Product restocked = productService.restockProduct(id, quantity);
            return ResponseEntity.ok(
                ApiResponse.success("Product restocked successfully", restocked));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity
                .badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Get expensive products
     * GET /api/products/expensive?threshold=100
     */
    @GetMapping("/expensive")
    public ResponseEntity<ApiResponse<List<Product>>> getExpensiveProducts(
            @RequestParam double threshold) {
        List<Product> products = productService.getExpensiveProducts(threshold);
        return ResponseEntity.ok(ApiResponse.success(products));
    }

    /**
     * Get total inventory value
     * GET /api/products/inventory/value
     */
    @GetMapping("/inventory/value")
    public ResponseEntity<ApiResponse<Double>> getTotalInventoryValue() {
        double totalValue = productService.calculateTotalInventoryValue();
        return ResponseEntity.ok(ApiResponse.success(totalValue));
    }

    /**
     * Deactivate product
     * POST /api/products/{id}/deactivate
     */
    @PostMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<String>> deactivateProduct(@PathVariable Long id) {
        try {
            productService.deactivateProduct(id);
            return ResponseEntity.ok(ApiResponse.success("Product deactivated successfully", null));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Activate product
     * POST /api/products/{id}/activate
     */
    @PostMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<String>> activateProduct(@PathVariable Long id) {
        try {
            productService.activateProduct(id);
            return ResponseEntity.ok(ApiResponse.success("Product activated successfully", null));
        } catch (ProductNotFoundException e) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiResponse.error(e.getMessage()));
        }
    }

    /**
     * Global exception handler for unexpected errors
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiResponse.error("An unexpected error occurred: " + e.getMessage()));
    }
}
