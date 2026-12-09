# GURU APP V2.0 — Personal Operating System (Android)

Complete, offline-first, production-grade Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **MVVM**, **Room Database**, **Hilt DI**, **DataStore Preferences**, **WorkManager**, and **Navigation Compose**.

## Included Modules (All 8 Modules + Splash & Dashboard)
1. **Splash Screen & Adaptive Golden-G Launcher Icon** (`ui/splash/SplashScreen.kt`, `res/drawable/ic_guru_logo.xml`)
2. **Home Dashboard** (`ui/dashboard/`): Dynamic greeting, live date/time, Day X/100 pill, daily progress bar, 8 quick-access module cards, and live cross-module summaries computed from Room.
3. **Module 1 — 100-Day Challenge Planner** (`ui/planner/`): Circular progress ring, 4 phase selectors (1–25, 26–50, 51–75, 76–100), day picker, goals/habits CRUD, day-wise notes, weekly/monthly progress, phase chart, auto daily progression, and reset/restart.
4. **Module 2 — Solar EPC Business Management** (`ui/solar/`): Leads & follow-up reminders, Projects & installation stages (panels, inverters, payments), Quotations, Income & Expenses, Material/Inventory with low-stock alerts, 7 real-time KPIs, and Sales/Profit charts.
5. **Module 3 — Fitness Tracker** (`ui/fitness/`): Workout CRUD & history, Weight/Height/BMI calculator, daily water intake, steps & calories, weekly progress bar, monthly workout analytics chart, streak counter, personal goals, and daily workout reminders.
6. **Module 4 — YouTube Studio** (`ui/youtube/` & `data/remote/YouTubeApiClient.kt`): Separate Kannada, Hindi, and English categories, Shorts & Long-Form filters, Ideas/Scripts/Recording/Editing/Scheduled/Published pipeline CRUD, and official YouTube Data API v3 + Analytics API v2 OAuth 2.0 integration (zero fake live stats).
7. **Module 5 — Farm Management** (`ui/farm/`): Fields & land parcels, crop growth stages, irrigation records, fertilizer & pesticide logs, labour & expenses, harvest income, seasonal plans, activity reminders, and financial reports.
8. **Module 6 — Daily Routine & Task Manager** (`ui/routine/`): Today, Morning Routine, Evening Routine, and History tabs, priorities, recurring tasks, Android Calendar export intent, and WorkManager reminders.
9. **Module 7 — Analytics & Reports** (`ui/analytics/`): Today/Week/Month/Year/100-Day filters, 2×2 KPI summary cards, 100-day area chart, and combined Solar + Farm Income vs. Expense bar chart.
10. **Module 8 — Settings & Data Backup** (`ui/settings/` & `data/backup/DataBackupManager.kt`): User profile, Dark/Light theme toggle, notification & daily reminder scheduler, full JSON Backup & Restore via Android Storage Access Framework, CSV Export, privacy toggle, and app info.

---

## How to Build Debug & Release APKs

### Prerequisites
- **Android Studio Ladybug (2024.2+)** or newer
- **JDK 17**
- **Android SDK 35** (minSdk 26 / Android 8.0+)

### Option A — Build in Android Studio (Recommended)
1. Unzip `GuruAppV2_Android_Project.zip`.
2. Open Android Studio → **File → Open** → select the `GuruAppV2` folder.
3. Let Gradle Sync finish (it downloads Gradle 8.9 and dependencies automatically).
4. **Build Debug APK**: Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
   - Output: `app/build/outputs/apk/debug/app-debug.apk`
5. **Build Signed Release APK**: Click **Build → Generate Signed App Bundle / APK → APK**, select or create a keystore, choose `release`, and click **Create**.
   - Output: `app/build/outputs/apk/release/app-release.apk`

### Option B — Build via Command Line (macOS / Linux / Windows)
If the Gradle wrapper JAR is not yet initialized, run `gradle wrapper` once (or open once in Android Studio), then run:

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug

# Build Release APK (unsigned unless signingConfig is added)
./gradlew assembleRelease

# Install Debug APK directly to a connected Android phone (USB Debugging enabled)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Optional: Connecting Official YouTube Data & Analytics APIs
1. Open [Google Cloud Console](https://console.cloud.google.com/) and create/select a project.
2. Enable **YouTube Data API v3** and **YouTube Analytics API**.
3. Create an **OAuth 2.0 Client ID** (Android / Web client with redirect URI `com.guruapp.os:/oauth2redirect`).
4. Open **Guru App → More → YouTube Studio → Configure & Connect YouTube OAuth**, paste your Client ID, and sign in with Google.
