# 🎓 Getting Started with Mockito Learning Project

## ✅ What We've Built

This project is a **complete, production-ready learning resource** for mastering Mockito 1.9.5 with Spring 6.1.0. Every file is extensively documented with inline comments explaining **WHAT**, **WHY**, and **ACCOMPLISHES**.

## 📂 Project Structure Overview

```
mockito/
├── pom.xml                          # Maven config with exact versions
├── README.md                        # Main documentation
├── MOCKITO_PATTERNS.md              # Complete pattern reference
├── .github/
│   └── copilot-instructions.md      # AI coding assistant guide
└── src/
    ├── main/java/com/learning/mockito/
    │   ├── config/                  # Spring configuration
    │   │   ├── PersistenceConfig.java
    │   │   ├── WebConfig.java
    │   │   └── WebAppInitializer.java
    │   ├── controller/              # REST API controllers
    │   │   └── ProductController.java (13 endpoints)
    │   ├── dto/
    │   │   └── ApiResponse.java     # Consistent response wrapper
    │   ├── entity/
    │   │   └── Product.java         # JPA entity with business logic
    │   ├── exception/               # Custom exceptions
    │   │   ├── ProductNotFoundException.java
    │   │   └── InsufficientStockException.java
    │   ├── repository/              # Data access layer
    │   │   ├── ProductRepository.java
    │   │   └── ProductRepositoryImpl.java
    │   └── service/                 # Business logic
    │       ├── ProductService.java (15 methods)
    │       ├── PriceCalculationService.java
    │       └── InventoryNotificationService.java
    └── test/java/com/learning/mockito/
        ├── entity/
        │   └── ProductTest.java     # 14 tests (entity testing, no mocking)
        ├── service/
        │   └── ProductServiceTest.java  # 20+ tests (ALL Mockito patterns) ⭐
        └── controller/
            └── ProductControllerTest.java  # 25+ tests (HTTP/REST testing)
```

## 🎯 Learning Path (Recommended Order)

