# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). This project does not follow
[Semantic Versioning](https://semver.org/spec/v2.0.0.html): the version is the Play Store build number (`5.0` = `versionCode 5`).

**How to read this:**
- Newest first. Dates are commit dates. The whole history is here; search it (`Ctrl+F`) for an error message, a file name or a feature.
- `(a3f291)` is a short SHA — `git show a3f291` to see the diff.
- Entries explain symptom + cause, not just "fixed."
- Last known-good commit: search for `✅`. The first hit from the top is the newest version or change that was checked and worked.

---

## [Unreleased]
_Changes since the last version. "Verified" = the unit tests passed; not yet tried on a phone._

### Added
- Permis A practice: 115 original questions in French and Arabic, each with its explanation and legal source. NARSA's bank needs a driving-school account. `(c9b4fd2)` ✅ verified (c9b4fd2)
- Mock exam in NARSA's format for A and A1 (46 questions, 38 to pass), a list of mistakes to review, links to Perminou and YouTube. `(c9b4fd2)` ✅ verified (c9b4fd2)
- Import of Scooter Companion v1 and Agility Companion save files, so the owner's real history can move to v2. Shows what the file holds and asks before replacing. `(2e02121)` ✅ verified (2e02121)
- Import card on an empty Garage, with the path to v1's export button. `(2e02121)` ✅ verified (2e02121)
- Service logbook: every job with date, km, parts, labour, garage, product. v2 only kept the last time a job was done. `(2e02121)` ✅ verified (2e02121)
- Documents (registration, licence, warranty…) with a reminder before they expire. `(2e02121)` ✅ verified (2e02121)
- Monthly target with a month-end projection; only fuel, parking, washing and charging are projected. `(2e02121)` ✅ verified (2e02121)
- Expense categories for fines, accessories and charging. `(2e02121)`
- Profile fields: VIN, engine number, color, dealer, warranty, price new, first registration, previous owners. `(2e02121)`

### Changed
- **Breaking:** save files are now version 2. This app still reads version 1, but app 5.0 cannot read a new file. `(2e02121)`
- New installs start in French, in Morocco, in MAD. A phone that never chose a language also switches to French. `(2e02121)` ✅ verified (2e02121)
- New fill-ups are partial unless "full tank" is switched on, as in v1: a 30 DH top-up saved as full gave a wrong L/100 km. `(5a5a25a)` ✅ verified (5a5a25a)
- "Mark done" opens the logbook form with the job ticked, so its cost and garage can be kept. `(2e02121)`
- Dates, months and numbers follow the app's language instead of the phone's. `(2e02121)` ✅ verified (2e02121)
- Architectural: database version 7, three new tables, additive migration tested against the real version 6 schema. `(2e02121)` ✅ verified (2e02121)
- Architectural: new `domain/` package; money totals now come from `SpendLedger` only. `(2e02121)`

### Fixed
- Renewing insurance erased the old contract and what it cost — caused by updating the row instead of adding one. `(2e02121)` ✅ verified (2e02121)
- An expired contract kept sending alerts after its renewal was entered — caused by checking each contract alone. `(2e02121)` ✅ verified (2e02121)
- The break-in service came due again every 300 km — caused by treating its deadline as a repeating interval. `(2e02121)` ✅ verified (2e02121)
- "This month" was too low in a month with an insurance payment — caused by adding only fuel and expenses. `(2e02121)` ✅ verified (2e02121)
- Cost per km could be absurdly high (12.38 MAD/km on test data) — caused by dividing by the km between fill-ups only. `(2e02121)` ✅ verified (2e02121)
- The Guide tab ignored an interval the owner had changed — caused by reading only the catalogue's interval. `(2e02121)`
- The update card opened the v1 app's releases — caused by a link to the v1 repo in `AppUpdatesCard.kt`. `(2e02121)`

- The stopping-distance calculator showed a "wet road" figure that is really for bends — caused by misreading card 18 of the ministry's guide. `(c9b4fd2)`

### Broken
- "Community packs" downloads always answer "not published yet": `community-data/` does not exist in the v1 repo (HTTP 404). Built-in Morocco guide unaffected. `(2dd1cb5)`

---

## 2026-12-30 — backup, reminders, translations

### Added
- JSON backup and restore, so data can move to another phone. `(54c19a9)`
- Daily notification for overdue maintenance and expiring insurance, without a new dependency. `(54c19a9)`
- First unit tests, for the backup and the reminders. `(54c19a9)`

### Changed
- French and Arabic cover the fuel, oil and transmission sheets, with correct plurals. `(2cf5a1f)`

---

## [v5.0] — 2026-12-29
_First code in this repo, exported from Google AI Studio. Never tagged._

### Added
- Offline Android app: fuel log, expenses, maintenance reminders, insurance countdown, English / French / Arabic. `(2dd1cb5)`
- 30 scooters with specs and a maintenance guide, including the Kymco Agility 50 from its manual and Moroccan passport. `(2dd1cb5)`
- Morocco guides: licence categories, points and fines, insurance rules, emergency numbers. `(2dd1cb5)`
- Fuel price of the day from DailyFuels for the chosen country. `(2dd1cb5)`

---

## 2026-12-29 — the first commit
- Project started: an empty repo with AI Studio's README. `(45f11e3)`

---

[Unreleased]: https://github.com/achma-learning/scooter-companion-v2/compare/54c19a9...HEAD
