# Development Guide

This guide covers everything you need to know to develop Finance Tracker locally.

## Prerequisites

| Tool | Version | Installation |
|------|---------|-------------|
| Node.js | ≥ 20.x | [nodejs.org](https://nodejs.org/) |
| npm | ≥ 10.x | Included with Node.js |
| Java | 21 (GraalVM) | [graalvm.org](https://www.graalvm.org/) |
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
# Create the database
createdb finance_tracker

# Or using psql
psql -c "CREATE DATABASE finance_tracker;"
```

### 3. Environment Configuration

```bash
# Web app
cp apps/web/.env.example apps/web/.env.local

# API server
cp apps/api/src/main/resources/application.yml.example \
   apps/api/src/main/resources/application.yml
```

### 4. Start Development Servers

Open **three terminal windows**:

```bash
# Terminal 1 — API Server
cd apps/api && ./mvnw spring-boot:run

# Terminal 2 — Web App
npm run dev

# Terminal 3 — (Optional) Watch shared types
npm run dev --workspace=packages/shared-types
```

## Common Tasks

### Running Tests

```bash
# All tests
npm run test

# Web tests only
npm run test --workspace=apps/web

# API tests only
cd apps/api && ./mvnw verify

# iOS tests
cd apps/ios && xcodebuild test \
  -project FinanceTracker/FinanceTracker.xcodeproj \
  -scheme FinanceTracker \
  -destination 'platform=iOS Simulator,name=iPhone 16'
```

### Code Quality

```bash
# Lint all packages
npm run lint

# Format all files
npm run format

# Type checking
npm run typecheck
```

### Building for Production

```bash
# Web
npm run build --workspace=apps/web

# API
cd apps/api && ./mvnw package -DskipTests

# iOS — use Xcode Archive or:
cd apps/ios && xcodebuild archive \
  -project FinanceTracker/FinanceTracker.xcodeproj \
  -scheme FinanceTracker \
  -archivePath build/FinanceTracker.xcarchive
```

## Useful Scripts

| Command | Description |
|---------|-------------|
| `npm run dev` | Start web dev server |
| `npm run build` | Build all JS/TS workspaces |
| `npm run lint` | Lint all JS/TS workspaces |
| `npm run format` | Format code with Prettier |
| `npm run format:check` | Check formatting (CI) |
| `npm run typecheck` | TypeScript type checking |
| `npm run test` | Run all tests |
| `npm run clean` | Remove all build artifacts and `node_modules` |

## IDE Setup

### VS Code (Recommended)

The repository includes recommended extensions (`.vscode/extensions.json`). Install them when prompted.

### IntelliJ IDEA

For the Spring Boot API:
1. Open `apps/api` as a project
2. Configure JDK 21
3. Enable annotation processing for Lombok (if used)

### Xcode

For the iOS app:
1. Open `apps/ios/FinanceTracker/FinanceTracker.xcodeproj`
2. Select your development team in Signing & Capabilities
3. Build & run on simulator

## Troubleshooting

### Common Issues

**`npm install` fails with workspace errors**
```bash
npm run clean && npm install
```

**API server won't start — database connection refused**
```bash
# Ensure PostgreSQL is running
brew services start postgresql@15
```

**iOS build fails with signing errors**
- Open Xcode → Select project → Signing & Capabilities
- Choose "Automatically manage signing"
- Select your personal team

---

For more help, [open an issue](https://github.com/aryatripm/finance-tracker/issues/new) or check the [architecture docs](../architecture/OVERVIEW.md).
