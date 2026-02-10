# Role-Based Access Control Tests

## Overview

This test suite provides comprehensive automated tests for role-based access control (RBAC) in the Car Rental application. Tests verify that each role (Customer, Employee, Manager) can only access appropriate endpoints and data.

## Test Structure

### Test Classes

1. **CustomerAccessTest** - Tests customer role permissions
   - Positive: Can view cars, favorites, own bookings, create bookings
   - Negative: Cannot access employee bookings, employee management, statistics

2. **EmployeeAccessTest** - Tests employee role permissions
   - Positive: Can view assigned bookings, update status, view cars
   - Negative: Cannot access favorites, customer bookings, employee management

3. **ManagerAccessTest** - Tests manager role permissions
   - Positive: Can view all bookings, manage employees, view statistics
   - Negative: Cannot access favorites, customer "My Bookings"

4. **SecurityValidationTest** - Tests security and data isolation
   - Unauthorized access (no token, invalid token)
   - Role isolation
   - Data isolation between roles

### Base Classes

- **BaseRoleAccessTest** - Common setup for all role tests
  - Creates test users (customer, employee, manager)
  - Generates JWT tokens for each role
  - Provides helper methods for creating test data

- **TestJwtUtil** - Utility for generating test JWT tokens

## Running Tests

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

### Run with Coverage
```bash
mvn test jacoco:report
```

## Test Configuration

### Database
- Uses H2 in-memory database for testing
- Configured in `application-test.properties`
- Database is created fresh for each test class
- Transactions are rolled back after each test

### JWT Tokens
- Tokens are generated using the same JwtUtil as production
- Tokens include: email, role, userId
- Tokens are valid for testing purposes

## Test Coverage

### Endpoints Tested

| Endpoint | Customer | Employee | Manager |
|----------|----------|----------|---------|
| `GET /api/cars` | ✅ | ✅ | ✅ |
| `GET /api/favorites` | ✅ | ❌ 403 | ❌ 403 |
| `POST /api/favorites/{id}` | ✅ | ❌ 403 | ❌ 403 |
| `DELETE /api/favorites/{id}` | ✅ | ❌ 403 | ❌ 403 |
| `GET /api/favorites/{id}/check` | ✅ | ✅ (false) | ✅ (false) |
| `GET /api/bookings?customerId={id}` | ✅ (own only) | ❌ 403 | ✅ (any) |
| `GET /api/bookings` | ❌ 403 | ❌ 403 | ✅ |
| `GET /api/bookings/employee` | ❌ 403 | ✅ (assigned) | ✅ (all) |
| `POST /api/bookings` | ✅ | ❌ | ❌ |
| `GET /api/users/employees` | ❌ | ❌ | ✅ |
| `POST /api/users/employees` | ❌ 403 | ❌ 403 | ✅ |
| `PUT /api/users/employees/{id}` | ❌ 403 | ❌ 403 | ✅ |
| `DELETE /api/users/employees/{id}` | ❌ 403 | ❌ 403 | ✅ |
| `GET /api/statistics` | ❌ | ❌ | ✅ |

## Test Patterns

### AAA Pattern (Arrange, Act, Assert)

All tests follow the AAA pattern:

```java
@Test
void testExample() {
    // Arrange - Set up test data
    Car car = createTestCar();
    
    // Act - Perform the action
    mockMvc.perform(get("/api/cars")
            .header("Authorization", getAuthHeader(customerToken)))
    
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

// Database verification
Favorite favorite = favoriteRepository.findByUserAndCar(user, car).orElse(null);
assert favorite != null : "Favorite should be created in database";
```

## Dependencies

### Required Test Dependencies
- `spring-boot-starter-test` - MockMvc, JUnit, AssertJ
- `h2` - In-memory database for testing
- `jwt` libraries - For token generation

### Maven Configuration
```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>test</scope>
</dependency>
```

## Troubleshooting

### Tests Fail with Database Errors
- Ensure H2 dependency is in `pom.xml`
- Check `application-test.properties` configuration
- Verify `@Transactional` is on base test class

### JWT Token Errors
- Verify `jwt.secret` in `application-test.properties` matches production
- Check token generation in `TestJwtUtil`
- Ensure `JwtUtil` is properly autowired

### MockMvc Errors
- Ensure `@AutoConfigureMockMvc` is on base class
- Check `@SpringBootTest` annotation
- Verify controllers are properly scanned

## Continuous Integration

These tests are designed to run in CI/CD pipelines:

```yaml
# Example GitHub Actions
- name: Run Tests
  run: mvn test
```

## Best Practices

1. **Isolation**: Each test is independent and uses `@Transactional`
2. **Clean Data**: Test data is created fresh for each test
3. **Realistic Scenarios**: Tests use realistic data structures
4. **Comprehensive Coverage**: Tests cover both positive and negative cases
5. **Database Verification**: Tests verify both API and database state

## Future Enhancements

- Add integration tests with Testcontainers (MySQL)
- Add performance tests for role-based queries
- Add tests for edge cases (deleted users, inactive accounts)
- Add tests for concurrent access scenarios
