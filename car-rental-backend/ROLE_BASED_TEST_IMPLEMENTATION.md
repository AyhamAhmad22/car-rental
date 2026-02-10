# Role-Based Access Control Test Implementation

## Overview

Complete automated JUnit test suite for role-based access control using Spring Boot + MockMvc. Tests verify that Customer, Employee, and Manager roles have correct access permissions.

## Test Architecture

### Test Structure

```
src/test/java/com/carrental/
├── base/
│   └── BaseRoleAccessTest.java          # Base class with common setup
├── config/
│   └── TestConfig.java                  # Test configuration
├── role/
│   ├── CustomerAccessTest.java          # Customer role tests
│   ├── EmployeeAccessTest.java          # Employee role tests
│   ├── ManagerAccessTest.java           # Manager role tests
│   └── SecurityValidationTest.java      # Security & isolation tests
└── util/
    └── TestJwtUtil.java                 # JWT token generation utility
```

### Test Configuration

**File:** `src/test/resources/application-test.properties`
- Uses H2 in-memory database
- Same JWT configuration as production
- Transactions rolled back after each test

## Test Classes

### 1. BaseRoleAccessTest

**Purpose:** Base class providing common setup for all role tests

**Features:**
- Creates test users (Customer, Employee, Manager)
- Generates JWT tokens for each role
- Provides helper methods
- Uses `@Transactional` for test isolation

**Setup:**
```java
@BeforeEach
void setUp() {
    createTestUsers();      // Creates customer, employee, manager
    generateTestTokens();   // Generates JWT tokens
}
```

### 2. CustomerAccessTest

**Test Count:** 14 tests (8 positive, 6 negative)

**Positive Tests:**
- ✅ View available cars
- ✅ Add/remove favorites
- ✅ Check favorite status
- ✅ Get favorites list
- ✅ View own bookings
- ✅ Create booking
- ✅ View booking details

**Negative Tests:**
- ❌ Cannot access employee bookings (403)
- ❌ Cannot view other customers' bookings (403)
- ❌ Cannot view all bookings without filter (403)
- ❌ Cannot access employee management (403)
- ❌ Cannot delete employee (403)
- ❌ Cannot update booking status (403)

### 3. EmployeeAccessTest

**Test Count:** 13 tests (5 positive, 8 negative)

**Positive Tests:**
- ✅ View assigned bookings only
- ✅ View assigned booking details
- ✅ Update booking status
- ✅ View cars (read-only)
- ✅ View profile

**Negative Tests:**
- ❌ Cannot add favorite (403)
- ❌ Cannot remove favorite (403)
- ❌ Cannot get favorites (403)
- ❌ Cannot check favorite (returns false)
- ❌ Cannot view customer bookings (403)
- ❌ Cannot view unassigned bookings
- ❌ Cannot view other employees' bookings
- ❌ Cannot create/delete employees (403)

### 4. ManagerAccessTest

**Test Count:** 13 tests (9 positive, 4 negative)

**Positive Tests:**
- ✅ View all bookings with assigned employees
- ✅ View all bookings (unfiltered)
- ✅ View dashboard statistics
- ✅ Create employee
- ✅ Update employee
- ✅ Delete employee
- ✅ Get all employees
- ✅ Update booking status
- ✅ View any customer's bookings

**Negative Tests:**
- ❌ Cannot add favorite (403)
- ❌ Cannot remove favorite (403)
- ❌ Cannot get favorites (403)
- ❌ Cannot check favorite (returns false)

### 5. SecurityValidationTest

**Test Count:** 11 tests

**Security Tests:**
- Unauthorized access (no token) → 401
- Invalid token → 401
- Malformed header → 401
- Role isolation (customer → employee endpoint) → 403
- Role isolation (employee → customer endpoint) → 403
- Role isolation (manager → customer endpoint) → 403

**Data Isolation Tests:**
- Customer can only see own bookings
- Employee can only see assigned bookings
- Manager can see all bookings

## Test Execution

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=CustomerAccessTest
mvn test -Dtest=EmployeeAccessTest
mvn test -Dtest=ManagerAccessTest
mvn test -Dtest=SecurityValidationTest
```

### Run with Coverage Report
```bash
mvn test jacoco:report
```

## Test Data Setup

### Test Users Created

1. **Customer 1**
   - Email: `testcustomer@test.com`
   - Role: `customer`
   - ID: `customerUserId`

2. **Customer 2** (for isolation tests)
   - Email: `othercustomer@test.com`
   - Role: `customer`
   - ID: `otherCustomerUserId`

3. **Employee**
   - Email: `testemployee@test.com`
   - Role: `employee`
   - ID: `employeeUserId`

4. **Manager**
   - Email: `testmanager@test.com`
   - Role: `manager`
   - ID: `managerUserId`

### JWT Tokens Generated

- `customerToken` - Valid JWT for customer
- `otherCustomerToken` - Valid JWT for other customer
- `employeeToken` - Valid JWT for employee
- `managerToken` - Valid JWT for manager

## Test Patterns

### AAA Pattern (Arrange, Act, Assert)

All tests follow the AAA pattern:

```java
@Test
@DisplayName("TC-C-001: Customer can view available cars")
void testCustomerCanViewCars() throws Exception {
    // Arrange - Set up test data
    Car car = createTestCar();
    
    // Act - Perform the action
    mockMvc.perform(get("/api/cars")
            .header("Authorization", getAuthHeader(customerToken))
            .contentType(MediaType.APPLICATION_JSON))
    
    // Assert - Verify results
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").isArray());
}
```

### Database Verification

Tests verify both API responses and database state:

```java
// API response check
.andExpect(status().isCreated())
.andExpect(jsonPath("$.message").value("Car added to favorites"));

