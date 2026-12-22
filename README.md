<div align="center">

# 💰 Finance Tracker

**Open-source personal finance tracker with web, API, and iOS apps.**

Track transactions, manage budgets, monitor cashflow, automate bank statement imports, and track financial assets — all in one monorepo.

[![CI](https://github.com/aryatripm/finance-tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/aryatripm/finance-tracker/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

[Features](#-features) · [Quick Start](#-quick-start) · [Architecture](#-architecture) · [Contributing](#-contributing) · [License](#-license)

</div>

---

## ✨ Features

| Feature                                          | Web | API | iOS |
| ------------------------------------------------ | :-: | :-: | :-: |
| Transaction Logging & Bulk Actions               | ✅  | ✅  | ✅  |
| Categories & Auto-Categorization                 | ✅  | ✅  | ✅  |
| Category Budget Tracking                         | ✅  | ✅  | ✅  |
| Recurring Transactions & Occurrence Calendar     | ✅  | ✅  | ✅  |
| Cashflow Reports & Analytics                     | ✅  | ✅  | ✅  |
| Daily Cashflow Heatmap & Charts                  | ✅  | ✅  |  —  |
| Bank Statement Import (BCA PDF & Email)          | ✅  | ✅  |  —  |
| Financial Asset Tracking & Modular Price Sync    | ✅  | ✅  | ✅  |
| Email-Forwarding & Shortcut Webhook Integrations | ✅  | ✅  |  —  |
| Auth (RBAC, API Keys & Email Password Reset)     | ✅  | ✅  | ✅  |
| Audit Logs & Server System Monitoring            | ✅  | ✅  |  —  |
| Chunked File Upload & Cloudflare R2 Storage      | ✅  | ✅  |  —  |

## 📦 Project Structure

```
finance-tracker/
├── apps/
│   ├── web/          # Next.js 16 — Web application
│   ├── api/          # Spring Boot 3.5 — REST API server
│   └── ios/          # SwiftUI — iOS mobile app
├── docs/             # Project documentation
│   ├── architecture/ # Architecture decisions & system overview
│   ├── api/          # REST API reference documentation
|   └── guides/       # Development, worker relay, market data & migration guides
└── .github/          # CI/CD workflows, issue & PR templates
```

## 🚀 Quick Start

### Prerequisites

| Tool                                        | Version                  | Purpose                     |
| ------------------------------------------- | ------------------------ | --------------------------- |
| [Node.js](https://nodejs.org/)              | ≥ 20.x                   | Web app & workspace tooling |
| [npm](https://www.npmjs.com/)               | ≥ 10.x                   | Package management          |
| [Java](https://www.oracle.com/java/)        | 21 (GraalVM recommended) | API server                  |
| [PostgreSQL](https://www.postgresql.org/)   | ≥ 15                     | Primary database            |
| [Xcode](https://developer.apple.com/xcode/) | ≥ 16                     | iOS development             |

### Installation

```bash
# Clone the repository
git clone https://github.com/aryatripm/finance-tracker.git
cd finance-tracker

# Install Node.js dependencies (root & apps/web)
npm install
```

### Running the Apps

#### 🌐 Web Application (`apps/web`)

```bash
# Development server (with Turbopack)
npm run dev

# Production build
npm run build

# Verify Web (lint, typecheck, build), API compile, and open-source hygiene
npm run verify
```

The web app will be available at `http://localhost:3000`.

#### ⚙️ API Server (`apps/api`)

```bash
cd apps/api

# Development
./mvnw spring-boot:run

# Run tests (requires Docker for Testcontainers or local test PostgreSQL)
./mvnw verify

# Production build
./mvnw package -DskipTests
```

The API server runs by default on `http://localhost:3001` (Swagger UI at `/swagger-ui.html`).

#### 📱 iOS App (`apps/ios`)

```bash
# Open in Xcode
open apps/ios/FinanceTracker.xcodeproj

# Or build from command line
cd apps/ios
xcodebuild build \
  -project FinanceTracker.xcodeproj \
  -scheme FinanceTracker \
  -destination 'platform=iOS Simulator,name=iPhone 16' \
  CODE_SIGNING_ALLOWED=NO
```

## 🏗️ Architecture

This project follows a **monorepo** structure housing three applications backed by a unified REST API:

```
┌──────────────┐    ┌──────────────┐
│   Web App    │    │   iOS App    │
│  (Next.js)   │    │  (SwiftUI)   │
└──────┬───────┘    └──────┬───────┘
       │                   │
       └───────┬───────────┘
               │  REST API (/api/v1)
       ┌───────▼───────┐
       │   API Server  │
       │ (Spring Boot) │
       └───────┬───────┘
               │
       ┌───────▼───────┐
       │   Database    │
       │  (PostgreSQL) │
       └───────────────┘
```

### Tech Stack

| Layer        | Technology                       | Key Libraries                                                                                                     |
| ------------ | -------------------------------- | ----------------------------------------------------------------------------------------------------------------- |
| **Web**      | Next.js 16, React 19, TypeScript | Tailwind CSS 4, shadcn/ui, TanStack Query & Table, Zustand, Recharts, Zod                                         |
| **API**      | Spring Boot 3.5, Java 21         | Spring Security (JWT + API Key), Spring Data JPA, Flyway, Spring Mail, PDFBox, AWS S3 SDK (R2), SpringDoc OpenAPI |
| **iOS**      | Swift 6+, SwiftUI                | MVVM Architecture, Swift Concurrency (`async`/`await`), Keychain storage                                          |
| **Database** | PostgreSQL                       | Flyway schema migrations                                                                                          |

For detailed documentation, see [`docs/architecture/OVERVIEW.md`](docs/architecture/OVERVIEW.md), [`docs/api/README.md`](docs/api/README.md), and [`docs/guides/`](docs/guides/).

## 🤝 Contributing

We welcome contributions from the community! Please read our [Contributing Guide](CONTRIBUTING.md) before submitting a pull request.

### Development Workflow

1. Fork the repository
2. Create your feature branch from `dev`:
   ```bash
   git checkout dev
   git pull origin dev
   git checkout -b feature/your-feature-name
   ```
3. Make your changes and commit using [Conventional Commits](https://www.conventionalcommits.org/):
   ```bash
   git commit -m "feat(web): add budget overview chart"
   ```
4. Push to your fork and submit a Pull Request to the `dev` branch

### Branch Strategy

| Branch      | Purpose                                |
| ----------- | -------------------------------------- |
| `main`      | Production-ready releases              |
| `dev`       | Active development (default PR target) |
| `feature/*` | New features                           |
| `fix/*`     | Bug fixes                              |
| `docs/*`    | Documentation updates                  |

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

This project consolidates the finance tracker modules originally built across `aryatripm-frontend`, `aryatripm-backend`, and `aryatripm-ios` into a standalone open-source monorepo.

---

<div align="center">

Made with ❤️ by [Arya Majiah](https://github.com/aryatripm)

</div>
