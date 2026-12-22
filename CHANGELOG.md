# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Multi-channel transaction integration management UI (`/transactions/integrations`) with single-click API key setup/rotation, Gmail forwarding setup guide (BCA), iOS Shortcut/webhook tester, per-integration Pause/Resume/Disconnect controls, and lazy-loaded newest-first execution logs
- Cloudflare Email Workers and Postfix free email forwarding relay guide (`docs/guides/EMAIL_FORWARDING_WORKERS.md`)
- Public Password Reset flow (`/forgot-password`, `/reset-password`, `POST /api/v1/auth/forgot-password`, `POST /api/v1/auth/reset-password`) backed by `spring-boot-starter-mail`, `EmailService`, and Flyway `V1_28` single-use SHA-256 reset tokens
- Role-aware `/dashboard` onboarding (Pending Financial Access notice for standard `USER` accounts and Quick Navigation cards for `FINANCIAL`/`ADMIN`/`MONITORING` roles) and styled `/403` access-denied recovery links
- Modular Market Data SPI (`MarketDataProvider`, `MarketDataRouterService`, `AlphaVantageMarketDataProvider`), TTL quote caching, per-`AssetType` provider routing, explicit `POST /api/v1/assets/refresh-prices` sync endpoint (`V1_29` sync metadata), and `docs/guides/MARKET_DATA_PROVIDERS.md`
- Working theme Appearance selector (`Light`/`Dark`/`System`) and browser locale/timezone card in `/account` Preferences, plus yesterday comparison metrics on `/transactions/overview`
- Monorepo verification scripts (`npm run verify`, `npm run verify:all`, `npm run check:secrets`) and `AGENTS.md` / `.agents/` gitignore entries
- Initial monorepo setup with npm workspaces (`apps/web`, `apps/api`, `apps/ios`), documentation (`README`, `CONTRIBUTING`, `CODE_OF_CONDUCT`, `SECURITY`, `LICENSE`, `docs/`), CI workflow, issue/PR templates, and editor configs

### Changed

- Updated `TransactionService.get` / `update` / `delete` / `list` and `TransactionCategoryService` to resolve `Principal` safely via `UserRepository` and validate ownership of `categoryId`, `recurringId`, and `parentId` references
- Updated Web transaction schema and Server Actions (`createTransactionAction`, `updateTransactionAction`) to allow optional categories and standardize `errors` payloads
- Updated 5 CRUD dialogs (`Transactions`, `Categories`, `Recurring`, `Assets`, `API Keys`) and Account Password form to reset/close only after server actions succeed while showing `Loader2` pending states
- Removed synchronous external market API calls from `GET /api/v1/assets/` and `GET /api/v1/assets/{id}`; added mixed-currency summary flags (`currencies`, `hasMixedCurrencies`) and dynamic symbol placeholders in `/assets`
- Granted `WEBHOOK` module permissions to `FINANCIAL` role (`V1_27` and `DatabaseSeeder`) and updated landing page / Gmail guide copy to accurately list supported banks (`BCA`) and universal webhook support

### Fixed

- **Security**: Scoped `GET /api/v1/transactions/integrations/` strictly by authenticated `Principal` (`user_id`) and enforced ownership checks on `PATCH /{id}/status` and `DELETE /{id}`
- Fixed PDF bulk import failing with `404 Category not found` when uncategorized rows sent `categoryId: 0`, and preserved preview rows if bulk submission fails
- Removed non-functional `"Login with Google"` and `"Register with Google"` buttons that omitted `type="button"` and accidentally triggered form submission
- Fixed API keys search filter column mapping and added duplicate email checks plus username/email normalization in `AuthService` and `UserService`
- Removed placeholder `"Test"` text from Account Preferences and static `"+0% from yesterday"` labels from Transaction Overview

### Migration Notes

This monorepo consolidates all finance, admin, auth, storage, and monitoring features (excluding `portfolio`, `note`, `church`, and `blog`) from:

- `aryatripm-frontend` (Next.js 16 / React 19 / TypeScript)
- `aryatripm-backend` (Spring Boot 3.5 / Java 21)
- `aryatripm-ios` (Swift 6 / SwiftUI)
