# Migration Guide

This document describes how to migrate finance tracker features from the original repositories into this monorepo.

## Source Repositories

| Repository | Technology | Relevant Modules |
|-----------|-----------|-----------------|
| `aryatripm-frontend` | Next.js 16 / React 19 | `src/app/financial-tracker/`, `src/app/(dashboard)/transactions/` |
| `aryatripm-backend` | Spring Boot 3.5 / Java 21 | `features/transaction/`, `features/portfolio/`, `features/webhook/` |
| `aryatripm-ios` | Swift 6 / SwiftUI | `Features/Transactions/`, `Features/Assets/` |

## Migration Steps

### Phase 1: Web Application (`apps/web`)

#### Files to Migrate from `aryatripm-frontend`

```
Source                                              → Destination
─────────────────────────────────────────────────────────────────
src/app/financial-tracker/                          → apps/web/src/app/(marketing)/
src/app/(dashboard)/transactions/                   → apps/web/src/app/(dashboard)/transactions/
src/components/ (transaction-related)               → apps/web/src/components/
src/hooks/ (transaction-related)                    → apps/web/src/hooks/
src/lib/ (API client, utils)                        → apps/web/src/lib/
```

#### Checklist

- [ ] Copy Next.js configuration (`next.config.ts`, `tailwind.config.ts`, etc.)
- [ ] Copy transaction-related pages and components
- [ ] Copy financial tracker landing page
- [ ] Copy shared UI components (shadcn/ui)
- [ ] Update import paths (`@/` → verify alias)
- [ ] Copy and adapt environment variables
- [ ] Update API endpoint configuration
- [ ] Verify build succeeds

### Phase 2: API Server (`apps/api`)

#### Files to Migrate from `aryatripm-backend`

```
Source                                              → Destination
─────────────────────────────────────────────────────────────────
pom.xml (extract relevant deps)                     → apps/api/pom.xml
src/main/java/.../features/transaction/             → apps/api/src/main/java/.../features/transaction/
src/main/java/.../features/portfolio/               → apps/api/src/main/java/.../features/portfolio/
src/main/java/.../features/webhook/                 → apps/api/src/main/java/.../features/webhook/
src/main/java/.../features/audit/                   → apps/api/src/main/java/.../features/audit/
src/main/java/.../features/auth/ (if needed)        → apps/api/src/main/java/.../features/auth/
src/main/java/.../features/user/ (if needed)        → apps/api/src/main/java/.../features/user/
src/test/java/.../features/transaction/             → apps/api/src/test/java/.../features/transaction/
application.yml / application.properties            → apps/api/src/main/resources/
```

#### Checklist

- [ ] Create new `pom.xml` with only finance-related dependencies
- [ ] Update package names (`com.aryatripm.backend` → `com.financetracker`)
- [ ] Copy transaction feature module (controller, service, repository, model, parser)
- [ ] Copy portfolio feature module
- [ ] Copy audit module (or simplify)
- [ ] Copy webhook module
- [ ] Extract and copy shared infrastructure (auth, security config, exception handling)
- [ ] Copy and update `application.yml`
- [ ] Copy database migration scripts
- [ ] Copy and update test files
- [ ] Verify `./mvnw verify` passes

### Phase 3: iOS Application (`apps/ios`)

#### Files to Migrate from `aryatripm-ios`

```
Source                                              → Destination
─────────────────────────────────────────────────────────────────
aryatripm-ios/Features/Transactions/                → apps/ios/FinanceTracker/Features/Transactions/
aryatripm-ios/Features/Assets/                      → apps/ios/FinanceTracker/Features/Assets/
aryatripm-ios/Core/Network/                         → apps/ios/FinanceTracker/Core/Network/
aryatripm-ios/Core/Storage/                         → apps/ios/FinanceTracker/Core/Storage/
aryatripm-ios/Core/DI/                              → apps/ios/FinanceTracker/Core/DI/
aryatripm-ios/Core/Theme/                           → apps/ios/FinanceTracker/Core/Theme/
aryatripm-ios/Core/Utils/                           → apps/ios/FinanceTracker/Core/Utils/
aryatripm-ios/Assets.xcassets                       → apps/ios/FinanceTracker/Assets.xcassets
```

#### Checklist

- [ ] Create new Xcode project (`FinanceTracker`) in `apps/ios/`
- [ ] Copy transaction-related Views, ViewModels, Models, Services
- [ ] Copy asset/portfolio feature module
- [ ] Copy Core infrastructure (Network, Storage, DI, Theme, Utils)
- [ ] Update bundle identifier and project name
- [ ] Update API base URL configuration
- [ ] Remove references to non-finance features (Auth can be kept as needed)
- [ ] Verify build succeeds on simulator

### Phase 4: Shared Packages

- [ ] Extract common TypeScript types from web app into `packages/shared-types`
- [ ] Set up shared ESLint config in `packages/eslint-config`
- [ ] Set up shared TypeScript config in `packages/tsconfig`

## Post-Migration Checklist

- [ ] All three apps build successfully
- [ ] All existing tests pass
- [ ] CI pipeline runs green
- [ ] API endpoints return expected responses
- [ ] Web app renders correctly
- [ ] iOS app runs on simulator
- [ ] Environment variables documented in `.env.example` files
- [ ] README updated with any new setup instructions

## Important Notes

> [!WARNING]
> Do not copy `.env`, `.env.local`, or any files containing secrets. Create new `.env.example` files with placeholder values.

> [!NOTE]
> The original repositories will remain untouched. This migration creates a fresh copy in the monorepo structure.

> [!TIP]
> When migrating Java files, consider updating the base package from `com.aryatripm.backend` to `com.financetracker` for the open-source release.
