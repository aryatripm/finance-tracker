# Migration Guide

This document describes exactly which modules, supporting components, and configurations to migrate from the original repositories into this monorepo.

> [!IMPORTANT]
> **Scope & Exclusions**
> - **Migrate all features EXCEPT**:
>   - `portfolio` (personal portfolio website builder & public landing)
>   - `note` (note-taking app)
>   - `church` (worship PowerPoint generator)
>   - `blog` (blog & blog management)
> - **Migrate all configs EXCEPT environment keys/secrets**:
>   - Do **NOT** copy `.env`, `.env.local`, or `application.properties` containing real credentials/secrets.
>   - Migrate structural/build/IDE/app configs and create sanitized `.env.example` / `application.properties.example` templates with placeholder values.

---

## Source Repositories

| Repository | Technology | Included Modules | Excluded Modules |
|-----------|-----------|-----------------|-----------------|
| `aryatripm-frontend` | Next.js 16 / React 19 / TypeScript | `financial-tracker` (landing), `transactions` (overview, categories, recurring, reports, integrations), `assets`, `account` (profile & api-keys), `dashboard`, `auth`, `users`, `roles`, `menus`, `modules` (+ `groups`), `monitoring` (server & audit-logs), `file`/`r2` | `(blog)`, `blog-management`, `(church)`, `notes`, `portfolio`, `(landing)` |
| `aryatripm-backend` | Spring Boot 3.5 / Java 21 (GraalVM) | `transaction`, `asset`, `webhook`, `audit`, `auth`, `user`, `apikey`, `file`, `r2`, `role`, `module`, `menu`, `monitoring` | `portfolio`, `note`, `church`, `blog` |
| `aryatripm-ios` | Swift 6 / SwiftUI | `Transactions`, `Assets`, `Auth`, `Profile` (+ `App` & `Core`) | — |

---

## Phase 1: API Server (`apps/api`)

### 1.1 Feature Modules to Migrate

All features under `src/main/java/com/aryatripm/backend/features/` **except** `portfolio/`, `note/`, `church/`, and `blog/` (13 of 17 feature modules):

