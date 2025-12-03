# Mockito 1.9.5 Complete Patterns Guide

## 📚 Table of Contents
1. [Basic Patterns](#basic-patterns)
2. [Stubbing Patterns](#stubbing-patterns)
3. [Verification Patterns](#verification-patterns)
4. [Argument Matching](#argument-matching)
5. [Advanced Patterns](#advanced-patterns)
6. [Common Mistakes](#common-mistakes)

---

## Basic Patterns

### 1. Creating Mocks
```java
// Create a mock object
ProductRepository mockRepo = mock(ProductRepository.class);
ProductService mockService = mock(ProductService.class);

// In Mockito 1.9.5, you MUST use mock() in setUp()
// NO @Mock annotations available in this version
@Before
public void setUp() {
    mockRepository = mock(ProductRepository.class);
    productService = new ProductService(mockRepository);
}
```

### 2. Basic Stubbing (when...thenReturn)
```java
// Stub a method to return a value
when(mockRepo.findById(1L))
    .thenReturn(Optional.of(product));

// Stub with multiple arguments
when(mockCalculator.calculate(100.0, 10.0))
    .thenReturn(90.0);

// Stub to return different values on consecutive calls
when(mockRepo.findById(1L))
    .thenReturn(Optional.of(product))      // First call
    .thenReturn(Optional.empty())          // Second call
    .thenReturn(Optional.of(anotherProduct)); // Third call

// Alternative syntax (same result)
when(mockRepo.findById(1L))
    .thenReturn(
        Optional.of(product),
        Optional.empty(),
        Optional.of(anotherProduct)
    );
```

### 3. Basic Verification
```java
// Verify a method was called once (default)
verify(mockRepo).save(product);

// Verify method was called with specific argument
verify(mockRepo).findById(1L);

// Verify method was never called
verify(mockRepo, never()).delete(any());
```

---

## Stubbing Patterns

### 4. Stubbing Exceptions
```java
// Stub method to throw exception
when(mockRepo.findById(999L))
    .thenThrow(new ProductNotFoundException("Not found"));

// Stub with exception class
when(mockRepo.findById(anyLong()))
    .thenThrow(RuntimeException.class);
```

### 5. Stubbing Void Methods
```java
// Void method does nothing (default behavior)
doNothing()
    .when(mockNotificationService)
    .notifyUser(any(Product.class));

// Void method throws exception
doThrow(new RuntimeException("Service down"))
    .when(mockNotificationService)
    .notifyUser(any(Product.class));

// IMPORTANT: Use do*().when() syntax for void methods
// NOT when().then*() (that's for methods with return values)
```

### 6. Stubbing with Custom Answer
```java
// Complex stubbing with custom logic
when(mockRepo.save(any(Product.class)))
    .thenAnswer(new Answer<Product>() {
        @Override
        public Product answer(InvocationOnMock invocation) throws Throwable {
            // Get the argument passed to save()
            Product passedProduct = (Product) invocation.getArguments()[0];
            
            // Custom logic: simulate database ID generation
            passedProduct.setId(100L);
            
            // Return the modified product
            return passedProduct;
        }
    });

// Access arguments by index
Object firstArg = invocation.getArguments()[0];
Object secondArg = invocation.getArguments()[1];
```

---

## Verification Patterns

### 7. Verification with Times
```java
// Verify called exactly once (default)
verify(mockRepo).save(product);

// Verify called exactly n times
verify(mockRepo, times(3)).findById(1L);

// Verify never called
verify(mockRepo, never()).delete(any());

// Verify called at least once
verify(mockRepo, atLeastOnce()).save(any());

// Verify called at least n times
verify(mockRepo, atLeast(2)).findAll();

// Verify called at most n times
verify(mockRepo, atMost(5)).findById(anyLong());
```

### 8. InOrder Verification (Call Sequence)
```java
// Create InOrder verifier for multiple mocks
InOrder inOrder = inOrder(mockRepo, mockNotificationService);

// Verify methods called in this exact order
inOrder.verify(mockRepo).findById(1L);
inOrder.verify(mockRepo).save(any(Product.class));
inOrder.verify(mockNotificationService).notifyUser(any());

// If methods called in different order, test FAILS
```

### 9. Verification Timeout (for async operations)
```java
// Verify method called within timeout (not commonly used in 1.9.5)
verify(mockRepo, timeout(1000)).save(product);

// Verify with times and timeout
verify(mockRepo, timeout(1000).times(2)).save(any());
```

---

## Argument Matching

### 10. Basic Argument Matchers
```java
// Match any object
verify(mockRepo).save(any());
verify(mockRepo).save(any(Product.class));

// Match any primitive
when(mockService.calculate(anyInt(), anyDouble()))
    .thenReturn(100.0);

// Common matchers
any()           // Any object
anyString()     // Any String
anyInt()        // Any int
anyLong()       // Any long
anyDouble()     // Any double
anyBoolean()    // Any boolean
anyList()       // Any List
anyMap()        // Any Map
anyCollection() // Any Collection

// Match null or not null
verify(mockRepo).save(isNull());
verify(mockRepo).save(isNotNull());
verify(mockRepo).save(notNull());
```

### 11. Exact Value Matching with eq()
```java
// CRITICAL RULE: If you use ANY matcher, ALL arguments must use matchers!

// WRONG - mixing matcher with literal
when(mockCalculator.calculate(any(), 10.0))  // COMPILATION ERROR!
    .thenReturn(90.0);

// CORRECT - use eq() for exact values
when(mockCalculator.calculate(any(), eq(10.0)))
    .thenReturn(90.0);

// CORRECT - all literals (no matchers)
when(mockCalculator.calculate(100.0, 10.0))
    .thenReturn(90.0);

// More examples
verify(mockRepo).update(eq(1L), any(Product.class));
verify(mockService).process(anyString(), eq("category"), eq(100));
```

### 12. Argument Captor (Capture and Inspect)
```java
// Step 1: Create ArgumentCaptor
ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);

// Step 2: Execute the method
productService.createProduct(newProduct);

// Step 3: Verify and capture the argument
verify(mockRepo).save(productCaptor.capture());

// Step 4: Get captured value and assert
Product capturedProduct = productCaptor.getValue();
assertEquals("Expected Name", capturedProduct.getName());
assertEquals(100.0, capturedProduct.getPrice(), 0.01);

// Capturing multiple invocations
verify(mockRepo, times(3)).save(productCaptor.capture());
List<Product> allCapturedProducts = productCaptor.getAllValues();
assertEquals(3, allCapturedProducts.size());
```

---

## Advanced Patterns

### 13. Stubbing Consecutive Calls
```java
// Different return values for consecutive calls
when(mockRepo.findById(1L))
    .thenReturn(Optional.of(product))    // 1st call
    .thenReturn(Optional.empty())        // 2nd call
    .thenReturn(Optional.of(product))    // 3rd call
    .thenThrow(new RuntimeException());  // 4th call throws!

// After 4th call, continues throwing exception
```

### 14. Resetting Mocks
```java
// Reset all interactions and stubbing
reset(mockRepo);

// After reset, mock returns null/0/false for all methods
// All previous when() stubs are cleared
// All verify() history is cleared

// Note: Rarely needed - usually better to create new mocks in @Before
```

### 15. Verifying No Interactions
```java
// Verify mock was never used at all
verifyZeroInteractions(mockRepo);

// Verify no more interactions after specific verifications
verify(mockRepo).findById(1L);
verifyNoMoreInteractions(mockRepo);  // Fails if any other method was called
```

### 16. Partial Mocking with Spy (Limited in 1.9.5)
```java
// Create a spy (partial mock of real object)
List<String> spyList = spy(new ArrayList<String>());

// Real method is called
spyList.add("one");
spyList.add("two");

// Stubbing still works
when(spyList.size()).thenReturn(100);

// Verify works
verify(spyList).add("one");

// WARNING: Spying is limited in Mockito 1.9.5
// Use real object when possible, or full mocks
```

---

## Common Mistakes

### ❌ Mistake 1: Mixing Matchers with Literals
```java
// WRONG
when(mockService.process(any(), 5))  // ERROR!
    .thenReturn(result);

// CORRECT
when(mockService.process(any(), eq(5)))
    .thenReturn(result);
```

### ❌ Mistake 2: Using when() for Void Methods
```java
// WRONG
when(mockService.voidMethod()).thenReturn(???);  // Void has no return!

// CORRECT
doNothing().when(mockService).voidMethod();
doThrow(exception).when(mockService).voidMethod();
```

### ❌ Mistake 3: Verifying Unstubbed Methods
```java
// This works, but be careful
verify(mockRepo).save(product);

// If you didn't stub save(), it returns null by default
// Your code might fail before reaching verify()
// Always stub methods that your code relies on!
```

### ❌ Mistake 4: Stubbing in Wrong Order
```java
// WRONG ORDER
productService.doSomething();  // Executes BEFORE stubbing!
when(mockRepo.findById(1L)).thenReturn(Optional.of(product));

// CORRECT ORDER
when(mockRepo.findById(1L)).thenReturn(Optional.of(product));
productService.doSomething();  // Now stub is active
```

### ❌ Mistake 5: Not Using eq() with Other Matchers
```java
// WRONG - causes InvalidUseOfMatchersException
verify(mockRepo).update(1L, any(Product.class));

// CORRECT - all matchers
verify(mockRepo).update(eq(1L), any(Product.class));
```

---

## Quick Reference Card

| Pattern | Syntax |
|---------|--------|
| Create mock | `mock(Class.class)` |
| Stub return | `when(mock.method()).thenReturn(value)` |
| Stub exception | `when(mock.method()).thenThrow(exception)` |
| Stub void | `doNothing().when(mock).method()` |
| Stub void exception | `doThrow(ex).when(mock).method()` |
| Verify once | `verify(mock).method()` |
| Verify times | `verify(mock, times(n)).method()` |
| Verify never | `verify(mock, never()).method()` |
| Any matcher | `any()`, `anyString()`, etc. |
| Exact matcher | `eq(value)` |
| Capture arg | `ArgumentCaptor.forClass(Class.class)` |
| Verify order | `InOrder inOrder = inOrder(mocks...)` |

---

## Testing Strategy

### Test Structure (AAA Pattern)
```java
@Test
public void testMethodName_Scenario_ExpectedOutcome() {
    // ARRANGE: Set up test data and mock behavior
    Product product = new Product("Test", "Desc", 100.0, 10, "Cat");
    when(mockRepo.findById(1L)).thenReturn(Optional.of(product));
    
    // ACT: Execute the method under test
    Product result = productService.getProductById(1L);
    
    // ASSERT: Verify results and mock interactions
    assertNotNull(result);
    assertEquals("Test", result.getName());
    verify(mockRepo).findById(1L);
}
```

### What to Test
1. **Happy Path**: Normal successful execution
2. **Edge Cases**: Empty lists, null values, zero quantities
3. **Error Cases**: Exceptions, validation failures
4. **Interactions**: Verify dependencies called correctly
5. **Call Order**: Verify sequence for workflows

### What to Mock
✅ **Mock:**
- Database repositories
- External services (email, payment, etc.)
- Other services your service depends on
- Slow or unreliable dependencies

❌ **Don't Mock:**
- The class you're testing (System Under Test)
- Simple data objects (entities, DTOs)
- Value objects
- Java standard library (String, List, etc.)

---

## Migration from JMockit

| JMockit | Mockito 1.9.5 |
|---------|---------------|
| `@Mocked` | `mock(Class.class)` in `@Before` |
| `new Expectations() {{ result = x; }}` | `when().thenReturn(x)` |
| `new Verifications() {{ }}` | `verify()` |
| `times = 2` | `verify(mock, times(2))` |
| `result = new Exception()` | `thenThrow()` or `doThrow()` |
| Partial mocking | Limited `spy()` support |

---

## Resources

- **Main learning file**: `ProductServiceTest.java` (exhaustive examples)
- **Entity testing**: `ProductTest.java` (no mocking)
- **Controller testing**: `ProductControllerTest.java` (HTTP layer)
- **Official docs**: Limited for 1.9.5, refer to code examples

**Next Steps**: 
1. Read through `ProductServiceTest.java` line by line
2. Run tests and observe behavior
3. Modify tests to experiment
4. Write your own tests using these patterns

---

*This guide covers Mockito 1.9.5 specifically. Newer versions (2.x, 3.x, 4.x) add `@Mock`, `@InjectMocks`, and other features not available here.*
