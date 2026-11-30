# SubTrack

> **Never be surprised by a recurring charge, and always know what your subscriptions cost.**

SubTrack is an offline-first, privacy-focused Android subscription tracker built with **Kotlin**, **Jetpack Compose**, **Navigation 3**, **Room**, **WorkManager**, **DataStore**, and **Koin**, designed strictly after a dedicated Figma design system (`:core:designsystem`) supporting both Light and Dark themes.

---

## Screenshots

### Light Mode

| Onboarding | Home Dashboard | Insights |
| :---: | :---: | :---: |
| <img src="docs/screenshots/01_onboarding.png" width="250" alt="Onboarding" /> | <img src="docs/screenshots/03_dashboard.png" width="250" alt="Home Dashboard" /> | <img src="docs/screenshots/04_insights.png" width="250" alt="Insights" /> |

| Subscriptions | Categories | Add Subscription |
| :---: | :---: | :---: |
| <img src="docs/screenshots/05_subscriptions.png" width="250" alt="Subscriptions" /> | <img src="docs/screenshots/06_categories.png" width="250" alt="Categories" /> | <img src="docs/screenshots/11_add_subscription.png" width="250" alt="Add Subscription" /> |

### Settings & Dark Mode

| Settings & Backup | Dashboard (Dark) | Detail & Actions (Dark) |
| :---: | :---: | :---: |
| <img src="docs/screenshots/07_settings.png" width="250" alt="Settings and Privacy" /> | <img src="docs/screenshots/09_dashboard_dark.png" width="250" alt="Home Dashboard Dark Mode" /> | <img src="docs/screenshots/10_detail_dark.png" width="250" alt="Subscription Detail Dark Mode" /> |

---

## Key Features

- **Offline-First & Private**: Zero account sign-up, zero bank credentials, zero SMS/email scraping. All data stays local on your device.
- **Clear Cost Visibility**: Consistent monthly and annualized estimates (`Weekly × 52`, `Monthly × 12`, `Quarterly × 4`, `Half-yearly × 2`, `Yearly × 1`, plus custom day/week/month/year intervals) using decimal-safe minor-unit arithmetic (`Long` + `BigDecimal`).
- **Mixed-Currency Safe**: Separates non-reporting currencies instead of summing unlike currencies.
- **Free Trial Tracking**: Tracks trial end dates, expected post-trial pricing, and explicit user-confirmed conversion or cancellation.
- **Best-Effort Renewal Reminders**: Per-subscription lead times (`On day`, `1d`, `3d`, `7d` before) scheduled with `WorkManager` unique work and Android 13+ runtime notification permission handling.
- **Search, Filter & Sort**: Filter by status (`Active`, `Trial`, `Paused`, `Cancelled`, `Archived`, `Needs Review`) or category, search by service/notes/category, and sort by next renewal, amount, name, or recently added.
- **JSON Backup & Restore**: Versioned schema export and import via Android's Storage Access Framework (`CreateDocument` / `OpenDocument`) with explicit **Replace** or **Merge** confirmation.

---

## Architecture & Modules

```text
SubTrack/
├── core/
│   └── designsystem/        # Standalone Figma Design System module (tokens, theme, layouts, components)
├── app/
│   ├── domain/              # Models, BillingCalculator, CurrencyFormatter, NextBillingDateCalculator
│   ├── data/                # Room database, DataStore settings, WorkManager reminders, JSON backup
│   ├── di/                  # Koin dependency injection module
│   └── ui/                  # Navigation 3 multi-back-stack shell, ViewModels, and Compose screens
└── docs/
    └── screenshots/         # App screenshots for documentation
```

### Tech Stack

- **UI & Design System**: Jetpack Compose, Material 3, dedicated `:core:designsystem` module
- **Navigation**: Jetpack Navigation 3 (`androidx.navigation3:navigation3-runtime`, `navigation3-ui`) with 5 independent tab back stacks and directional slide/fade transitions
- **Persistence**: Room (`SubscriptionDao`, `CategoryDao`) & Jetpack DataStore Preferences
- **Background Work**: WorkManager (`RenewalReminderWorker`)
- **DI**: Koin (`koin-android`, `koin-androidx-compose`, `koin-androidx-workmanager`)
- **Serialization**: `kotlinx.serialization.json`

---

## Build & Test

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests (recurrence calculations, annualized formulas, currency separation, backup round-trip)
./gradlew testDebugUnitTest
```
