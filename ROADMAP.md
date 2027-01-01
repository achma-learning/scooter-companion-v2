# Scooter Companion v2 — Roadmap, Milestones & To-Do List

Repository: [`achma-learning/scooter-companion-v2`](https://github.com/achma-learning/scooter-companion-v2)  
Current Version: **v7.0** (`versionCode = 7`)

---

## Product Principles

1. **Privacy-first, local by default:** All user data stays in local on-device Room storage with zero mandatory sign-in. Any future cloud backup/sync must remain strictly opt-in.
2. **Morocco-first, community-extensible:** Deep, accurate local references for Morocco (MAD pricing, Law 52-05 / 116-14, local brands & gear) with on-demand JSON packs so community contributors can add scooters and countries without bloating the APK.
3. **Practical rider utility:** Every guide, maintenance interval, and gear recommendation should be grounded in real-world scooter ownership.

---

## Milestones

### Milestone v7.1 — Owner Manuals, Per-Scooter Hero Art & Gear Polish
- [ ] **Per-Scooter Custom Hero Banner Images** *(In Progress)*
  - [x] **KYMCO Agility 50 4T (12")** — custom dusk hero banner displayed on the Home garage card when selected.
  - [ ] **Remaining Catalog Scooters** — add bespoke hero banner art per model (Honda SH 125i/150i/350i, PCX 125, ADV 350, Yamaha NMAX/XMAX/TMAX, SYM Symphony/Jet 14/Cruisym, Vespa Primavera/GTS, Kymco Agility City 125 / X-Town / Downtown, Piaggio, Peugeot, Zontes, etc.); keep default urban dusk scooter hero banner as automatic fallback until each model's image is added.
- [ ] **Per-Scooter Owner Manuals & Service Guides** *(Priority: High)*
  - [x] **KYMCO Agility 50 4T (12")** — OCR-verified seller Driver's Manual + Kymco Maroc Maintenance Passport specs integrated into Engine Oil & Care sheets (EN / FR / AR).
  - [ ] Add `ownerManualUrl`, `serviceManualUrl`, and `quickReferenceHighlights` fields to remaining scooter models & community scooter packs.
  - [ ] Provide a dedicated **Owner Manual & Quick Guide** section inside the Scooter Specs / Care screens with offline-cached highlights (fluid capacities, tire PSI cold solo/2-up, spark plug gap, belt width limit, fuse box map, torque specs).
  - [ ] Support opening official manufacturer PDF manuals directly or caching downloaded PDFs locally for offline viewing.
  - [ ] Initial target models: Honda SH 125i / 150i / 350i, Honda PCX 125, Yamaha NMAX 125/155, Yamaha XMAX 300, Kymco Agility City / X-Town / Downtown, SYM Symphony / Jet 14 / Cruisym, Vespa Primavera / GTS.
- [ ] **Gear Section Optimization** *(In Progress)*
  - [x] Add budget jet helmet **LS2 Airflow (OF562)** at **800 MAD** with custom LS2 vector badge.
  - [x] Add **Bluetooth Intercoms** category (`SuggestionGroup.INTERCOM`) with Solo/GPS, Rider+Passenger Duo, and Mesh/N-Com tiers + Morocco Law 52-05 Art. 185 hands-free buying guide (EN / FR / AR).
  - [ ] Add budget & mid-range **Full-Face** and **Modular** helmet tiers (e.g., LS2 Rapid II, LS2 Stream II, HJC C10, MT Stinger 2) with ECE 22.06 & SHARP rating notes.
  - [ ] Add **Seasonal Gloves & Jackets** filter tags (Summer Mesh vs. Rain/Winter Waterproof) and knee/leg-cover scooter aprons (Tucano Urbano Termoscud).
  - [ ] Allow riders to mark gear items as **Owned / Wishlist** and track helmet replacement date (5-year EPS lifespan reminder).
- [ ] **Local Backup Import & Restore** *(In Progress)*
  - [x] Shipped in v7.0: JSON backup **Export & Import / Restore** via `BackupCodec` + Storage Access Framework with schema validation and off-main-thread file I/O.
  - [ ] Configure Android Auto Backup (`allowBackup` + `backup_rules.xml`) for encrypted Google Drive device backup without requiring app-level sign-in.
- [ ] **Morocco Driving Licence & Law 52-05 Enrichment**
  - Integrate structured study checklists and exam-day requirements from the official Moroccan driving school guides (`Projet-guide-enseignement-motocycles`, `modele-contrat-formation`, `مدونة السير على الطرق`).
  - Add an interactive **Points & Fines Quick Lookup** (1st / 2nd / 3rd degree fines, 24h / 15-day discounts under Art. 219, point deduction & recovery under Art. 23–35).

---

### Milestone v7.0 — Optional Cloud Backup & Community Pack Hub
- [ ] **Optional Google Sign-In & Cloud Sync (Opt-In Only)**
  - Keep **Local-Only Mode** as the default onboarding path — no login prompt blocking the app.
  - Add an opt-in **"Cloud Backup & Sync"** section in Settings using Jetpack `CredentialManager` (`GetSignInWithGoogleOption`) + Firebase Auth & Firestore.
  - Sync scooters, maintenance logs, fuel entries, expenses, and document reminders across devices when signed in; support one-tap sign-out and cloud data deletion.
- [ ] **Community Data Repository (`community-data/`)**
  - Publish versioned JSON manifests in `achma-learning/scooter-companion-v2/community-data/` for:
    - `scooters/` — model specs, service intervals, torque values, and official manual links.
    - `countries/` — driving licence rules, insurance requirements, speed limits, and emergency numbers per country.
    - `gear/` — localized rider gear suggestions and regional street prices.
  - Add SHA-256 verification, offline cache invalidation, and "Check for Pack Updates" indicator.

---

### Milestone v8.0 — Smart Ownership & Diagnostics
- [ ] **Trip & Fuel Efficiency Insights**
  - Visualize L/100km trends and monthly cost-per-km breakdowns with native Compose charts.
  - Alert riders when fuel consumption spikes unexpectedly (possible air filter, tire pressure, or CVT wear).
- [ ] **Notification Reminders** *(In Progress)*
  - [x] Shipped in v7.0: Daily local care reminders (`ReminderScheduler`, `ReminderReceiver`, `ReminderEvaluator`) with Settings toggle, boot rescheduling, and monochrome status-bar notification icon.
  - [ ] Expand with `WorkManager` background sync and helmet 5-year EPS lifespan expiry alerts.
- [ ] **Widget & Quick-Log Shortcuts**
  - Home-screen Glance widget showing current odometer, next service due, and a 1-tap Fuel Log shortcut.

---

## Open Issues & Engineering To-Do List

### High Priority (Fixes & Technical Debt)
- [ ] **#1 — Enable R8 Minification & Shrink APK Size:** Enable `isMinifyEnabled = true` and `isShrinkResources = true` for release builds; replace broad `material-icons-extended` dependency usage with targeted icons or vector drawables to cut APK size significantly.
- [ ] **#2 — Room Schema Export & Explicit Migrations:** Set `exportSchema = true` in `ScooterDatabase`, commit schema JSONs under `app/schemas/`, and replace destructive fallback migrations with tested explicit `Migration` paths so user data is never lost across updates.
- [ ] **#3 — Modularize Large Source Files:** Split oversized files (>500 lines) into focused feature components:
  - `CareScreen.kt` -> overview cards, service history, interval editor
  - `HomeScreen.kt` -> dashboard summary, active scooter switcher, quick actions
  - `ScooterCatalog.kt` -> move static catalog data into JSON assets / community packs
  - `DrivingLicenceGuideSheet.kt` -> separate licence data models from UI composables
- [ ] **#4 — Automated Unit & Robolectric Tests:** *(In Progress)*
  - [x] Shipped in v7.0: `BackupCodecTest` (JSON backup/restore serialization) and `ReminderEvaluatorTest` (maintenance/legal due alerts).
  - [ ] Add JVM unit tests for fuel consumption (L/100km) math, currency formatting (MAD/EUR/USD), and ViewModel state transitions.

### Content & Community Issues
- [ ] **#5 — Per-Scooter Owner Manual Links & Spec Verification:** Audit and attach official PDF owner manual links and verified oil/coolant/tire specs for all bundled scooter models.
- [ ] **#6 — Expand Brand Logos & Model Badges:** Add crisp vector/cropped brand badges for Piaggio, Vespa, Peugeot, Suzuki, Aprilia, BMW Motorrad, Benelli, Zontes, and Voge.
- [ ] **#7 — Multi-Country Driving & Insurance Packs:** Prepare community pack templates for France, Spain, Italy, and Tunisia alongside the Morocco default guide.
