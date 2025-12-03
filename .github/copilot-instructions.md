# Copilot Instructions for Mockito Learning Project

## Project Overview
Educational web application demonstrating Mockito 2.28.2 testing patterns with Spring 6.1.0 and Hibernate 6.5.2 (no Spring Boot). This is a Product management API with comprehensive test examples showing ALL Mockito patterns.

## Technology Constraints
- **Mockito 2.28.2**: Use `mock()` method (no annotations in examples for learning clarity)
  - Note: This version SUPPORTS `@Mock` and `@InjectMocks` but we use explicit `mock()` for educational purposes
  - Students should learn fundamentals first, then annotations later
- **Spring 6.1.0**: Jakarta EE namespace (jakarta.servlet, jakarta.persistence)
- **Hibernate 6.5.2**: Use modern JPA annotations
- **JUnit 4.13.2**: Use JUnit 4 syntax, NOT JUnit 5

## Architecture (Strict Layering)
```
Controller (REST API) → Service (Business Logic) → Repository (Data Access) → Entity (JPA)
```

**Critical Pattern**: Each layer only depends on the layer directly below:
- Controllers depend on Services (never Repositories)
- Services depend on Repositories and other Services
- Repositories depend on EntityManager
- Entities have no dependencies

## Development Commands
```bash
mvn clean install    # Build project
mvn test            # Run all tests
mvn test -Dtest=ProductServiceTest  # Run specific test
mvn package         # Create WAR file
```

## Testing Conventions

### Test File Locations
- Entity tests: `src/test/java/.../entity/`
- Service tests: `src/test/java/.../service/`
- Controller tests: `src/test/java/.../controller/`

### Mockito Pattern Reference (2.28.2 Syntax)
```java
// Creating mocks (explicit mock() for learning - annotations available but not used)
ProductRepository mockRepo = mock(ProductRepository.class);

// Stubbing returns
when(mockRepo.findById(1L)).thenReturn(Optional.of(product));

// Stubbing void methods
doNothing().when(mockService).voidMethod();
doThrow(new Exception()).when(mockService).voidMethod();

// Verification
verify(mockRepo).save(any(Product.class));
verify(mockRepo, times(2)).findAll();
verify(mockRepo, never()).delete(any());

// Argument matching (MUST use matchers for ALL args if using any)
when(mock.method(any(), eq(5))).thenReturn(value);  // CORRECT
when(mock.method(any(), 5)).thenReturn(value);      // WRONG!
```

### Test Structure (Always AAA)
```java
@Test
public void testMethodName_Scenario_ExpectedResult() {
    // ARRANGE: Setup mocks and data
    when(mockRepo.findById(1L)).thenReturn(Optional.of(product));
    
    // ACT: Execute method under test
    Product result = service.getProductById(1L);
    
    // ASSERT: Verify results and interactions
    assertNotNull(result);
    verify(mockRepo).findById(1L);
}
```

### What to Mock (Critical Decision Tree)
**DO Mock:**
- Repositories (database access)
- External services (notification, payment, etc.)
- Other service dependencies within same service

**DON'T Mock:**
- The class you're testing (SUT - System Under Test)
- Entities (POJOs - test them directly)
- DTOs (simple data containers)
- Value objects

## Key Files for Learning

### Start Here (In Order)
1. **`ProductTest.java`**: Entity testing (no mocking)
2. **`ProductServiceTest.java`**: ⭐ ALL Mockito patterns with explanations
3. **`ProductControllerTest.java`**: Controller/HTTP testing

### Implementation Reference
- `ProductService.java`: Complex service with multiple dependencies
- `ProductController.java`: REST API with proper status codes
- `ProductRepository.java`: Repository pattern interface

## Common Patterns in This Codebase

### Service Layer Pattern
```java
@Service
@Transactional
public class ProductService {
    private final Repository repo;      // Data access
    private final OtherService service;  // Dependencies
    
    @Autowired  // Constructor injection (always use this)
    public ProductService(Repository repo, OtherService service) {
        this.repo = repo;
        this.service = service;
    }
}
```

### Exception to HTTP Mapping
- `ProductNotFoundException` → 404 NOT FOUND
- `IllegalArgumentException` → 400 BAD REQUEST
- `InsufficientStockException` → 400 BAD REQUEST
- Generic `Exception` → 500 INTERNAL SERVER ERROR

### API Response Wrapper
All endpoints return `ApiResponse<T>`:
```java
{
  "success": true/false,
  "message": "description",
  "data": actualData
}
```

## Critical Gotchas

### Mockito 2.28.2 Features vs Our Teaching Approach
- Mockito 2.28.2 SUPPORTS `@Mock` and `@InjectMocks` annotations
- We deliberately use explicit `mock()` calls for educational clarity
- Students learn fundamentals first, then can adopt annotations
- Create mocks in `@Before setUp()` method
- Manual dependency injection shows what annotations hide

### Argument Matcher Rules (MUST FOLLOW)
If you use ANY matcher (`any()`, `anyString()`, etc.), you MUST use matchers for ALL arguments:
```java
// WRONG - mixing matcher with literal
when(mock.method(any(), 5)).thenReturn(value);

// CORRECT - all arguments use matchers
when(mock.method(any(), eq(5))).thenReturn(value);
```

### Spring 6.1.0 Namespace Changes
- Use `jakarta.persistence.*` NOT `javax.persistence.*`
- Use `jakarta.servlet.*` NOT `javax.servlet.*`
- EntityManager comes from jakarta.persistence

## Testing Different Scenarios

### Testing Success Cases
Focus on: correct return values, method calls happen, call order

### Testing Exceptions
```java
@Test(expected = ProductNotFoundException.class)
public void testMethod_Throws() {
    when(mock.method()).thenThrow(new ProductNotFoundException());
    service.method(); // Should throw
}
```

### Testing Void Methods
```java
@Test
public void testVoidMethod() {
    doNothing().when(mockService).voidMethod();
    service.callsVoidMethod();
    verify(mockService).voidMethod();
}
```

### Verifying Call Order (Important for Workflows)
```java
InOrder inOrder = inOrder(mock1, mock2);
inOrder.verify(mock1).first();
inOrder.verify(mock2).second();
```

## When Adding New Code

### Adding New Entity
1. Create entity with JPA annotations
2. Add business logic methods
3. Write entity tests (no mocking needed)

### Adding New Service
1. Define service with `@Service` and `@Transactional`
2. Use constructor injection for dependencies
3. Create comprehensive tests mocking all dependencies
4. Test success cases AND exception cases

### Adding New Controller
1. Use `@RestController` and `@RequestMapping`
2. Return `ResponseEntity<ApiResponse<T>>`
3. Catch exceptions and map to HTTP status codes
4. Test status codes, response structure, and service calls

## IntelliJ / IDE Setup
- Java 17 SDK
- Maven auto-import enabled
- Test runner: JUnit 4
- No Spring Boot run configuration needed (tests run standalone)

## Reference: All Test Patterns in ProductServiceTest.java
See `ProductServiceTest.java` for exhaustive examples of:
- Mock creation, stubbing, verification
- Argument matchers and captors
- InOrder verification
- Custom Answer implementations
- Exception testing
- Void method testing
- Multiple return values
- Times/never/atLeast verification

**Every pattern is documented with WHAT/WHY/ACCOMPLISHES comments.**
