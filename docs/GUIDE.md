# Project Guide

## Tech Stack

| Category | Technology | Version |
| ---------- | ----------- | --------- |
| Framework | Spring Boot | 4.1.0 |
| Language | Java | — |
| Build Tool | Gradle (Kotlin DSL) | — |
| Database | H2 (file-based) | — |
| Migrations | Liquibase | — |
| API Docs | SpringDoc OpenAPI | 3.0.3 |
| Mapping | MapStruct | 1.6.3 |
| Monitoring | Spring Boot Actuator | — |

## Useful URLs

| URL | Description |
| ----- | ------------- |
| <http://localhost:8082/api/swagger-ui> | Swagger UI |
| <http://localhost:8082/api/v3/api-docs> | OpenAPI JSON |
| <http://localhost:8082/api/h2-console> | H2 Database Console |
| <http://localhost:8082/api/actuator> | Actuator Endpoints |
| <http://localhost:8082/api/actuator/info> | Git & Build Info |

> **H2 Console:** Use JDBC URL `jdbc:h2:file:./data/app`, username `sa`, no password.

## Gradle Plugins & Commands

### Spotless (Code Formatting)

Auto-formats Java code using Google Java Format on every compilation.

```bash
# Auto-format all Java files
./gradlew spotlessApply

# Check formatting (CI-friendly, fails if unformatted)
./gradlew spotlessCheck
```

**What it does (in order):**

1. `cleanthat` — Code modernization refactors
2. `removeUnusedImports` — Strips dead imports
3. `importOrder` — Sorts imports
4. `formatAnnotations` — Annotations on separate lines
5. `googleJavaFormat` — Applies Google Java style
6. `trimTrailingWhitespace` — Removes trailing spaces
7. `endWithNewline` — Ensures file ends with newline

> Spotless runs automatically before `compileJava` — no manual step needed.

### Ben Manes Versions (Dependency Updates)

Check for outdated dependencies:

```bash
./gradlew dependencyUpdates
```

Outputs a report showing which dependencies have newer versions available.

### Git Properties

Exposes git commit info (branch, commit hash, time, message) via Actuator's `/info` endpoint. No manual command needed — generated automatically during build.

## Project Structure

```text
src/main/java/com/learn/
├── StarterApp.java              # Application entry point
├── controller/                  # REST controllers
├── dto/
│   ├── request/                 # Request DTOs with validation
│   └── response/                # Response DTOs
├── entity/                      # JPA entities
├── exception/                   # Global exception handling
├── mapper/                      # MapStruct mappers
├── repository/                  # Spring Data JPA repositories
└── service/                     # Business logic layer

src/main/resources/
├── application.yaml             # App configuration
└── db/changelog/
    ├── db.changelog-master.yaml # Liquibase master changelog
    ├── migrations/              # Schema migrations
    └── seed/                    # Seed data
```

## Database Migrations

Migrations are managed by Liquibase. Add new changesets under:

- `src/main/resources/db/changelog/migrations/` — Schema changes
- `src/main/resources/db/changelog/seed/` — Seed/reference data

Include them in `db.changelog-master.yaml`. Liquibase runs automatically on startup.

## Dependency Management

All versions are centralized in `gradle/libs.versions.toml`. To update a dependency:

1. Change the version in `[versions]` section
2. Run `./gradlew dependencyUpdates` to check for newer versions
3. Rebuild: `./gradlew build`