| Module | Path | Contents |
|--------|------|----------|
| **transaction** | `features/transaction/` | Core finance module (55 files) |
| ↳ controller | `transaction/controller/` | `TransactionController`, `TransactionCategoryController`, `TransactionIntegrationController`, `TransactionIntegrationLogController`, `TransactionReportController`, `RecurringTransactionController` |
| ↳ service | `transaction/service/` | `TransactionService`, `TransactionCategoryService`, `TransactionCategoryMatchingService`, `TransactionIntegrationService`, `TransactionIntegrationLogService`, `TransactionReportService`, `RecurringTransactionService` |
| ↳ repository | `transaction/repository/` | `TransactionRepository`, `TransactionCategoryRepository`, `TransactionIntegrationRepository`, `TransactionIntegrationLogRepository`, `RecurringTransactionRepository` |
| ↳ model | `transaction/model/` | `Transaction`, `TransactionCategory`, `TransactionIntegration`, `TransactionIntegrationLog`, `RecurringTransaction`, `TransactionType`, `RecurrencePeriod`, `TransactionCount`, `TransactionReportAverage`, `TransactionReportComparison`, `TransactionReportSummaryCount`, `DailyCashFlowResponse`, + all `*Request` / `*Response` DTOs |
| ↳ parser | `transaction/parser/` | `BankStatementParser`, `BankStatementParserService` |
| ↳ parser/bca | `transaction/parser/bca/` | `BcaCreditCardStatementParser`, `BcaDebitStatementParser`, `BcaEmailParser`, `BcaParserHelper` |
| ↳ parser/model | `transaction/parser/model/` | `ParsedTransaction` |
| **asset** | `features/asset/` | Financial asset tracking (10 files) |
| ↳ controller | `asset/controller/` | `AssetController` |
| ↳ service | `asset/service/` | `AssetService`, `AlphaVantageService` |
| ↳ repository | `asset/repository/` | `AssetRepository` |
| ↳ model | `asset/model/` | `Asset`, `AssetType`, `AssetResponse`, `AssetSummaryResponse`, `CreateAssetRequest`, `UpdateAssetRequest` |
| **webhook** | `features/webhook/` | External integrations — email forwarding & transaction webhooks (6 files) |
| ↳ controller | `webhook/controller/` | `WebhookController` |
| ↳ service | `webhook/service/` | `WebhookService` |
| ↳ model | `webhook/model/` | `CreateTransactionWebhookRequest`, `EmailContent`, `EmailForwardRequest`, `WebhookResponse` |
| **audit** | `features/audit/` | Audit logging (14 files) |
| ↳ annotation | `audit/annotation/` | `AuditedEntity` |
| ↳ aspect | `audit/aspect/` | `AuditAspect`, `Audited` |
| ↳ controller | `audit/controller/` | `AuditLogController` |
| ↳ listener | `audit/listener/` | `AuditLogEvent`, `AuditLogEventListener`, `HibernateAuditListener`, `HibernateListenerConfigurer` |
| ↳ model | `audit/model/` | `AuditAction`, `AuditLog`, `AuditLogResponse`, `AuditStatus` |
| ↳ repository | `audit/repository/` | `AuditLogRepository` |
| ↳ service | `audit/service/` | `AuditLogService` |
| **auth** | `features/auth/` | Authentication — JWT & refresh token (11 files; `auth/util/` is empty) |
| ↳ controller | `auth/controller/` | `AuthController` |
| ↳ service | `auth/service/` | `AuthService`, `LogoutService` |
| ↳ repository | `auth/repository/` | `TokenRepository` |
| ↳ model | `auth/model/` | `Token`, `LoginRequest`, `LoginResponse`, `RegisterRequest`, `RegisterResponse`, `ChangePasswordRequest`, `ChangePasswordResponse` |
| **user** | `features/user/` | User & profile management (6 files) |
| ↳ controller | `user/controller/` | `UserController`, `ProfileController` |
| ↳ service | `user/service/` | `UserService` |
| ↳ repository | `user/repository/` | `UserRepository` |
| ↳ model | `user/model/` | `User`, `UserResponse` |
| **apikey** | `features/apikey/` | API key management (6 files) |
| ↳ controller | `apikey/controller/` | `ApiKeyController` |
| ↳ service | `apikey/service/` | `ApiKeyService` |
| ↳ repository | `apikey/repository/` | `ApiKeyRepository` |
| ↳ model | `apikey/model/` | `ApiKey`, `ApiKeyResponse`, `CreateApiKeyRequest` |
| **file** | `features/file/` | Chunked file upload management (9 files) |
| ↳ controller | `file/controller/` | `FileController` |
| ↳ service | `file/service/` | `FileService` *(remove `NoteRepository` dependency — see §1.5)* |
| ↳ repository | `file/repository/` | `FileUploadRepository` |
| ↳ model | `file/model/` | `FileUpload`, `FileUploadResponse`, `InitUploadRequest`, `InitUploadResponse`, `StorageType`, `UploadChunkResponse` |
| **r2** | `features/r2/` | Cloudflare R2 multipart storage (9 files) |
| ↳ controller | `r2/controller/` | `R2Controller` |
| ↳ service | `r2/service/` | `R2Service` *(remove `NoteRepository` dependency — see §1.5)* |
| ↳ model | `r2/model/` | `CompleteMultipartRequest`, `CompleteMultipartResponse`, `InitMultipartRequest`, `InitMultipartResponse`, `PartETagDto`, `PresignPartRequest`, `PresignPartResponse` |
| **role** | `features/role/` | Role-based access control (11 files) |
| ↳ controller | `role/controller/` | `RoleController` |
| ↳ service | `role/service/` | `RoleService` |
| ↳ repository | `role/repository/` | `RoleRepository` |
| ↳ model | `role/model/` | `Role`, `RoleResponse`, `RoleModulePermissions`, `RoleModuleResponse`, `PermissionResponse`, `CreateRoleRequest`, `UpdateRoleRequest`, `UpdateUserRoleRequest` |
| **module** | `features/module/` | Module & permission management (15 files) |
| ↳ controller | `module/controller/` | `ModuleController`, `ModuleGroupController` |
| ↳ service | `module/service/` | `ModuleService`, `ModuleGroupService` |
| ↳ repository | `module/repository/` | `ModuleRepository`, `ModuleGroupRepository` |
| ↳ model | `module/model/` | `Module`, `ModuleGroup`, `Permission`, `ModuleResponse`, `ModuleGroupResponse`, `CreateModuleRequest`, `CreateModuleGroupRequest`, `UpdateModuleRequest`, `UpdateModuleGroupRequest` |
| **menu** | `features/menu/` | Sidebar menu management (8 files) |
| ↳ controller | `menu/controller/` | `MenuController` |
| ↳ service | `menu/service/` | `MenuService` |
| ↳ repository | `menu/repository/` | `MenuRepository` |
| ↳ model | `menu/model/` | `Menu`, `MenuResponse`, `SidebarResponse`, `CreateMenuRequest`, `UpdateMenuRequest` |
| **monitoring** | `features/monitoring/` | System health monitoring (5 files) |
| ↳ controller | `monitoring/controller/` | `SystemMonitorController` |
| ↳ service | `monitoring/service/` | `SystemMonitorService` |
| ↳ repository | `monitoring/repository/` | `SystemMetricRepository` |
| ↳ model | `monitoring/model/` | `SystemMetric`, `SystemMetricResponse` |

### 1.2 Infrastructure & Config (non-feature Java code)

```
Source (aryatripm-backend/src/main/java/com/aryatripm/backend/) → Destination (apps/api/src/main/java/com/financetracker/)
──────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────
# Application entry point
BackendApplication.java                              → FinanceTrackerApplication.java (rename & update package)

# Common / Base classes
common/Auditable.java                                → common/Auditable.java

# Configuration
config/ApplicationAuditAware.java                    → config/ApplicationAuditAware.java
config/ApplicationConfig.java                        → config/ApplicationConfig.java
config/AuthManager.java                              → config/AuthManager.java
config/FileStorageProperties.java                    → config/FileStorageProperties.java
config/R2ClientConfig.java                           → config/R2ClientConfig.java
config/R2Properties.java                             → config/R2Properties.java
config/SecurityConfiguration.java                    → config/SecurityConfiguration.java (clean up excluded routes — see §1.5)

# Database
db/DatabaseSeeder.java                               → db/DatabaseSeeder.java (remove excluded seeds — see §1.5)

# Error handling
error/CustomAccessDeniedHandler.java                 → error/CustomAccessDeniedHandler.java
error/CustomAuthenticationEntryPoint.java             → error/CustomAuthenticationEntryPoint.java
error/CustomErrorRouteController.java                → error/CustomErrorRouteController.java
error/GlobalExceptionHandler.java                    → error/GlobalExceptionHandler.java

# Utility classes
util/ApiKeyAuthenticationFilter.java                 → util/ApiKeyAuthenticationFilter.java
util/JwtAuthenticationFilter.java                    → util/JwtAuthenticationFilter.java
util/JwtService.java                                 → util/JwtService.java
util/PagingResponse.java                             → util/PagingResponse.java
util/QueryHelper.java                                → util/QueryHelper.java
util/RequestLoggingFilter.java                       → util/RequestLoggingFilter.java
util/UUIDConverter.java                              → util/UUIDConverter.java
util/ValidationService.java                          → util/ValidationService.java
util/WebResponse.java                                → util/WebResponse.java
```

