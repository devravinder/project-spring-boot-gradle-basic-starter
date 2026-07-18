# Testing Guide

## Overview

This project implements multiple test layers to ensure reliability at every level.

| Test Type | Scope | Annotation | Speed |
|-----------|-------|-----------|-------|
| Unit (Service) | Single class, mocked dependencies | `@ExtendWith(MockitoExtension.class)` | ⚡ Fast |
| Unit (Mapper) | MapStruct generated code | Plain JUnit (no Spring) | ⚡ Fast |
| Repository | JPA layer + queries | `@DataJpaTest` | 🔶 Medium |
| Controller (Slice) | Web layer only | `@WebMvcTest` | 🔶 Medium |
| Integration | Full application end-to-end | `@SpringBootTest` | 🐢 Slow |

## Test Structure

```
src/test/java/com/learn/
├── service/impl/
│   └── UserServiceImplTest.java       # Unit tests for business logic
├── mapper/
│   └── UserMapperTest.java            # MapStruct mapping correctness
├── repository/
│   └── UserRepositoryTest.java        # JPA query tests
├── controller/
│   └── UserControllerTest.java        # Slice tests (web layer + validation + errors)
└── integration/
    └── UserIntegrationTest.java       # Full CRUD flow end-to-end
```

## Running Tests

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "com.learn.service.impl.UserServiceImplTest"

# Run specific test method
./gradlew test --tests "com.learn.service.impl.UserServiceImplTest.GetAllUsers.shouldReturnListOfUsers"

# Run by package
./gradlew test --tests "com.learn.integration.*"
```

## Test Types Explained

### 1. Unit Tests — Service Layer

**File:** `UserServiceImplTest.java`

Tests business logic in isolation. All dependencies (repository, mapper) are mocked.

**What it covers:**
- CRUD operation happy paths
- `ResourceNotFoundException` when entity not found
- `DuplicateResourceException` when email already exists
- Email uniqueness check only triggers when email changes on update
- Default `active=true` when not provided

**Key patterns:**
```java
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {
  @Mock private UserRepository userRepository;
  @Mock private UserMapper userMapper;
  @InjectMocks private UserServiceImpl userService;
}
```

### 2. Unit Tests — Mapper

**File:** `UserMapperTest.java`

Tests MapStruct-generated mapping code by instantiating `UserMapperImpl` directly (no Spring context needed).

**What it covers:**
- Entity → Response mapping (all fields)
- Request → Entity mapping (ignores id, timestamps)
- Partial update with null-value ignore strategy
- Null input handling
- List mapping

**Key pattern:**
```java
class UserMapperTest {
  private UserMapper userMapper = new UserMapperImpl();
}
```

### 3. Repository Tests

**File:** `UserRepositoryTest.java`

Tests custom JPA queries against a real H2 database (Liquibase disabled, schema auto-created).

**What it covers:**
- `findByEmail` — found, not found, case sensitivity
- `existsByEmail` — true/false
- Standard CRUD (save, update, delete, findAll)

**Key patterns:**
```java
@DataJpaTest
@TestPropertySource(properties = {
    "spring.liquibase.enabled=false",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserRepositoryTest {
  @Autowired private UserRepository userRepository;
  @Autowired private TestEntityManager entityManager;
}
```

### 4. Controller Slice Tests

**File:** `UserControllerTest.java`

Tests the web layer only — request routing, serialization, validation, and error responses. Service is mocked.

**What it covers:**
- All endpoints: GET, POST, PUT, DELETE
- Correct HTTP status codes (200, 201, 204, 400, 404, 409)
- Validation error responses with field-level messages
- Exception handler integration (`@RestControllerAdvice`)
- JSON request/response serialization

**Key patterns:**
```java
@WebMvcTest(UserController.class)
class UserControllerTest {
  @Autowired private MockMvc mockMvc;
  @MockitoBean private UserService userService;
}
```

> **Spring Boot 4.x note:** Use `@MockitoBean` from `org.springframework.test.context.bean.override.mockito` instead of the deprecated `@MockBean`.

### 5. Integration Tests

**File:** `UserIntegrationTest.java`

Tests the full application stack — controller → service → repository → H2 database.

**What it covers:**
- Full CRUD flow (create → read → update → delete)
- Duplicate email rejection (409)
- Not found scenarios (404)
- Validation rejection (400)
- Field length validation
- Optional fields with defaults

**Key patterns:**
```java
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.liquibase.enabled=false"
})
class UserIntegrationTest {
  @Autowired private MockMvc mockMvc;
  @Autowired private UserRepository userRepository;
}
```

## Dependencies

The following test dependencies are used (managed via `libs.versions.toml`):

| Dependency | Purpose |
|-----------|---------|
| `spring-boot-starter-test` | JUnit 5, Mockito, AssertJ, Spring Test |
| `spring-boot-starter-webmvc-test` | `@WebMvcTest`, `@AutoConfigureMockMvc`, MockMvc |
| `h2` | In-memory database for tests |

## Spring Boot 4.x Import Changes

| Old (3.x) | New (4.x) |
|-----------|-----------|
| `org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest` | `org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` |
| `org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc` | `org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc` |
| `org.springframework.boot.test.mock.mockito.MockBean` | `org.springframework.test.context.bean.override.mockito.MockitoBean` |

## Best Practices Used

1. **`@DisplayName`** — Human-readable test names in reports
2. **`@Nested`** — Logical grouping of tests by method/scenario
3. **`@BeforeEach`** — Consistent test setup, clean state
4. **`@TestPropertySource`** — Override configs for test environment without affecting main app
5. **Disable Liquibase in tests** — Use `ddl-auto=create-drop` for fast schema creation
6. **In-memory H2** — Tests use `jdbc:h2:mem:testdb` instead of file-based storage


## Code Coverage — JaCoCo

### Overview

JaCoCo is integrated to measure test effectiveness and enforce a **75% minimum instruction coverage** threshold. The build fails if coverage drops below this threshold.

### How It Works

| Task | Purpose |
|------|---------|
| `./gradlew test` | Runs tests + generates coverage report |
| `./gradlew jacocoTestReport` | Generates HTML & XML coverage reports |
| `./gradlew jacocoTestCoverageVerification` | Checks coverage meets 75% minimum |
| `./gradlew check` | Runs tests + verification (part of `build`) |

The `test` task automatically triggers `jacocoTestReport`, and `check` triggers `jacocoTestCoverageVerification` — so running `./gradlew build` validates everything.

### Reports

After running tests, reports are available at:

| Format | Location |
|--------|----------|
| HTML | `build/reports/jacoco/test/html/index.html` |
| XML | `build/reports/jacoco/test/jacocoTestReport.xml` |

### Excluded from Coverage

The following classes are excluded from coverage measurement (boilerplate/generated code):

| Exclusion | Reason |
|-----------|--------|
| `StarterApp.class` | Spring Boot main class |
| `**/dto/**` | Data transfer objects (Lombok-generated) |
| `**/entity/**` | JPA entities (Lombok-generated) |
| `**/mapper/*Impl.class` | MapStruct-generated mapper implementations |
| `**/config/**` | Configuration classes |

### Configuration

```kotlin
// build.gradle.kts
jacoco {
    toolVersion = "0.8.12"
}

tasks.jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                minimum = "0.75".toBigDecimal() // 75% instruction coverage
            }
        }
    }
}
```

### If the Build Fails Due to Coverage

1. Run `./gradlew jacocoTestReport` to generate the report
2. Open `build/reports/jacoco/test/html/index.html` in a browser
3. Identify uncovered classes/methods
4. Add tests for the uncovered code paths
