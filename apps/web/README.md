# apps/web

Next.js web application for Finance Tracker.

## Migration Source

Migrated from `aryatripm-frontend` — includes `(marketing)` landing page (`/`, `/financial-tracker`), `(auth)` (`/login`, `/register`, `/forgot-password`, `/reset-password`), `(dashboard)` (role-aware `/dashboard`, `transactions` + sub-routes including `integrations`, `assets` with market price refresh, `account` with API keys & appearance preferences, `users`, `roles`, `menus`, `modules`, `monitoring`), `/403`, `api/` preview proxies, `components/`, `hooks/`, `lib/`, and `middlewares/`.

Excluded modules: `(blog)`, `blog-management`, `(church)`, `notes`, `portfolio`, `(landing)`.

## Tech Stack

- Next.js 16 (App Router, Turbopack)
- React 19 & TypeScript
- Tailwind CSS 4 & shadcn/ui (Radix UI)
- TanStack Query & TanStack Table
- Zustand (state management)
- React Hook Form & Zod (forms & validation)
- Recharts & Framer Motion

## Local Run

Default port: `3000`. See [`MIGRATION.md`](../../docs/guides/MIGRATION.md) and [`DEVELOPMENT.md`](../../docs/guides/DEVELOPMENT.md).
