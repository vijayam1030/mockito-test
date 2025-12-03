package com.learning.mockito.entity;

import org.junit.Before;
import org.junit.Test;

import java.time.LocalDateTime;

import static org.junit.Assert.*;

/**
 * ============================================================================
 * ENTITY TESTS - Testing Plain Java Objects (POJOs)
 * ============================================================================
 * 
 * Entity tests typically DON'T need Mockito because entities are simple POJOs.
 * We test:
 * 1. Constructors and initialization
 * 2. Getters and setters
 * 3. Business logic methods within the entity
 * 4. equals() and hashCode() methods
 * 5. Edge cases and validation logic
 * 
 * NO MOCKING NEEDED HERE - Just plain JUnit assertions!
 */
public class ProductTest {

    // We'll create a fresh product before each test
    private Product product;

    /**
     * @Before annotation means this method runs BEFORE EACH test method.
     * 
     * WHY: Sets up a clean state for each test to avoid test interdependence.
     * WHAT: Creates a new Product instance with known values.
     * ACCOMPLISHES: Test isolation - each test starts with fresh data.
     */
    @Before
    public void setUp() {
        product = new Product("Laptop", "Dell XPS 15", 1500.0, 10, "Electronics");
    }

    /**
     * TEST 1: Testing Constructor and Default Values
     * 
     * WHY: Verify that object is created correctly with expected defaults.
     * WHAT: Check that all fields are initialized properly.
     * ACCOMPLISHES: Ensures constructor works and default values (like 'active') are set.
     */
    @Test
    public void testConstructorSetsFieldsCorrectly() {
        // Assert that fields match what we passed to constructor
        assertEquals("Laptop", product.getName());
        assertEquals("Dell XPS 15", product.getDescription());
        assertEquals(Double.valueOf(1500.0), product.getPrice());
        assertEquals(Integer.valueOf(10), product.getQuantity());
        assertEquals("Electronics", product.getCategory());
        
        // Assert default values are set correctly
        assertTrue("New product should be active by default", product.getActive());
        assertNotNull("Created date should be set", product.getCreatedAt());
        assertNotNull("Updated date should be set", product.getUpdatedAt());
    }

    /**
     * TEST 2: Testing Default Constructor
     * 
     * WHY: JPA requires a no-arg constructor. We verify it works.
     * WHAT: Create product using default constructor.
     * ACCOMPLISHES: Ensures JPA can instantiate entities.
     */
    @Test
    public void testDefaultConstructor() {
        Product emptyProduct = new Product();
        
        // Default constructor should set default values
        assertTrue("Default active should be true", emptyProduct.getActive());
        assertNotNull("CreatedAt should be initialized", emptyProduct.getCreatedAt());
        assertNotNull("UpdatedAt should be initialized", emptyProduct.getUpdatedAt());
    }

    /**
     * TEST 3: Testing Getters and Setters
     * 
     * WHY: Ensure data can be properly read and written.
     * WHAT: Use setters to change values, then verify with getters.
     * ACCOMPLISHES: Validates basic property access works correctly.
     */
    @Test
    public void testGettersAndSetters() {
        product.setName("Updated Laptop");
        product.setPrice(1800.0);
        product.setQuantity(5);
        product.setActive(false);
        
        assertEquals("Updated Laptop", product.getName());
        assertEquals(Double.valueOf(1800.0), product.getPrice());
        assertEquals(Integer.valueOf(5), product.getQuantity());
        assertFalse(product.getActive());
    }

    /**
     * TEST 4: Testing isInStock() Business Logic
     * 
     * WHY: Verify business logic correctly identifies stock availability.
     * WHAT: Test different quantity scenarios.
     * ACCOMPLISHES: Ensures stock check works for various edge cases.
     */
    @Test
    public void testIsInStock_WithPositiveQuantity_ReturnsTrue() {
        product.setQuantity(5);
        assertTrue("Product with quantity > 0 should be in stock", product.isInStock());
    }

    @Test
    public void testIsInStock_WithZeroQuantity_ReturnsFalse() {
        product.setQuantity(0);
        assertFalse("Product with quantity = 0 should not be in stock", product.isInStock());
    }

