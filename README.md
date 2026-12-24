# Hangry — Android Wellness & Fitness App

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-blue.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-green.svg)](https://developer.android.com/jetpack/compose)
[![Room](https://img.shields.io/badge/Room-2.7.2-orange.svg)](https://developer.android.com/training/data-storage/room)
[![Health Connect](https://img.shields.io/badge/Health%20Connect-1.1.0-red.svg)](https://developer.android.com/health-and-fitness/guides/health-connect)
[![Tests](https://img.shields.io/badge/Tests-331%20Passed-brightgreen.svg)]()

**Hangry** is a local-first, open-source Android wellness and fitness app. It reads your health data through Android Health Connect, stores it on your phone in Room, and turns it into recovery, sleep, strain, nutrition and body-composition insights - plus **Dash**, an AI companion that knows your data and can log things for you.

There are **no Hangry servers, no accounts, no ads and no analytics**. Your data lives in the app's private database on your device. The optional AI features call [OpenRouter](https://openrouter.ai) directly from your phone with **your own API key** - nothing goes through a Hangry server.

> Hangry is for your own tracking and is **not medical advice**. Ranges and estimates are general reference points; talk to a doctor about your results.

---

## 📲 Download & Install

Android 9.0+ (API 28+):

[![Download APK](https://img.shields.io/badge/Download-Latest%20Hangry%20APK-brightgreen?style=for-the-badge&logo=android)](https://github.com/sqrlwallet/hangry/releases/latest)

1. Download the latest **`hangry-vX.Y.Z.apk`** from the [Releases page](https://github.com/sqrlwallet/hangry/releases/latest).
2. Open it on your phone to install (allow "Install unknown apps" if prompted).
3. Open **Hangry** - onboarding connects Health Connect and asks for permissions in one step.
4. Optional: turn on **AI Features** in Settings and add your OpenRouter API key to unlock Dash, meal photo logging, supplement label reading, body-fat and posture analysis.

Release notes for every version are on the [Releases page](https://github.com/sqrlwallet/hangry/releases).

---

## 🌟 Features

### Today
- **Hangry Recovery (0–100)** from HRV, resting heart rate and sleep against your own 30-day baseline. No HRV from your device? It counts as excellent by default, and you can set how you actually feel.
- **Sleep & Strain** - sleep score, debt and consistency, plus a 0–21 day strain and training load.
- **Rest mode** - unwell, injured or worn out? Pause your streaks and keep your strain target gentle until you're ready. Hangry offers it when your overnight readings suggest you're fighting something.
- **Daily Activity rings** for steps and active calories with editable goals.
- **Five looks** - Classic, Sticker playground, Graphite, Health summary or Volt, picked in Settings > Appearance; widgets and share cards follow your choice.
- **Customizable dashboard** - reorder, hide or add metric cards, plus home-screen widgets (activity, sleep, recovery, overview, heart, weight, goals, calories, nutrition, fasting, quick meal log, supplements and more).

### Nutrition
- **Snap to log** - Log Meal opens the camera; AI (Gemini 3.8 Flash by default) weighs each part of the plate, estimates calories, macros and fiber and logs it straight away, with an Edit shortcut. Something off? Tell Dash in a comment ("half portion, cooked in butter") and it re-estimates from the photo. Tap the photo to see it full screen, zoom in or save it to your phone. Manual entry is still there in the menu.
- **Fiber tracking** - a daily fiber target (about 14g per 1,000 kcal) with practical ways to close the gap.
- **Weekly review** - your last 7 days of eating against your targets, with recommendations on what to add and how; with AI on, Dash reviews the meals you actually logged.
- **Saved meals & quick add** - every food you log is saved for one-tap logging again, in ½×, 1× or 2× portions, plus 56 common foods ready from day one.
- **Intermittent fasting** - fasting timer, schedules, reminders and streaks.
- **Allergy alerts** - if you've added allergies, meal photos are checked against them.
- **Calorie target worked out daily** - today's BMR + NEAT (today's steps, or your usual day's until today's pass it) + today's workouts + digesting food (10% of what you eat), corrected by what your logs and weigh-ins show. A goal weight sets a safe deficit or surplus (0.5 kg/week to lose by default, or your own pace with a target date).
- Entries sync to Health Connect, and edits update the Health Connect record.

### Training
- Today's workouts from your watch or fitness apps, with duration, distance, pace and calories.
- 5-zone heart-rate breakdown set from your own heart-rate reserve.
- **Heart-rate recovery** after hard workouts: how far your heart rate drops in the first one and two minutes.
- **Cardio fitness** - your VO2 max level for your age and sex, its 3-month trend, and an alert if it stays low or falls.
- **Guided programs** with levels you move up through.

### Body Metrics
- 20+ metrics from your height, weight, age, sex, tape measurements and body-fat scans: BMI, healthy weight range, FFMI, fat mass index, waist-to-height, waist-to-hip, body roundness index, conicity, V-taper, BMR (Mifflin–St Jeor / Katch–McArdle), protein and water targets and more.
- Every metric explains what it is, the exact sum with your numbers, why it matters and where its ranges come from.
- **Body fat calculator** - U.S. Navy tape method, health-history estimate, or AI photo analysis.

### Health Records & Goals
- Track blood pressure, blood sugar, HbA1c, cholesterol (total, LDL, HDL), triglycerides and testosterone (men), in mg/dL or mmol/L.
- Set goals (lower blood pressure, blood sugar or LDL, raise HDL) and track progress.
- Allergies, conditions, and - for women - pregnancy and menstrual cycle tracking with next-period predictions.
- Imports from Health Connect, including **medical records** (lab results, conditions, allergies, pregnancy) on Android 16+. Blood pressure and blood sugar you enter are shared back to Health Connect for other apps.

### Supplements
- Photograph the bottle and label - AI reads the dose and ingredients and flags overlaps or cautions.
- Set dose times, get reminders with a **Mark taken** button, and tick doses off from the app or the home-screen widget.

### Ask Dash 🦊
- An AI companion that sees your recovery, sleep, trends, nutrition, body metrics, health records and supplements.
- **Send photos** (meals, supplement labels, lab reports, monitor screens) and Dash proposes actions - log a meal, save lab readings, add a supplement, update goals, log sleep and more. **Nothing is saved until you tap to confirm.**
- Replies stream word by word; data-aware suggestion chips; voice input.
- **Separate chats with history**: start a new chat any time, and reopen, search, rename or delete past ones. Each chat keeps its own context; what Dash should always remember lives in your journal.

### More
- **Guided breathing** - six embedded breathing videos: box breathing, 4-7-8 for sleep, and 3, 4, 5 and 6 breaths-per-minute sessions (several with a dark screen for bedtime).
- **Posture analysis** from photos with corrective exercises.

---

## 🔒 Privacy

- All data is stored locally in Room on your device; there is no Hangry backend.
- Nothing goes to Google's cloud backup. **Settings → Backup & restore** saves everything to a file you choose, and restores it on this or a new phone.
- Health Connect access is requested per category and can be revoked any time in Android settings.
- AI features are **off by default**. When on, the photos and text you submit - and, when you chat with Dash, your health context - are sent from your phone to OpenRouter using your own key.
- See [PRIVACY.md](PRIVACY.md) and the in-app Privacy screen for details.

---

## 📚 Project Documentation

| Document | Description |
|---|---|
| [PRODUCT_SCOPE.md](PRODUCT_SCOPE.md) | Product boundaries, non-medical wellness positioning and supported record types. |
| [ARCHITECTURE.md](ARCHITECTURE.md) | Layered local-first architecture, boundaries and unidirectional data flow. |
| [HEALTH_CONNECT.md](HEALTH_CONNECT.md) | Record types, SDK compatibility, permissions and conflict resolution. |
| [DATA_MODEL.md](DATA_MODEL.md) | Room schema, indexes, audit metadata and type converters. |
| [SYNC_DESIGN.md](SYNC_DESIGN.md) | Bounded historical sync, SHA-256 fingerprint deduplication and idempotency. |
| [CALCULATIONS.md](CALCULATIONS.md) | Specification for recovery, sleep debt, training load and calorie calculations. |
| [BRAND_GUIDELINES.md](BRAND_GUIDELINES.md) | Brand identity, supportive non-clinical voice, visual tokens and copy. |
| [BRAND_ASSETS.md](BRAND_ASSETS.md) | Emblem design, vector paths, launcher icon specs and licensing notes. |
| [PRIVACY.md](PRIVACY.md) | Local-only privacy guarantees, export tools and data deletion. |
| [TESTING.md](TESTING.md) | Testing strategy, test inventory and commands. |
| [ROADMAP.md](ROADMAP.md) | Progress across delivery phases. |

---

## 🛠️ Technology Stack

- **Language**: Kotlin 2.2.10
- **UI**: Jetpack Compose with Material 3
- **Local persistence**: Room 2.7.2 with KSP (`2.2.10-2.0.2`)
- **Navigation**: Navigation Compose 2.8.8
- **Background work**: WorkManager 2.10.0, AlarmManager (supplement reminders)
- **Health data**: Health Connect Client 1.1.0, including medical records (FHIR)
- **AI (optional)**: OpenRouter via OkHttp, with streaming; API key encrypted with Android Keystore
- **Architecture**: Clean Architecture / MVVM with unidirectional data flow
- **Async**: Kotlin Coroutines 1.10.1 & StateFlow
- **Testing**: JUnit 4, Kotlinx Coroutines Test, Turbine, Room Testing

---

## 🚀 Building & Testing

### Prerequisites
- Android Studio Ladybug / Meerkat or newer
- Android SDK Platform 36 (`compileSdk = 36`, `minSdk = 28`, `targetSdk = 36`)
- JDK 17+ (e.g. Android Studio's bundled JBR)

### Run Unit Tests
```bash
export JAVA_HOME="/path/to/android-studio/jbr"
./gradlew testDebugUnitTest
```

### Build Debug APK
```bash
export JAVA_HOME="/path/to/android-studio/jbr"
./gradlew assembleDebug
```

---

## 📜 License

This project is open-source under the **PolyForm Noncommercial License 1.0.0** (`LICENSE`).
You are free to download, inspect, run, modify, and distribute this software for **personal and non-commercial purposes**. Commercial use is prohibited.