### 1.3 Resources, Build & Test Configs

```
Source (aryatripm-backend/)                          → Destination (apps/api/)
──────────────────────────────────────────────────────────────────────────────
# Build & Git wrapper config
pom.xml                                              → pom.xml (remove unused poi, poi-ooxml, jsoup; keep pdfbox, s3, mail, etc.)
.mvn/wrapper/maven-wrapper.properties                → .mvn/wrapper/maven-wrapper.properties
mvnw, mvnw.cmd                                       → mvnw, mvnw.cmd
.gitattributes                                       → .gitattributes (keeps LF for mvnw and CRLF for *.cmd)

# Application resources (non-secret structural configs)
src/main/resources/logback-spring.xml                → src/main/resources/logback-spring.xml (update logger package name)
src/main/resources/application.properties            → src/main/resources/application.properties.example & application.properties
                                                       (preserve structural settings; replace secrets/keys with ${ENV_VAR} placeholders)

# Test resources
src/test/resources/application-test.yml              → src/test/resources/application-test.yml (use env/local test DB defaults)
src/test/resources/mockito-extensions/
  └── org.mockito.plugins.MockMaker                  → src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker

# DB Migrations — INCLUDE (20 files)
db/migration/V1__create_init_table.sql               → ✅ (users, roles, modules, menus, token, transactions, transaction_categories)
db/migration/V1_1__update_transactions_date_column.sql → ✅
db/migration/V1_2__add_recurring_transaction_table.sql → ✅
db/migration/V1_3__add_api_keys_table.sql            → ✅
db/migration/V1_7__add_file_uploads_table.sql        → ✅
db/migration/V1_11__create_system_metrics_table.sql  → ✅
db/migration/V1_12__create_assets_table.sql          → ✅
db/migration/V1_13__add_budget_to_transaction_categories.sql → ✅
db/migration/V1_14__create_audit_logs_table.sql      → ✅
db/migration/V1_15__add_icon_to_transaction_categories.sql → ✅
db/migration/V1_17__update_token_column.sql          → ✅
db/migration/V1_17_1__update_token_column.sql        → ✅
db/migration/V1_19__create_transaction_integration_tables.sql → ✅
db/migration/V1_20__create_user_roles_table.sql      → ✅
db/migration/V1_21__add_parent_to_modules.sql        → ✅
db/migration/V1_22__refactor_to_module_groups.sql    → ✅
db/migration/V1_23__add_module_group_to_menus.sql    → ✅
db/migration/V1_24__add_icon_dashboardUrl_module_group.sql → ✅
db/migration/V1_25__unify_menu_module_authorization.sql → ✅ (note: lines 37-38 update PORTFOLIO menus; safe or remove)
db/migration/V1_26__add_storage_type_to_file_uploads.sql → ✅

# DB Migrations — SKIP (13 files from excluded features)
db/migration/V1_4__add_portfolio_table.sql           → ❌ portfolio
db/migration/V1_4_1__insert_portfolio_configuration.sql → ❌ portfolio
db/migration/V1_4_2__add_order_to_portfolio_element.sql → ❌ portfolio
db/migration/V1_5__add_audit_fields_to_portfolio_elements.sql → ❌ portfolio
db/migration/V1_6__add_notes_table.sql               → ❌ note
db/migration/V1_6_1__add_user_to_notes.sql           → ❌ note
db/migration/V1_7_1__update_note_type_column.sql     → ❌ note
db/migration/V1_8__add_upload_id_to_notes.sql        → ❌ note
db/migration/V1_9__create_church_tables.sql          → ❌ church
db/migration/V1_9_1__rename_church_tables.sql        → ❌ church
db/migration/V1_10__create_contact_message_table.sql → ❌ portfolio
db/migration/V1_16__create_blog_tables.sql           → ❌ blog
db/migration/V1_18__add_status_to_blogs.sql          → ❌ blog
```

#### Application Config Keys (`application.properties` — NO hard-coded secrets)

Preserve all structural configuration keys and externalize environment keys/secrets into `.env.example`:

- **Keep structural defaults**: `spring.application.name`, `server.port`, `spring.jpa.*`, `spring.flyway.*`, `application.security.jwt.expiration`, `application.security.jwt.refresh-token.expiration`, `application.file.temp-dir`, `application.file.storage-dir`, `application.file.chunk-size`, `application.stock-market-api-url`, `application.r2.presigned-expiry-minutes`, `application.r2.max-file-size`, `application.r2.region`.
- **Externalize via `${ENV_VAR}` placeholders**:
  - `spring.datasource.url`, `spring.datasource.username`, `spring.datasource.password`
  - `application.security.jwt.secret-key`
  - `application.cors.allowed-origins`
  - `application.stock-market-api` (AlphaVantage API key)
  - `application.r2.endpoint`, `application.r2.access-key-id`, `application.r2.secret-access-key`, `application.r2.bucket-name`, `application.r2.public-url`

