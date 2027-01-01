# TRAJECTORY
_Last synced: 2027-01-01 @ 5436892 · built from: my requests (chat) + GitHub issues (none in this repo; v1 repo #16)_

## 🎯 Destination (Final Desired Version)
Scooter Companion v2 is the only app I use and update. It has what was good in v1 and all my data, with what v2
makes easy: upgrades through the Play Store and free work in Google AI Studio. It opens in French and in Morocco,
and it also helps people study for the motorcycle licence (permis A).

**Arrived when:**
- [ ] My real v1 save file is imported and the totals match v1
- [ ] v1 is uninstalled and nothing is missed from it
- [ ] An update made in AI Studio or here reaches my phone through the Play Store
- [ ] The French app has no English left in it
- [ ] I pass the permis A theory test after practising in the app

## 🗺️ Route Overview — Milestones (Bird's-Eye View)
| Status | Milestone | Goal (reached when…) | Tasks |
|---|---|---|---|
| ✅ | **M1 — v2 exists** | the AI Studio app is in this repo and builds | `T001` |
| 📍 | **M2 — My data moves to v2** | my real save file is in v2, published on the Play Store | `T002–T007, T010–T011` |
| ⏭️ | **M3 — French and Morocco everywhere** | nothing is left in English in the French app | `T008, T012–T013` |
| ⏭️ | **M4 — The rest of what is good in v1** | I no longer open v1 for anything | `T009, T014–T019` |
| 📍 | **M5 — Permis A** | I can study for the motorcycle licence in the app | `T020, T022–T024` |

## 🧭 Current To-Do List (Turn-by-Turn)

### Now _(next turns — max 3)_
- [ ] **T010** `[M2]` — Import my real v1 save file — only sample files were tested so far · `(chat)`
  - [ ] In v1: Plus → Réglages et sauvegarde → Exporter
  - [ ] In v2: Garage → J'ai un fichier de sauvegarde
  - [ ] Compare the odometer, the number of services and the total spent with v1; keep the file
- [ ] **T011** `[M2]` — Pull this code into AI Studio and publish it — that is how the update reaches my phone · `(chat)`

### Next _(upcoming turns — max 7, in order)_
- [ ] **T012** `[M3]` — Translate maintenance jobs, guide details and snackbars — French is now the default and these are still English · `(chat, CONTEXT §7)`
- [ ] **T014** `[M4]` — Count never-done jobs from the first registration date — a used scooter is older than my purchase date · `(v1 #16)`
- [ ] **T015** `[M4]` — Statistics screen from v1 — see where the money goes over time · `(chat)`
- [ ] **T016** `[M4]` — Home-screen widget from v1 — target, insurance days and next service without opening the app · `(chat)`

### Later _(future legs — coarse until closer)_
- [ ] **T017** `[M4]` — v1's model data (47 scooters, v2 has 30) and the compare screen · start when: M3 is done · `(chat)`
- [ ] **T018** `[M4]` — Pre-ride checklist and last month's report from v1 · start when: M3 is done · `(chat)`
- [ ] **T019** `[M4]` — Choose or change the scooter photo — v2 only shows the one imported from v1 · start when: M3 is done · `(chat)`
- [ ] **T013** `[M3]` — Community packs: publish them in this repo or remove the button · start when: the question below is answered · `(CHANGELOG Broken)`
- [ ] **T022** `[M5]` — More permis A questions, above all road signs: about 100 more, written from the law · start when: I have a Claude subscription · `(chat)`
- [ ] **T024** `[M5]` — Get the Perminou question database into the app, if possible — the official bank has about 1,000 questions · start when: I have a Claude subscription and the roadblock below is cleared · `(chat)`
- [ ] **T023** `[M5]` — Permis A study guide: short lessons by topic, from the same sources as the questions · start when: T022 is under way · `(chat)`

## 🚧 Questions & Roadblocks
- **Perminou database (T024):** it is NARSA's and behind a login, so scraping it may break its terms and copyright, and could get the app removed from the Play Store. First step: ask NARSA for permission or an open-data copy. Without a yes, T022 is the route.
- **Permis A rules:** the decree used is the 2010 text. Has anything changed since for motorcycles? A driving school should confirm.
- **Permis A exam:** can a question have several right answers, and how long is allowed for each? NARSA's public page doesn't say.
- **Community packs:** does anyone need downloadable packs, or is the built-in Morocco guide enough?
- **License:** v1 is MIT; this repo has no `LICENSE`. Same license here?

## ✔️ Passed — Done (latest 10)
- [x] **T020** `[M5]` — Question bank and mock exam for permis A · `(c9b4fd2)`
- [x] **T009** `[M4]` — A top-up is no longer saved as a full tank, as in v1 · `(5a5a25a)`
- [x] **T008** `[M3]` — French and Morocco on a new install, dates in the app's language · `(2e02121)`
- [x] **T007** `[M2]` — Insurance renewals keep the old contract; no alerts for replaced ones · `(2e02121)`
- [x] **T006** `[M2]` — Paperwork fields in the profile (VIN, engine number, first registration…) · `(2e02121)`
- [x] **T005** `[M2]` — Documents with expiry reminders · `(2e02121)`
- [x] **T004** `[M2]` — Monthly target · `(2e02121)`
- [x] **T003** `[M2]` — Service logbook with costs · `(2e02121)`
- [x] **T002** `[M2]` — Read v1 and Agility Companion save files · `(2e02121)`
- [x] **T001** `[M1]` — First v2 from AI Studio, then backup and reminders · `(2dd1cb5, 2cf5a1f, 54c19a9)`

## ❌ Off-Route — Won't Do
- **T021** — New features in v1 — why not: v1 is paused, all work goes to v2 · `(chat)`

---

## Update Protocol (Verbatim)
> **For the AI Assistant:** when asked to "Update TRAJECTORY.md":
> 1. Re-run Phase 0: the existing file, this conversation, all GitHub issues, CHANGELOG, git log since the last sync, TODO comments.
> 2. New requests or issues → new items with the next free ID (`T` + number), linked to a milestone (`[M#]`). IDs never change and are never reused.
> 3. Finished items → tick them and move them to **Passed — Done** with the commit or PR. Keep only the latest 10 there; older ones are already in `CHANGELOG.md`.
> 4. Advance the `📍` pin in **Route Overview** when a milestone's checkpoint is met (`📍` → `✅`, next leg → `📍`).
> 5. Rejected items or closed-as-not-planned issues → move to **Off-Route — Won't Do** with the reason.
> 6. Re-order **Next** by value to me ÷ effort, and say in one line what moved or rerouted and why.
> 7. Rewrite the **Destination** only if my requests changed where we're going. Then say what changed.
> 8. Refresh the `_Last synced_` line.