    @Test
    public void testIsInStock_WithNullQuantity_ReturnsFalse() {
        product.setQuantity(null);
        assertFalse("Product with null quantity should not be in stock", product.isInStock());
    }

    /**
     * TEST 5: Testing isAvailable() Business Logic
     * 
     * WHY: Verify that availability depends on BOTH active status AND stock.
     * WHAT: Test all combinations of active/inactive and in-stock/out-of-stock.
     * ACCOMPLISHES: Validates compound business rule implementation.
     */
    @Test
    public void testIsAvailable_ActiveAndInStock_ReturnsTrue() {
        product.setActive(true);
        product.setQuantity(10);
        assertTrue("Active product with stock should be available", product.isAvailable());
    }

    @Test
    public void testIsAvailable_InactiveProduct_ReturnsFalse() {
        product.setActive(false);
        product.setQuantity(10);
        assertFalse("Inactive product should not be available", product.isAvailable());
    }

    @Test
    public void testIsAvailable_ActiveButOutOfStock_ReturnsFalse() {
        product.setActive(true);
        product.setQuantity(0);
        assertFalse("Product without stock should not be available", product.isAvailable());
    }

    /**
     * TEST 6: Testing reduceQuantity() - Happy Path
     * 
     * WHY: Verify quantity reduction works correctly.
     * WHAT: Reduce quantity and check the result.
     * ACCOMPLISHES: Tests normal operation of inventory reduction.
     */
    @Test
    public void testReduceQuantity_ValidAmount_ReducesCorrectly() {
        product.setQuantity(10);
        product.reduceQuantity(3);
        
        assertEquals("Quantity should be reduced by 3", 
            Integer.valueOf(7), product.getQuantity());
    }

    /**
     * TEST 7: Testing reduceQuantity() - Error Cases
     * 
     * WHY: Ensure proper validation and error handling.
     * WHAT: Try to reduce by negative or excessive amounts.
     * ACCOMPLISHES: Validates business rules and prevents invalid operations.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testReduceQuantity_NegativeAmount_ThrowsException() {
        // expected = IllegalArgumentException.class means:
        // "This test PASSES if this exception is thrown"
        // WHY: We want to ensure negative reductions are rejected
        product.reduceQuantity(-5);
        // If we reach here without exception, test FAILS
    }

    @Test(expected = IllegalStateException.class)
    public void testReduceQuantity_InsufficientQuantity_ThrowsException() {
        product.setQuantity(5);
        // Trying to reduce by more than available should throw exception
        product.reduceQuantity(10);
    }

    /**
     * TEST 8: Testing increaseQuantity() - Happy Path
     * 
     * WHY: Verify restocking functionality works.
     * WHAT: Add to quantity and verify result.
     * ACCOMPLISHES: Tests inventory increase operation.
     */
    @Test
    public void testIncreaseQuantity_ValidAmount_IncreasesCorrectly() {
        product.setQuantity(10);
        product.increaseQuantity(5);
        
        assertEquals("Quantity should increase by 5", 
            Integer.valueOf(15), product.getQuantity());
    }

    /**
     * TEST 9: Testing increaseQuantity() - Error Case
     * 
     * WHY: Prevent invalid increases.
     * WHAT: Try to increase by negative amount.
     * ACCOMPLISHES: Validates input validation.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testIncreaseQuantity_NegativeAmount_ThrowsException() {
        product.increaseQuantity(-5);
    }

    /**
     * TEST 10: Testing calculateTotalValue()
     * 
     * WHY: Verify inventory value calculation is correct.
     * WHAT: Calculate price * quantity.
     * ACCOMPLISHES: Tests mathematical operations in entity.
     */
    @Test
    public void testCalculateTotalValue() {
        product.setPrice(100.0);
        product.setQuantity(5);
        
        Double totalValue = product.calculateTotalValue();
        
        assertEquals("Total value should be price * quantity", 
            Double.valueOf(500.0), totalValue);
    }

