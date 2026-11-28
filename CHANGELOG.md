# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added

- Initial monorepo setup with npm workspaces (`apps/web`, `apps/api`, `apps/ios`)
- Open-source repository documentation (`README`, `CONTRIBUTING`, `CODE_OF_CONDUCT`, `SECURITY`, `LICENSE`)
- Architecture overview (`docs/architecture/OVERVIEW.md`), API reference (`docs/api/README.md`), Development guide (`docs/guides/DEVELOPMENT.md`), and Migration guide (`docs/guides/MIGRATION.md`)
- GitHub Actions CI workflow, issue templates, and PR template
- EditorConfig, Prettier, and VS Code workspace configuration

### Migration Notes

This monorepo consolidates all finance, admin, auth, storage, and monitoring features (excluding `portfolio`, `note`, `church`, and `blog`) from:
- `aryatripm-frontend` (Next.js 16 / React 19 / TypeScript)
- `aryatripm-backend` (Spring Boot 3.5 / Java 21)
- `aryatripm-ios` (Swift 6 / SwiftUI)
