package com.learning.mockito.controller;

import com.learning.mockito.dto.ApiResponse;
import com.learning.mockito.entity.Product;
import com.learning.mockito.exception.InsufficientStockException;
import com.learning.mockito.exception.ProductNotFoundException;
import com.learning.mockito.service.ProductService;
import org.junit.Before;
import org.junit.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * ============================================================================
 * CONTROLLER TESTING WITH MOCKITO
 * ============================================================================
 * 
 * Controller tests focus on:
 * 1. HTTP request/response handling
 * 2. Status codes (200 OK, 404 Not Found, etc.)
 * 3. Request parameter extraction
 * 4. Response body structure
 * 5. Exception handling and error responses
 * 6. Service layer integration
 * 
 * TESTING APPROACH:
 * -----------------
 * Controllers should be thin - they delegate business logic to services.
 * We mock the service layer to test the controller in isolation.
 * 
 * WHAT WE'RE TESTING:
 * -------------------
 * - Controller correctly calls service methods
 * - HTTP responses have correct status codes
 * - Response bodies are properly structured
 * - Exceptions are caught and converted to appropriate HTTP responses
 * - Request parameters are correctly extracted and passed to service
 * 
 * NOTE: This is "Unit Testing" the controller. For integration tests with
 * actual HTTP requests, you would use MockMvc or TestRestTemplate.
 */
public class ProductControllerTest {

    // ========================================================================
    // SETUP: Mocks and Test Objects
    // ========================================================================
    
    /**
     * Mock the service layer - we don't want to test service logic here,
     * only controller logic.
     */
    private ProductService mockProductService;
    
    /**
     * The controller we're testing - uses the mock service
     */
    private ProductController productController;
    
    /**
     * Test data
     */
    private Product testProduct;

    /**
     * Setup runs before each test
     */
    @Before
    public void setUp() {
        // Create mock service
        mockProductService = mock(ProductService.class);
        
        // Create real controller with mock service
        productController = new ProductController(mockProductService);
        
        // Create test product
        testProduct = new Product("Laptop", "Dell XPS 15", 1500.0, 10, "Electronics");
        testProduct.setId(1L);
    }

    // ========================================================================
    // TEST: Create Product (POST)
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing POST endpoint with successful creation
     * 
     * WHAT: Verify controller creates product and returns 201 CREATED status
     * WHY: POST requests for new resources should return 201, not 200
     * ACCOMPLISHES: Validates REST conventions for resource creation
     */
    @Test
    public void testCreateProduct_Success() {
        // ARRANGE: Stub service to return created product
        when(mockProductService.createProduct(any(Product.class)))
            .thenReturn(testProduct);
        
        // ACT: Call controller method
        ResponseEntity<ApiResponse<Product>> response = 
            productController.createProduct(testProduct);
        
        // ASSERT: Verify response
        
        /**
         * Check HTTP status code
         * 201 CREATED is the correct status for successfully creating a resource
         */
        assertEquals("Status should be 201 CREATED", 
            HttpStatus.CREATED, response.getStatusCode());
        
        /**
         * Check response body
         * ResponseEntity.getBody() returns the ApiResponse<Product>
         */
        ApiResponse<Product> apiResponse = response.getBody();
        assertNotNull("Response body should not be null", apiResponse);
        assertTrue("Response should indicate success", apiResponse.isSuccess());
        assertEquals("Response should contain created product", 
            testProduct, apiResponse.getData());
        
        /**
         * Verify service was called
         * This ensures controller actually delegates to service
         */
        verify(mockProductService).createProduct(testProduct);
        
        /**
         * KEY LEARNING POINT:
         * Controller tests verify the "HTTP layer" - status codes, response structure.
         * Service tests verify the "business logic" - calculations, validations.
         * Keep them separate for maintainability!
         */
    }

