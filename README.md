# Spring Boot Gradle Starter

A well-structured Spring Boot starter project designed for collaborative development. Pre-configured with everything a team needs to build, maintain, and scale a production-grade application.

## What a Good Project Needs

| Concern | Solution                                        | Tool |
|---------|-------------------------------------------------|------|
| DB Migrations | Version-controlled schema changes               | Liquibase |
| API Documentation | Auto-generated, always up-to-date docs          | SpringDoc OpenAPI |
| Metrics & Management | Health checks, metrics, environment info        | Spring Boot Actuator |
| Code Formatting | Consistent style across the team                | Spotless (Google Java Format) |
| Library Update Checker | Know when dependencies are outdated             | Ben Manes Versions Plugin |
| Pre-commit Checks | Format & validate before compilation            | Spotless auto-runs on build |
| Code Coverage | Measure test effectiveness, enforce 75% minimum | JaCoCo |
| Git Info | Track which commit is deployed                  | Git Properties Plugin |

## What a Good Spring Boot Project Needs

| Concern | Solution | Tool |
|---------|----------|------|
| Object Mapping | Compile-time DTO ↔ Entity mapping | MapStruct |
| Boilerplate Reduction | No manual getters/setters/constructors | Lombok |
| Centralized Versions | Single source of truth for all dependencies | Gradle Version Catalog (`libs.versions.toml`) |
| Request Validation | Declarative input validation | `spring-boot-starter-validation` |
| Configuration Properties | Type-safe externalized config | `@ConfigurationProperties` + annotation processor |
| Global Exception Handling | Consistent error responses | `@ControllerAdvice` |

## Quick Start

```bash
# Run the app
./gradlew bootRun

# Format code
./gradlew spotlessApply

# Check for dependency updates
./gradlew dependencyUpdates

# Build (includes coverage check — fails if < 75%)
./gradlew build

# Generate coverage report only
./gradlew jacocoTestReport
# Report: build/reports/jacoco/test/html/index.html
```

App runs on **<http://localhost:8082/api>**

## Documentation

See [docs/GUIDE.md](docs/GUIDE.md) for detailed information on project structure, plugin usage, URLs, and database migrations.