// Database verification
Favorite favorite = favoriteRepository.findByUserAndCar(user, car).orElse(null);
assert favorite != null : "Favorite should be created in database";
```

## Endpoint Coverage

### Tested Endpoints

| Endpoint | Method | Customer | Employee | Manager |
|----------|--------|---------|----------|---------|
| `/api/cars` | GET | ✅ 200 | ✅ 200 | ✅ 200 |
| `/api/favorites` | GET | ✅ 200 | ❌ 403 | ❌ 403 |
| `/api/favorites/{id}` | POST | ✅ 201 | ❌ 403 | ❌ 403 |
| `/api/favorites/{id}` | DELETE | ✅ 200 | ❌ 403 | ❌ 403 |
| `/api/favorites/{id}/check` | GET | ✅ 200 | ✅ 200 (false) | ✅ 200 (false) |
| `/api/bookings?customerId={id}` | GET | ✅ 200 (own) | ❌ 403 | ✅ 200 (any) |
| `/api/bookings` | GET | ❌ 403 | ❌ 403 | ✅ 200 |
| `/api/bookings/employee` | GET | ❌ 403 | ✅ 200 (assigned) | ✅ 200 (all) |
| `/api/bookings` | POST | ✅ 201 | ❌ | ❌ |
| `/api/bookings/{id}/status` | PATCH | ❌ 403 | ✅ 200 | ✅ 200 |
| `/api/users/employees` | GET | ❌ | ❌ | ✅ 200 |
| `/api/users/employees` | POST | ❌ 403 | ❌ 403 | ✅ 201 |
| `/api/users/employees/{id}` | PUT | ❌ 403 | ❌ 403 | ✅ 200 |
| `/api/users/employees/{id}` | DELETE | ❌ 403 | ❌ 403 | ✅ 200 |
| `/api/statistics` | GET | ❌ | ❌ | ✅ 200 |

## Test Results Summary

### Total Test Count: **51 tests**

- **CustomerAccessTest:** 14 tests
- **EmployeeAccessTest:** 13 tests
- **ManagerAccessTest:** 13 tests
- **SecurityValidationTest:** 11 tests

### Expected Results

- ✅ All positive tests: **200/201 OK**
- ❌ All negative tests: **403 Forbidden** or **401 Unauthorized**
- ✅ Data isolation verified in database
- ✅ Role-based access enforced at API level

## Dependencies

### Required in `pom.xml`

```xml
<!-- H2 Database for Testing -->
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>

<!-- Spring Boot Test (already included) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-test</artifactId>
    <scope>test</scope>
</dependency>
```

## Configuration Files

### `application-test.properties`

```properties
# H2 in-memory database
spring.datasource.url=jdbc:h2:mem:testdb
spring.jpa.hibernate.ddl-auto=create-drop

# JWT (same as production)
jwt.secret=your-secret-key-change-this-in-production-minimum-256-bits
jwt.expiration=86400000
```

## Running Tests in CI/CD

### GitHub Actions Example

```yaml
name: Run Tests

on: [push, pull_request]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 17
        uses: actions/setup-java@v2
        with:
          java-version: '17'
      - name: Run tests
        run: mvn test
```

## Troubleshooting

### Issue: Tests fail with "Table not found"
**Solution:** Ensure H2 dependency is in `pom.xml` and `@SpringBootTest` loads application context

### Issue: JWT token validation fails
**Solution:** Verify `jwt.secret` in `application-test.properties` matches production

### Issue: Database state persists between tests
**Solution:** Ensure `@Transactional` is on base test class

### Issue: MockMvc not found
**Solution:** Ensure `@AutoConfigureMockMvc` is on base test class

## Best Practices

1. ✅ **Isolation:** Each test is independent
2. ✅ **Clean Data:** Fresh test data for each test
3. ✅ **Realistic:** Uses real entity structures
4. ✅ **Comprehensive:** Tests both positive and negative cases
5. ✅ **Verification:** Checks both API and database state
6. ✅ **AAA Pattern:** Clear Arrange-Act-Assert structure
7. ✅ **Descriptive Names:** Test names explain what they test

## Summary

✅ **51 comprehensive test cases** covering all role-based access scenarios  
✅ **H2 in-memory database** for fast, isolated testing  
✅ **JWT token mocking** using real token generation  
✅ **Database verification** ensures data integrity  
✅ **AAA pattern** for clear, maintainable tests  
✅ **Production-ready** test code following best practices  

**All tests are ready to run!** 🎉
