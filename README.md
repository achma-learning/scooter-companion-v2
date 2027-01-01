# Scooter Companion v2

[![Download Latest APK](https://img.shields.io/badge/Download-Latest%20APK-1E88E5?style=for-the-badge&logo=android&logoColor=white)](https://github.com/achma-learning/scooter-companion-v2/releases/latest)
[![Languages](https://img.shields.io/badge/Languages-FR%20%7C%20AR%20%28RTL%29%20%7C%20EN-2E7D32?style=for-the-badge)](#what-it-is)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20%28API%2024%2B%29-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/achma-learning/scooter-companion-v2/releases/latest)

> Your scooter's memory: fuel or home charges, owner-manual maintenance, insurance & papers, monthly budget target, and Morocco Permis A exam practice — built local-first with optional Google Cloud Backup.

![Garage with the monthly target, the service logbook, and the insurance tab, in French](./docs/preview.png)
_Real screens filled with a sample garage._

---

## Download & Install APK (Android)

You do not need to compile anything to use the app on your phone:

1. Open the [**Latest Release**](https://github.com/achma-learning/scooter-companion-v2/releases/latest) page and download the `.apk` file (`scooter-companion-vX.Y.Z.apk`).
2. Tap the downloaded file in your browser or file manager.
3. If Android asks, allow **Install unknown apps** for your browser/file manager, then tap **Install**.
4. Open **Scooter Companion** — it starts ready for **Morocco (MAD)** in **French**, with instant switching to **Arabic (full RTL)** or **English** in Settings.

> **Coming from Scooter Companion v1?** Export your backup in v1 (**Plus → Réglages et sauvegarde → Exporter**), then tap **J'ai un fichier de sauvegarde** on the Garage screen (or **Restaurer JSON** in Settings) to bring your fuel logs, service history, insurance, expenses, documents, and scooter photo into v2.

---

## What it is

An open-source Android companion tailored for Moroccan everyday riders in the **≤ 50cc thermal** and **≤ 4 kW electric cyclomoteur** segments — as well as 125cc+ commuters:

- **≤ 50cc Thermal & ≤ 4 kW Electric Cyclomoteurs**: Built-in catalog covering **Kymco** (Agility 50 4T 12"/16", People S, Like, Agility Carry), **SYM** (Orbit II 50, Symphony S 50, Symphony ST 50/125, Fiddle, Jet), **Yadea** (E8S, G5, M6), **TAILG** (D3000, Nova), **Yamaha** (Neo's, Aerox, NMAX, XMAX), **Honda** (SH 125/350, PCX, Vision, Forza), and **Zontes**.
- **Dedicated Hero Banners & CAD Blueprints**: Custom dusk-street hero banners and technical blueprints for Kymco Agility 50, SYM Orbit II 50, SYM Symphony S 50, and SYM Symphony ST 50 (with a clean fallback for models awaiting custom art).
- **EV-Aware Experience**: Dedicated `≤ 4 kW EV` catalog filter, electric-only maintenance guides (battery health, brakes, tires, charger — no engine oil or spark plugs), home-charging ONEE Morocco (~1.40 MAD/kWh) cost estimate, and Morocco Cyclomoteur legal notes covering both ≤ 50cc and ≤ 4 kW (≤ 45 km/h).
- **Trilingual UI**: **French (default)**, **Arabic (proper RTL layout)**, and **English** across every screen, guide, and settings card.
- **Morocco Permis A Exam Practice**: **Entretien → Assurance → Examen du permis A** — 115 original questions in French and Arabic by topic or 46-question mock exam, with legal citations and road signs. (Use alongside your driving school and [Perminou](https://perminou.narsa.gov.ma/).)
- **Local-First Backup + Optional Google Cloud Backup**: Works 100% offline with portable JSON export/restore, plus optional **Sign in with Google** Cloud Backup (manual backup, restore with preview confirmation, and optional background auto-backup).

---

## Build from Source

Requirements: **JDK 17+** and the **Android SDK with platform 37** (`ANDROID_HOME` configured).

```bash
git clone https://github.com/achma-learning/scooter-companion-v2.git
cd scooter-companion-v2

# Once: create a local debug signing key (not committed to git)
keytool -genkeypair -keystore debug.keystore -storepass android -keypass android \
  -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US"

./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Run the full JVM + Robolectric unit test suite:

```bash
./gradlew testDebugUnitTest
```

No API key is required for local builds — the app runs fully offline and keeps local JSON backup active automatically.

---

## Optional Google Account Cloud Backup Setup (Self-Hosted / Forks)

Cloud backup is **100% optional** and stores each signed-in user's private backup JSON at `users/{uid}/backups/latest` in Cloud Firestore (strictly isolated to `request.auth.uid == userId`). If unconfigured, the app never crashes and displays **Local backup active** in Settings.

To enable Google Cloud Backup on your own fork:

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/) and register Android app `com.aistudio.scootercompanion.mrxqvk` (or your fork's `applicationId`) with your keystore's **SHA-1** and **SHA-256** fingerprints.
2. Enable **Authentication → Sign-in method → Google** and create a **Cloud Firestore** database.
3. Download `google-services.json` into `app/google-services.json` (and update `firestore_database_id` in `app/src/main/res/values/firebase_applet_config.xml` if you use a custom database ID).
4. Deploy the hardened security rules from [`docs/firestore.rules`](./docs/firestore.rules).
5. *(Optional override)* Copy `.env.example` to `.env` (or configure AI Studio Secrets) and set `GOOGLE_WEB_CLIENT_ID=<your-oauth-web-client-id>` if you want to override the Web Client ID generated from `google-services.json`.

### Automated GitHub Release APKs

Pushing a version tag (`git tag v9.1.0 && git push origin v9.1.0`) or running the **Build & Release Android APK** workflow manually runs `./gradlew testDebugUnitTest`, builds an APK, and publishes a GitHub Release automatically:

- Configure repository secrets `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` (plus optional `GOOGLE_SERVICES_JSON_BASE64` / `GOOGLE_WEB_CLIENT_ID`) to publish a signed **Release APK**.
- On fresh forks without signing secrets, the workflow automatically falls back to building a signed **Debug APK** so releases work out of the box.

---

## Contributing & Forking

Moroccan riders, mechanics, and Android developers are warmly welcome to contribute or fork! Great ways to help:

- **Add more scooters & owner manuals**: Share verified specs, maintenance schedules, tire/brake sizes, or studio reference photos for popular models (Yamaha Neo's, Yamaha Aerox, Honda SH 125/350, Yadea & TAILG EVs, Benelli, Becker, etc.).
- **Improve translations**: Polish French, Moroccan-friendly Arabic (RTL), or English wording across `app/src/main/java/com/example/ui/i18n/`.
- **Expand Permis A questions & Morocco guides**: Add law-backed exam questions or updated insurer/licence notes.

To contribute:

1. Fork this repository and create a branch (`git checkout -b feat/my-scooter`).
2. Make your changes and verify `./gradlew testDebugUnitTest` passes.
3. Open a Pull Request describing your update.

---

## See Also

- [`docs/firestore.rules`](./docs/firestore.rules) — private per-user Firestore security rules
- [`TRAJECTORY.md`](./TRAJECTORY.md) — roadmap, milestones, and active to-do list
- [`CHANGELOG.md`](./CHANGELOG.md) — release history
- [`CONTEXT.md`](./CONTEXT.md) — architecture notes for contributors & AI assistants
- [`TROUBLESHOOTING.md`](./TROUBLESHOOTING.md) — solved build & runtime notes
- [Scooter Companion v1](https://github.com/achma-learning/Scooter-companion) — original predecessor (paused)
