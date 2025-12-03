# Mockito Learning Project

## 🎯 Project Overview

This is a comprehensive learning project demonstrating **Mockito 2.28.2** testing patterns with **Spring 6.1.0** and **Hibernate 6.5.2** (without Spring Boot). 

The project provides a complete web application with:
- RESTful Product API
- Layered architecture (Controller → Service → Repository → Entity)
- **Extensive test examples** with detailed explanations
- All major Mockito patterns and techniques

**Why Mockito 2.28.2?** Originally planned for 1.9.5, but upgraded for Java 17 compatibility. The good news: 2.28.2 maintains the same core API (mock(), when(), verify()) while adding modern Java support and optional annotations.

## 📋 Technology Stack

| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Framework | 6.1.0 | DI, MVC, Transaction Management |
| Hibernate | 6.5.2.Final | ORM / JPA Implementation |
| Mockito | **2.28.2** | Mocking framework for testing |
| JUnit | 4.13.2 | Testing framework |
| H2 Database | 2.2.224 | In-memory database |
| Java | 17 | Programming language |
| Maven | 3.x | Build tool |

### 📝 Note on Mockito Version
- **Originally planned**: Mockito 1.9.5
- **Upgraded to**: Mockito 2.28.2 for Java 17 compatibility
- **Impact**: Zero! All `mock()`, `when()`, `verify()` syntax works identically
- **Bonus**: You can now optionally use `@Mock` annotations (not used in examples for learning clarity)

## 🏗️ Project Structure

```
src/
├── main/
│   └── java/com/learning/mockito/
│       ├── config/              # Spring configuration
│       │   ├── PersistenceConfig.java
│       │   ├── WebConfig.java
│       │   └── WebAppInitializer.java
│       ├── controller/          # REST controllers
│       │   └── ProductController.java
│       ├── dto/                 # Data transfer objects
│       │   └── ApiResponse.java
│       ├── entity/              # JPA entities
│       │   └── Product.java
│       ├── exception/           # Custom exceptions
│       │   ├── ProductNotFoundException.java
│       │   └── InsufficientStockException.java
│       ├── repository/          # Data access layer
│       │   ├── ProductRepository.java
│       │   └── ProductRepositoryImpl.java
│       └── service/             # Business logic
│           ├── ProductService.java
│           ├── PriceCalculationService.java
│           └── InventoryNotificationService.java
└── test/
    └── java/com/learning/mockito/
        ├── entity/
        │   └── ProductTest.java           # ⭐ Entity testing examples
        ├── service/
        │   └── ProductServiceTest.java    # ⭐ ALL Mockito patterns
        └── controller/
            └── ProductControllerTest.java # ⭐ Controller testing patterns
```

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.x

### Build the Project
```bash
mvn clean install
```

### Run Tests
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ProductServiceTest

