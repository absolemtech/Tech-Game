# Project State — Tech Game / Aprende Computación

*Updated: 2026-08-22 — P4.3 (audio/legal/release-quality infrastructure) implemented;
NOT release-ready — blocked on the user providing 6 real `.ogg` files + their licenses.
P4.2 (stabilization) closed and tagged `p4.2-stabilized` — see "P4.2 Gate" below.*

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
- Automated tests: **208 unit tests passing** (0 failures, 0 errors, 11 suites — see
  "P4.2 Gate" below). No physical device attached since P4.1 —
  `connectedDebugAndroidTest` was skipped in P4.1/P4.2 (last known-good run: 1/1 on
  Sony G3223, see "P4 Gate" below).
- Build status: debug APK builds clean (lint 0 errors, `IconDipSize` resolved), verified
  both via the portable Gradle install and the real wrapper `--offline`. Release build
  NOT re-verified since P4 (no signing/version change requested in P4.1/P4.2) — see
  "P4 Gate" for the last release validation.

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
- **P4.2 (2026-08-22) — stabilization, 5 sub-phases, all IMPLEMENTED:**
  - **P4.2.1 — Git baseline audit**: fixed `LICENSE` placeholder, baseline doc count,
    pruned CCGS-template files from tracking (`docs/engine-reference`, `docs/examples`,
    empty registries, template `CLAUDE.md`s) — see
    `production/baseline-p4.1-audited.md` for the full before/after.
  - **P4.2.2 — Save protection**: `player_state_backup` SharedPreferences key,
    transactional `commit()`-based writes (never `apply()`), typed
    `PlayerStateLoadResult` (`Fresh`/`Loaded`/`RecoveredFromBackup`/`ResetAfterCorruption`)
    with automatic backup fallback on primary corruption, write-failure returns the
    previous state instead of a stale "success". `loadState()` kept for compatibility.
  - **P4.2.3 — Calendar-day streak fix**: `computeStreakState` compares `lastPlayDate`/
    `todayStr` as pure calendar days (Hinnant days-from-civil, no `Date`/`Calendar`/DST),
    fixing a real bug where boot-after-recovery blindly incremented streak instead of
    applying the gap/reset rule.
  - **P4.2.4 — Build/toolchain debt**: removed the Foojay resolver plugin (broke offline
    builds), added a real Gradle Wrapper pinned to 9.6.1, renamed the Gradle project to
    `AprendeComputacion`, removed dead version-catalog aliases (Firebase/Room/Retrofit/
    OkHttp/Camera/Location/Secrets), fixed the 6 real Compose deprecation warnings, and
    found + repaired the actual root cause of the `IconDipSize` lint warning: all 10
    launcher `.webp` files were corrupted by an accidental UTF-8/Latin-1 double-encoding
    pass (reversed deterministically, verified byte-exact against the RIFF/WebP spec).
  - **P4.2.5 — Documentation**: removed the AI Studio/Gemini boilerplate from
    `game-android/README.md` (was still the un-edited template — wrong build/signing
    instructions), fixed the stale ×0.50 economy reference in `RELEASE.md`'s manual
    checklist, marked the `generate_curriculum*.js`/`update_*.js` scripts as historical/
    non-authoritative (real curriculum lives hand-edited in `GameState.kt`), made the
    documentation hierarchy explicit in the root `README.md`.
  - Unaffected by any of the above: `PlayerState.schemaVersion` (still 4),
    `currentStreak`/`lastPlayDate` field names, R8, `allowBackup=false`, `applicationId`,
    `namespace`, `targetSdk`, economy constants, `MainDashboard`/`GameViewModel`/
    `GameStateManager` were NOT split.
  - P4.2 CLOSED and tagged `p4.2-stabilized` (commit `7851790`). Accepted by the user.
- **P4.3 (2026-08-22) — Audio/legal/release-quality infrastructure: IMPLEMENTED,
  but P4.3 is NOT release-ready and should not be reported as closed.** Everything code-
  and doc-side that does not require the user's actual audio files is done:
  - `validateReleaseAudioAssets` Gradle task (`app/build.gradle.kts`) wired into
    `assembleRelease`/`bundleRelease` — fails the build if any of the 6 required
    `.ogg` files is missing/empty, or if `LEGAL.md` still has `(pending)` for any of
    them. `assembleDebug` has zero dependency on this task (confirmed via
    `--dry-run`) — debug stays tolerant of missing audio assets, by design.
  - `SoundManager` audited (not re-coded, already correct): real decoding
    (MediaPlayer/SoundPool), music loop, independent music/SFX volume, pause/resume
    via Activity lifecycle, real `AudioFocusRequest` (API26+/legacy), silent
    (never crashes) when an asset is absent in debug.
  - `LEGAL.md`: audio table intact with all 6 rows still `(pending)` — this is
    CORRECT, it reflects reality (no `.ogg` files provided). Added provenance audit:
    launcher icon (original vector art from the initial AI Studio scaffold, see
    ADR-001), zero bundled fonts (the 3 `FontChoice` options are Android's built-in
    generic families), zero brand logos/images anywhere in the codebase (audited).
  - `PRIVACY-POLICY.md` (new, repo root): publishable draft with exactly 2
    placeholders (publish date, contact email/URL) — both are the user's decision,
    not invented.
  - **What's still missing (blocks release, not implementation):** the user has not
    provided the 6 real `.ogg` files or their license/source/author/attribution. No
    audio files were invented or committed. `validateReleaseAudioAssets` will
    correctly fail `assembleRelease`/`bundleRelease` until they land — this is the
    intended behavior, not a bug.

## P4.2 Gate — final consolidated validation (2026-08-22), before tag `p4.2-stabilized`

Ran with `JAVA_HOME`/`ANDROID_HOME` explicit (JDK 21 required — Java 17 makes
Robolectric + SDK 36 fail before tests run). No physical device attached this pass.

| Step | Result |
|---|---|
| `testDebugUnitTest` | **208/208 passing**, 0 failures, 0 errors (11 suites) |
| `lintDebug` | **0 errors**, `IconDipSize` fully resolved (0 mentions in report) |
| `assembleDebug` | OK |
| `./gradlew.bat ... --offline` (real wrapper, pinned 9.6.1) | OK, same results |

- Debug APK: `game-android/app/build/outputs/apk/debug/app-debug.apk`
  SHA-256: `a489894b5c3a45f0cbc23e6cddfa83ed73493f90df482bdca24c4c9927682f4e`
- Invariants re-confirmed unchanged: `versionCode=6`, `versionName="1.7"`,
  `applicationId=com.enzog.aprendecomputacion`, `namespace=com.example`, `targetSdk=36`,
  `PlayerState.schemaVersion=4`, R8 (`isMinifyEnabled=true` on release) untouched,
  `android:allowBackup="false"` untouched.
- Confirmed nothing forbidden is tracked: no keystores, no `.apk`/`.aab`, no `build/`,
  no `.gradle/`, no `local.properties`, no `tools/` (SDK/JDK) — checked via
  `git ls-files` + `git add -A --dry-run`.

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
