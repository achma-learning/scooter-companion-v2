# Scooter Companion v2 — AI Context File
_Last synced: 2027-01-01 @ c9b4fd2_

## 1. What This Is (Plain English)
- **In one sentence:** an Android app that remembers everything about your scooter (fuel, repairs,
  insurance, papers, spending) and warns you before something is due or runs out.
- **Why it exists:** it replaces Scooter Companion **v1** (`achma-learning/Scooter-companion`, now
  paused). v2 was made in Google AI Studio, which is free for the owner and publishes through the Play
  Store, so shipping an update is easy. The owner's real data was in v1, so v2 must be able to read it.
- **Who uses it:** the owner first (a Kymco Agility 50 rider in Marrakech), then any scooter owner,
  Morocco first. It holds people's real history, so be careful with data.
- **Vibe:** polished personal tool, built by prompting AI. New installs start in **French**, in
  **Morocco**, in **MAD**; English and Arabic are one tap away in Settings.

## 2. How To Run It
- **In AI Studio (the owner's way):** open the app, pull the latest code from the GitHub tab, preview,
  publish to the Play Store from there.
- **Setup once (on a computer):** JDK 17 or newer and the Android SDK with platform 37. Then create the
  debug key, which is not in the repo on purpose:
  ```bash
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
  ```
- **Run dev:** `./gradlew assembleDebug`, then install `app/build/outputs/apk/debug/app-debug.apk`.
- **Tests:** `./gradlew testDebugUnitTest` (53 tests, no phone needed). Add `SCREENSHOTS_DIR=/some/folder`
  in front to also get a picture of each screen.
- **Build / deploy:** a release build needs the upload key and its passwords; AI Studio supplies them
  (`app/build.gradle.kts`). There is no CI in this repo.
- **Required env vars:** none to run. Release signing reads `KEYSTORE_PATH`, `STORE_PASSWORD`,
  `KEY_PASSWORD`. `.env.example` names `GEMINI_API_KEY`, commented out: no code uses it.

## 3. Tech Stack
- **Language + runtime:** Kotlin 2.4.21, Gradle 9.3.1, AGP 9.1.1, minSdk 24, compile/target SDK 37
  (`gradle/libs.versions.toml`, `app/build.gradle.kts`).
- **Key libraries:** Jetpack Compose (BOM 2026.06.01) with Material 3, Room 2.7.0 (KSP), Navigation
  Compose 2.8.9, Coil 2.7.0. JSON is Android's own `org.json`. Tests: JUnit 4, Robolectric 4.16.1.
- **Kind:** single-module Android app, package `com.example`, application id
  `com.aistudio.scootercompanion.mrxqvk`, versionName 5.0 (versionCode 5).
- **External services (read-only, no account):** `dailyfuels.com` (fuel prices),
  `open.er-api.com` (exchange rates), GitHub (update check, community packs).

## 4. Code Map (The Important Files Only)
All under `app/src/main/java/com/example/`. Open `MainActivity.kt` first.
- `MainActivity.kt` — navigation, every sheet and dialog, and what each button does.
- `ui/viewmodel/ScooterUiState.kt` — `compute()` turns raw tables into everything the screens show.
  Pure Kotlin; most logic bugs live or die here.
- `ui/viewmodel/ScooterViewModel.kt` — connects screens to the repository; refreshes the fuel price.
- `data/local/` — Room database `scooter_companion.db`, **version 7**, 8 tables, migrations in `AppDatabase.kt`.
- `data/repository/ScooterRepository.kt` — all writes. Logbook entries and reminders are kept in step here.
- `data/backup/BackupCodec.kt` — v2's save file (`scooter-companion-v2`, version 2; still reads version 1).
- `data/backup/V1BackupImporter.kt` + `V1TaskCatalog.kt` — reads v1 and Agility Companion save files and
  translates v1 job ids (`engine-oil`) into v2 job titles.
- `domain/SpendLedger.kt` — the one place payments are added up; also the monthly target.
- `domain/InsuranceTimeline.kt` — which contract counts today, and what a renewal looks like.
- `domain/CalendarDays.kt` — day and month arithmetic. `domain/BreakInService.kt` — the one-time first service.
- `data/reminders/` — daily check at about 9:00 and its notification.
- `data/catalog/ScooterCatalog.kt` — 30 models with specs and maintenance guide.
- `data/permis/` + `app/src/main/assets/permis/questions.json` — permis A practice: 115 questions (FR/AR), mock exam,
  progress. Screen: `ui/screens/PermisScreen.kt`; signs are drawn in `ui/components/RoadSign.kt`.
- `data/packs/DrivingLicenceCatalog.kt` — Morocco licence categories (AM, A1, A, B), points, fines.
- `ui/i18n/` — all text, one Kotlin data class per area, each in EN / FR / AR.
- `public/assets/aistudio/` — 46 MB of source documents given to AI Studio. Not in the APK.

## 5. Rules For Editing This Code
- **Never lose someone's data.** A table change needs a version bump, a real `Migration` and a case in
  `DatabaseTest`. No destructive fallback.
- **The save file is a contract.** New fields get defaults; never rename or remove one. Both v1 files in
  `app/src/test/resources/` must keep importing (`V1ImportTest`).
- **Money totals come from `SpendLedger` or `ScooterUiState`.** Don't add up tables in a screen.
- **A price that is only a reference is never spending** (`newPrice`, insurance benchmarks).
- **New text goes in `ui/i18n/`, in all three languages.** The `res/values*/strings.xml` texts are
  unused except the app name.
- **Permis questions are original and sourced.** Never copy from NARSA's bank, Perminou, an app or a video: copyright, and
  unchecked answers. Each one cites its article or card (`D38`, `L99`, `G17`); the first answer is the right one. Run `PermisTest`.
- **Dates:** compare days with `CalendarDays`, never with milliseconds ÷ 24 h. Date-picker values go
  through `CalendarDays.fromPicker` / `toPicker`.
- **Dates and numbers on screen** go through `Formatters`, which follows the app's language.
- **Keep the signing blocks in `app/build.gradle.kts`** and the package name: AI Studio needs them.
- **Prefer no new dependency.** Backup, reminders and network use what Android already has.

## 6. Fragile Bits & Landmines
**Works, but subtle**
- **Maintenance jobs are matched by title.** Renaming a title in `ScooterCatalog.kt` cuts the link to
  the owner's reminders, logbook and v1 imports.
- **A reminder holds only the last time a job was done;** the history is in `service_records`. Saving,
  editing or deleting a logbook entry adjusts the reminder (`saveServiceRecord`, `recountFrom`).
- **Importing replaces the whole garage.** It is decoded and confirmed first, then written in one transaction.
- **Cleaning is not replacing:** v1's `air-filter-clean` and `plug-clean` become their own reminders and
  must not reset "Air Filter Element" or "Spark Plug" (`V1TaskCatalog.kt`).
- **Theft-only insurance must not silence the mandatory one** (`InsuranceTimeline.replaces`).

- **The law text in `public/assets/aistudio/` extracts badly:** tables lose their row order. Read article 99 (points) as an
  image. The traffic rules are in decree 2-10-420, which is not in the repo: [French text, 2010](https://mtl.fornetmaroc.com/sites/default/files/reglementation/transport-routier/D%C3%A9cret%202.10.420%20Fr.pdf) (scanned).

**Hard-won fixes**
- Renewing creates a *new* contract. It used to overwrite the old one and its price.
- Cost per km divides by every km since the first mileage logged. Using only the km between fill-ups
  once showed 12.38 MAD/km.
- New fill-ups are *not* full tanks by default. A 30 DH top-up saved as full gives a wrong L/100 km.
- The update card must point at this repo; it used to offer v1's APK (`AppUpdatesCard.kt`).

**Skip on cleanup passes**
- `app/src/test/resources/schema-v6.sql` is the database as installed phones had it. Never regenerate it.
- The commented-out dependencies in `app/build.gradle.kts` are AI Studio's template.
- `MIGRATION_1_2`'s US defaults: they describe old rows, not new installs.

**Conflicts found**
- The first commit message says "Gemini AI integration", and `metadata.json` declares a Gemini capability;
  the code has neither.
- The downloadable "community packs" point at `community-data/` in the v1 repo, which doesn't exist (404).
  The app says "not published yet".

## 7. Current State
- **Last shipped:** AI Studio's app 5.0 (Dec 2026).
- **Working on now:** moving what was good in v1 into v2: save-file import, service logbook, documents,
  monthly target, French and Morocco by default (`2e02121`, `5a5a25a`), and permis A practice (`c9b4fd2`). Tested with v1's sample files; not yet tried
  with the owner's real save file.
- **Still English in the French and Arabic app:** maintenance job titles, guide details, most snackbars,
  the insurance key numbers, the country name.
- **Next up:** see `TRAJECTORY.md`.

## 8. Update Protocol (Verbatim)
> **For the AI Assistant:** When asked to "Update CONTEXT.md":
> 1. Re-run Phase 0 — check for new or changed `CLAUDE.md` / `AGENTS.md` / `GEMINI.md` / `.github/` files, merge what's new, and re-run Phase 3 so each of them still points to `CONTEXT.md`.
> 2. Re-scan the tree, manifests, and `.github/workflows/` for drift.
> 3. Read our recent conversation for new decisions, fragile bits discovered, or shifted goals.
> 4. Refresh the `_Last synced_` line with today's date and current commit SHA.
> 5. Rewrite — do not append. One clean source of truth. Preserve still-true content, revise the rest.
> 6. Keep §1 and §2 in plain English. Keep the file under ~200 lines.
