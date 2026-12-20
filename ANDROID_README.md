# Gulab Worker Book — Native Android App (Kotlin + Jetpack Compose)

Offline-first native Android app for tracking daily worker attendance (**Hajri**), **Wages**, **Advance**, **Monthly Hisab**, **PDF Reports**, and **WhatsApp Sharing**.

## Features
- **Daily Hajri Tab**: Date navigator (`Prev` / Date Picker / `Next`), Today Hajri / Wages / Advance summary, worker cards with monthly progress strip, `Abs` / `-0.5` / editable Hajri / `+0.5`, Advance (`₹`), Work Note, and live status indicator.
- **Rate & Mazdoor Tab**: Add, Edit, and Delete up to **20 workers** with daily rate (`₹`) and optional phone number (delete confirmation dialog included). Pre-seeded with initial workers (`Sns`, `Jay`, `Shiva`, `Amar`) on first launch only.
- **Hisab & PDF Tab**: Filter by `All Months (सभी महीने)` or any month, 2×2 totals grid, native offline **PDF Download** (`Downloads/GulabWorkerBook/`), **PDF Share** via `FileProvider`, **WhatsApp Text Share**, and per-worker individual PDF / Share / WhatsApp buttons.
- **Offline Storage**: Persisted locally via Jetpack **DataStore Preferences** (no internet permission required).
- **Theme**: Material 3 Light & Dark theme toggle in top app bar.

## Tech Stack
- Kotlin `1.9.24` + Jetpack Compose (`BOM 2024.06.00`) + Material 3
- AGP `8.5.2` + Gradle `8.7` + JDK `17` (`minSdk = 24`, `targetSdk = 34`, `compileSdk = 34`)
- MVVM (`AndroidViewModel`, `StateFlow`, `SharedFlow`, Coroutines)
- DataStore Preferences + Gson
- Native `android.graphics.pdf.PdfDocument` + `MediaStore.Downloads` + `FileProvider`

## Automated APK Build (GitHub Actions)
Push this repository to GitHub — `.github/workflows/android.yml` automatically:
1. Runs unit tests (`gradle testDebugUnitTest`) and lint (`gradle lintDebug`)
2. Builds `GulabWorkerBook-debug.apk` and uploads it as a workflow artifact
3. Builds signed `GulabWorkerBook.apk` when the 4 signing secrets are added:
   - `KEYSTORE_BASE64`
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS`
   - `KEY_PASSWORD`
4. Publishes a GitHub Release automatically when you push a version tag such as `v1.0.0`.