# Run specific test method
mvn test -Dtest=ProductServiceTest#testGetProductById_Success
```

### Package as WAR
```bash
mvn clean package
```

## 📚 Learning Path

### 1️⃣ Start with Entity Tests (`ProductTest.java`)
- **No mocking needed** - entities are POJOs
- Focus on: constructors, getters/setters, business logic methods
- Learn: JUnit basics, assertions, `@Before` setup, `(expected=Exception.class)`

**Key Concepts:**
- Test initialization
- Testing edge cases
- Exception testing
- equals/hashCode testing

### 2️⃣ Master Service Tests (`ProductServiceTest.java`) ⭐ MOST IMPORTANT
This file contains **ALL Mockito patterns** you'll need:

#### Basic Patterns
1. **Creating Mocks**: `mock(ClassName.class)`
2. **Stubbing Returns**: `when(mock.method()).thenReturn(value)`
3. **Verifying Calls**: `verify(mock).method()`
4. **Argument Matchers**: `any()`, `anyString()`, `eq()`

#### Intermediate Patterns
5. **Argument Captors**: Capture and inspect arguments
6. **Stubbing Void Methods**: `doNothing()`, `doThrow()`
7. **Multiple Returns**: `.thenReturn(val1).thenReturn(val2)`
8. **Verification Modes**: `times()`, `never()`, `atLeast()`

#### Advanced Patterns
9. **InOrder Verification**: Verify method call sequence
10. **Custom Answers**: Complex stubbing with `Answer<T>`
11. **Exception Testing**: Stub methods to throw exceptions
12. **Mixing Matchers**: Use `eq()` with other matchers

**Every test includes:**
- **WHAT**: What we're testing
- **WHY**: Why this pattern matters
- **ACCOMPLISHES**: What we achieve

### 3️⃣ Study Controller Tests (`ProductControllerTest.java`)
- Testing HTTP layer (status codes, responses)
- Mocking service dependencies
- Testing error handling
- Request/response validation

**Key Concepts:**
- `ResponseEntity` testing
- HTTP status codes (200, 201, 400, 404, 500)
- Path variables and query parameters
- Exception handling to HTTP responses

## 🎓 Key Mockito Concepts Explained

### What is Mocking?
Mocking replaces real dependencies with "fake" objects you control. This lets you:
- Test in isolation (no database, network, files)
- Simulate error conditions
- Speed up tests
- Verify interactions

### When to Mock
✅ **DO MOCK:**
- External dependencies (database, APIs)
- Other services/layers
- Complex objects hard to construct
- Classes with side effects

❌ **DON'T MOCK:**
- The class you're testing
- Simple data objects (entities, DTOs)
- Value objects with no dependencies

### Mock vs Stub vs Spy
- **Mock**: Fake object that tracks calls - `mock(Class.class)`
- **Stub**: Set return values - `when(...).thenReturn(...)`
- **Spy**: Partial mock (real object, mock some methods) - Mockito 1.9.5 has limited support
- **Verify**: Check if methods were called - `verify(mock).method()`

## 📖 Test Structure (AAA Pattern)

All tests follow the **Arrange-Act-Assert** pattern:

```java
@Test
public void testExample() {
    // ARRANGE: Set up test data and stubs
    when(mockRepository.findById(1L))
        .thenReturn(Optional.of(product));
    
    // ACT: Execute the method under test
    Product result = service.getProductById(1L);
    
    // ASSERT: Verify results and interactions
    assertNotNull(result);
    verify(mockRepository).findById(1L);
}
```

## 🔍 Common Mockito Patterns Quick Reference

### Creating Mocks
```java
ProductRepository mockRepo = mock(ProductRepository.class);
```

### Stubbing Return Values
```java
when(mockRepo.findById(1L)).thenReturn(Optional.of(product));
when(mockService.calculate(anyDouble())).thenReturn(100.0);
```

### Stubbing Void Methods
```java
doNothing().when(mockService).notifyUser();
doThrow(new RuntimeException()).when(mockService).notifyUser();
```

### Verifying Calls
```java
verify(mockRepo).save(any(Product.class));
verify(mockRepo, times(2)).findAll();
verify(mockRepo, never()).delete(any());
```

### Argument Matching
```java
any()           // Any object
anyString()     // Any string
anyInt()        // Any integer
eq(value)       // Exact value (use with other matchers)
isNull()        // Null value
isNotNull()     // Non-null value
```

### Capturing Arguments
```java
ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
verify(mockRepo).save(captor.capture());
Product captured = captor.getValue();
assertEquals("Expected", captured.getName());
```

### Verifying Order
```java
InOrder inOrder = inOrder(mock1, mock2);
inOrder.verify(mock1).firstMethod();
inOrder.verify(mock2).secondMethod();
```

### Custom Answers
```java
when(mockRepo.save(any())).thenAnswer(new Answer<Product>() {
    @Override
    public Product answer(InvocationOnMock invocation) {
        Product p = (Product) invocation.getArguments()[0];
        p.setId(100L);
        return p;
    }
});
```

## 🎯 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/products` | Create product |
| GET | `/api/products/{id}` | Get product by ID |
| GET | `/api/products` | Get all products |
| GET | `/api/products/category/{category}` | Get by category |
| GET | `/api/products/active` | Get active products |
| PUT | `/api/products/{id}` | Update product |
| DELETE | `/api/products/{id}` | Delete product |
| POST | `/api/products/{id}/purchase?quantity=5` | Purchase product |
| POST | `/api/products/{id}/discount?percentage=10` | Apply discount |
| POST | `/api/products/{id}/restock?quantity=100` | Restock product |
| GET | `/api/products/expensive?threshold=1000` | Get expensive products |
| GET | `/api/products/inventory/value` | Get inventory value |

## 💡 Tips for Learning

1. **Start Simple**: Read tests in order - Entity → Service → Controller
2. **Run Tests**: Execute each test and see it pass/fail
3. **Modify Tests**: Change values and see what breaks
4. **Read Comments**: Every line explains WHAT, WHY, ACCOMPLISHES
5. **Practice**: Write your own tests using these patterns
6. **Debug**: Set breakpoints and step through mock interactions

## 🔧 Troubleshooting

### Tests Not Running?
```bash
# Clean and rebuild
mvn clean test
```

### Import Errors?
```bash
# Download dependencies
mvn dependency:resolve
```

### Mockito Version Issues?
This project uses **Mockito 1.9.5** specifically (as requested). Some newer Mockito features won't work:
- No `@Mock` annotations (use `mock()` instead)
- No `@InjectMocks` (manual construction)
- Limited spy functionality

## 📝 Migration from JMockit to Mockito

| JMockit | Mockito 2.28.2 |
|---------|----------------|
| `@Mocked` | `mock(Class.class)` or `@Mock` (we use explicit mock()) |
| `new Expectations() {{ }}` | `when().thenReturn()` |
| `new Verifications() {{ }}` | `verify()` |
| `times = 2` | `verify(mock, times(2))` |
| `result = value` | `thenReturn(value)` |
| `result = exception` | `thenThrow(exception)` |

**Note**: Mockito 2.28.2 supports annotations, but we teach explicit `mock()` first for clarity.

## 🎓 Further Learning

After mastering this project:
1. Upgrade to Mockito 2.x/3.x for `@Mock` annotations
2. Learn MockMvc for integration testing
3. Explore Spring Test framework
4. Study test-driven development (TDD)
5. Learn BDD with frameworks like Cucumber

## 📧 Questions?

Each test file contains extensive documentation. If something is unclear:
1. Read the comments in the test file
2. Run the test and observe behavior
3. Modify the test to experiment
4. Compare with similar tests

## 🎉 Key Takeaways

1. **Mockito isolates tests** - no database, no network
2. **Verify behavior** - not just results, but interactions
3. **Test structure matters** - Arrange, Act, Assert
4. **Mock dependencies** - not the class under test
5. **Read the test files** - they're comprehensive tutorials!

---

**Start with `ProductServiceTest.java` - it's your complete Mockito guide!**
