# Architecture Overview

This document describes the architecture of the Finance Tracker monorepo across all three migrated applications.

## System Architecture

```
                    ┌─────────────────────────────────────────┐
                    │                Clients                  │
                    │                                         │
                    │  ┌─────────────┐    ┌─────────────┐    │
                    │  │  Web App    │    │   iOS App   │    │
                    │  │ (Next.js)   │    │  (SwiftUI)  │    │
                    │  └──────┬──────┘    └──────┬──────┘    │
                    └─────────┼──────────────────┼───────────┘
                              │                  │
                              │  HTTPS / REST    │
                              │  (/api/v1/*)     │
                              └────────┬─────────┘
                                       │
                    ┌──────────────────▼──────────────────────┐
                    │              API Server                 │
                    │         (Spring Boot 3.5 / Java 21)     │
                    │                                         │
                    │  ┌──────┐ ┌───────────┐ ┌───────┐      │
                    │  │ Auth │ │Transaction│ │ Asset │ ...  │
                    │  └───┬──┘ └─────┬─────┘ └───┬───┘      │
                    │      │          │           │          │
                    │  ┌───▼──────────▼───────────▼───────┐  │
                    │  │   Spring Data JPA + Flyway       │  │
                    │  └──────────────┬───────────────────┘  │
                    └─────────────────┼───────────────────────┘
                                      │
                    ┌─────────────────▼───────────────────────┐
                    │           PostgreSQL Database           │
                    └─────────────────────────────────────────┘
```

## Monorepo Structure

| App        | Technology                       | Description                                                                                                                  |
| ---------- | -------------------------------- | ---------------------------------------------------------------------------------------------------------------------------- |
| `apps/web` | Next.js 16, React 19, TypeScript | Web application with marketing landing page, auth, transaction & asset dashboard, reports, RBAC, and monitoring              |
| `apps/api` | Spring Boot 3.5, Java 21         | REST API server handling auth, transactions, bank statement parsing, assets, webhooks, RBAC, file/R2 storage, and audit logs |
| `apps/ios` | Swift 6+, SwiftUI                | Native iOS application using MVVM architecture for transactions, budgets, recurring items, reports, and asset tracking       |

## Module Architecture

### API Modules (`apps/api`)

The Spring Boot backend uses a **feature-based modular architecture** (13 feature modules + shared infrastructure):

```
com.financetracker (migrated from com.aryatripm.backend)/
├── common/               # Auditable base entity
├── config/               # SecurityConfiguration, ApplicationConfig, AuthManager, R2 & File properties
├── db/                   # DatabaseSeeder (non-prod)
├── error/                # GlobalExceptionHandler, custom 401/403/error handlers
├── util/                 # JWT & API key auth filters, RequestLoggingFilter, WebResponse, PagingResponse, QueryHelper
└── features/
    ├── transaction/      # Transactions, categories, budgets, recurring rules, reports, overview metrics, integrations & BCA parsers
    ├── asset/            # Financial assets tracking, mixed-currency summary, marketdata/ SPI & router
    ├── webhook/          # Email transaction & email forwarding webhooks
    ├── audit/            # Hibernate & AOP audit logging
    ├── auth/             # Login, registration (duplicate email/username checks), JWT refresh, logout & single-use password reset (`EmailService`)
    ├── user/             # User management & profile endpoints
    ├── apikey/           # API key generation & revocation
    ├── file/             # Chunked local file uploads & preview
    ├── r2/               # Cloudflare R2 (S3-compatible) multipart uploads & presigned URLs
    ├── role/             # Role & permission management
    ├── module/           # Module & module group registry
    ├── menu/             # Dynamic sidebar menu hierarchy
    └── monitoring/       # Server CPU/memory/disk metrics & history
```

### Web Modules (`apps/web`)

The Next.js web app uses the **App Router** with feature-based server actions, components, and repository layers:

```
src/
├── app/
│   ├── (marketing)/              # Public Financial Tracker landing page (migrated from financial-tracker/)
│   ├── (auth)/                   # Login, Register, Forgot Password & Reset Password flows
│   ├── (dashboard)/              # Authenticated dashboard routes
│   │   ├── dashboard/            # Role-aware dashboard home (pending access vs module quick links)
│   │   ├── transactions/         # Transactions, overview, categories, recurring, reports, integrations
│   │   ├── assets/               # Financial asset tracking & explicit market price refresh
│   │   ├── account/              # Profile, security, appearance preferences & API key management
│   │   ├── users/                # User management
│   │   ├── roles/                # Role & permission management
│   │   ├── menus/                # Sidebar menu configuration
│   │   ├── modules/              # Modules & module groups
│   │   └── monitoring/           # Server metrics & audit logs
│   └── api/                      # Next.js proxy routes for file & R2 previews
├── components/
│   ├── ui/                       # shadcn/ui primitives (32 components)
│   ├── common/                   # DataTable, Sidebar, Breadcrumb, FormInput, IconPicker, PermissionGuard, etc.
│   └── providers/                # AuthProvider, ReactQueryProvider, ThemeProvider
├── hooks/                        # Custom React hooks (use-data-table, use-permission, use-r2-upload, etc.)
├── lib/
│   ├── constants/                # Cookie, table & route constants
│   ├── features/                 # Feature models, repositories & Zod validations
│   ├── helpers/                  # HTTP client, JWT utils, query builder, formatters
│   ├── stores/                   # Zustand auth store
│   └── types/                    # Shared WebResponse types
└── middlewares/                  # Auth & RBAC route middleware
```

