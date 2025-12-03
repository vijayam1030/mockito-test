# Testing Concepts Summary - Quick Reference

## Mockito Fundamentals

### What is Mocking?
- **Mocking** = Creating fake objects to replace real dependencies
- **Purpose** = Test one component in isolation without needing database, network, etc.
- **Mock object** = Returns what you tell it via `when()`, tracks all method calls
- **Stub** = Pre-configured behavior you set on a mock (what it returns)
- **Stubbing** = The act of configuring what a mock should return using `when().thenReturn()`

### Creating Mocks
- `mock(ClassName.class)` creates a fake object that implements all methods
- Mocks return `null`/`0`/`false` by default until you stub them
- Use `when().thenReturn()` to define what mock methods return
- Mockito uses reflection and bytecode generation to create mocks at runtime

### Core Mockito API
- **`when(mock.method()).thenReturn(value)`** = Define return value
- **`verify(mock).method()`** = Verify method was called
- **`verify(mock, times(n)).method()`** = Verify called exactly n times
- **`verify(mock, never()).method()`** = Verify method was never called
- **`any()`, `anyString()`, `anyLong()`** = Argument matchers for flexible stubbing
- **`eq(value)`** = Exact value matcher (use with other matchers)
- **`ArgumentCaptor`** = Capture and inspect arguments passed to mocks
- **`doNothing().when(mock).voidMethod()`** = Stub void methods
- **`doThrow(exception).when(mock).voidMethod()`** = Make void method throw
- **`InOrder`** = Verify methods called in specific order

---

## JUnit Fundamentals

### What is JUnit?
- **JUnit** = Test framework that runs your tests
- **Provides** = `@Test`, `@Before`, `@After`, assertions (`assertEquals`, `assertTrue`)
- **Not a mocker** = JUnit runs tests, Mockito creates mocks
- **They work together** = JUnit runs the test, Mockito provides fake objects

### Key Annotations
- **`@Test`** = Marks a method as a test
- **`@Before`** = Runs before each test method (setup)
- **`@After`** = Runs after each test method (cleanup)
- **`@Test(expected = Exception.class)`** = Test passes if exception thrown

### Assertions
- **`assertEquals(expected, actual)`** = Check values are equal
- **`assertNotNull(value)`** = Check value is not null
- **`assertTrue(condition)`** = Check condition is true
- **`assertFalse(condition)`** = Check condition is false

---

## JMockit vs Mockito

### JMockit (What You're Migrating From)
- Different mocking framework (alternative to Mockito)
- Uses `Expectations` and `Verifications` blocks
- Can mock static methods, private methods, final classes easily
- Steeper learning curve, less popular, less active development

### Mockito (What You're Learning)
- Industry standard mocking framework
- Simpler syntax: `when().thenReturn()`, `verify()`
- More widely used, better documentation, active community
- Works with JUnit seamlessly

### Why Migrate?
- Mockito is more popular and has better support
- Easier to read and maintain
- Better documentation and examples available

---

## Mock vs Stub vs Spy vs Fake

### Mock
- Completely fake object created by Mockito
- No real implementation, returns what you stub
- Used for most testing scenarios

### Stub
- Pre-configured behavior on a mock
- "When this method is called, return this value"
- The configuration itself, not a separate object type

### Spy
- Partial mock with some real behavior
- `spy(realObject)` wraps a real object
- Can stub some methods while others call real implementation
- Use sparingly, usually indicates design issue

### Fake
- Simple, working implementation (not Mockito)
- Hand-written fake version (like in-memory database)
- Example: `FakeRepository` with HashMap instead of real database

---

## @Mock vs @InjectMocks

### @Mock
- Creates a mock object (fake dependency)
- Used for dependencies you want to fake
- Multiple `@Mock` fields per test class

### @InjectMocks
- Creates the real object under test
- Automatically injects all `@Mock` objects into it
- Usually one `@InjectMocks` per test class (the class being tested)

### Example
```java
@Mock private ProductRepository mockRepo;        // Fake dependency
@InjectMocks private ProductService service;     // Real service with fake repo
```

### Why Your Project Uses Explicit mock()
- Educational clarity - you see exactly what's happening
- Understand fundamentals before using annotation shortcuts
- Both approaches are correct, annotations just save typing

---

## @Autowired vs @InjectMocks

### @Autowired (Spring Framework)
- Injects real Spring beans from Spring context
- Requires full Spring application startup
- Used for integration tests
- Slow (5-30 seconds startup)
- Tests multiple components together

