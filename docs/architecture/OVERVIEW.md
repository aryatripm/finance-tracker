# Architecture Overview

This document describes the high-level architecture of the Finance Tracker monorepo.

## System Architecture

```
                    ┌─────────────────────────────────────────┐
                    │              Clients                     │
                    │                                         │
                    │  ┌─────────────┐    ┌─────────────┐    │
                    │  │  Web App    │    │   iOS App   │    │
                    │  │ (Next.js)   │    │  (SwiftUI)  │    │
                    │  └──────┬──────┘    └──────┬──────┘    │
                    └─────────┼──────────────────┼───────────┘
                              │                  │
                              │  HTTPS / REST    │
                              └────────┬─────────┘
                                       │
                    ┌──────────────────▼──────────────────────┐
                    │           API Server                     │
                    │         (Spring Boot)                    │
                    │                                         │
                    │  ┌─────────┐ ┌──────────┐ ┌─────────┐ │
                    │  │  Auth   │ │Transaction│ │Portfolio│ │
                    │  │ Module  │ │  Module   │ │ Module  │ │
                    │  └────┬────┘ └─────┬─────┘ └────┬────┘ │
                    │       │            │             │      │
                    │  ┌────▼────────────▼─────────────▼────┐ │
                    │  │          Spring Data JPA           │ │
                    │  └───────────────┬───────────────────┘ │
                    └─────────────────┼───────────────────────┘
                                      │
                    ┌─────────────────▼───────────────────────┐
                    │           PostgreSQL Database            │
                    └─────────────────────────────────────────┘
```

## Monorepo Structure

### Apps

| App | Technology | Description |
|-----|-----------|-------------|
| `apps/web` | Next.js 16, React 19, TypeScript | Server-side rendered web application with dashboard, transaction management, reports, and settings |
| `apps/api` | Spring Boot 3.5, Java 21 | RESTful API server handling authentication, data persistence, business logic, and integrations |
| `apps/ios` | Swift 6+, SwiftUI | Native iOS application with MVVM architecture for on-the-go finance tracking |

### Shared Packages

| Package | Description |
|---------|-------------|
| `packages/shared-types` | TypeScript type definitions shared between web app and any TS-based tooling |
| `packages/eslint-config` | Shared ESLint configuration for consistent linting across JS/TS packages |
| `packages/tsconfig` | Base TypeScript compiler configurations |

## Module Architecture

### API Modules (Spring Boot)

The API follows a **feature-based modular architecture**:

```
features/
├── transaction/          # Core transaction CRUD, search, filtering
│   ├── controller/       # REST endpoints
│   ├── service/          # Business logic
│   ├── repository/       # Data access (JPA)
│   ├── model/            # Entities & DTOs
│   └── parser/           # Bank statement parsers (e.g., BCA)
├── portfolio/            # Asset & portfolio management
├── webhook/              # External webhook integrations
├── audit/                # Audit logging & tracking
├── auth/                 # Authentication & authorization
├── user/                 # User management
└── monitoring/           # Health checks & metrics
```

### Web Modules (Next.js)

The web app uses **Next.js App Router** with feature-based organization:

```
src/
├── app/
│   ├── (dashboard)/      # Authenticated dashboard routes
│   │   ├── transactions/ # Transaction management pages
│   │   ├── reports/      # Financial reports
│   │   └── settings/     # User settings
│   └── financial-tracker/# Public landing page
├── components/           # Reusable UI components
├── hooks/                # Custom React hooks
└── lib/                  # Utilities, API client, helpers
```

### iOS Modules (SwiftUI)

The iOS app follows **MVVM** architecture:

```
Features/
├── Transactions/
│   ├── Views/            # SwiftUI views
│   ├── ViewModels/       # View models with business logic
│   ├── Models/           # Data models
│   └── Services/         # API services
├── Assets/               # Portfolio & asset tracking
├── Auth/                 # Authentication flow
└── Profile/              # User profile management

Core/
├── Network/              # HTTP client & API layer
├── Storage/              # Local persistence
├── DI/                   # Dependency injection
├── Theme/                # Design system & theming
└── Utils/                # Shared utilities
```

## Data Flow

### Transaction Creation

```
User Input → Client Validation (Zod/Swift) → REST API
    → Server Validation → Business Logic → JPA → PostgreSQL
    → Response DTO → Client State Update → UI Re-render
```

### Bank Statement Import

```
File Upload → API Endpoint → Parser Selection (by bank)
    → Statement Parsing → Category Matching → Batch Insert
    → Integration Log → Response with import summary
```

## Key Design Decisions

| Decision | Choice | Rationale |
|----------|--------|-----------|
| Monorepo | npm workspaces | Simpler dependency management, shared tooling, atomic changes across apps |
| API framework | Spring Boot | Mature ecosystem, strong typing, excellent for financial applications |
| Web framework | Next.js (App Router) | SSR/SSG support, React Server Components, Turbopack for fast DX |
| iOS architecture | MVVM + SwiftUI | Native Apple development pattern, declarative UI, testable view models |
| Database | PostgreSQL | ACID compliance critical for financial data, JSON support, extensibility |
| Auth | JWT-based | Stateless, works across web and mobile clients |

## Security Considerations

- All API endpoints require authentication (except public routes)
- Financial data is never cached in CDN or public caches
- Bank credentials are never stored; only parsed statements
- Audit logging tracks all data mutations
- HTTPS enforced in production
- Input validation at both client and server layers

---

For more details, see the specific architecture docs:
- [API Documentation](../api/)
- [Developer Guides](../guides/)
