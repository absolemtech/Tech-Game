# Project State — Tech Game / Aprende Computación

*Updated: 2026-08-22 — P4.1 (chest/lesson economy rebalance) implemented and validated*

## Current Baseline

- Executable project: `game-android/`
- Stack: Android native, Kotlin, Jetpack Compose, Gradle 9.6.1, JDK 21, Android SDK 36.1
- Version: `versionName = "1.7"`, `versionCode = 6` — **UNCHANGED in P4 by explicit user
  instruction**. The real v1.8 RC (versionCode 7) has NOT been cut yet.
- Application ID: `com.enzog.aprendecomputacion`
- Namespace: `com.example` (kept stable; no package move)
- Persistence: Moshi JSON in SharedPreferences (`PlayerState`) + a SEPARATE
  SharedPreferences file for `AppPreferences` (`tech_game_app_preferences`) — never mixed
- Schema: `PlayerState.schemaVersion = 4` — **unchanged in P4** (no new persisted fields;
  `WorkshopDeliveryOutcome`/`SellDuplicatesOutcome` are transient sealed results, not
  persisted state)
- Automated tests: **171 unit tests passing** (0 failures, 0 errors). No physical device
  attached during the P4.1 pass — `connectedDebugAndroidTest` was skipped (last known-good
  run: 1/1 on Sony G3223, see P4 Gate below, unaffected by this economy-only change).
- Build status: debug APK builds clean (lint 0 errors). Release build NOT re-verified in
  P4.1 (no signing/version change requested) — see "P4 Gate" for the last release validation.

## Current Product

Tech Game is an educational Android game about PC hardware/software. The current loop is:

learn lessons -> earn stars/gold/XP -> unlock milestones/module rewards/chests -> inspect
stock -> assemble a PC in the workshop -> deliver Abso's contracts -> beat your personal
record -> Settings/Milestones accessible anytime from the header.

Implemented systems:

- 5 learning modules with quiz lessons
- Star scoring and lesson summaries
- Abso mentor advice
- Milestones and module rewards, evaluated in real time from every minigame (P2) and now
  also from workshop contract delivery (P3)
- Dedicated Milestones/Achievements screen (P2)
- Level-gated chests
- Stock inspection
- PC workshop compatibility validation
- **Workshop with purpose (P3+P4):** 9 linear Abso contracts (level+prerequisite gated),
  personal best-score record, 5 fixed build save slots (save/rename/replace/load/delete,
  all with confirmation). **P4 rewrote delivery as a single transactional operation**
  (`GameStateManager.deliverWorkshopContract`, replaces `completeWorkshopContract`):
  every successful delivery — first time or repeat — consumes exactly 1 unit of each
  installed component (duplicates and unused stock survive), clears the current build,
  closes the active order, and revalidates level/lock/requirements/inventory from
  scratch. First delivery pays 100%, repeats pay 70% (floor) and require re-arming the
  full build. A rejected delivery never mutates state. Saved build slots now show
  "Faltan N componentes" and can't be loaded when incomplete.
- **P4 economy (rebalanced in P4.1):** `CHEST_PRICE` 50 → 500 → **300**. Lesson gold
  reward ×0.50 → **×0.65**, lesson XP reward stays ×0.85 — applied as the LAST step,
  after stars/daily bonus/combo/challenge, never touching fail consolation XP, milestone
  rewards, module rewards, or first-time contract rewards. Lesson summary shows the net
  lesson reward separately from external prizes (milestones/module); the combo/challenge
  note now reads "Incluye combos y desafíos ya ajustados por balance." (was misleadingly
  implying bonuses were pre-reduction). Duplicate selling: `sellPrice` by rarity
  (COMMON 50/RARE 100/EPIC 200/LEGENDARY 350, unchanged), always keeps ≥1 copy,
  sell-one/sell-all with a gold-amount confirmation dialog.
- Concept matcher
- Technical diagnosis minigame — 12 cases, 5-case turns, first-resolution-only payout (P2)
- Settings/Accessibility screen: text scale, font family, haptics, music/SFX toggles+volume (P2)
- Real audio pipeline (MediaPlayer/SoundPool/Vibrator) — code complete, real `.ogg` assets
  not yet provided (see `assets/audio/README.md`)

## Phase Status

- v1.5 Etapa D: closed by automated tests.
- P1 Play-ready: CLOSED — physical device walkthrough approved by the user (2026-07-30).
- P2 (v1.6): CLOSED — manual validation accepted by the user. Real audio assets still
  pending (carries forward as an open item).
- P3 (v1.7): CLOSED at code/test level; its device-pass items were folded into and
  superseded by the P4 fixes below (route return, real component consumption).
- **P4 (economy, workshop integrity, RC v1.8 gate): sections 1-5 IMPLEMENTED and
  VALIDATED (see "P4 Gate" below). Sections 6 (real RC signing) and 7 (Play Store) are
  NOT done — see "P4 Real Blockers".**
