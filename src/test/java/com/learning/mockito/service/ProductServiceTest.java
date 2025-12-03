package com.learning.mockito.service;

import com.learning.mockito.entity.Product;
import com.learning.mockito.exception.InsufficientStockException;
import com.learning.mockito.exception.ProductNotFoundException;
import com.learning.mockito.repository.ProductRepository;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * ============================================================================
 * COMPREHENSIVE MOCKITO 2.28.2 TESTING GUIDE
 * ============================================================================
 * 
 * This test class demonstrates ALL major Mockito patterns you'll use when
 * migrating from JMockit to Mockito.
 * 
 * VERSION NOTE: Mockito 2.28.2
 * - Originally planned for 1.9.5, upgraded for Java 17 compatibility
 * - All core API (mock(), when(), verify()) works identically
 * - Annotations (@Mock, @InjectMocks) now available but NOT used here
 * - We use explicit mock() calls for educational clarity
 * 
 * WHAT IS MOCKING?
 * ----------------
 * Mocking replaces real dependencies with "fake" objects that we control.
 * This allows us to test ONE component in isolation without needing the
 * entire application running.
 * 
 * WHY USE MOCKITO?
 * ----------------
 * 1. Isolate the class under test from its dependencies
 * 2. Test without database, network, or file system
 * 3. Simulate error conditions that are hard to reproduce
 * 4. Verify that methods were called with correct parameters
 * 5. Speed up tests (no real I/O operations)
 * 
 * KEY MOCKITO CONCEPTS IN THIS FILE:
 * -----------------------------------
 * 1. Creating mocks with mock()
 * 2. Stubbing return values with when().thenReturn()
 * 3. Verifying method calls with verify()
 * 4. Argument matchers (any(), eq(), anyString(), etc.)
 * 5. Argument capturing with ArgumentCaptor
 * 6. Stubbing void methods with doNothing(), doThrow()
 * 7. Stubbing consecutive calls with multiple thenReturn()
 * 8. Verifying call order with InOrder
 * 9. Verifying number of invocations
 * 10. Custom answers with Answer interface
 * 11. Handling Optional returns
 * 12. Testing exception scenarios
 */
public class ProductServiceTest {

    // ========================================================================
    // STEP 1: DECLARE MOCKS AND THE OBJECT UNDER TEST
    // ========================================================================
    
    /**
     * These are the DEPENDENCIES that ProductService needs.
     * We'll create MOCK versions of these so we can control their behavior.
     * 
     * WHY: ProductService depends on these, but we don't want to test them here.
     * We only want to test ProductService logic in isolation.
     */
    private ProductRepository mockRepository;
    private PriceCalculationService mockPriceCalculator;
    private InventoryNotificationService mockNotificationService;
    
    /**
     * This is the ACTUAL object we're testing - the "System Under Test" (SUT).
     * It will use our mock dependencies.
     */
    private ProductService productService;
    
    /**
     * Test data we'll use across multiple tests
     */
    private Product testProduct;

    // ========================================================================
    // STEP 2: SETUP - RUNS BEFORE EACH TEST
    // ========================================================================
    
    /**
     * @Before runs before EACH test method.
     * 
     * WHAT: Creates fresh mocks and a new service instance for each test.
     * WHY: Ensures tests don't interfere with each other (test isolation).
     * ACCOMPLISHES: Clean slate for every test, preventing cross-test pollution.
     * 
     * NOTE: Mockito 2.28.2 supports @Mock annotations with @RunWith(MockitoJUnitRunner.class),
     * but we use explicit mock() calls here for learning clarity. You see exactly what
     * is being mocked and when, which helps understand the fundamentals.
     */
    @Before
    public void setUp() {
        // ====================================================================
        // MOCKITO PATTERN #1: Creating Mocks with mock()
        // ====================================================================
        /**
         * mock() creates a "fake" object that:
         * - Implements all methods of the given interface/class
         * - Returns null/0/false for all methods by default
         * - Allows us to control what methods return
         * - Tracks all method calls for verification
         * 
         * SYNTAX: ClassName mockObject = mock(ClassName.class);
         * 
         * ALTERNATIVE (not used here for learning): 
         * You could use @Mock annotation with MockitoJUnitRunner in Mockito 2.x+
         */
        mockRepository = mock(ProductRepository.class);
        mockPriceCalculator = mock(PriceCalculationService.class);
        mockNotificationService = mock(InventoryNotificationService.class);
        
        /**
         * Create the REAL ProductService with MOCK dependencies.
         * This is called "Dependency Injection" - we inject mocks instead of real objects.
         */
        productService = new ProductService(
            mockRepository, 
            mockPriceCalculator, 
            mockNotificationService
        );
        
        /**
         * Create test data - a product we'll use in many tests
         */
        testProduct = new Product("Laptop", "Dell XPS 15", 1500.0, 10, "Electronics");
        testProduct.setId(1L);
    }

