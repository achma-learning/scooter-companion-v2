# Troubleshooting

3 a.m. survival manual. Errors, gotchas, regressions, and the fixes that made them go away.
_Last synced: 2027-01-01_

**How to read this:**
- Sorted by frequency-then-severity. Top entries are the ones you'll hit again.
- Error strings are **verbatim** so `Ctrl+F` and pasted-into-AI lookups hit on the first match.
- `(sha)` cites the commit where the fix landed. `git show <sha>` for the diff.
- Frequency: ▲ rare · ▲▲ occasional · ▲▲▲ weekly.

---

## Quick Index

- [`Keystore file '…/debug.keystore' not found for signing config 'debugConfig'.`](#keystore-file-debugkeystore-not-found-for-signing-config-debugconfig)
- [`SDK location not found.`](#sdk-location-not-found)
- [`Unsupported backup format: 'scooter-companion'` when opening a v1 save file](#unsupported-backup-format-scooter-companion-when-opening-a-v1-save-file)
- [`Received status code 429 from server: Too Many Requests` during a Gradle build](#received-status-code-429-from-server-too-many-requests-during-a-gradle-build)
- [L/100 km is far too low or too high](#l100-km-is-far-too-low-or-too-high)
- [Insurance still says expired after entering the renewal](#insurance-still-says-expired-after-entering-the-renewal)
- [`androidx.compose.ui.test.ComposeTimeoutException` when a test takes a screenshot](#androidxcomposeuitestcomposetimeoutexception-when-a-test-takes-a-screenshot)
- [`org.junit.ComparisonFailure` on a price or a date](#orgjunitcomparisonfailure-on-a-price-or-a-date)
- [The break-in service is due again and again](#the-break-in-service-is-due-again-and-again)
- [Cost per km is absurdly high](#cost-per-km-is-absurdly-high)
- [The update card offers the old app](#the-update-card-offers-the-old-app)

---

## `Keystore file '…/debug.keystore' not found for signing config 'debugConfig'.`

- **First seen:** 2027-01-01 | **Frequency:** ▲▲ (every fresh clone)
- **Symptom:** a fresh clone compiles, then `./gradlew assembleDebug` stops with:
  ```
  Execution failed for task ':app:validateSigningDebug'.
  > Keystore file '/home/user/scooter-companion-v2/debug.keystore' not found for signing config 'debugConfig'.
  ```
- **Cause:** `app/build.gradle.kts` signs debug builds with `debug.keystore` at the repo root, and `.gitignore` leaves that file out.
- **Fix:** create it once, at the repo root:
  ```bash
  keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"
  ```
- **Why this happens:** AI Studio supplies its own key. Don't "fix" it by editing the signing block: AI Studio needs it.

---

## `SDK location not found.`

- **First seen:** 2027-01-01 | **Frequency:** ▲▲ (every new computer)
- **Symptom:**
  ```
  Could not determine the dependencies of task ':app:compileDebugKotlin'.
  > SDK location not found. Define a valid SDK location with an ANDROID_HOME environment variable or by setting the sdk.dir path in your project's local properties file at '/home/user/scooter-companion-v2/local.properties'.
  ```
- **Cause:** Gradle doesn't know where the Android SDK is. `local.properties` is not in the repo.
- **Fix:** install platform 37, then point to the SDK (change the path to yours):
  ```bash
  echo "sdk.dir=/path/to/Android/Sdk" > local.properties
  ```

---

## `Unsupported backup format: 'scooter-companion'` when opening a v1 save file

- **First seen:** 2027-01-01 | **Frequency:** ▲▲ (everyone moving from v1) | `(2e02121)`
- **Symptom:** in app 5.0, restoring a file exported from v1 shows "Invalid backup file. Please select a Scooter Companion JSON backup." (French: "Fichier invalide. Sélectionnez une sauvegarde JSON Scooter Companion.").
- **Cause:** v1 files say `"format": "scooter-companion"` and v2 files say `"scooter-companion-v2"`. App 5.0 only accepts its own.
- **Fix:** update v2 to a build that contains `2e02121`, then import again. The v1 file is fine: don't edit it by hand.
  The reader is `app/src/main/java/com/example/data/backup/V1BackupImporter.kt`.
- **Related:** a save file made by the new app can't be opened by app 5.0 either (`Unsupported backup version: 2`). Update the app on the other phone.

---

## `Received status code 429 from server: Too Many Requests` during a Gradle build

- **First seen:** 2027-01-01 | **Frequency:** ▲▲ (cloud machines)
- **Symptom:**
  ```
  Could not resolve org.gradle.toolchains:foojay-resolver:1.0.0.
  > Could not get resource 'https://repo.maven.apache.org/maven2/org/gradle/toolchains/foojay-resolver/1.0.0/foojay-resolver-1.0.0.pom'.
  > Could not GET 'https://repo.maven.apache.org/maven2/org/gradle/toolchains/foojay-resolver/1.0.0/foojay-resolver-1.0.0.pom'. Received status code 429 from server: Too Many Requests
  ```
- **Cause:** Maven Central was refusing requests from that machine. The project is not at fault.
- **Fix:** wait and retry, or use Google's mirror on that machine only. Put this in `~/.gradle/init.d/mirror.gradle`:
  ```groovy
  def M = 'https://maven-central.storage-download.googleapis.com/maven2/'
  def fix = { repos -> repos.all { r ->
    if (r instanceof org.gradle.api.artifacts.repositories.MavenArtifactRepository && r.url.toString().contains('repo.maven.apache.org')) r.setUrl(M) } }
  beforeSettings { s -> fix(s.pluginManagement.repositories); fix(s.dependencyResolutionManagement.repositories) }
  allprojects { p -> p.tasks.withType(Test).configureEach { systemProperty 'robolectric.dependency.repo.url', M } }
  ```
- **Why this happens:** the last line matters too: Robolectric downloads Android itself from Maven Central when the tests start.

---

## L/100 km is far too low or too high

- **First seen:** 2027-01-01 | **Frequency:** ▲▲ | `(5a5a25a)`
- **Symptom:** the consumption on the Garage screen is not believable after small top-ups.
- **Cause:** a 20 or 30 DH top-up was saved as a full tank. Consumption is measured from one full tank to the next. App 5.0 switched "full tank" on by default.
- **Fix:** in the fuel log, open each top-up and switch **full tank** off. New entries are partial by default since `5a5a25a`.

---

## Insurance still says expired after entering the renewal

- **First seen:** 2027-01-01 | **Frequency:** ▲ | `(2e02121)`
- **Symptom:** two contracts exist, the new one is valid, and the red card and daily notification stay.
- **Cause:** each contract was checked alone. Now a contract that was replaced counts as history.
- **Fix:** update the app. If it still alerts, check these, because then the alert is right:
  - the new contract starts *after* a gap, and today is inside that gap;
  - the new contract covers only theft or fire, so the mandatory liability cover (RC) really did expire.

  The rule is in `app/src/main/java/com/example/domain/InsuranceTimeline.kt`.

---

## `androidx.compose.ui.test.ComposeTimeoutException` when a test takes a screenshot

- **First seen:** 2027-01-01 | **Frequency:** ▲ | `(2e02121)`
- **Symptom:** every check in the test passes, then `onRoot().captureToImage()` fails with `androidx.compose.ui.test.ComposeTimeoutException at ScreensTest.kt:108`.
- **Cause:** _root cause unconfirmed — workaround below_. It happens under Robolectric, where there is no real screen.
- **Fix:** draw the view into a bitmap instead. See `shoot()` in `app/src/test/java/com/example/ScreensTest.kt`:
  ```kotlin
  val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
  view.draw(Canvas(bitmap))
  ```

---

## `org.junit.ComparisonFailure` on a price or a date

- **First seen:** 2027-01-01 | **Frequency:** ▲ | `(2e02121)`
- **Symptom:** a test expects `MAD 14.09` and the app writes `MAD 14,09`.
- **Cause:** `Formatters` follows the app's language, and the default is French (decimal comma).
- **Fix:** set the language in the test, and put it back at the end:
  ```kotlin
  Formatters.language = AppLanguage.EN
  try { /* checks */ } finally { Formatters.language = AppLanguage.DEFAULT }
  ```

---

## The break-in service is due again and again

- **First seen:** 2027-01-01 | **Frequency:** ▲ | `(2e02121)`
- **Symptom:** "Break-in Service" is overdue at 2,890 km although it was done at 310 km.
- **Cause:** its 300 km is a deadline, but it was treated as a repeating interval.
- **Fix:** update the app. It now ends once it is in the logbook, or past 3,000 km (`app/src/main/java/com/example/domain/BreakInService.kt`).

---

## Cost per km is absurdly high

- **First seen:** 2027-01-01 | **Frequency:** ▲ | `(2e02121)`
- **Symptom:** 12.38 MAD per km on a scooter with two fill-ups and a few services.
- **Cause:** all costs were divided by the km between the first and last fill-up (220 km).
- **Fix:** update the app. It divides by every km since the first mileage logged anywhere (`avgCostPerKm` in `ScooterUiState.kt`).
  In the first weeks the figure is still high: few km, same costs.

---

## The update card offers the old app

- **First seen:** 2027-01-01 | **Frequency:** ▲ | `(2e02121)`
- **Symptom:** Settings → App updates → Releases opens the v1 repo. Its APK installs as a second app, without your v2 data.
- **Cause:** the links in `AppUpdatesCard.kt` were still v1's.
- **Fix:** update v2 from the Play Store. If you installed v1 by accident, uninstall that one; v2's data is separate.