### 1.4 Test Files to Migrate

```
Source (aryatripm-backend/src/test/)                  → Migrate?
──────────────────────────────────────────────────────────────────
# Infrastructure tests (7 files)
AllTestsSuite.java                                   → ✅ (update @SelectPackages if base package changes)
BackendApplicationTests.java                         → ✅
BaseIntegrationTest.java                             → ✅
config/R2ClientConfigTest.java                       → ✅
error/CustomErrorRouteControllerTest.java            → ✅
util/JwtServiceTest.java                             → ✅
util/ValidationServiceTest.java                      → ✅

# Feature tests — INCLUDE (43 files)
features/transaction/**/*Test.java (14 files)        → ✅
features/asset/**/*Test.java (3 files)               → ✅
features/webhook/**/*Test.java (2 files)             → ✅
features/audit/**/*Test.java (2 files)               → ✅
features/auth/**/*Test.java (3 files)                → ✅
features/user/**/*Test.java (3 files)                → ✅
features/apikey/**/*Test.java (2 files)              → ✅
features/file/**/*Test.java (2 files)                → ✅
features/r2/**/*Test.java (2 files)                  → ✅ (update R2ServiceTest.java — see §1.5)
features/role/**/*Test.java (2 files)                → ✅
features/module/**/*Test.java (4 files)              → ✅
features/menu/**/*Test.java (2 files)                → ✅
features/monitoring/**/*Test.java (2 files)          → ✅

# Feature tests — SKIP (16 files)
features/portfolio/**/*Test.java (6 files)           → ❌
features/note/**/*Test.java (5 files)                → ❌
features/church/**/*Test.java (2 files)              → ❌
features/blog/**/*Test.java (3 files)                → ❌
```

### 1.5 Required Backend Decoupling / Cleanup

These migrated files contain direct references to excluded modules (`note`, `portfolio`, `church`, `blog`) that must be cleaned up so `apps/api` compiles and boots cleanly:

1. `features/file/service/FileService.java` — remove `Note` / `NoteRepository` imports, field injection, and the `noteRepository.findByUploadIdAndUser_Id(...)` cleanup block inside `deleteUpload()`.
2. `features/r2/service/R2Service.java` — remove `NoteRepository` import, field injection, and `noteRepository.findByUploadIdAndUser_Id(...)` cleanup block inside `deleteUpload()`.
3. `features/r2/service/R2ServiceTest.java` — remove `@Mock private NoteRepository noteRepository` and its `when(noteRepository...)` stubbing.
4. `db/DatabaseSeeder.java` — remove `Note`/`NoteType`/`NoteRepository` imports & field, `noteGroup`, `BLOG-MANAGEMENT`/`PORTFOLIO`/`NOTES` modules, `noteRole`, excluded menus (`Blog Management`, `Portfolio`, `Elements`, `Contacts`, `Notes`), and `seedNotes()`.
5. `config/SecurityConfiguration.java` — remove `/api/v1/portfolio/landing`, `/api/v1/portfolio/contact`, `/api/v1/church/**`, and `/api/v1/blogs/**` from `WHITE_LIST_URL`.
6. `pom.xml` — optionally remove `org.apache.poi:poi`, `org.apache.poi:poi-ooxml` (only used by `church`), and `org.jsoup:jsoup` (only used by `blog`). Keep `org.apache.pdfbox:pdfbox` (required by `BankStatementParserService`).

---

## Phase 2: Web Application (`apps/web`)

### 2.1 App Routes & Root App Files to Migrate

