# API Documentation

## Overview

The Finance Tracker API is a RESTful service built with Spring Boot 3.5+ and Java 21.

**Default Local Base URL**: `http://localhost:3001/api/v1`

OpenAPI / Swagger documentation is provided via `springdoc-openapi` when running locally.

## Authentication

All protected endpoints require either:

- **JWT Bearer Token** (Web & iOS clients):
  ```
  Authorization: Bearer <access_token>
  ```
- **API Key** (for webhook & automated integrations):
  ```
  X-API-KEY: <api_key>
  ```

Public endpoints (no auth required):

- `/api/v1/auth/**` (`/login`, `/register`, `/refresh-token`, `/forgot-password`, `/reset-password`)
- `/api/v1/files/preview/**`
- `/api/v1/r2/preview/**`
- `/error/**`

## Standard Response Envelope

All JSON endpoints wrap responses in `WebResponse<T>`:

```json
{
  "data": {},
  "paging": {
    "currentPage": 0,
    "totalPage": 1,
    "size": 10,
    "totalItem": 5
  },
  "errors": null
}
```

On validation or runtime errors, `GlobalExceptionHandler` returns `WebResponse<String>` with `errors` populated and an appropriate HTTP status code (`400`, `401`, `403`, `404`, `405`, `415`, `500`):

```json
{
  "data": null,
  "paging": null,
  "errors": "Validation Error - amount: must be greater than 0"
}
```

## Endpoints

### Authentication (`/api/v1/auth`)

| Method | Endpoint                | Description                                                       |
| ------ | ----------------------- | ----------------------------------------------------------------- |
| `POST` | `/auth/login`           | Authenticate user and issue access + refresh tokens               |
| `POST` | `/auth/register`        | Register a new user account                                       |
| `POST` | `/auth/refresh-token`   | Issue a new access token from a valid refresh token               |
| `POST` | `/auth/forgot-password` | Request a password reset email link (anti-enumeration response)   |
| `POST` | `/auth/reset-password`  | Reset user password using a single-use email reset token          |
| `POST` | `/auth/logout`          | Invalidate current session token (Spring Security logout handler) |

### Profiles (`/api/v1/profiles`)

| Method  | Endpoint                    | Description                                  |
| ------- | --------------------------- | -------------------------------------------- |
| `GET`   | `/profiles/current`         | Get currently authenticated user info        |
| `GET`   | `/profiles/menus`           | Get authorized sidebar menu groups and items |
| `PATCH` | `/profiles/change-password` | Update current user password                 |

### Transactions (`/api/v1/transactions`)

| Method   | Endpoint                      | Description                                                   |
| -------- | ----------------------------- | ------------------------------------------------------------- |
| `GET`    | `/transactions/`              | List transactions (paginated, filterable, sortable)           |
| `GET`    | `/transactions/{id}`          | Get transaction by ID                                         |
| `POST`   | `/transactions/`              | Create a new transaction                                      |
| `POST`   | `/transactions/bulk`          | Bulk create transactions                                      |
| `PUT`    | `/transactions/{id}`          | Update a transaction                                          |
| `PUT`    | `/transactions/bulk/category` | Bulk assign category to transactions                          |
| `DELETE` | `/transactions/{id}`          | Delete a transaction                                          |
| `GET`    | `/transactions/overview`      | Get transaction overview summary                              |
| `POST`   | `/transactions/import`        | Import bank statements (`multipart/form-data`, field `files`) |

### Transaction Categories (`/api/v1/transactions/categories`)

| Method   | Endpoint                           | Description                                    |
| -------- | ---------------------------------- | ---------------------------------------------- |
| `GET`    | `/transactions/categories/`        | List categories (paginated)                    |
| `GET`    | `/transactions/categories/parents` | List parent categories                         |
| `GET`    | `/transactions/categories/{id}`    | Get category by ID                             |
| `POST`   | `/transactions/categories/`        | Create a new category (supports budget & icon) |
| `PUT`    | `/transactions/categories/{id}`    | Update a category                              |
| `DELETE` | `/transactions/categories/{id}`    | Delete a category                              |

### Recurring Transactions (`/api/v1/transactions/recurring`)

| Method   | Endpoint                              | Description                                            |
| -------- | ------------------------------------- | ------------------------------------------------------ |
| `GET`    | `/transactions/recurring/`            | List recurring transactions (paginated)                |
| `GET`    | `/transactions/recurring/{id}`        | Get recurring transaction by ID                        |
| `POST`   | `/transactions/recurring/`            | Create a recurring transaction                         |
| `PUT`    | `/transactions/recurring/{id}`        | Update a recurring transaction                         |
| `DELETE` | `/transactions/recurring/{id}`        | Delete a recurring transaction                         |
| `GET`    | `/transactions/recurring/occurrences` | Preview recurring occurrences (`startDate`, `endDate`) |

### Transaction Reports (`/api/v1/transactions/reports`)

| Method | Endpoint                             | Description                                                                                   |
| ------ | ------------------------------------ | --------------------------------------------------------------------------------------------- |
| `GET`  | `/transactions/reports/`             | Get monthly financial report (`month`, `year`)                                                |
| `GET`  | `/transactions/reports/transactions` | Get cashflow chart series (`month`, `year`, `groupBy`, `monthsBack`, `categoryIds`, `filter`) |
| `GET`  | `/transactions/reports/categories`   | Get category breakdown counts (`filter`)                                                      |