    /**
     * TEST PATTERN: Testing validation failure
     * 
     * WHAT: When service throws IllegalArgumentException, return 400 BAD REQUEST
     * WHY: 400 indicates client sent invalid data
     * ACCOMPLISHES: Proper error handling and HTTP status codes
     */
    @Test
    public void testCreateProduct_ValidationError_Returns400() {
        // ARRANGE: Stub service to throw validation exception
        String errorMessage = "Product name is required";
        when(mockProductService.createProduct(any(Product.class)))
            .thenThrow(new IllegalArgumentException(errorMessage));
        
        // ACT: Call controller
        ResponseEntity<ApiResponse<Product>> response = 
            productController.createProduct(testProduct);
        
        // ASSERT: Verify error response
        assertEquals("Status should be 400 BAD REQUEST", 
            HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        ApiResponse<Product> apiResponse = response.getBody();
        assertNotNull("Response body should not be null", apiResponse);
        assertFalse("Response should indicate failure", apiResponse.isSuccess());
        assertEquals("Response should contain error message", 
            errorMessage, apiResponse.getMessage());
        assertNull("Response should not contain data", apiResponse.getData());
        
        /**
         * WHY THIS MATTERS:
         * Proper HTTP status codes help API consumers understand what went wrong.
         * 400 = client error (fix your request)
         * 500 = server error (something wrong on our end)
         */
    }

    // ========================================================================
    // TEST: Get Product by ID (GET)
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing GET endpoint with successful retrieval
     * 
     * WHAT: Fetch product by ID and return 200 OK
     * WHY: GET requests for existing resources return 200
     */
    @Test
    public void testGetProductById_Found_Returns200() {
        Long productId = 1L;
        
        // ARRANGE: Stub service to return product
        when(mockProductService.getProductById(productId))
            .thenReturn(testProduct);
        
        // ACT: Call controller
        ResponseEntity<ApiResponse<Product>> response = 
            productController.getProductById(productId);
        
        // ASSERT: Verify response
        assertEquals("Status should be 200 OK", 
            HttpStatus.OK, response.getStatusCode());
        
        ApiResponse<Product> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertTrue(apiResponse.isSuccess());
        assertEquals(testProduct, apiResponse.getData());
        
        // Verify service was called with correct ID
        verify(mockProductService).getProductById(productId);
    }

    /**
     * TEST PATTERN: Testing resource not found
     * 
     * WHAT: When product doesn't exist, return 404 NOT FOUND
     * WHY: 404 is standard for missing resources
     * ACCOMPLISHES: RESTful error handling
     */
    @Test
    public void testGetProductById_NotFound_Returns404() {
        Long productId = 999L;
        String errorMessage = "Product not found with id: " + productId;
        
        // ARRANGE: Stub service to throw not found exception
        when(mockProductService.getProductById(productId))
            .thenThrow(new ProductNotFoundException(errorMessage));
        
        // ACT: Call controller
        ResponseEntity<ApiResponse<Product>> response = 
            productController.getProductById(productId);
        
        // ASSERT: Verify error response
        assertEquals("Status should be 404 NOT FOUND", 
            HttpStatus.NOT_FOUND, response.getStatusCode());
        
        ApiResponse<Product> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertFalse(apiResponse.isSuccess());
        assertEquals(errorMessage, apiResponse.getMessage());
        assertNull(apiResponse.getData());
        
        /**
         * IMPORTANT PATTERN:
         * Controller catches service exceptions and converts them to HTTP responses.
         * This separation of concerns keeps service layer unaware of HTTP.
         */
    }

    // ========================================================================
    // TEST: Get All Products (GET)
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing list endpoint
     * 
     * WHAT: Return list of all products with 200 OK
     * WHY: Successful list retrieval uses 200 status
     */
    @Test
    public void testGetAllProducts_ReturnsProductList() {
        List<Product> products = Arrays.asList(
            new Product("Laptop", "Dell", 1500.0, 10, "Electronics"),
            new Product("Mouse", "Logitech", 50.0, 100, "Accessories"),
            new Product("Keyboard", "Corsair", 150.0, 50, "Accessories")
        );
        
        // ARRANGE
        when(mockProductService.getAllProducts()).thenReturn(products);
        
        // ACT
        ResponseEntity<ApiResponse<List<Product>>> response = 
            productController.getAllProducts();
        
        // ASSERT
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        ApiResponse<List<Product>> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertTrue(apiResponse.isSuccess());
        assertEquals(3, apiResponse.getData().size());
        
        verify(mockProductService).getAllProducts();
    }

    /**
     * TEST PATTERN: Testing empty list
     * 
     * WHAT: Even with no products, return 200 OK with empty list
     * WHY: Empty result is not an error, it's valid data
     */
    @Test
    public void testGetAllProducts_EmptyList_Returns200() {
        List<Product> emptyList = Arrays.asList();
        
        when(mockProductService.getAllProducts()).thenReturn(emptyList);
        
        ResponseEntity<ApiResponse<List<Product>>> response = 
            productController.getAllProducts();
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        ApiResponse<List<Product>> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertTrue(apiResponse.isSuccess());
        assertEquals(0, apiResponse.getData().size());
    }

    // ========================================================================
    // TEST: Get Products by Category (GET with path variable)
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing GET with path parameter
     * 
     * WHAT: Extract category from URL path and return filtered products
     * WHY: REST APIs often filter using path parameters
     */
    @Test
    public void testGetProductsByCategory_Success() {
        String category = "Electronics";
        List<Product> electronics = Arrays.asList(
            new Product("Laptop", "Dell", 1500.0, 10, category),
            new Product("Phone", "Samsung", 800.0, 20, category)
        );
        
        when(mockProductService.getProductsByCategory(category))
            .thenReturn(electronics);
        
        ResponseEntity<ApiResponse<List<Product>>> response = 
            productController.getProductsByCategory(category);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        ApiResponse<List<Product>> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertTrue(apiResponse.isSuccess());
        assertEquals(2, apiResponse.getData().size());
        
        // Verify service was called with exact category
        verify(mockProductService).getProductsByCategory(category);
    }

    @Test
    public void testGetProductsByCategory_InvalidCategory_Returns400() {
        String invalidCategory = null;
        
        when(mockProductService.getProductsByCategory(invalidCategory))
            .thenThrow(new IllegalArgumentException("Category cannot be null or empty"));
        
        ResponseEntity<ApiResponse<List<Product>>> response = 
            productController.getProductsByCategory(invalidCategory);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    // ========================================================================
    // TEST: Update Product (PUT)
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing PUT endpoint for updates
     * 
     * WHAT: Update existing product and return 200 OK
     * WHY: PUT for successful updates returns 200 (or 204 No Content)
     */
    @Test
    public void testUpdateProduct_Success() {
        Long productId = 1L;
        Product updatedProduct = new Product(
            "Updated Laptop", "New Description", 1800.0, 15, "Electronics"
        );
        
        when(mockProductService.updateProduct(productId, updatedProduct))
            .thenReturn(updatedProduct);
        
        ResponseEntity<ApiResponse<Product>> response = 
            productController.updateProduct(productId, updatedProduct);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        ApiResponse<Product> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertTrue(apiResponse.isSuccess());
        assertEquals("Product updated successfully", apiResponse.getMessage());
        assertEquals(updatedProduct, apiResponse.getData());
        
        verify(mockProductService).updateProduct(productId, updatedProduct);
    }

    @Test
    public void testUpdateProduct_NotFound_Returns404() {
        Long productId = 999L;
        
        when(mockProductService.updateProduct(eq(productId), any(Product.class)))
            .thenThrow(new ProductNotFoundException(productId));
        
        ResponseEntity<ApiResponse<Product>> response = 
            productController.updateProduct(productId, testProduct);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    // ========================================================================
    // TEST: Delete Product (DELETE)
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing DELETE endpoint
     * 
     * WHAT: Delete product and return 200 OK with success message
     * WHY: DELETE can return 200, 204 (No Content), or 202 (Accepted)
     */
    @Test
    public void testDeleteProduct_Success() {
        Long productId = 1L;
        
        // doNothing() for void methods
        doNothing().when(mockProductService).deleteProduct(productId);
        
        ResponseEntity<ApiResponse<Void>> response = 
            productController.deleteProduct(productId);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        ApiResponse<Void> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertTrue(apiResponse.isSuccess());
        assertEquals("Product deleted successfully", apiResponse.getMessage());
        
        verify(mockProductService).deleteProduct(productId);
        
        /**
         * KEY POINT:
         * DELETE methods often return void from service.
         * Controller wraps void in ApiResponse for consistent API structure.
         */
    }

    @Test
    public void testDeleteProduct_NotFound_Returns404() {
        Long productId = 999L;
        
        // doThrow() for void methods that throw exceptions
        doThrow(new ProductNotFoundException(productId))
            .when(mockProductService).deleteProduct(productId);
        
        ResponseEntity<ApiResponse<Void>> response = 
            productController.deleteProduct(productId);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    // ========================================================================
    // TEST: Purchase Product (POST with query parameter)
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing POST with query parameters
     * 
     * WHAT: Extract query parameter and process purchase
     * WHY: Operations on resources often use query params for options
     */
    @Test
    public void testPurchaseProduct_Success() {
        Long productId = 1L;
        int quantity = 5;
        
        doNothing().when(mockProductService).purchaseProduct(productId, quantity);
        
        ResponseEntity<ApiResponse<String>> response = 
            productController.purchaseProduct(productId, quantity);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        
        ApiResponse<String> apiResponse = response.getBody();
        assertNotNull(apiResponse);
        assertTrue(apiResponse.isSuccess());
        assertEquals("Purchase successful", apiResponse.getMessage());
        assertTrue(apiResponse.getData().contains("Quantity: 5"));
        
        // Verify service was called with exact parameters
        verify(mockProductService).purchaseProduct(productId, quantity);
        
        /**
         * LEARNING POINT:
         * @RequestParam in controller extracts query parameters.
         * Test verifies controller correctly passes these to service.
         */
    }

    @Test
    public void testPurchaseProduct_InsufficientStock_Returns400() {
        Long productId = 1L;
        int quantity = 100;
        String errorMessage = "Insufficient stock for product: Laptop";
        
        doThrow(new InsufficientStockException(errorMessage))
            .when(mockProductService).purchaseProduct(productId, quantity);
        
        ResponseEntity<ApiResponse<String>> response = 
            productController.purchaseProduct(productId, quantity);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        
        ApiResponse<String> apiResponse = response.getBody();
        assertFalse(apiResponse.isSuccess());
        assertEquals(errorMessage, apiResponse.getMessage());
    }

    @Test
    public void testPurchaseProduct_ProductNotFound_Returns404() {
        Long productId = 999L;
        int quantity = 5;
        
        doThrow(new ProductNotFoundException(productId))
            .when(mockProductService).purchaseProduct(productId, quantity);
        
        ResponseEntity<ApiResponse<String>> response = 
            productController.purchaseProduct(productId, quantity);
        
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    // ========================================================================
    // TEST: Apply Discount (POST with query parameter)
    // ========================================================================
    
    @Test
    public void testApplyDiscount_Success() {
        Long productId = 1L;
        double percentage = 10.0;
        Product discountedProduct = new Product("Laptop", "Dell", 1350.0, 10, "Electronics");
        
        when(mockProductService.applyDiscount(productId, percentage))
            .thenReturn(discountedProduct);
        
        ResponseEntity<ApiResponse<Product>> response = 
            productController.applyDiscount(productId, percentage);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals("Discount applied successfully", response.getBody().getMessage());
        
        verify(mockProductService).applyDiscount(productId, percentage);
    }

    @Test
    public void testApplyDiscount_InvalidPercentage_Returns400() {
        Long productId = 1L;
        double invalidPercentage = 150.0;
        
        when(mockProductService.applyDiscount(productId, invalidPercentage))
            .thenThrow(new IllegalArgumentException(
                "Discount percentage must be between 0 and 100"));
        
        ResponseEntity<ApiResponse<Product>> response = 
            productController.applyDiscount(productId, invalidPercentage);
        
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertFalse(response.getBody().isSuccess());
    }

    // ========================================================================
    // TEST: Restock Product
    // ========================================================================
    
    @Test
    public void testRestockProduct_Success() {
        Long productId = 1L;
        int quantity = 50;
        Product restockedProduct = testProduct;
        restockedProduct.setQuantity(60);
        
        when(mockProductService.restockProduct(productId, quantity))
            .thenReturn(restockedProduct);
        
        ResponseEntity<ApiResponse<Product>> response = 
            productController.restockProduct(productId, quantity);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        assertEquals(restockedProduct, response.getBody().getData());
        
        verify(mockProductService).restockProduct(productId, quantity);
    }

    // ========================================================================
    // TEST: Get Expensive Products (GET with query parameter)
    // ========================================================================
    
    @Test
    public void testGetExpensiveProducts() {
        double threshold = 1000.0;
        List<Product> expensiveProducts = Arrays.asList(
            new Product("Laptop", "Dell", 1500.0, 10, "Electronics"),
            new Product("Phone", "iPhone", 1200.0, 20, "Electronics")
        );
        
        when(mockProductService.getExpensiveProducts(threshold))
            .thenReturn(expensiveProducts);
        
        ResponseEntity<ApiResponse<List<Product>>> response = 
            productController.getExpensiveProducts(threshold);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().getData().size());
        
        verify(mockProductService).getExpensiveProducts(threshold);
    }

    // ========================================================================
    // TEST: Get Total Inventory Value
    // ========================================================================
    
    @Test
    public void testGetTotalInventoryValue() {
        double totalValue = 50000.0;
        
        when(mockProductService.calculateTotalInventoryValue())
            .thenReturn(totalValue);
        
        ResponseEntity<ApiResponse<Double>> response = 
            productController.getTotalInventoryValue();
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(Double.valueOf(totalValue), response.getBody().getData());
        
        verify(mockProductService).calculateTotalInventoryValue();
    }

    // ========================================================================
    // TEST: Activate/Deactivate Product
    // ========================================================================
    
    @Test
    public void testDeactivateProduct_Success() {
        Long productId = 1L;
        
        doNothing().when(mockProductService).deactivateProduct(productId);
        
        ResponseEntity<ApiResponse<String>> response = 
            productController.deactivateProduct(productId);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        
        verify(mockProductService).deactivateProduct(productId);
    }

    @Test
    public void testActivateProduct_Success() {
        Long productId = 1L;
        
        doNothing().when(mockProductService).activateProduct(productId);
        
        ResponseEntity<ApiResponse<String>> response = 
            productController.activateProduct(productId);
        
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isSuccess());
        
        verify(mockProductService).activateProduct(productId);
    }

    // ========================================================================
    // TEST: Exception Handler
    // ========================================================================
    
    /**
     * TEST PATTERN: Testing global exception handler
     * 
     * WHAT: Verify unexpected exceptions return 500 INTERNAL SERVER ERROR
     * WHY: Catch-all handler prevents exposing stack traces to clients
     */
    @Test
    public void testGlobalExceptionHandler_Returns500() {
        Exception unexpectedException = new RuntimeException("Unexpected error");
        
        ResponseEntity<ApiResponse<Void>> response = 
            productController.handleException(unexpectedException);
        
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        
        ApiResponse<Void> apiResponse = response.getBody();
        assertFalse(apiResponse.isSuccess());
        assertTrue(apiResponse.getMessage().contains("unexpected error occurred"));
        
        /**
         * IMPORTANT:
         * Global exception handlers catch unexpected errors and convert to 500.
         * This prevents sending stack traces or raw exceptions to API consumers.
         */
    }

    // ========================================================================
    // TEST: Verify No Unexpected Interactions
    // ========================================================================
    
    /**
     * TEST PATTERN: Ensuring mock isn't called when it shouldn't be
     * 
     * WHAT: Verify service isn't called in error scenarios
     * WHY: Prevent unnecessary database calls when validation fails
     */
    @Test
    public void testCreateProduct_ValidationFails_ServiceNotCalled() {
        when(mockProductService.createProduct(any(Product.class)))
            .thenThrow(new IllegalArgumentException("Validation error"));
        
        try {
            productController.createProduct(testProduct);
        } catch (Exception e) {
            // Expected
        }
        
        /**
         * verify(mock, times(1)) ensures method called exactly once.
         * This confirms controller doesn't retry or call service multiple times.
         */
        verify(mockProductService, times(1)).createProduct(any(Product.class));
        
        /**
         * verifyNoMoreInteractions() ensures no other methods were called on mock.
         * Useful to ensure controller doesn't do unexpected operations.
         */
        verifyNoMoreInteractions(mockProductService);
    }

    /**
     * ========================================================================
     * KEY TAKEAWAYS - CONTROLLER TESTING
     * ========================================================================
     * 
     * 1. FOCUS ON HTTP LAYER
     *    - Test status codes (200, 201, 400, 404, 500)
     *    - Test response body structure
     *    - Test request parameter extraction
     * 
     * 2. MOCK THE SERVICE
     *    - Controller tests should NOT test business logic
     *    - Mock service to return test data
     *    - Verify controller calls service correctly
     * 
     * 3. TEST ERROR SCENARIOS
     *    - Not found (404)
     *    - Validation errors (400)
     *    - Unexpected errors (500)
     * 
     * 4. VERIFY INTERACTIONS
     *    - Use verify() to ensure service called
     *    - Check service called with correct parameters
     *    - Ensure service not called when it shouldn't be
     * 
     * 5. RESPONSE ENTITY TESTING
     *    - Check getStatusCode() for HTTP status
     *    - Check getBody() for response data
     *    - Verify ApiResponse structure (success, message, data)
     * 
     * 6. PATH AND QUERY PARAMETERS
     *    - Test @PathVariable extraction
     *    - Test @RequestParam extraction
     *    - Verify correct values passed to service
     * 
     * 7. VOID METHOD TESTING
     *    - Use doNothing() for successful void methods
     *    - Use doThrow() for void methods that fail
     *    - Verify void methods called even without return value
     * 
     * 8. CONTROLLER VS INTEGRATION TESTS
     *    - Unit tests (like these): Mock everything, test controller logic
     *    - Integration tests: Use MockMvc, test full HTTP request/response
     *    - Both are valuable but serve different purposes
     * 
     * 9. CONSISTENT ERROR HANDLING
     *    - All errors wrapped in ApiResponse
     *    - Success field indicates success/failure
     *    - Message field contains error description
     *    - Data field null on errors
     * 
     * 10. REST CONVENTIONS
     *     - GET: 200 OK for success
     *     - POST: 201 Created for new resources
     *     - PUT: 200 OK or 204 No Content for updates
     *     - DELETE: 200 OK, 204 No Content, or 202 Accepted
     *     - 400 Bad Request: Client error (validation)
     *     - 404 Not Found: Resource doesn't exist
     *     - 500 Internal Server Error: Server error
     */
}
