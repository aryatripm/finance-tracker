# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Initial monorepo setup with npm workspaces
- Project documentation (README, CONTRIBUTING, CODE_OF_CONDUCT)
- CI/CD pipeline with GitHub Actions
- Issue and PR templates
- EditorConfig and Prettier configuration
- Placeholder structure for `apps/web`, `apps/api`, and `apps/ios`
- Shared packages structure (`shared-types`, `eslint-config`, `tsconfig`)
- Architecture documentation
- Security policy

### Migration Notes

This project consolidates the finance tracker features from:
- `aryatripm-frontend` (Next.js 16 / React 19 / TypeScript)
- `aryatripm-backend` (Spring Boot 3.5 / Java 21)
- `aryatripm-ios` (Swift 6 / SwiftUI)