```
Source (aryatripm-frontend/src/app/)                  → Destination (apps/web/src/app/)
──────────────────────────────────────────────────────────────────────────────
# Financial Tracker Landing / Marketing (14 files)
financial-tracker/page.tsx                           → (marketing)/page.tsx (or keep financial-tracker/page.tsx)
financial-tracker/_components/                       → (marketing)/_components/
  ├── hero-section.tsx                               →   ├── hero-section.tsx
  ├── transaction-logging-section.tsx                →   ├── transaction-logging-section.tsx
  ├── monthly-cashflow-chart-section.tsx             →   ├── monthly-cashflow-chart-section.tsx
  ├── cashflow-heatmap-section.tsx                   →   ├── cashflow-heatmap-section.tsx
  ├── recurring-and-budgets-section.tsx              →   ├── recurring-and-budgets-section.tsx
  ├── bank-sync-section.tsx                          →   ├── bank-sync-section.tsx
  ├── asset-portfolio-section.tsx                    →   ├── asset-portfolio-section.tsx
  ├── security-section.tsx                           →   ├── security-section.tsx
  ├── faq-section.tsx                                →   ├── faq-section.tsx
  ├── cta-section.tsx                                →   ├── cta-section.tsx
  ├── tracker-navbar.tsx                             →   ├── tracker-navbar.tsx
  ├── tracker-logo.tsx                               →   ├── tracker-logo.tsx
  └── tracker-footer.tsx                             →   └── tracker-footer.tsx

# Auth (6 files)
(auth)/layout.tsx                                    → (auth)/layout.tsx
(auth)/_actions/auth-action.ts                       → (auth)/_actions/auth-action.ts
(auth)/login/                                        → (auth)/login/ (page + _components/login.tsx)
(auth)/register/                                     → (auth)/register/ (page + _components/register.tsx)

# Dashboard layout & shared actions (3 files)
(dashboard)/layout.tsx                               → (dashboard)/layout.tsx
(dashboard)/_actions/r2-action.ts                    → (dashboard)/_actions/r2-action.ts
(dashboard)/_actions/sidebar-action.ts               → (dashboard)/_actions/sidebar-action.ts

# Dashboard — Transactions (42 files total across all sub-routes)
(dashboard)/transactions/page.tsx                    → ✅ (1 file)
(dashboard)/transactions/_actions/                   → ✅ (2 files: transaction-action.ts, transaction-recurring-action.ts)
(dashboard)/transactions/_components/                → ✅ (8 files: list, column, dialog, provider, primary-action, list-action, bulk-action, last-transactions-card)
(dashboard)/transactions/categories/                 → ✅ (8 files: page + 1 _actions + 6 _components)
(dashboard)/transactions/integrations/               → ✅ (5 files: page + 1 _actions + 3 _components)
(dashboard)/transactions/overview/                   → ✅ (4 files: page + 3 _components)
(dashboard)/transactions/recurring/                  → ✅ (9 files: page + 8 _components)
(dashboard)/transactions/reports/                    → ✅ (5 files: page + 1 _actions + 3 _components)

# Dashboard — Assets (8 files)
(dashboard)/assets/                                  → ✅ (page + 1 _actions + 6 _components)

# Dashboard — Account & API Keys (11 files)
(dashboard)/account/                                 → ✅ (page + 1 _actions + 9 _components: general, preferences, page, api-keys, api-keys-column, api-keys-dialog, api-keys-list-action, api-keys-primary-action, api-keys-provider)

# Dashboard — Dashboard home (2 files)
(dashboard)/dashboard/                               → ✅ (page + _components/dashboard.tsx)

# Dashboard — Users management (8 files)
(dashboard)/users/                                   → ✅ (page + 1 _actions + 6 _components)

# Dashboard — Roles management (8 files)
(dashboard)/roles/                                   → ✅ (page + 1 _actions + 6 _components)

# Dashboard — Menus management (9 files)
(dashboard)/menus/                                   → ✅ (page + 1 _actions + 7 _components)

# Dashboard — Modules management (16 files)
(dashboard)/modules/                                 → ✅ (page + 1 _actions + 6 _components)
(dashboard)/modules/groups/                          → ✅ (page + 1 _actions + 6 _components)

# Dashboard — Monitoring (12 files)
(dashboard)/monitoring/audit-logs/                   → ✅ (page + 1 _actions + 5 _components)
(dashboard)/monitoring/server/                       → ✅ (page + 1 _actions + 3 _components)

# Root app files & styles
globals.css                                          → ✅ (Tailwind v4 theme tokens; remove unused .ProseMirror/.tiptap rules if rich-editor excluded)
favicon.ico                                          → ✅
layout.tsx                                           → ✅ (update metadata/title — see §2.7)
page.tsx                                             → ✅ (replace portfolio landing with financial-tracker landing or redirect — see §2.7)
error.tsx                                            → ✅
not-found.tsx                                        → ✅
robots.ts                                            → ✅ (clean up excluded routes — see §2.7)
sitemap.ts                                           → ✅ (remove blog/church imports & routes — see §2.7)
_components/header.tsx                               → ✅ (remove /blogs link if header is kept — see §2.7)
privacy-policy/page.tsx                              → ✅ (update legal text to remove excluded modules)
terms-conditions/page.tsx                            → ✅ (update legal text to remove excluded modules)
403/page.tsx                                         → ✅

# API proxy routes (2 files)
api/files/preview/[id]/route.ts                      → ✅
api/r2/preview/[id]/route.ts                         → ✅

# SKIP — excluded features & empty/unused directories
(blog)/**                                            → ❌
(church)/**                                          → ❌
(landing)/**                                         → ❌ (portfolio landing)
(dashboard)/notes/**                                 → ❌
(dashboard)/portfolio/**                             → ❌
(dashboard)/blog-management/**                       → ❌
finance/                                             → ❌ (empty directory in source)
```

### 2.2 Supporting Components

```
Source (aryatripm-frontend/src/components/)           → Destination (apps/web/src/components/)
──────────────────────────────────────────────────────────────────────────────
# UI components (shadcn/ui — all 32 files)
ui/*.tsx                                             → ✅ (alert-dialog, avatar, badge, breadcrumb, button, calendar, card, chart, checkbox, collapsible, command, dialog, dropdown-menu, form, input, input-group, item, label, pagination, popover, select, separator, sheet, sidebar, skeleton, sonner, table, tabs, textarea, toggle, toggle-group, tooltip)

# Common components — INCLUDE (14 active files)
common/app-breadcrumb.tsx                            → ✅
common/app-sidebar.tsx                               → ✅
common/bulk-action-toolbar.tsx                       → ✅
common/confirm-dialog.tsx                            → ✅
common/data-table.tsx                                → ✅
common/data-table-header.tsx                         → ✅
common/data-table-pagination.tsx                     → ✅
common/data-table-toolbar.tsx                        → ✅
common/dropdown-action.tsx                           → ✅
common/form-input.tsx                                → ✅
common/icon-picker.tsx                               → ✅
common/permission-guard.tsx                          → ✅
common/responsive-dialog.tsx                         → ✅
common/theme-switch.tsx                              → ✅

# Common components — SKIP (only used by excluded portfolio/note/blog features)
common/block-card.tsx                                → ❌ (only used by (landing) & portfolio/builder)
common/rich-editor/ (13 files)                       → ❌ (only used by notes & blog-management)
common/theme-toggle.tsx                              → ❌ (only used by (landing) & portfolio/elements)
common/theme-toggle-landing.tsx                      → ❌ (only used by (landing))

# Providers (3 files)
providers/auth-provider.tsx                          → ✅
providers/react-query-provider.tsx                   → ✅
providers/theme-provider.tsx                         → ✅
```

