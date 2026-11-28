# apps/web

Next.js web application for Finance Tracker.

## Migration Source

Migrated from `aryatripm-frontend` — includes `financial-tracker` (landing page), `(auth)`, `(dashboard)` (`dashboard`, `transactions` + sub-routes, `assets`, `account`, `users`, `roles`, `menus`, `modules`, `monitoring`), `api/` preview proxies, `components/`, `hooks/`, `lib/`, and `middlewares/`.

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