### Phase 1: Setup (5 minutes)
1. **Install Java 17**: Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or [Adoptium](https://adoptium.net/)
2. **Install Maven**: Download from [Apache Maven](https://maven.apache.org/download.cgi)
3. **Verify installation**:
   ```bash
   java -version   # Should show Java 17
   mvn -version    # Should show Maven 3.x
   ```

### Phase 2: Build & Test (10 minutes)
```bash
# Navigate to project
cd c:\charry\project\language\random\mockito

# Download dependencies and compile
mvn clean install

# Run all tests
mvn test

# Run specific test
mvn test -Dtest=ProductServiceTest
```

### Phase 3: Study the Code (2-4 hours)

#### Step 1: Entity Testing (30 minutes)
**File**: `src/test/java/.../entity/ProductTest.java`
- 14 comprehensive tests
- No mocking needed (entities are POJOs)
- Learn: JUnit basics, assertions, exception testing

**What to notice:**
- `@Before` method for test setup
- `(expected = Exception.class)` for exception tests
- Testing edge cases (null, zero, negative values)
- equals/hashCode testing

#### Step 2: Service Testing (1-2 hours) ⭐ MOST IMPORTANT
**File**: `src/test/java/.../service/ProductServiceTest.java`
- 20+ tests demonstrating ALL Mockito patterns
- Every line has explanatory comments
- Patterns covered:
  - Creating mocks
  - Stubbing returns (`when().thenReturn()`)
  - Verifying calls (`verify()`)
  - Argument matchers (`any()`, `eq()`)
  - Argument captors
  - Stubbing void methods (`doNothing()`, `doThrow()`)
  - Testing exceptions
  - InOrder verification
  - Custom Answer implementations
  - Multiple return values
  - Verification modes (`times()`, `never()`, `atLeast()`)

**How to study:**
1. Read the header comment (explains the entire file)
2. Read each test method sequentially
3. Run each test individually to see it pass
4. Break a test (change assertion) to see it fail
5. Modify stubs to experiment

#### Step 3: Controller Testing (1 hour)
**File**: `src/test/java/.../controller/ProductControllerTest.java`
- 25+ tests for HTTP/REST layer
- Learn: testing ResponseEntity, status codes, error handling
- Patterns: path variables, query parameters, exception mapping

**What to notice:**
- Testing HTTP status codes (200, 201, 400, 404, 500)
- ApiResponse structure validation
- Service mocking in controllers
- Exception to HTTP status mapping

### Phase 4: Reference Documentation (ongoing)

#### Quick Reference: `MOCKITO_PATTERNS.md`
- Organized by pattern type
- Side-by-side examples
- Common mistakes section
- JMockit migration guide

#### AI Assistant Guide: `.github/copilot-instructions.md`
- Architecture patterns
- Testing conventions
- Common gotchas
- When to mock vs. not mock

## 🔑 Key Concepts to Master

### 1. The AAA Pattern (Arrange-Act-Assert)
Every test follows this structure:
```java
@Test
public void testMethodName() {
    // ARRANGE: Setup mocks and test data
    when(mockRepo.findById(1L)).thenReturn(Optional.of(product));
    
    // ACT: Execute method under test
    Product result = service.getProductById(1L);
    
    // ASSERT: Verify results and interactions
    assertNotNull(result);
    verify(mockRepo).findById(1L);
}
```

### 2. What to Mock
✅ **DO Mock:**
- Database repositories
- External services (email, payment, notifications)
- Other services your service depends on

❌ **DON'T Mock:**
- The class you're testing (System Under Test)
- Entities and DTOs (simple data objects)
- Java standard library

### 3. Mockito 1.9.5 Limitations
- **NO** `@Mock` annotations (use `mock()` in `@Before`)
- **NO** `@InjectMocks` (manual dependency injection)
- **NO** `@RunWith(MockitoJUnitRunner.class)`
- Must use `mock()` method explicitly

### 4. Critical Rules

#### Argument Matcher Rule
If you use **ANY** matcher, you **MUST** use matchers for **ALL** arguments:
```java
// WRONG - compiler error
when(mock.method(any(), 5)).thenReturn(value);

// CORRECT - all matchers
when(mock.method(any(), eq(5))).thenReturn(value);
```

#### Void Method Rule
Use `do*().when()` syntax, not `when().then*()`:
```java
// CORRECT for void methods
doNothing().when(mock).voidMethod();
doThrow(exception).when(mock).voidMethod();

// WRONG for void methods
when(mock.voidMethod()).thenReturn(???);  // No return value!
```

## 🧪 Running Tests

### All Tests
```bash
mvn test
```

### Specific Test Class
```bash
mvn test -Dtest=ProductServiceTest
mvn test -Dtest=ProductTest
mvn test -Dtest=ProductControllerTest
```

### Specific Test Method
```bash
mvn test -Dtest=ProductServiceTest#testGetProductById_Success
```

### With Verbose Output
```bash
mvn test -X
```

## 📊 Test Coverage Summary

| Test File | # Tests | Focus Area | Mocking? |
|-----------|---------|------------|----------|
| ProductTest.java | 14 | Entity logic | No |
| ProductServiceTest.java | 20+ | ALL Mockito patterns | Yes ⭐ |
| ProductControllerTest.java | 25+ | HTTP/REST layer | Yes |
| **TOTAL** | **60+** | Complete coverage | - |

## 💡 Study Tips

### For Beginners
1. **Start with ProductTest.java** - no mocking, pure JUnit
2. **Then ProductServiceTest.java** - read comments thoroughly
3. **Run tests one at a time** - see them pass
4. **Break tests intentionally** - learn what makes them fail
5. **Experiment** - modify stubs, change assertions

### For Intermediate
1. **Focus on ProductServiceTest.java** patterns
2. **Try writing your own tests** for new methods
3. **Study InOrder verification** for workflows
4. **Learn ArgumentCaptor** for complex assertions
5. **Understand Custom Answer** for dynamic behavior

### For Advanced
1. **Study controller tests** for HTTP layer patterns
2. **Learn exception handling** strategies
3. **Master verification modes** (times, never, atLeast)
4. **Practice with real migration** scenarios
5. **Contribute improvements** to test documentation

## 🎓 Exercises

### Exercise 1: Add New Test
Add a test for `ProductService.getExpensiveProducts()`:
1. Create mock repository
2. Stub `findAll()` to return list of products
3. Call `getExpensiveProducts(1000.0)`
4. Assert result contains only products > $1000
5. Verify `findAll()` was called

### Exercise 2: Test Error Handling
Add a test for purchase with inactive product:
1. Set product as inactive
2. Stub repository to return this product
3. Try to purchase
4. Assert `IllegalStateException` is thrown
5. Verify repository was called but not saved

### Exercise 3: Test Call Order
Test that discount application follows correct order:
1. Fetches product from repository
2. Calculates discounted price
3. Saves updated product
Use `InOrder` to verify sequence.

## 🐛 Troubleshooting

### Maven Not Found
```bash
# Windows: Add Maven to PATH
# Or download from: https://maven.apache.org/download.cgi
```

### Java Version Wrong
```bash
# Check Java version
java -version

# Should be Java 17 or higher
# Download from: https://adoptium.net/
```

### Tests Failing
```bash
# Clean and rebuild
mvn clean test

# Run specific test for details
mvn test -Dtest=ProductServiceTest#testGetProductById_Success -X
```

### IDE Issues
- **IntelliJ IDEA**: Right-click `pom.xml` → Maven → Reload Project
- **Eclipse**: Right-click project → Maven → Update Project
- **VS Code**: Install Java Extension Pack

## 📚 Additional Resources

### In This Project
- **README.md** - Main documentation
- **MOCKITO_PATTERNS.md** - Complete pattern reference
- **.github/copilot-instructions.md** - AI assistant guide
- **Test files** - Inline documentation

### External Resources
- [Mockito Official Docs](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [JUnit 4 Documentation](https://junit.org/junit4/)
- [Spring Framework Docs](https://docs.spring.io/spring-framework/reference/)

## 🎯 Success Metrics

You've mastered Mockito when you can:
- [ ] Create mocks without looking at examples
- [ ] Stub methods with appropriate return values
- [ ] Use argument matchers correctly (especially `eq()`)
- [ ] Verify method calls and interactions
- [ ] Test exceptions and error paths
- [ ] Use ArgumentCaptor for complex assertions
- [ ] Verify call order with InOrder
- [ ] Understand when to mock vs. test directly
- [ ] Write clean, readable tests following AAA pattern
- [ ] Debug test failures efficiently

## 🚀 Next Steps

After mastering this project:
1. **Upgrade to Mockito 2.x/3.x** - learn `@Mock` annotations
2. **Learn MockMvc** - integration testing for Spring MVC
3. **Study Spring Test** - comprehensive Spring testing
4. **Practice TDD** - write tests first, code second
5. **Explore BDD** - Behavior-Driven Development with Cucumber

## ❓ Questions?

1. **Read the test comments** - exhaustive explanations
2. **Check MOCKITO_PATTERNS.md** - pattern reference
3. **Run and experiment** - break things to learn
4. **Search test files** - likely already covered

## 🎉 Project Highlights

✅ **60+ comprehensive tests** with detailed explanations
✅ **Every Mockito pattern** demonstrated with examples
✅ **Real-world architecture** (Controller → Service → Repository → Entity)
✅ **Production-quality code** with proper error handling
✅ **Extensive documentation** (README, patterns guide, inline comments)
✅ **Learning-focused** design (WHAT/WHY/ACCOMPLISHES comments)
✅ **Exact versions** as specified (Mockito 1.9.5, Spring 6.1.0, Hibernate 6.5.2)

---

**Start your learning journey with `src/test/java/.../service/ProductServiceTest.java` - it's your complete Mockito tutorial!**