### 2.3 Hooks (6 files)

```
Source (aryatripm-frontend/src/hooks/)                → Destination (apps/web/src/hooks/)
──────────────────────────────────────────────────────────────────────────────
use-data-table.ts                                    → ✅
use-debounce.ts                                      → ✅
use-dialog-state.ts                                  → ✅
use-mobile.ts                                        → ✅
use-permission.ts                                    → ✅
use-r2-upload.ts                                     → ✅
```

### 2.4 Lib (feature models, repositories, validations, helpers)

```
Source (aryatripm-frontend/src/lib/)                  → Destination (apps/web/src/lib/)
──────────────────────────────────────────────────────────────────────────────
# Constants (3 files)
constants/cookie.ts                                  → ✅
constants/data-table-constant.ts                     → ✅
constants/route.ts                                   → ✅ (clean up excluded PUBLIC_ROUTES — see §2.7)

# Helpers (6 files)
helpers/format-helper.ts                             → ✅
helpers/http-client.ts                               → ✅
helpers/jwt-utils.ts                                 → ✅
helpers/monitoring-helper.ts                         → ✅
helpers/query-builder.ts                             → ✅
helpers/query-helper.ts                              → ✅

# Stores & Types & Utils (3 files)
stores/auth-store.ts                                 → ✅
types/web-response.d.ts                              → ✅
utils.ts                                             → ✅

# Feature libs — INCLUDE (54 files across 10 modules)
features/transaction/ (15 files: 6 models, 5 repositories, 4 validations) → ✅
features/asset/ (3 files: 1 model, 1 repository, 1 validation)            → ✅
features/auth/ (6 files: 3 models, 1 repository, 2 validations)           → ✅
features/user/ (6 files: 2 models, 2 repositories, 2 validations)         → ✅
features/file/ (8 files: 1 constant, 2 models, 2 repositories, 1 service, 2 validations) → ✅
features/role/ (3 files: 1 model, 1 repository, 1 validation)             → ✅
features/module/ (3 files: 1 model, 1 repository, 1 validation)           → ✅
features/module-group/ (3 files: 1 model, 1 repository, 1 validation)     → ✅
features/menu/ (3 files: 1 model, 1 repository, 1 validation)             → ✅
features/monitoring/ (4 files: 2 models, 2 repositories)                  → ✅

# Feature libs — SKIP (23 files across 4 excluded modules)
features/blog/ (3 files)                             → ❌
features/church/ (3 files)                           → ❌
features/note/ (7 files)                             → ❌
features/portfolio/ (10 files)                       → ❌
```

### 2.5 Middleware

```
Source (aryatripm-frontend/src/)                      → Destination (apps/web/src/)
──────────────────────────────────────────────────────────────────────────────
middleware.ts                                        → ✅
middlewares/auth-middleware.ts                        → ✅
```

### 2.6 Config Files, IDE Configs & Public Assets

```
Source (aryatripm-frontend/)                          → Destination (apps/web/)
──────────────────────────────────────────────────────────────────────────────
# Build, TypeScript, Styling, Linting, Shadcn Configs
package.json                                         → ✅ (remove excluded-only deps: @tiptap/*, @dnd-kit/*, @fortawesome/*, sanitize-html, @types/sanitize-html, animate-number-react)
tsconfig.json                                        → ✅ (add "typecheck": "tsc --noEmit" script in package.json for root monorepo compatibility)
next.config.mjs                                      → ✅ (replace hardcoded production domain in images.remotePatterns)
tailwind.config.mjs                                  → ✅ (keep theme extensions; safelist can be trimmed if portfolio blocks removed)
postcss.config.mjs                                   → ✅
eslint.config.mjs                                    → ✅
components.json                                      → ✅
global.d.ts                                          → ✅
next-env.d.ts                                        → (auto-generated by Next.js on build/dev)

# VS Code & Git configs
.vscode/settings.json                                → ✅ (or merge into root .vscode/settings.json)
.vscode/launch.json                                  → ✅ (or adapt for monorepo workspace=apps/web)
.gitignore                                           → ✅ (adapt for apps/web if needed)
.github/workflows/deploy.yml                         → (reference only — root .github/workflows/ci.yml handles CI)

# Design reference
DESIGN.md                                            → ✅ (optional — copy to docs/ or apps/web/DESIGN.md as UI system reference)

# SKIP — Environment keys & unrelated public assets
.env.local                                           → ❌ (create .env.example instead)
public/*                                             → ❌ (bangkit.webp, cv.pdf, dailycloud.webp, hebat.webp, kampusmerdeka.webp, movieticket.webp are portfolio/blog assets; starter svgs unused)
```

