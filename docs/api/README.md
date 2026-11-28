# API Documentation

## Overview

The Finance Tracker API is a RESTful service built with Spring Boot 3.5+ and Java 21.

**Base URL**: `http://localhost:8080/api/v1`

## Authentication

All API endpoints (except public routes) require a valid JWT token in the `Authorization` header:

```
Authorization: Bearer <token>
```

## Endpoints

### Transactions

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/transactions` | List transactions (paginated, filterable) |
| `GET` | `/transactions/{id}` | Get transaction by ID |
| `POST` | `/transactions` | Create a new transaction |
| `PUT` | `/transactions/{id}` | Update a transaction |
| `DELETE` | `/transactions/{id}` | Delete a transaction |

### Transaction Categories

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/transaction-categories` | List all categories |
| `POST` | `/transaction-categories` | Create a new category |
| `PUT` | `/transaction-categories/{id}` | Update a category |
| `DELETE` | `/transaction-categories/{id}` | Delete a category |

### Recurring Transactions

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/recurring-transactions` | List recurring transactions |
| `POST` | `/recurring-transactions` | Create a recurring transaction |
| `PUT` | `/recurring-transactions/{id}` | Update a recurring transaction |
| `DELETE` | `/recurring-transactions/{id}` | Delete a recurring transaction |

### Reports

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/reports/cashflow` | Monthly cashflow summary |
| `GET` | `/reports/category-breakdown` | Spending by category |
| `GET` | `/reports/trends` | Income/expense trends |

### Bank Integrations

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/integrations` | List connected integrations |
| `POST` | `/integrations` | Add a new integration |
| `POST` | `/integrations/{id}/import` | Import bank statement |
| `GET` | `/integrations/{id}/logs` | View import logs |

### Portfolio / Assets

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/portfolio` | List all assets |
| `POST` | `/portfolio` | Add an asset |
| `PUT` | `/portfolio/{id}` | Update an asset |
| `DELETE` | `/portfolio/{id}` | Remove an asset |

## Query Parameters

### Pagination

| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| `page` | integer | `0` | Page number (zero-based) |
| `size` | integer | `20` | Page size |
| `sort` | string | `date,desc` | Sort field and direction |

### Transaction Filters

| Parameter | Type | Description |
|-----------|------|-------------|
| `startDate` | ISO date | Filter from date |
| `endDate` | ISO date | Filter to date |
| `categoryId` | UUID | Filter by category |
| `type` | enum | `INCOME` or `EXPENSE` |
| `search` | string | Search in description |

## Error Responses

All errors follow a consistent format:

```json
{
  "timestamp": "2026-11-28T06:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    {
      "field": "amount",
      "message": "must be greater than 0"
    }
  ]
}
```

### Status Codes

| Code | Description |
|------|-------------|
| `200` | Success |
| `201` | Created |
| `204` | No Content (successful delete) |
| `400` | Bad Request (validation error) |
| `401` | Unauthorized (missing/invalid token) |
| `403` | Forbidden (insufficient permissions) |
| `404` | Not Found |
| `409` | Conflict (duplicate resource) |
| `500` | Internal Server Error |

---

> [!NOTE]
> This is a preliminary API specification based on the existing backend implementation. Endpoints and contracts may evolve as features are migrated and refined.