    /**
     * TEST 11: Testing equals() Method
     * 
     * WHY: Entities often need comparison, especially in collections.
     * WHAT: Compare products based on ID.
     * ACCOMPLISHES: Ensures entity equality works correctly.
     */
    @Test
    public void testEquals_SameId_ReturnsTrue() {
        Product product1 = new Product("Laptop", "Dell", 1500.0, 10, "Electronics");
        Product product2 = new Product("Mouse", "Logitech", 50.0, 100, "Accessories");
        
        product1.setId(1L);
        product2.setId(1L);
        
        // Even though products have different data, same ID means equal
        assertEquals("Products with same ID should be equal", product1, product2);
    }

    @Test
    public void testEquals_DifferentId_ReturnsFalse() {
        Product product1 = new Product("Laptop", "Dell", 1500.0, 10, "Electronics");
        Product product2 = new Product("Laptop", "Dell", 1500.0, 10, "Electronics");
        
        product1.setId(1L);
        product2.setId(2L);
        
        // Same data but different IDs means not equal
        assertNotEquals("Products with different IDs should not be equal", product1, product2);
    }

    @Test
    public void testEquals_NullComparison_ReturnsFalse() {
        assertNotEquals("Product should not equal null", product, null);
    }

    @Test
    public void testEquals_SameInstance_ReturnsTrue() {
        assertEquals("Product should equal itself", product, product);
    }

    /**
     * TEST 12: Testing hashCode() Consistency
     * 
     * WHY: Objects used in HashMaps/HashSets must have consistent hashCode.
     * WHAT: Verify hashCode is based on ID.
     * ACCOMPLISHES: Ensures products can be used in hash-based collections.
     */
    @Test
    public void testHashCode_ConsistentWithEquals() {
        Product product1 = new Product("Laptop", "Dell", 1500.0, 10, "Electronics");
        Product product2 = new Product("Mouse", "Logitech", 50.0, 100, "Accessories");
        
        product1.setId(1L);
        product2.setId(1L);
        
        // Equal objects MUST have equal hash codes
        assertEquals("Equal products must have same hashCode", 
            product1.hashCode(), product2.hashCode());
    }

    /**
     * TEST 13: Testing toString() Method
     * 
     * WHY: Useful for logging and debugging.
     * WHAT: Verify string representation contains key fields.
     * ACCOMPLISHES: Ensures meaningful string output for debugging.
     */
    @Test
    public void testToString_ContainsKeyInformation() {
        product.setId(1L);
        String productString = product.toString();
        
        // toString should contain important fields
        assertTrue("toString should contain product name", 
            productString.contains("Laptop"));
        assertTrue("toString should contain product ID", 
            productString.contains("1"));
        assertTrue("toString should contain price", 
            productString.contains("1500"));
    }

    /**
     * TEST 14: Testing Edge Case - Boundary Values
     * 
     * WHY: Edge cases often reveal bugs.
     * WHAT: Test with extreme values (0, very large numbers).
     * ACCOMPLISHES: Ensures robustness with unusual inputs.
     */
    @Test
    public void testReduceQuantity_ToZero_Works() {
        product.setQuantity(10);
        product.reduceQuantity(10);
        
        assertEquals("Should be able to reduce to exactly zero", 
            Integer.valueOf(0), product.getQuantity());
    }

    @Test
    public void testLargeQuantityValues() {
        product.setQuantity(Integer.MAX_VALUE);
        assertTrue("Should handle maximum integer value", 
            product.getQuantity() > 0);
    }

    /**
     * ============================================================================
     * KEY TAKEAWAYS FOR ENTITY TESTING:
     * ============================================================================
     * 
     * 1. NO MOCKITO NEEDED: Entities are POJOs, test them directly
     * 2. Test constructors, getters/setters thoroughly
     * 3. Focus on business logic methods (isInStock, reduceQuantity, etc.)
     * 4. Test edge cases (null, zero, negative values)
     * 5. Verify equals/hashCode if entities will be in collections
     * 6. Use @Before for test setup to keep tests DRY (Don't Repeat Yourself)
     * 7. Use (expected = Exception.class) to test exception handling
     * 8. Use descriptive test names that explain the scenario
     * 9. Each test should test ONE thing (Single Responsibility)
     * 10. Use assertions that give meaningful failure messages
     */
}