#### Expected Environment Keys (`apps/web/.env.example`)

Create `apps/web/.env.example` with placeholders for these environment variables referenced in `src/`:
- `BACKEND_API_URL` (server-side API base URL, e.g., `http://localhost:3001/api/v1/`)
- `NEXT_PUBLIC_BACKEND_API_URL` (client-side API base URL, e.g., `http://localhost:3001/api/v1/`)
- `NEXT_PUBLIC_APP_URL` (public web URL, e.g., `http://localhost:3000`)
- `BASE_URL` (server-side web base URL, e.g., `http://localhost:3000/`)
- `NEXT_PUBLIC_MAX_UPLOAD_SIZE` (optional max upload bytes, default `52428800`)

### 2.7 Required Web Decoupling / Cleanup

These migrated web files reference excluded modules (`blog`, `church`, `portfolio`, `note`) and must be updated:

1. `src/app/page.tsx` — currently renders `(landing)/_components/landing-page` via `(landing)/_actions/landing-action`. Replace with the Financial Tracker landing page (or redirect to `/financial-tracker` / `/dashboard`).
2. `src/app/layout.tsx` — update metadata (`"Arya's Portfolio"`, `"Portfolio"`, `"Tech Blog"`) to Finance Tracker branding.
3. `src/app/_components/header.tsx` — remove `<Link href="/blogs">Blog</Link>` if `header.tsx` is kept.
4. `src/app/sitemap.ts` — remove `fetchPublicBlogs` import and `/blogs`, `/blog/*`, `/worship-powerpoint-generator` entries; include `/financial-tracker`.
5. `src/app/robots.ts` — remove `/blogs`, `/blog/`, `/worship-powerpoint-generator`, `/blog-management/`, `/notes/`, `/portfolio/` entries.
6. `src/lib/constants/route.ts` — remove `"/worship-powerpoint-generator"`, `"/cv.pdf"`, `"/blogs"`, `"/blog"` from `PUBLIC_ROUTES`.
7. `src/app/privacy-policy/page.tsx` & `src/app/terms-conditions/page.tsx` — remove text mentioning personal notes, blog articles, portfolio showcase, and church worship generator.
8. `next.config.mjs` — generalize `images.remotePatterns` instead of hardcoding `https://backend.aryatripm.com/...`.

---

## Phase 3: iOS Application (`apps/ios`)

`aryatripm-ios` contains only finance-related modules (`Transactions`, `Assets`, `Auth`, `Profile`). None of the excluded modules (`portfolio`, `note`, `church`, `blog`) exist in iOS. *(Note: UI labels like `"Total Portfolio Value"` in `Assets` refer to financial asset holdings, not the excluded portfolio website builder).*

### 3.1 Feature Modules to Migrate (42 Swift files)

```
Source (aryatripm-ios/aryatripm-ios/)                 → Destination (apps/ios/FinanceTracker/)
──────────────────────────────────────────────────────────────────────────────
# Features — Transactions (23 files)
Features/Transactions/Models/
  └── TransactionModels.swift                        → ✅

Features/Transactions/Services/
  ├── TransactionService.swift                       → ✅
  └── TransactionServiceProtocol.swift               → ✅

Features/Transactions/ViewModels/
  ├── CategoryListViewModel.swift                    → ✅
  ├── HomeDashboardViewModel.swift                   → ✅
  ├── RecurringTransactionsViewModel.swift            → ✅
  ├── ReportViewModel.swift                          → ✅
  ├── TransactionFormViewModel.swift                  → ✅
  └── TransactionListViewModel.swift                 → ✅

Features/Transactions/Views/
  ├── BudgetCardView.swift                           → ✅
  ├── CategoryFormSheet.swift                        → ✅
  ├── CategoryListView.swift                         → ✅
  ├── HomeDashboardView.swift                        → ✅
  ├── LastTransactionsSectionView.swift              → ✅
  ├── NetCashFlowCarouselView.swift                  → ✅
  ├── RecurringTransactionFormSheet.swift             → ✅
  ├── RecurringTransactionsView.swift                → ✅
  ├── ReportView.swift                               → ✅
  ├── TransactionFormSheet.swift                     → ✅
  ├── TransactionListView.swift                      → ✅
  ├── TransactionRowView.swift                       → ✅
  ├── UncategorizedTransactionsSheet.swift            → ✅
  └── UpcomingAndReportCardsView.swift               → ✅

# Features — Assets (10 files)
Features/Assets/Models/
  └── AssetModels.swift                              → ✅

Features/Assets/Services/
  ├── AssetService.swift                             → ✅
  └── AssetServiceProtocol.swift                     → ✅

Features/Assets/ViewModels/
  ├── AssetFormViewModel.swift                       → ✅
  └── AssetListViewModel.swift                       → ✅

Features/Assets/Views/
  ├── AssetDummyPageView.swift                       → ✅
  ├── AssetFormSheet.swift                           → ✅
  ├── AssetListView.swift                            → ✅
  ├── AssetRowView.swift                             → ✅
  └── AssetSummaryCard.swift                         → ✅

# Features — Auth (5 files)
Features/Auth/Models/AuthModels.swift                → ✅
Features/Auth/Services/AuthService.swift             → ✅
Features/Auth/Services/AuthServiceProtocol.swift     → ✅
Features/Auth/ViewModels/AuthViewModel.swift         → ✅
Features/Auth/Views/LoginView.swift                  → ✅

# Features — Profile (4 files)
Features/Profile/Services/ProfileService.swift       → ✅
Features/Profile/Services/ProfileServiceProtocol.swift → ✅
Features/Profile/ViewModels/ProfileViewModel.swift   → ✅
Features/Profile/Views/ProfileView.swift             → ✅
```

