# apps/api

Spring Boot REST API server for Finance Tracker.

## Migration Source

Migrated from `aryatripm-backend` — includes **13 of 17 feature modules** (`transaction`, `asset`, `webhook`, `audit`, `auth`, `user`, `apikey`, `file`, `r2`, `role`, `module`, `menu`, `monitoring`) plus shared infrastructure (`common`, `config`, `db`, `error`, `util`, Flyway migrations, and tests).

Excluded modules: `portfolio`, `note`, `church`, `blog`.

## Tech Stack

- Spring Boot 3.5.3 (Java 21 / GraalVM)
- Maven (`./mvnw`)
- Spring Security (JWT + API Key authentication)
- Spring Data JPA + PostgreSQL + Flyway
- Apache PDFBox (bank statement parsing)
- AWS S3 SDK (Cloudflare R2 storage)
- SpringDoc OpenAPI / Swagger UI
- Actuator + Logstash Logback Encoder
- JUnit 5, Mockito & Testcontainers

## Local Run

Default port: `3001` (`/api/v1/*`). See [`MIGRATION.md`](../../docs/guides/MIGRATION.md) and [`DEVELOPMENT.md`](../../docs/guides/DEVELOPMENT.md).