### @InjectMocks (Mockito)
- Injects mock objects (no Spring)
- No application startup needed
- Used for unit tests
- Fast (milliseconds)
- Tests single component in isolation

### Key Difference
- **@Autowired** = Integration test (real components)
- **@InjectMocks** = Unit test (fake components)

---

## Unit Tests vs Integration Tests

### Unit Tests
- **Goal** = Test ONE class in isolation
- **Naming** = `*Test.java` (e.g., `ProductServiceTest.java`)
- **Speed** = Fast (milliseconds)
- **Dependencies** = All mocked
- **Database** = No database (mocks instead)
- **Spring** = No Spring context
- **Run command** = `mvn test`
- **Maven plugin** = maven-surefire-plugin
- **Quantity** = 70-80% of your tests

### Integration Tests
- **Goal** = Test components working together
- **Naming** = `*IT.java` or `*IntegrationTest.java`
- **Speed** = Slow (seconds)
- **Dependencies** = Real or autowired
- **Database** = Real database (H2 or test DB)
- **Spring** = Full Spring context loaded
- **Run command** = `mvn verify`
- **Maven plugin** = maven-failsafe-plugin
- **Quantity** = 20-30% of your tests

### Test Pyramid
```
     E2E Tests (10%) - Very slow, few tests
   Integration Tests (20%) - Slow, some tests
 Unit Tests (70%) - Fast, many tests
```

---

## Optional and Exception Testing

### Optional Pattern
- `Optional<T>` = Container that may or may not have a value
- `Optional.of(value)` = Contains a value
- `Optional.empty()` = No value (not the same as null)
- `.orElseThrow()` = Return value if present, otherwise throw exception
- **No NullPointerException** = Forces explicit handling of missing values

### Testing Exceptions (JUnit 4)
```java
@Test(expected = ProductNotFoundException.class)
public void test() {
    // If this throws ProductNotFoundException, test PASSES
    // If no exception or different exception, test FAILS
}
```

### How @Test(expected) Works
- JUnit expects the exception to be thrown
- If thrown, JUnit catches it and test passes
- If not thrown, test fails

---

## Java Reflection and Class Literals

### What is ClassName.class?
- **Class literal** = Gets the Class object (metadata about the type)
- **Not an instance** = It's metadata, not an actual object
- **Contains** = Method signatures, field info, constructors, annotations
- **Example** = `ProductRepository.class` gives metadata about ProductRepository

### How Mockito Uses It
- Mockito reads the Class object to see what methods exist
- Uses bytecode generation to create a proxy/subclass
- Generated mock implements all methods and intercepts calls
- Returns stubbed values or defaults (null/0/false)

### Why Not Pass Instance?
- Need the blueprint (Class) to create the mock
- Don't have a real instance yet (that's what we're avoiding)
- Class object tells Mockito what to create

---

## Static Imports

### What is `import static`?
- Imports static methods so you can use them without class name
- `import static org.mockito.Mockito.*;` imports all Mockito static methods
- Makes code cleaner: `when()` instead of `Mockito.when()`

### Common Static Imports in Tests
```java
import static org.mockito.Mockito.*;      // when, verify, mock, any, etc.
import static org.junit.Assert.*;        // assertEquals, assertNotNull, etc.
```

---

## Nested Dependencies Problem

### The Problem
- Service depends on ExternalService
- ExternalService depends on HttpClient
- HttpClient depends on SSLContext
- SSLContext depends on CertificateManager...

### Solution: Mock Only Direct Dependencies
- **Mock what YOUR class directly uses**
- Don't mock nested dependencies (the mock doesn't need them)
- Mocks are hollow shells with no internal implementation
- Example: Mock `ExternalService` only, ignore its internal dependencies

### Alternative: Use Real Objects for Return Values
- Mock the service, but return real data objects (not mocks)
- `when(service.getData()).thenReturn(realDataObject)`
- Easier than mocking complex nested return types

---

## ReflectionTestUtils

### What is it?
- Spring utility to forcefully set private fields via reflection
- Bypasses encapsulation to inject test values

### When to Use
- Fields annotated with `@Value` (not in constructor)
- Fields set by Spring framework (not constructor-injected)
- Static final constants you want to override for testing
- Legacy code you can't refactor

### When NOT to Use (Preferred)
- All dependencies should be constructor-injected
- Testable without reflection
- Your Mockito project is designed this way - no ReflectionTestUtils needed!

