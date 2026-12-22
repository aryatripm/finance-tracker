# Development Guide

This guide covers everything you need to know to develop Finance Tracker locally.

## Prerequisites

| Tool | Version | Installation |
|------|---------|-------------|
| Node.js | ≥ 20.x | [nodejs.org](https://nodejs.org/) |
| npm | ≥ 10.x | Included with Node.js |
| Java | 21 (GraalVM recommended) | [graalvm.org](https://www.graalvm.org/) |
| PostgreSQL | ≥ 15 | [postgresql.org](https://www.postgresql.org/) |
| Xcode | ≥ 16 | Mac App Store |

## Project Setup

### 1. Clone & Install

```bash
git clone https://github.com/aryatripm/finance-tracker.git
cd finance-tracker
npm install
```

### 2. Database Setup

```bash
# Create local development database
createdb finance_tracker

# Or using psql
psql -c "CREATE DATABASE finance_tracker;"
```

Flyway migrations in `apps/api/src/main/resources/db/migration/` run automatically when the API starts.

### 3. Environment & App Configuration

```bash
# Web app
cp apps/web/.env.example apps/web/.env.local

# API server
cp apps/api/src/main/resources/application.properties.example \
   apps/api/src/main/resources/application.properties
```

Update the database connection, JWT secret, CORS origins (`http://localhost:3000`), and optional R2, AlphaVantage, and SMTP mail (`MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`, `FRONTEND_URL`) keys in your local config files (never commit secrets).

### 4. Start Development Servers

```bash
# Terminal 1 — API Server (http://localhost:3001)
cd apps/api && ./mvnw spring-boot:run

# Terminal 2 — Web App (http://localhost:3000)
npm run dev
```

For iOS, open `apps/ios/FinanceTracker.xcodeproj` in Xcode and run on an iOS Simulator.

## Common Tasks

### Running Tests

```bash
# Web tests (if present)
npm run test

# API tests (unit + Testcontainers integration tests)
cd apps/api && ./mvnw verify

# iOS build / tests
cd apps/ios && xcodebuild build \
  -project FinanceTracker.xcodeproj \
  -scheme FinanceTracker \
  -destination 'platform=iOS Simulator,name=iPhone 16' \
  CODE_SIGNING_ALLOWED=NO
```

### Code Quality

```bash
# Lint web workspace
npm run lint

# Type checking
npm run typecheck

# Format repository files
npm run format

# Check formatting (CI)
npm run format:check
```

### Building for Production

```bash
# Web
npm run build

# API
cd apps/api && ./mvnw package -DskipTests

# iOS
cd apps/ios && xcodebuild archive \
  -project FinanceTracker.xcodeproj \
  -scheme FinanceTracker \
  -archivePath build/FinanceTracker.xcarchive
```

## Useful Root Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Start Next.js web dev server (`apps/web`) |
| `npm run build` | Build Next.js web app |
| `npm run lint` | Lint web app |
| `npm run typecheck` | TypeScript type check for web app |
| `npm run test` | Run web workspace tests |
| `npm run format` | Format code with Prettier |
| `npm run format:check` | Verify formatting |
| `npm run clean` | Clean build artifacts and `node_modules` |

## IDE Setup

### VS Code

The repository includes `.vscode/extensions.json` and `.vscode/settings.json` for ESLint, Prettier, Tailwind CSS, EditorConfig, and Java/Spring Boot support.

### IntelliJ IDEA

For the Spring Boot API (`apps/api`):
1. Open `apps/api/pom.xml` as a Maven project
2. Configure JDK 21
3. Enable annotation processing for Lombok

### Xcode

For the iOS app (`apps/ios`):
1. Open `apps/ios/FinanceTracker.xcodeproj`
2. Configure your signing team under Signing & Capabilities
3. Select an iPhone simulator and run

## Troubleshooting

### `npm install` fails with workspace errors

```bash
npm run clean && npm install
```

### API server fails to start — database connection refused

```bash
# Ensure PostgreSQL is running
brew services start postgresql@15
```

### iOS build fails with signing errors

- Open Xcode → Select the `FinanceTracker` target → Signing & Capabilities
- Enable "Automatically manage signing" and choose your development team, or pass `CODE_SIGNING_ALLOWED=NO` for simulator builds.

---

For more help, [open an issue](https://github.com/aryatripm/finance-tracker/issues/new), see [`OVERVIEW.md`](../architecture/OVERVIEW.md), or read the [Free Email Forwarding Workers Guide](EMAIL_FORWARDING_WORKERS.md) for setting up Cloudflare Email Workers / Postfix relays.