    // ========================================================================
    // BASIC MOCKITO PATTERNS: Stubbing and Verification
    // ========================================================================

    /**
     * ========================================================================
     * MOCKITO PATTERN #2: Basic Stubbing with when().thenReturn()
     * ========================================================================
     * 
     * WHAT: Define what a mock method should return when called.
     * WHY: Control the behavior of dependencies to test specific scenarios.
     * SYNTAX: when(mockObject.method(args)).thenReturn(value);
     */
    @Test
    public void testGetProductById_Success() {
        // ARRANGE: Set up the test scenario
        Long productId = 1L;
        
        /**
         * STUBBING: Tell the mock what to return
         * 
         * when(mockRepository.findById(productId)) - "When findById is called with productId"
         * .thenReturn(Optional.of(testProduct)) - "Return this value"
         * 
         * Without this stubbing, findById would return null (default for mocks).
         */
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        
        // ACT: Execute the method we're testing
        Product result = productService.getProductById(productId);
        
        // ASSERT: Verify the results
        assertNotNull("Product should not be null", result);
        assertEquals("Should return correct product", testProduct.getId(), result.getId());
        assertEquals("Should return correct name", "Laptop", result.getName());
        
        /**
         * ====================================================================
         * MOCKITO PATTERN #3: Verifying Method Calls with verify()
         * ====================================================================
         * 
         * WHAT: Check that a mock method was called with expected arguments.
         * WHY: Ensure our service actually uses its dependencies correctly.
         * SYNTAX: verify(mockObject).method(args);
         * 
         * This verifies:
         * 1. The method WAS called
         * 2. It was called with the EXACT arguments specified
         */
        verify(mockRepository).findById(productId);
        
        /**
         * This verify() means:
         * "Assert that mockRepository.findById() was called exactly once 
         *  with the argument productId"
         * 
         * If it wasn't called, or was called with different args, test FAILS.
         */
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #4: Testing Exception Scenarios
     * ========================================================================
     * 
     * WHAT: Verify that service throws correct exceptions.
     * WHY: Test error handling paths.
     */
    @Test(expected = ProductNotFoundException.class)
    public void testGetProductById_NotFound_ThrowsException() {
        Long productId = 999L;
        
        /**
         * Stub the repository to return empty Optional (product not found).
         * Optional.empty() represents "no value found".
         */
        when(mockRepository.findById(productId))
            .thenReturn(Optional.empty());
        
        /**
         * This should throw ProductNotFoundException.
         * The (expected = ...) in @Test annotation means test PASSES if exception is thrown.
         */
        productService.getProductById(productId);
        
        // If we reach here, test FAILS because exception wasn't thrown
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #5: Argument Matchers
     * ========================================================================
     * 
     * WHAT: Use placeholders instead of exact values in stubbing/verification.
     * WHY: Sometimes we don't care about exact argument values.
     * 
     * COMMON MATCHERS:
     * - any() - matches any object
     * - anyString() - matches any String
     * - anyInt() / anyLong() / anyDouble() - matches any number
     * - eq(value) - matches exact value (use with other matchers)
     * - isNull() / isNotNull() - matches null or non-null
     */
    @Test
    public void testCreateProduct_UsesAnyMatcher() {
        /**
         * any(Product.class) means "any Product object"
         * 
         * WHY USE THIS: We don't care what exact Product is passed,
         * we just want to stub the save() method for any Product.
         */
        when(mockRepository.save(any(Product.class)))
            .thenReturn(testProduct);
        
        Product newProduct = new Product("Mouse", "Logitech", 50.0, 100, "Accessories");
        Product result = productService.createProduct(newProduct);
        
        assertNotNull(result);
        
        /**
         * Verify save was called with ANY Product object.
         * Could also use verify(mockRepository).save(newProduct) for exact match.
         */
        verify(mockRepository).save(any(Product.class));
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #6: Argument Captor
     * ========================================================================
     * 
     * WHAT: Capture arguments passed to mock methods for inspection.
     * WHY: When we want to verify specific properties of passed arguments.
     * 
     * This is VERY useful when you can't use equals() to verify.
     */
    @Test
    public void testCreateProduct_CapturesAndVerifiesArgument() {
        /**
         * STEP 1: Create an ArgumentCaptor
         * This will "capture" the Product passed to save()
         */
        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        
        /**
         * STEP 2: Stub the method
         */
        when(mockRepository.save(any(Product.class)))
            .thenReturn(testProduct);
        
        /**
         * STEP 3: Execute the test
         */
        Product newProduct = new Product("Mouse", "Logitech", 50.0, 100, "Accessories");
        productService.createProduct(newProduct);
        
        /**
         * STEP 4: Verify and CAPTURE the argument
         * 
         * verify() with captor.capture() means:
         * "Verify save() was called AND capture the argument that was passed"
         */
        verify(mockRepository).save(productCaptor.capture());
        
        /**
         * STEP 5: Get the captured value and assert on it
         * 
         * Now we have the ACTUAL Product object that was passed to save()
         * and can verify its properties individually.
         */
        Product capturedProduct = productCaptor.getValue();
        assertEquals("Captured product should have correct name", 
            "Mouse", capturedProduct.getName());
        assertEquals("Captured product should have correct price", 
            Double.valueOf(50.0), capturedProduct.getPrice());
        
        /**
         * WHY THIS IS USEFUL:
         * - Can verify individual fields of complex objects
         * - Can check objects that don't have proper equals()
         * - Can verify transformations applied to arguments
         */
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #7: Stubbing Void Methods
     * ========================================================================
     * 
     * WHAT: Control behavior of methods that return void.
     * WHY: void methods can't use when().thenReturn(), need different syntax.
     * 
     * SYNTAX: 
     * - doNothing().when(mock).voidMethod()  -- method does nothing (default)
     * - doThrow(exception).when(mock).voidMethod()  -- method throws exception
     */
    @Test
    public void testPurchaseProduct_WithLowStock_NotifiesService() {
        Long productId = 1L;
        int purchaseQuantity = 5;
        
        // Product starts with 10 items, after purchasing 5, will have 5 left
        testProduct.setQuantity(10);
        
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        
        when(mockRepository.save(any(Product.class)))
            .thenReturn(testProduct);
        
        /**
         * STUBBING VOID METHOD: doNothing()
         * 
         * This says: "When notifyLowStock() is called, do nothing (don't throw exception)"
         * 
         * In Mockito, void methods do nothing by default, so this is often optional.
         * But it makes intent explicit and allows us to verify() later.
         */
        doNothing().when(mockNotificationService).notifyLowStock(any(Product.class));
        
        // Execute the purchase (this reduces quantity from 10 to 5)
        productService.purchaseProduct(productId, purchaseQuantity);
        
        // After purchase, quantity is 5, which is < 10, so notification should be sent
        
        /**
         * VERIFY VOID METHOD WAS CALLED
         * 
         * Even though method returns void, we can verify it was invoked.
         * This ensures side effects (like notifications) actually happen.
         */
        verify(mockNotificationService).notifyLowStock(any(Product.class));
        
        /**
         * Also verify the product was saved with reduced quantity
         */
        verify(mockRepository).save(any(Product.class));
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #8: Stubbing Void Methods to Throw Exceptions
     * ========================================================================
     * 
     * WHAT: Make a void method throw an exception.
     * WHY: Test error handling when dependencies fail.
     */
    @Test(expected = RuntimeException.class)
    public void testVoidMethodThrowsException() {
        /**
         * doThrow().when() syntax for void methods that should throw exceptions
         * 
         * This says: "When notifyLowStock() is called, throw RuntimeException"
         */
        doThrow(new RuntimeException("Notification service down"))
            .when(mockNotificationService)
            .notifyLowStock(any(Product.class));
        
        // This would throw if notification is called
        Product product = new Product("Test", "Test", 100.0, 5, "Test");
        mockNotificationService.notifyLowStock(product);
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #9: Multiple Return Values (Consecutive Calls)
     * ========================================================================
     * 
     * WHAT: Stub a method to return different values on consecutive calls.
     * WHY: Test behavior when method is called multiple times.
     * 
     * SYNTAX: when(method()).thenReturn(value1).thenReturn(value2).thenReturn(value3);
     * OR: when(method()).thenReturn(value1, value2, value3);
     */
    @Test
    public void testMultipleReturnValues() {
        /**
         * First call returns Optional.empty()
         * Second call returns Optional.of(testProduct)
         */
        when(mockRepository.findById(1L))
            .thenReturn(Optional.empty())
            .thenReturn(Optional.of(testProduct));
        
        // First call - returns empty
        Optional<Product> firstCall = mockRepository.findById(1L);
        assertFalse("First call should return empty", firstCall.isPresent());
        
        // Second call - returns product
        Optional<Product> secondCall = mockRepository.findById(1L);
        assertTrue("Second call should return product", secondCall.isPresent());
        
        /**
         * Alternative syntax (both do the same thing):
         */
        when(mockRepository.findById(2L))
            .thenReturn(Optional.empty(), Optional.of(testProduct));
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #10: Verification with Times
     * ========================================================================
     * 
     * WHAT: Verify how many times a method was called.
     * WHY: Ensure methods are called correct number of times (not too many/few).
     * 
     * MODIFIERS:
     * - times(n) - called exactly n times
     * - never() - never called
     * - atLeastOnce() - called one or more times
     * - atLeast(n) - called at least n times
     * - atMost(n) - called at most n times
     */
    @Test
    public void testVerificationWithTimes() {
        when(mockRepository.findById(1L))
            .thenReturn(Optional.of(testProduct));
        
        // Call the method 3 times
        productService.getProductById(1L);
        productService.getProductById(1L);
        productService.getProductById(1L);
        
        /**
         * Verify findById was called exactly 3 times
         */
        verify(mockRepository, times(3)).findById(1L);
        
        /**
         * Verify findById was called at least twice
         */
        verify(mockRepository, atLeast(2)).findById(1L);
        
        /**
         * Verify findById was called at most 5 times
         */
        verify(mockRepository, atMost(5)).findById(1L);
    }

    @Test
    public void testVerifyNeverCalled() {
        // Don't call any methods
        
        /**
         * Verify that findById was NEVER called
         * Useful to ensure certain code paths aren't executed
         */
        verify(mockRepository, never()).findById(any(Long.class));
        verify(mockRepository, never()).save(any(Product.class));
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #11: InOrder Verification
     * ========================================================================
     * 
     * WHAT: Verify methods were called in a specific ORDER.
     * WHY: Some operations must happen in sequence (e.g., validate then save).
     * 
     * This is critical for testing workflows with multiple steps.
     */
    @Test
    public void testPurchaseProduct_CallsMethodsInCorrectOrder() {
        Long productId = 1L;
        testProduct.setQuantity(15);
        
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        when(mockRepository.save(any(Product.class)))
            .thenReturn(testProduct);
        doNothing().when(mockNotificationService).notifyLowStock(any(Product.class));
        
        // Execute
        productService.purchaseProduct(productId, 7);
        
        /**
         * CREATE INORDER VERIFIER
         * 
         * Pass all mocks whose order we want to verify
         */
        InOrder inOrder = inOrder(mockRepository, mockNotificationService);
        
        /**
         * VERIFY CALLS IN ORDER
         * 
         * These verifications must match the order calls actually happened.
         * If wrong order, test FAILS.
         */
        inOrder.verify(mockRepository).findById(productId);  // Called first
        inOrder.verify(mockRepository).save(any(Product.class));  // Called second
        inOrder.verify(mockNotificationService).notifyLowStock(any(Product.class));  // Called third
        
        /**
         * WHY THIS MATTERS:
         * - Must fetch product BEFORE modifying it
         * - Must modify product BEFORE saving it
         * - Must save BEFORE notifying
         * If these happen out of order, business logic is broken!
         */
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #12: Custom Answer with Answer Interface
     * ========================================================================
     * 
     * WHAT: Implement complex stubbing logic with custom behavior.
     * WHY: Sometimes return values depend on the input arguments dynamically.
     * 
     * This is advanced but powerful for complex scenarios.
     */
    @Test
    public void testWithCustomAnswer() {
        /**
         * Answer<T> interface lets us write custom logic for stubbing.
         * 
         * T is the return type of the method we're stubbing.
         * answer() method receives InvocationOnMock with argument details.
         */
        when(mockRepository.save(any(Product.class)))
            .thenAnswer(new Answer<Product>() {
                @Override
                public Product answer(InvocationOnMock invocation) throws Throwable {
                    /**
                     * Get the argument that was passed to save()
                     * getArguments()[0] = first argument
                     * getArguments()[1] = second argument (if exists)
                     */
                    Product passedProduct = (Product) invocation.getArguments()[0];
                    
                    /**
                     * Custom logic: Set an ID and return the product
                     * This simulates database auto-generating an ID
                     */
                    passedProduct.setId(100L);
                    return passedProduct;
                }
            });
        
        Product newProduct = new Product("Test Product", "Description", 99.0, 10, "Test");
        Product result = productService.createProduct(newProduct);
        
        /**
         * Verify that the returned product has the ID we set in Answer
         */
        assertEquals("Answer should have set the ID", 
            Long.valueOf(100L), result.getId());
        
        /**
         * WHY USE ANSWER:
         * - Compute return values based on input
         * - Simulate complex dependency behavior
         * - Validate arguments and throw custom exceptions
         * - Perform side effects during stubbing
         */
    }

    /**
     * ========================================================================
     * MOCKITO PATTERN #13: Mixing Argument Matchers
     * ========================================================================
     * 
     * IMPORTANT RULE: If you use ANY matcher, you must use matchers for ALL arguments!
     * 
     * WRONG: when(mock.method(any(), 5))  -- Can't mix matcher with literal
     * RIGHT: when(mock.method(any(), eq(5)))  -- Use eq() for literal values
     */
    @Test
    public void testMixingMatchers() {
        /**
         * Imagine a method: boolean transfer(Product from, Product to, int quantity)
         * 
         * If we want to match any product for 'from' but specific value for quantity:
         * Must use eq() to wrap the literal value!
         */
        
        // This example uses price calculator with two parameters
        when(mockPriceCalculator.calculateDiscountedPrice(anyDouble(), eq(10.0)))
            .thenReturn(90.0);
        
        /**
         * This stub matches:
         * - ANY double for first parameter
         * - EXACTLY 10.0 for second parameter
         */
        
        double result = mockPriceCalculator.calculateDiscountedPrice(100.0, 10.0);
        assertEquals(90.0, result, 0.01);
    }

    /**
     * ========================================================================
     * REAL-WORLD COMPLEX TEST: Purchase Product
     * ========================================================================
     * 
     * This demonstrates multiple Mockito patterns working together in a
     * realistic test scenario.
     */
    @Test
    public void testPurchaseProduct_CompleteWorkflow() {
        // ARRANGE: Setup test data and stubs
        Long productId = 1L;
        int purchaseQuantity = 5;
        testProduct.setQuantity(10);
        testProduct.setActive(true);
        
        // Stub repository calls
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        when(mockRepository.save(any(Product.class)))
            .thenReturn(testProduct);
        
        // Stub void notification method
        doNothing().when(mockNotificationService).notifyLowStock(any(Product.class));
        
        // ACT: Execute the method under test
        productService.purchaseProduct(productId, purchaseQuantity);
        
        // ASSERT: Verify results and interactions
        
        // Verify product quantity was reduced
        assertEquals("Quantity should be reduced", 
            Integer.valueOf(5), testProduct.getQuantity());
        
        // Verify repository interactions
        verify(mockRepository).findById(productId);
        verify(mockRepository).save(any(Product.class));
        
        // Verify notification was sent (quantity 5 < 10)
        verify(mockNotificationService).notifyLowStock(any(Product.class));
        
        // Verify order of operations
        InOrder inOrder = inOrder(mockRepository, mockNotificationService);
        inOrder.verify(mockRepository).findById(productId);
        inOrder.verify(mockRepository).save(any(Product.class));
        inOrder.verify(mockNotificationService).notifyLowStock(any(Product.class));
    }

    /**
     * ========================================================================
     * TEST: Exception Handling in Purchase
     * ========================================================================
     */
    @Test(expected = InsufficientStockException.class)
    public void testPurchaseProduct_InsufficientStock_ThrowsException() {
        Long productId = 1L;
        testProduct.setQuantity(3);  // Only 3 in stock
        testProduct.setActive(true);
        
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        
        // Try to purchase 5 when only 3 available
        productService.purchaseProduct(productId, 5);
        
        // Should throw InsufficientStockException
        // Notification should NOT be called
        verify(mockNotificationService, never()).notifyLowStock(any(Product.class));
    }

    @Test(expected = IllegalStateException.class)
    public void testPurchaseProduct_InactiveProduct_ThrowsException() {
        Long productId = 1L;
        testProduct.setActive(false);  // Product is inactive
        testProduct.setQuantity(10);
        
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        
        // Try to purchase inactive product
        productService.purchaseProduct(productId, 5);
        
        // Should throw IllegalStateException
    }

    /**
     * ========================================================================
     * TEST: Apply Discount with Multiple Dependencies
     * ========================================================================
     */
    @Test
    public void testApplyDiscount() {
        Long productId = 1L;
        double originalPrice = 1000.0;
        double discountPercentage = 20.0;
        double discountedPrice = 800.0;
        
        testProduct.setPrice(originalPrice);
        
        // Stub repository
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        when(mockRepository.save(any(Product.class)))
            .thenReturn(testProduct);
        
        // Stub price calculator
        when(mockPriceCalculator.calculateDiscountedPrice(originalPrice, discountPercentage))
            .thenReturn(discountedPrice);
        
        // Execute
        Product result = productService.applyDiscount(productId, discountPercentage);
        
        // Verify price calculator was called with correct arguments
        verify(mockPriceCalculator).calculateDiscountedPrice(originalPrice, discountPercentage);
        
        // Verify product was saved
        verify(mockRepository).save(any(Product.class));
        
        // Verify price was updated
        assertEquals("Price should be updated", 
            Double.valueOf(discountedPrice), result.getPrice());
    }

    /**
     * ========================================================================
     * TEST: List Operations
     * ========================================================================
     */
    @Test
    public void testGetAllProducts() {
        List<Product> products = Arrays.asList(
            new Product("Laptop", "Dell", 1500.0, 10, "Electronics"),
            new Product("Mouse", "Logitech", 50.0, 100, "Accessories"),
            new Product("Keyboard", "Corsair", 150.0, 50, "Accessories")
        );
        
        when(mockRepository.findAll()).thenReturn(products);
        
        List<Product> result = productService.getAllProducts();
        
        assertEquals("Should return all products", 3, result.size());
        verify(mockRepository).findAll();
    }

    @Test
    public void testGetProductsByCategory() {
        String category = "Electronics";
        List<Product> electronics = Arrays.asList(
            new Product("Laptop", "Dell", 1500.0, 10, category),
            new Product("Phone", "Samsung", 800.0, 20, category)
        );
        
        when(mockRepository.findByCategory(category))
            .thenReturn(electronics);
        
        List<Product> result = productService.getProductsByCategory(category);
        
        assertEquals("Should return products in category", 2, result.size());
        verify(mockRepository).findByCategory(category);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetProductsByCategory_NullCategory_ThrowsException() {
        productService.getProductsByCategory(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetProductsByCategory_EmptyCategory_ThrowsException() {
        productService.getProductsByCategory("   ");
    }

    /**
     * ========================================================================
     * TEST: Update Product
     * ========================================================================
     */
    @Test
    public void testUpdateProduct() {
        Long productId = 1L;
        Product updatedData = new Product(
            "Updated Laptop", 
            "Updated Description", 
            1800.0, 
            15, 
            "Electronics"
        );
        
        when(mockRepository.findById(productId))
            .thenReturn(Optional.of(testProduct));
        when(mockRepository.save(any(Product.class)))
            .thenReturn(testProduct);
        
        Product result = productService.updateProduct(productId, updatedData);
        
        // Verify original product was updated
        assertEquals("Name should be updated", "Updated Laptop", testProduct.getName());
        assertEquals("Price should be updated", Double.valueOf(1800.0), testProduct.getPrice());
        
        // Verify save was called
        verify(mockRepository).save(testProduct);
    }

    /**
     * ========================================================================
     * TEST: Delete Product
     * ========================================================================
     */
    @Test
    public void testDeleteProduct() {
        Long productId = 1L;
        
        when(mockRepository.existsById(productId)).thenReturn(true);
        doNothing().when(mockRepository).deleteById(productId);
        
        productService.deleteProduct(productId);
        
        verify(mockRepository).existsById(productId);
        verify(mockRepository).deleteById(productId);
    }

    @Test(expected = ProductNotFoundException.class)
    public void testDeleteProduct_NotFound_ThrowsException() {
        Long productId = 999L;
        
        when(mockRepository.existsById(productId)).thenReturn(false);
        
        productService.deleteProduct(productId);
    }

    /**
     * ========================================================================
     * KEY TAKEAWAYS - MOCKITO PATTERNS SUMMARY
     * ========================================================================
     * 
     * 1. CREATING MOCKS
     *    - mock(ClassName.class) creates mock objects
     * 
     * 2. STUBBING BEHAVIOR
     *    - when(mock.method()).thenReturn(value) - return value
     *    - when(mock.method()).thenThrow(exception) - throw exception
     *    - doNothing().when(mock).voidMethod() - stub void methods
     *    - doThrow().when(mock).voidMethod() - void method throws exception
     * 
     * 3. VERIFICATION
     *    - verify(mock).method() - verify method was called once
     *    - verify(mock, times(n)).method() - called exactly n times
     *    - verify(mock, never()).method() - never called
     *    - verify(mock, atLeast(n)).method() - at least n times
     * 
     * 4. ARGUMENT MATCHING
     *    - any() - any object
     *    - anyString(), anyInt(), anyLong() - any primitive/String
     *    - eq(value) - exact value (use with other matchers)
     *    - ArgumentCaptor - capture and inspect arguments
     * 
     * 5. ADVANCED PATTERNS
     *    - InOrder - verify call order
     *    - Answer - custom stubbing logic
     *    - Multiple thenReturn() - different values for consecutive calls
     * 
     * 6. TESTING STRATEGY
     *    - Arrange: Set up mocks and test data
     *    - Act: Execute the method under test
     *    - Assert: Verify results and mock interactions
     * 
     * 7. WHAT TO MOCK
     *    - External dependencies (database, network, file system)
     *    - Other services/components
     *    - Complex objects you don't want to construct
     * 
     * 8. WHAT NOT TO MOCK
     *    - Simple data objects (entities, DTOs)
     *    - The class you're testing itself
     *    - Value objects with no dependencies
     */
}