### Why Your Project Doesn't Need It
- All dependencies in constructor parameters
- No `@Value` annotations
- Clean, testable design
- Can use `@InjectMocks` or manual `new Class(mocks)`

---

## Test Best Practices

### AAA Pattern (Always Use This)
- **Arrange** = Set up test data, create mocks, stub behavior
- **Act** = Execute the method under test
- **Assert** = Verify results and mock interactions

### What to Mock
- External dependencies (database, network, file system)
- Other services/components
- Anything slow or hard to set up
- Anything outside the class you're testing

### What NOT to Mock
- The class you're testing itself (System Under Test)
- Simple data objects (entities, DTOs)
- Value objects with no dependencies
- Java standard library (String, List, etc.)

### Test Naming Convention
- `testMethodName_Scenario_ExpectedResult()`
- Example: `testGetProductById_ProductNotFound_ThrowsException()`
- Descriptive names make failures easy to understand

---

## Testing Frameworks Overview

### JUnit 4 (What You're Using)
- Test framework that runs tests
- `@Test`, `@Before`, `@After`
- `assertEquals()`, `assertTrue()`, etc.

### Mockito 2.28.2 (What You're Using)
- Mocking framework for creating fakes
- `mock()`, `when()`, `verify()`
- Works with JUnit

### AssertJ (Nice to Have)
- Fluent assertion library
- More readable: `assertThat(x).isEqualTo(y)`
- Easier to learn than JUnit's basic assertions

### Spring Test (For Integration Tests)
- Testing support for Spring applications
- `@SpringBootTest`, `@Autowired`, `MockMvc`
- Use for integration tests only

### TestContainers (For Real Infrastructure)
- Runs Docker containers during tests
- Test with real PostgreSQL, Redis, Kafka, etc.
- Better than in-memory databases for integration tests

### RestAssured (For API Testing)
- Testing REST APIs from outside
- BDD syntax: `given().when().then()`
- Good for end-to-end API tests

### Cucumber (For BDD)
- Write tests in plain English (Gherkin)
- Non-technical people can read/write tests
- More complex setup, use when business needs it

---

## Quick Command Reference

### Maven Commands
```bash
# Unit tests only (fast)
mvn test

# Integration tests only
mvn verify

# All tests
mvn clean verify

# Specific test class
mvn test -Dtest=ProductServiceTest

# Skip tests
mvn install -DskipTests

# Skip only integration tests
mvn install -DskipITs
```

### Test Structure
```
src/test/java/
├── *Test.java           # Unit tests (run with mvn test)
├── *IT.java             # Integration tests (run with mvn verify)
└── *IntegrationTest.java # Integration tests (run with mvn verify)
```

---

## Key Takeaways

1. **JUnit runs tests, Mockito creates mocks** - They work together, not alternatives
2. **Mock = fake object, Stub = configured behavior** - Stub is what you do to a mock
3. **@Mock creates fakes, @InjectMocks creates real object** - Inject mocks into real
4. **@Autowired is for integration tests, @InjectMocks for unit tests** - Different purposes
5. **Unit tests should be 70-80% of your tests** - Fast feedback, test in isolation
6. **Mock only direct dependencies** - Don't mock nested dependencies
7. **Use constructor injection** - Makes testing easy, no ReflectionTestUtils needed
8. **AAA pattern in every test** - Arrange, Act, Assert for clarity
9. **Test naming is important** - `testMethod_Scenario_ExpectedResult()`
10. **Explicit mock() calls teach fundamentals** - Annotations are shortcuts you learn later

---

## Learning Path

### ✅ You've Learned (Your Current Project)
- JUnit 4 basics
- Mockito 2.28.2 fundamentals
- Unit testing with mocks
- AAA pattern
- Constructor injection
- Test isolation

### 🎯 Next Steps (When Ready)
1. **AssertJ** - Better assertions (easiest upgrade)
2. **Spring Test** - Integration testing with Spring
3. **TestContainers** - Real database tests
4. **RestAssured** - API testing
5. **Cucumber** - If business needs readable tests

### 📚 Advanced Topics (Later)
- Performance testing (JMeter, Gatling)
- UI testing (Selenium, Playwright)
- Contract testing (Pact)
- Mutation testing (PIT)
- Test coverage analysis (JaCoCo)

---

**Your Mockito learning project is set up perfectly for mastering unit testing fundamentals!** 🎯
