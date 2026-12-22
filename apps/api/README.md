# apps/api

Spring Boot REST API server for Finance Tracker.

## Migration Source

Migrated from `aryatripm-backend` — includes **13 of 17 feature modules** (`transaction`, `asset`, `webhook`, `audit`, `auth`, `user`, `apikey`, `file`, `r2`, `role`, `module`, `menu`, `monitoring`) plus shared infrastructure (`common`, `config`, `db`, `error`, `util`, Flyway migrations, and tests).

Excluded modules: `portfolio`, `note`, `church`, `blog`.

## Tech Stack

- Spring Boot 3.5.3 (Java 21 / GraalVM)
- Maven (`./mvnw`)
- Spring Security (JWT + API Key authentication)
- Spring Data JPA + PostgreSQL + Flyway (23 migrations, latest `V1_29`)
- Spring Mail (`JavaMailSender` for optional SMTP password reset emails)
- Modular `MarketDataProvider` SPI + `MarketDataRouterService` (`AlphaVantageMarketDataProvider`)
- Apache PDFBox (bank statement parsing)
- AWS S3 SDK (Cloudflare R2 storage)
- SpringDoc OpenAPI / Swagger UI
- Actuator + Logstash Logback Encoder
- JUnit 5, Mockito & Testcontainers

## Endpoints & Configuration

- Default port: `3001` (`/api/v1/*`, `97` controller endpoints across `13` feature modules).
- Config templates: [`application.properties.example`](src/main/resources/application.properties.example) and [`.env.example`](.env.example).
- References: [`API Documentation`](../../docs/api/README.md), [`Market Data Providers Guide`](../../docs/guides/MARKET_DATA_PROVIDERS.md), [`Email Forwarding Workers Guide`](../../docs/guides/EMAIL_FORWARDING_WORKERS.md), and [`DEVELOPMENT.md`](../../docs/guides/DEVELOPMENT.md).
