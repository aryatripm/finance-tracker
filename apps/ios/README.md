# apps/ios

Native SwiftUI iOS mobile application for Finance Tracker.

## Migration Source

Migrated from `aryatripm-ios` — includes `Transactions`, `Assets`, `Auth`, and `Profile` feature modules along with `Core/` (`Network`, `Storage`, `DI`, `Theme`, `Utils`, `Mocks`, `Testing`), `App/` navigation shell, `Assets.xcassets`, and Xcode project config.

## Tech Stack

- Swift 6+ / SwiftUI (zero external package dependencies)
- MVVM Architecture with protocol-oriented DI
- Swift Concurrency (`async`/`await`)
- Keychain storage for JWT credentials

See [`MIGRATION.md`](../../docs/guides/MIGRATION.md) and [`DEVELOPMENT.md`](../../docs/guides/DEVELOPMENT.md).
