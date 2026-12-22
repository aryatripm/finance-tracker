# Contributing to Finance Tracker

First off, thank you for considering contributing to Finance Tracker! 🎉

This document provides guidelines and information about contributing to this project. By participating in this project, you agree to abide by our [Code of Conduct](CODE_OF_CONDUCT.md).

## Table of Contents

- [Getting Started](#getting-started)
- [Development Setup](#development-setup)
- [Making Changes](#making-changes)
- [Commit Messages](#commit-messages)
- [Pull Request Process](#pull-request-process)
- [Project Structure](#project-structure)
- [Coding Standards](#coding-standards)
- [Reporting Bugs](#reporting-bugs)
- [Suggesting Features](#suggesting-features)

## Getting Started

1. **Fork** the repository on GitHub
2. **Clone** your fork locally:
   ```bash
   git clone https://github.com/<your-username>/finance-tracker.git
   cd finance-tracker
   ```
3. **Add upstream** remote:
   ```bash
   git remote add upstream https://github.com/aryatripm/finance-tracker.git
   ```
4. **Create a branch** from `dev`:
   ```bash
   git checkout dev
   git pull upstream dev
   git checkout -b feature/your-feature-name
   ```

## Development Setup

### Prerequisites

- **Node.js** ≥ 20.x and **npm** ≥ 10.x
- **Java** 21 (GraalVM recommended)
- **PostgreSQL** ≥ 15
- **Xcode** ≥ 16 (for iOS development)

### Install Dependencies

```bash
# Root — installs web workspace & formatter dependencies
npm install
```

### Environment Variables

Copy the example config/environment files and fill in your local values:

```bash
# Web app
cp apps/web/.env.example apps/web/.env.local

# API server
cp apps/api/src/main/resources/application.properties.example \
   apps/api/src/main/resources/application.properties
```

> [!NOTE]
> Never commit `.env`, `.env.local`, or `application.properties` containing real credentials or API keys.

## Making Changes

1. Make your changes in the appropriate `apps/` directory (`apps/web`, `apps/api`, or `apps/ios`)
2. Write or update tests as needed
3. Run linting, verification, and tests:
   ```bash
   npm run verify
   npm run format:check
   ```
4. For full API integration tests (requires PostgreSQL/Docker) or iOS builds, also run:
   ```bash
   npm run test:api
   npm run verify:ios
   ```

## Commit Messages

We follow [Conventional Commits](https://www.conventionalcommits.org/) for consistent, meaningful commit history.

### Format

```
<type>(<scope>): <description>

[optional body]

[optional footer(s)]
```

### Types

| Type       | Description                                             |
| ---------- | ------------------------------------------------------- |
| `feat`     | A new feature                                           |
| `fix`      | A bug fix                                               |
| `docs`     | Documentation changes only                              |
| `style`    | Code style changes (formatting, semicolons, etc.)       |
| `refactor` | Code change that neither fixes a bug nor adds a feature |
| `perf`     | Performance improvement                                 |
| `test`     | Adding or updating tests                                |
| `build`    | Build system or dependency changes                      |
| `ci`       | CI/CD configuration changes                             |
| `chore`    | Other changes that don't modify src or test files       |

### Scopes

| Scope  | Description                           |
| ------ | ------------------------------------- |
| `web`  | Web application (`apps/web`)          |
| `api`  | API server (`apps/api`)               |
| `ios`  | iOS app (`apps/ios`)                  |
| `docs` | Documentation (`docs/*`, root `*.md`) |
| `ci`   | CI/CD and DevOps (`.github/*`)        |
| `deps` | Dependency updates                    |

### Examples

```
feat(web): add monthly budget overview chart
fix(api): correct transaction date timezone handling
docs: update contributing guide with iOS setup
refactor(ios): extract transaction list into reusable component
test(api): add unit tests for recurring transaction service
```

## Pull Request Process

1. Update documentation for any new features or API changes
2. Ensure all CI checks pass
3. Submit your PR targeting the `dev` branch
4. Fill in the PR template completely
5. Request a review from at least one maintainer
6. Address any review feedback

> [!IMPORTANT]
> All PRs must target the `dev` branch. Direct PRs to `main` will be closed.

## Project Structure

```
finance-tracker/
├── apps/
│   ├── web/          # Next.js web application
│   ├── api/          # Spring Boot API server
│   └── ios/          # SwiftUI iOS app
├── docs/             # Architecture, API, and development guides
└── .github/          # CI workflows & templates
```

## Coding Standards

### TypeScript / JavaScript (Web)

- Use TypeScript with ESLint (`eslint.config.mjs`)
- Use Prettier for formatting
- Prefer functional components and hooks
- Use Zod for runtime validation

### Java (API)

- Follow standard Java & Spring Boot conventions
- Write unit and integration tests for services and controllers
- Keep Flyway migrations incremental and backward-compatible

### Swift (iOS)

- Follow Swift API Design Guidelines
- Use SwiftUI and MVVM pattern
- Leverage Swift Concurrency (`async`/`await`)

### General

- Keep functions small and focused
- Write meaningful variable and function names
- Comment _why_, not _what_
- Add tests for new features and bug fixes

## Reporting Bugs

Use the [Bug Report](https://github.com/aryatripm/finance-tracker/issues/new?template=bug_report.md) template to file bugs. Include:

- Steps to reproduce
- Expected vs. actual behavior
- Screenshots if applicable
- Environment details

## Suggesting Features

Use the [Feature Request](https://github.com/aryatripm/finance-tracker/issues/new?template=feature_request.md) template. Describe:

- The problem you're trying to solve
- Your proposed solution
- Which platforms it should affect

---

Thank you for helping make Finance Tracker better! 🚀