- **P4.1 (2026-08-22) — chest/lesson economy rebalance: IMPLEMENTED and VALIDATED**
  (unit tests + lint + assembleDebug green; no device attached to re-run
  `connectedDebugAndroidTest`). Triggered by manual playtest feedback: at
  `CHEST_PRICE=500`/gold×0.50 the pace required nearly finishing all content to open a
  handful of chests, starving the Workshop/Contracts of components. No new systems, no
  new content, no structural progression change — economy constants only.

## P4 Gate — validation run (2026-08-04), NOT the final RC

Ran with a physical device attached (Sony G3223, Android 8.0.0) and a throwaway
validation keystore (generated and deleted within this same session, never committed):

| Step | Result |
|---|---|
| `testDebugUnitTest` | **170/170 passing**, 0 failures, 0 errors |
| `lintDebug` | **0 errors** |
| `assembleDebug` | OK |
| `connectedDebugAndroidTest` (Sony G3223) | **1/1 passing** (see fix below) |
| `assembleRelease` | OK — signed with the throwaway validation keystore, verified with `apksigner verify` (v2 scheme valid) |
| `bundleRelease` | OK — same throwaway keystore |

- **Pre-existing debt fixed during this gate (not introduced by P4):**
  `ExampleInstrumentedTest.useAppContext` still asserted the legacy package name
  `"com.example"`; it was never updated when P1 changed `applicationId` to
  `com.enzog.aprendecomputacion`. Fixed in
  `app/src/androidTest/java/com/example/ExampleInstrumentedTest.kt`.
- Validation build artifacts (NOT release-signed, do not distribute):
  - `app-release.apk` SHA-256: `69bed7102b9f7d88382d760e73a3f53d9a5696d5cba36d255acbabe893644850`
  - `app-release.aab` SHA-256: `46a99269722e26b90de710628daac895829fa9e677ae81e85ed539d3252ffeb2`
- `versionCode`/`versionName` deliberately left at `6`/`"1.7"` — the RC cut (versionCode
  7, versionName "1.8") has NOT happened.

## P4.1 Gate — economy rebalance validation run (2026-08-22)

No physical device was attached this pass — `connectedDebugAndroidTest` was skipped
(explicitly allowed: "si hay dispositivo disponible"). No release build was re-generated
(P4.1 didn't touch signing or version).

| Step | Result |
|---|---|
| `testDebugUnitTest` | **171/171 passing**, 0 failures, 0 errors |
| `lintDebug` | **0 errors** |
| `assembleDebug` | OK |

- Debug APK: `game-android/app/build/outputs/apk/debug/app-debug.apk`
  SHA-256: `d4e9111b64a4d690b47acc14b68c7782893190ec3183ccbc2c06e08cf6d9eba1`
- `versionCode`/`versionName` unchanged (`6`/`"1.7"`) — no RC cut, no signing key created.

## P4 Real Blockers (nothing below is done — do not report as closed)

1. **Real upload/signing key** — no definitive Play App Signing key exists yet. Creating
   and backing it up is a user-controlled step outside the repo (see `RELEASE.md`).
2. **Six real `.ogg` audio files + licenses** — `assets/audio/` still only has the
   README; `LEGAL.md`'s license table is still all `*(pending)*`.
3. **Full manual P4 device checklist on the Sony** — not walked yet (route return
   position, delivery consuming exact duplicates, repeat-contract flow, sell one/all,
   chest boundaries, app restart persistence, 3 text sizes × 3 fonts). See `RELEASE.md`.
4. **Play Console** — account, App Signing enablement, internal testing track, privacy
   policy, Data Safety form, age rating, store listing: none of this has been touched.

## P4 Baseline Risks

- No real audio files yet (carried over from P2/P3) — music/SFX are silent placeholders
  by design (never crash). Must be added + licensed in `LEGAL.md` before public release.
- Contract requirement thresholds (budget/score/consumption caps) were hand-derived and
  verified by automated tests against the real catalog, but combined with P4's new
  component-consumption-on-delivery, a human has never actually played through
  "deliver → re-earn pieces → repeat a contract" end to end. The device checklist above
  is what closes that gap.
- `_isDeliveringContract` is still a synchronous guard (no real async work today).

## Do Not Change In P4 (carried over + new)

- `RewardRules.CHEST_PRICE = 300`, `RewardRules.chestTierWeights`,
  `RewardRules.LESSON_GOLD_MULTIPLIER = 0.65`, `RewardRules.LESSON_XP_MULTIPLIER = 0.85`,
  `RewardRules.sellPrice(tier)` — single sources of truth, never hardcode elsewhere.
- Hardware `unlockLevel` gating, `droppable` semantics
- Existing persisted field names (`PlayerState`, `AppPreferences`,
  `BuildSnapshot`/`SavedWorkshopBuild`) — `schemaVersion` stays 4
- Protected Triage IDs `t_1..t_3` / `t_4..t_12`
- Protected Workshop contract IDs `abso_01_office..abso_09_master`
- `GameStateManager.deliverWorkshopContract` is the ONLY way to pay/consume a workshop
  contract — never re-introduce a partial-credit path like the old `completeWorkshopContract`