### iOS Modules (`apps/ios`)

The iOS app follows **MVVM** architecture with protocol-oriented services and a central dependency container:

```
FinanceTracker/
├── FinanceTrackerApp.swift       # App entry point & debug screen/test launch arguments
├── App/                          # AppState, MainTabView, AppleFloatingMenuBar, navigation routes
├── Core/
│   ├── Network/                  # APIClient, APIEndpoint, NetworkError, WebResponse
│   ├── Storage/                  # KeychainHelper for token persistence
│   ├── DI/                       # DependencyContainer
│   ├── Theme/                    # ThemeColors & ViewModifiers
│   ├── Utils/                    # CurrencyFormatter & DateUtils
│   ├── Mocks/                    # MockServices for previews & testing
│   └── Testing/                  # ViewModelUnitTests
├── Features/
│   ├── Transactions/             # Home dashboard, transaction list/form, categories, budgets, recurring, reports
│   ├── Assets/                   # Financial asset list, summary & form
│   ├── Auth/                     # Login & auth state
│   └── Profile/                  # Current user profile
└── Assets.xcassets/              # App icons & accent colors
```

## Data Flow

### Authenticated Request Flow

```
Client (Web / iOS)
    → Request with Bearer JWT (or X-API-KEY for webhooks/integrations)
    → ApiKeyAuthenticationFilter → JwtAuthenticationFilter → RequestLoggingFilter
    → Controller (@PreAuthorize permission/role check)
    → Service → JPA Repository → PostgreSQL
    → WebResponse<T> (with optional PagingResponse)
```

### Bank Statement Import

```
PDF / Statement Upload → POST /api/v1/transactions/import
    → BankStatementParserService → Bank-specific parser (e.g., BCA Debit / Credit Card)
    → TransactionCategoryMatchingService → Batch save Transactions + TransactionIntegrationLog
    → Response with import summary
```

### Market Data Price Sync Flow

```
POST /api/v1/assets/refresh-prices
    → AssetService.refreshPrices()
    → MarketDataRouterService (in-memory TTL cache + per-AssetType provider chain)
    → MarketDataProvider implementation (e.g., AlphaVantageMarketDataProvider)
    → Update Asset currentPrice, priceProvider, and lastPriceSyncedAt
```

`GET /api/v1/assets/` and `GET /api/v1/assets/{id}` read directly from PostgreSQL without triggering synchronous external HTTP calls.

## Key Design Decisions

| Decision             | Choice                    | Rationale                                                                                           |
| -------------------- | ------------------------- | --------------------------------------------------------------------------------------------------- |
| Monorepo             | npm workspaces (`apps/*`) | Unified repository for Web, API, and iOS with consistent CI, formatting, and documentation          |
| API framework        | Spring Boot 3.5 (Java 21) | Strong typing, mature Spring Security & JPA ecosystem, Flyway database versioning                   |
| Web framework        | Next.js 16 (App Router)   | Server Actions, React 19, Tailwind CSS v4, Turbopack                                                |
| iOS architecture     | MVVM + SwiftUI            | Native declarative UI, zero external package dependencies, protocol-based DI & testable view models |
| Database             | PostgreSQL + Flyway       | ACID compliance for financial records and versioned SQL migrations                                  |
| Auth & Authorization | JWT + API Keys + RBAC     | Stateless Bearer auth for web/iOS, `X-API-KEY` for webhooks, granular module permissions            |

## Security Considerations

- All endpoints require JWT or API key authentication except explicit public routes (`/api/v1/auth/**`, `/api/v1/files/preview/**`, `/api/v1/r2/preview/**`, `/error/**`)
- Bank account credentials are never ingested or stored — statements are imported via PDF upload or forwarded emails
- Hibernate & AOP audit listeners record entity mutations in `audit_logs`
- Input validation enforced with Zod (Web) and Bean Validation (`@Valid`, API)

---

For further details, see:

- [API Documentation](../api/README.md)
- [Development Guide](../guides/DEVELOPMENT.md)
- [Email Forwarding Workers Guide](../guides/EMAIL_FORWARDING_WORKERS.md)
- [Modular Market Data Providers Guide](../guides/MARKET_DATA_PROVIDERS.md)
- [Migration Guide](../guides/MIGRATION.md)