### 3.2 Core Infrastructure (14 Swift files)

```
Source (aryatripm-ios/aryatripm-ios/Core/)            → Destination (apps/ios/FinanceTracker/Core/)
──────────────────────────────────────────────────────────────────────────────
# Network layer
Network/APIClient.swift                              → ✅ (move hardcoded baseURL to Config/xcconfig)
Network/APIClientProtocol.swift                      → ✅
Network/APIEndpoint.swift                            → ✅
Network/NetworkError.swift                           → ✅
Network/WebResponse.swift                            → ✅

# Storage
Storage/KeychainHelper.swift                         → ✅
Storage/KeychainHelperProtocol.swift                 → ✅

# Dependency Injection
DI/DependencyContainer.swift                         → ✅

# Theme
Theme/ThemeColors.swift                              → ✅
Theme/ViewModifiers.swift                            → ✅

# Utils
Utils/CurrencyFormatter.swift                        → ✅
Utils/DateUtils.swift                                → ✅

# Testing & Mocks
Testing/ViewModelUnitTests.swift                     → ✅
Mocks/MockServices.swift                             → ✅
```

### 3.3 App Shell, Assets & Xcode Config (6 Swift files + Assets + Xcode Project)

```
Source (aryatripm-ios/)                               → Destination (apps/ios/)
──────────────────────────────────────────────────────────────────────────────
# App entry & navigation
aryatripm-ios/aryatripm_iosApp.swift                 → FinanceTracker/FinanceTrackerApp.swift (rename struct & file)
aryatripm-ios/App/AppState.swift                     → FinanceTracker/App/AppState.swift
aryatripm-ios/App/AppleFloatingMenuBar.swift         → FinanceTracker/App/AppleFloatingMenuBar.swift
aryatripm-ios/App/HomeNavigationRoute.swift          → FinanceTracker/App/HomeNavigationRoute.swift
aryatripm-ios/App/MainTabView.swift                  → FinanceTracker/App/MainTabView.swift
aryatripm-ios/App/ScrollVisibilityTracker.swift      → FinanceTracker/App/ScrollVisibilityTracker.swift

# Assets
aryatripm-ios/Assets.xcassets/                       → FinanceTracker/Assets.xcassets/
  ├── Contents.json                                  → ✅
  ├── AccentColor.colorset/Contents.json             → ✅
  └── AppIcon.appiconset/Contents.json               → ✅

# Xcode project & scheme configs (adapt names/identifiers for open-source)
aryatripm-ios.xcodeproj/project.pbxproj              → FinanceTracker.xcodeproj/project.pbxproj
  ↳ Remove personal DEVELOPMENT_TEAM (68GPC6G79Y)
  ↳ Update PRODUCT_BUNDLE_IDENTIFIER (com.aryatripm.aryatripm-ios → open-source ID)
  ↳ Rename target & PBXFileSystemSynchronizedRootGroup to FinanceTracker
aryatripm-ios.xcodeproj/project.xcworkspace/
  └── contents.xcworkspacedata                         → FinanceTracker.xcodeproj/project.xcworkspace/contents.xcworkspacedata
aryatripm-ios.xcodeproj/xcshareddata/xcschemes/
  └── aryatripm-ios.xcscheme                           → FinanceTracker.xcodeproj/xcshareddata/xcschemes/FinanceTracker.xcscheme
```

---

## Post-Migration Checklist

- [ ] All three apps build successfully (`apps/web`, `apps/api`, `apps/ios`)
- [ ] All migrated backend tests (50 test files) & iOS unit tests pass
- [ ] CI pipeline (`.github/workflows/ci.yml`) runs green
- [ ] Backend decoupling completed (§1.5: `FileService`, `R2Service`, `R2ServiceTest`, `DatabaseSeeder`, `SecurityConfiguration`)
- [ ] Web decoupling completed (§2.7: `page.tsx`, `layout.tsx`, `sitemap.ts`, `robots.ts`, `route.ts`, `header.tsx`, `privacy-policy`, `terms-conditions`, `next.config.mjs`)
- [ ] Update Java package names (`com.aryatripm.backend` → `com.financetracker`) and `logback-spring.xml`
- [ ] Update iOS bundle identifier, remove personal `DEVELOPMENT_TEAM`, and externalize `APIClient.baseURL`
- [ ] `.env.example` & `application.properties.example` created with placeholder values only (no secrets committed)
- [ ] `README.md` updated with final instructions
- [ ] Run repository-wide grep for `portfolio`, `note`, `church`, and `blog` to verify zero stale references remain

> [!WARNING]
> Do not copy `.env`, `.env.local`, or `application.properties` containing real API keys, database credentials, R2 keys, or JWT secrets. Always use `.env.example` / `application.properties.example` templates with placeholder values.

> [!NOTE]
> The original repositories (`aryatripm-frontend`, `aryatripm-backend`, `aryatripm-ios`) remain untouched. This migration creates a clean open-source copy in the monorepo structure.
