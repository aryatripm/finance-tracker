<div align="center">

# 💰 Finance Tracker

**Open-source personal finance tracker with web, API, and iOS apps.**

Track transactions, manage budgets, monitor cashflow, and visualize your financial health — all in one place.

[![CI](https://github.com/aryatripm/finance-tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/aryatripm/finance-tracker/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

[Features](#-features) · [Quick Start](#-quick-start) · [Architecture](#-architecture) · [Contributing](#-contributing) · [License](#-license)

</div>

---

## ✨ Features

| Feature | Web | API | iOS |
|---|:---:|:---:|:---:|
| Transaction Logging | ✅ | ✅ | ✅ |
| Categories & Auto-Categorization | ✅ | ✅ | ✅ |
| Recurring Transactions | ✅ | ✅ | ✅ |
| Monthly Cashflow Reports | ✅ | ✅ | ✅ |
| Cashflow Heatmap | ✅ | ✅ | — |
| Budget Tracking | ✅ | ✅ | ✅ |
| Bank Statement Import (BCA) | ✅ | ✅ | — |
| Asset / Portfolio Management | ✅ | ✅ | ✅ |
| Webhook Integrations | — | ✅ | — |
| Dashboard & Analytics | ✅ | ✅ | ✅ |

## 📦 Project Structure

```
finance-tracker/
├── apps/
│   ├── web/          # Next.js 16 — Web application
│   ├── api/          # Spring Boot 3.5 — REST API server
│   └── ios/          # SwiftUI — iOS mobile app
├── packages/
│   ├── shared-types/ # Shared TypeScript type definitions
│   ├── eslint-config/# Shared ESLint configuration
│   └── tsconfig/     # Shared TypeScript configuration
├── docs/             # Project documentation
│   ├── architecture/ # Architecture decisions & diagrams
│   ├── api/          # API reference documentation
│   └── guides/       # Developer & user guides
├── scripts/          # Build & utility scripts
└── .github/          # CI/CD workflows & templates
```

## 🚀 Quick Start

### Prerequisites

| Tool | Version | Purpose |
|------|---------|---------|
| [Node.js](https://nodejs.org/) | ≥ 20.x | Web app & tooling |
| [npm](https://www.npmjs.com/) | ≥ 10.x | Package management |
| [Java](https://www.oracle.com/java/) | 21 (GraalVM recommended) | API server |
| [Maven](https://maven.apache.org/) | ≥ 3.9 | API build tool |
| [Xcode](https://developer.apple.com/xcode/) | ≥ 16 | iOS development |

### Installation

```bash
# Clone the repository
git clone https://github.com/aryatripm/finance-tracker.git
cd finance-tracker

# Install Node.js dependencies (web app & shared packages)
npm install
```

### Running the Apps

#### 🌐 Web Application

```bash
# Development server (with Turbopack)
npm run dev

# Production build
npm run build --workspace=apps/web
```

The web app will be available at `http://localhost:3000`.

#### ⚙️ API Server

```bash
cd apps/api

# Development (with hot reload)
./mvnw spring-boot:run

# Run tests
./mvnw verify

# Production build
./mvnw package -DskipTests
```

The API server will be available at `http://localhost:8080`.

#### 📱 iOS App

```bash
# Open in Xcode
open apps/ios/FinanceTracker/FinanceTracker.xcodeproj

# Or build from command line
cd apps/ios
xcodebuild build \
  -project FinanceTracker/FinanceTracker.xcodeproj \
  -scheme FinanceTracker \
  -destination 'platform=iOS Simulator,name=iPhone 16'
```

## 🏗️ Architecture

This project follows a **monorepo** structure housing three independent applications that share a common API contract:

```
┌──────────────┐    ┌──────────────┐
│   Web App    │    │   iOS App    │
│  (Next.js)   │    │  (SwiftUI)   │
└──────┬───────┘    └──────┬───────┘
       │                   │
       └───────┬───────────┘
               │  REST API
       ┌───────▼───────┐
       │   API Server   │
       │ (Spring Boot)  │
       └───────┬───────┘
               │
       ┌───────▼───────┐
       │   Database     │
       │  (PostgreSQL)  │
       └───────────────┘
```

### Tech Stack

| Layer | Technology | Key Libraries |
|-------|-----------|---------------|
| **Web** | Next.js 16, React 19, TypeScript | Tailwind CSS 4, shadcn/ui, TanStack Query, Zustand, Recharts, Zod |
| **API** | Spring Boot 3.5, Java 21 | Spring Security, Spring Data JPA, Maven |
| **iOS** | Swift 6+, SwiftUI | MVVM, Swift Package Manager |
| **Database** | PostgreSQL | — |

For detailed architecture documentation, see [`docs/architecture/`](docs/architecture/).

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

| Branch | Purpose |
|--------|---------|
| `main` | Production-ready releases |
| `dev` | Active development (default PR target) |
| `feature/*` | New features |
| `fix/*` | Bug fixes |
| `docs/*` | Documentation updates |

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

This project was originally developed as part of the [aryatripm](https://github.com/aryatripm) ecosystem and has been extracted into a standalone open-source project.

---

<div align="center">

Made with ❤️ by [Arya Majiah](https://github.com/aryatripm)

</div>