### Transaction Integrations (`/api/v1/transactions/integrations`)

| Method   | Endpoint                                 | Description                                                                        |
| -------- | ---------------------------------------- | ---------------------------------------------------------------------------------- |
| `GET`    | `/transactions/integrations/`            | List current user's transaction integrations (paginated, default sort `id desc`)   |
| `PATCH`  | `/transactions/integrations/{id}/status` | Pause or activate an owned integration (`status`: `ACTIVE` or `PAUSED`)            |
| `DELETE` | `/transactions/integrations/{id}`        | Soft-delete/disconnect an owned integration                                        |
| `GET`    | `/transactions/integrations/logs/`       | List current user's integration execution logs (paginated, default sort `id desc`) |

### Assets (`/api/v1/assets`)

| Method   | Endpoint                 | Description                                                                                                                                  |
| -------- | ------------------------ | -------------------------------------------------------------------------------------------------------------------------------------------- |
| `GET`    | `/assets/`               | List financial assets (paginated)                                                                                                            |
| `GET`    | `/assets/{id}`           | Get asset by ID                                                                                                                              |
| `POST`   | `/assets/`               | Create a financial asset                                                                                                                     |
| `PUT`    | `/assets/{id}`           | Update an asset                                                                                                                              |
| `DELETE` | `/assets/{id}`           | Delete an asset                                                                                                                              |
| `GET`    | `/assets/summary`        | Get portfolio value, cost, PnL summary, and currency breakdown by asset type                                                                 |
| `POST`   | `/assets/refresh-prices` | Refresh current market prices for eligible symbol-bearing assets via configured market data providers (`force` query param, default `false`) |

### Webhooks (`/api/v1/webhook`)

| Method | Endpoint                     | Description                                                                                                                                  |
| ------ | ---------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------- |
| `POST` | `/webhook/email-transaction` | Create transaction from JSON webhook / iOS Shortcut (`date`, `description`, `amount`, optional `type` `EXPENSE`/`INCOME`, optional `source`) |
| `POST` | `/webhook/email-forward`     | Ingest forwarded bank notification or Gmail forwarding verification email (`rawContent`)                                                     |

### API Keys (`/api/v1/api-keys`)

| Method   | Endpoint           | Description                                                 |
| -------- | ------------------ | ----------------------------------------------------------- |
| `GET`    | `/api-keys/`       | List user API keys (paginated)                              |
| `GET`    | `/api-keys/me`     | Get active user API key                                     |
| `POST`   | `/api-keys/`       | Generate a new API key (max 1 active key per user)          |
| `POST`   | `/api-keys/rotate` | Atomically revoke active key and generate a replacement key |
| `DELETE` | `/api-keys/`       | Revoke an API key (`key` query param)                       |

### RBAC & Administration (`/api/v1/users`, `/roles`, `/modules`, `/module-groups`, `/menus`)

| Resource      | Base Path        | Supported Operations                                                                                |
| ------------- | ---------------- | --------------------------------------------------------------------------------------------------- |
| Users         | `/users`         | `GET /`, `GET /{username}`, `DELETE /{id}`                                                          |
| Roles         | `/roles`         | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`, `GET /permissions`, `PUT /update-user` |
| Modules       | `/modules`       | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`                                         |
| Module Groups | `/module-groups` | `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`                                         |
| Menus         | `/menus`         | `GET /`, `GET /parent`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`                          |

### Files & R2 Storage (`/api/v1/files`, `/api/v1/r2`)

| Resource            | Base Path | Key Endpoints                                                                                                                                                                                                      |
| ------------------- | --------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Local Chunked Files | `/files`  | `POST /init`, `POST /{uploadId}/chunk`, `GET /{uploadId}/status`, `GET /{uploadId}`, `GET /download/{uploadId}`, `GET /preview/{uploadId}`, `DELETE /{uploadId}`                                                   |
| Cloudflare R2       | `/r2`     | `POST /init-multipart`, `POST /{uploadId}/presign-part`, `POST /{uploadId}/complete`, `POST /{uploadId}/abort`, `GET /{uploadId}`, `GET /{uploadId}/download-url`, `GET /preview/{uploadId}`, `DELETE /{uploadId}` |

### Monitoring & Audit Logs (`/api/v1/monitoring`, `/api/v1/audit-logs`)

| Resource          | Base Path     | Key Endpoints                                                                                                      |
| ----------------- | ------------- | ------------------------------------------------------------------------------------------------------------------ |
| System Monitoring | `/monitoring` | `GET /current`, `GET /history` (`from`, `to`, `bucketMinutes`), `GET /history/recent` (`minutes`, `bucketMinutes`) |
| Audit Logs        | `/audit-logs` | `GET /` (paginated), `GET /{id}`                                                                                   |

## Common Query Parameters

Paginated list endpoints accept:

| Parameter | Type    | Default | Description                                 |
| --------- | ------- | ------- | ------------------------------------------- |
| `page`    | integer | `0`     | Zero-based page index                       |
| `size`    | integer | `10`    | Items per page                              |
| `filter`  | string  | `""`    | Search/filter query parsed by `QueryHelper` |
| `sort`    | string  | `id`    | Sort expression                             |
