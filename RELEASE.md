# Release Guide — Tech Game Android

*Updated: 2026-08-22 — P4.1 (chest/lesson economy rebalance). Code is still
versionName "1.7" — the v1.8 RC has NOT been cut.*

## Identity

- App name: Aprende Computación
- Application ID: `com.enzog.aprendecomputacion`
- Version name: `1.7` (unchanged — v1.8 RC not cut yet)
- Version code: `6` until a final release candidate is cut
- Release format for Play Store: AAB

## P4 Validation Gate (2026-08-04) — NOT the final RC

Run with a physical device attached (Sony G3223, Android 8.0.0) and a **throwaway
validation keystore generated and deleted within the same session** (never committed,
never used as the real upload key):

| Step | Result |
|---|---|
| `testDebugUnitTest` | 170/170 passing, 0 failures, 0 errors |
| `lintDebug` | 0 errors |
| `assembleDebug` | OK |
| `connectedDebugAndroidTest` | 1/1 passing on Sony G3223 |
| `assembleRelease` | OK — verified with `apksigner verify` (v2 scheme valid) |
| `bundleRelease` | OK |

- `app-release.apk` SHA-256: `69bed7102b9f7d88382d760e73a3f53d9a5696d5cba36d255acbabe893644850`
- `app-release.aab` SHA-256: `46a99269722e26b90de710628daac895829fa9e677ae81e85ed539d3252ffeb2`

These artifacts are validation-only — do not distribute them. The real RC needs a real
upload key (see below) before it can be considered a release candidate.

## P4.1 Validation Gate (2026-08-22) — economy rebalance only, NOT the final RC

Chest price and lesson gold multiplier tuned down after manual playtest feedback (P4's
`CHEST_PRICE=500`/×0.50 gold made the Workshop/Contracts effectively unreachable without
finishing nearly all content). No device was attached this pass; no release artifacts
were regenerated (no signing/version change involved).

| Step | Result |
|---|---|
| `testDebugUnitTest` | 171/171 passing, 0 failures, 0 errors |
| `lintDebug` | 0 errors |
| `assembleDebug` | OK |
| `connectedDebugAndroidTest` | skipped — no device attached |

- Debug APK: `game-android/app/build/outputs/apk/debug/app-debug.apk`
  SHA-256: `d4e9111b64a4d690b47acc14b68c7782893190ec3183ccbc2c06e08cf6d9eba1`
- `versionCode`/`versionName` unchanged (`6`/`"1.7"`).

## P4.4 Pre-RC External Checklist — nothing here is done yet

Everything in this section is a **user decision or a user-supplied artifact** — none of
it can be completed by an assistant working in this repo. `versionCode`/`versionName`
stay at `6`/`"1.7"` and no RC gets cut until every box below is checked for real (not
just documented as "planned"). See `PROJECT_STATE.md` P4.3 section for why this is
blocked right now: the 6 audio files.

### User Inputs Needed

Use this as the handoff package for the next step. Do not paste passwords here or in any
chat/log; only provide files and non-secret metadata.

Required audio files:

| File | Provided? | Source / URL | Author | License | Attribution text required? |
|---|---|---|---|---|---|
| `music_loop.ogg` | [ ] |  |  |  |  |
| `sfx_click.ogg` | [ ] |  |  |  |  |
| `sfx_correct.ogg` | [ ] |  |  |  |  |
| `sfx_error.ogg` | [ ] |  |  |  |  |
| `sfx_chest.ogg` | [ ] |  |  |  |  |
| `sfx_levelup.ogg` | [ ] |  |  |  |  |

Publication details needed from the user:

- Privacy policy public URL:
- Privacy policy publication date:
- Support email or support URL:
- Store listing trademark/no-affiliation disclaimer approved: [ ]

Signing / Play Console details needed from the user, without secrets:

- Upload key created outside this repo: [ ]
- Upload key alias:
- Upload key SHA-256 certificate fingerprint:
- Keystore encrypted in two independent locations: [ ]
- Play Console access confirmed: [ ]
- Play App Signing activated or ready to activate: [ ]

### Audio / Legal (blocks `assembleRelease`/`bundleRelease` automatically — see P4.3)

- [ ] Provide the 6 real files in `game-android/app/src/main/assets/audio/`:
      `music_loop.ogg`, `sfx_click.ogg`, `sfx_correct.ogg`, `sfx_error.ogg`,
      `sfx_chest.ogg`, `sfx_levelup.ogg`.
- [ ] Fill in Source/License/Attribution for all 6 rows in `LEGAL.md`'s audio table
      (no more `(pending)`).
- [ ] Publish `PRIVACY-POLICY.md` at a public URL (any static host — GitHub Pages,
      a personal site, etc.).
- [ ] Fill in the real publish date and a real contact email/URL in
      `PRIVACY-POLICY.md` (currently 2 placeholders).

### Signing key (must happen outside this repo, never inside it)

- [ ] Create the definitive Play App Signing upload key outside the repo (e.g. with
      `keytool -genkeypair`, on your own machine, NOT in `game-android/`).
- [ ] Store the keystore file **encrypted**, in **two independent locations**
      (e.g. an encrypted password manager attachment + an encrypted external drive/
      cloud vault — not the same provider twice, and never this Git repo).
- [ ] Record, WITHOUT passwords, in a safe note (not committed):
      - key alias
      - SHA-256 certificate fingerprint (command below)
      - the logical location of each of the two encrypted copies (not the password)
      - a recovery procedure: who can access each location, and the steps to restore
        the keystore from either copy if the working machine is lost.

### Play Console

- [ ] Confirm access to a Play Console account under which
      `com.enzog.aprendecomputacion` will be registered/verified.
- [ ] Activate Play App Signing for the app once the upload key above is ready.

### Safe verification commands (no secrets printed, nothing generated)

Get the SHA-256 fingerprint of a keystore to record above (prompts for the store
password interactively — never pass it as a CLI argument, never paste it anywhere that
gets logged):

```powershell
& "C:\Users\EnzoG\TechGame\tools\jdk-21\bin\keytool.exe" -list -v -keystore "C:\path\to\your\upload-key.jks" -alias your-alias
```
(Read the `SHA256:` line from the output — the rest of the output, including any
password prompt, never needs to be recorded or shared.)

Confirm no keystore/APK/AAB is tracked in Git (should print nothing):

```powershell
cd C:\Users\EnzoG\TechGame
git ls-files | Select-String -Pattern "\.keystore$|\.jks$|\.apk$|\.aab$"
```

Confirm the release gate still blocks (should print `BUILD FAILED` with a message
about missing/pending audio, as long as the 6 `.ogg` files aren't provided yet):

```powershell
cd C:\Users\EnzoG\TechGame\game-android
$env:JAVA_HOME = 'C:\Users\EnzoG\TechGame\tools\jdk-21'
$env:ANDROID_HOME = 'C:\Users\EnzoG\TechGame\tools\android-sdk'
.\gradlew.bat validateReleaseAudioAssets --console=plain
```

## Required Environment

Set these variables before any release build:

```powershell
$env:JAVA_HOME='C:\Users\EnzoG\TechGame\tools\jdk-21'
$env:ANDROID_HOME='C:\Users\EnzoG\TechGame\tools\android-sdk'
$env:KEYSTORE_PATH='C:\path\to\upload-keystore.jks'
$env:STORE_PASSWORD='...'
$env:KEY_ALIAS='...'
$env:KEY_PASSWORD='...'
```

The upload keystore must stay outside the repository. Use Play App Signing for production.

P1 validation used a throwaway keystore outside the repository only to prove the pipeline. Do not publish with that validation keystore.

## Commands

From `game-android/`, with the Gradle Wrapper (pinned to 9.6.1 since P4.2.4 — works
`--offline` once Gradle has been downloaded/cached once). `JAVA_HOME` must be JDK 21
explicit — Java 17 makes Robolectric + SDK 36 fail before tests even run:

```powershell
.\gradlew.bat testDebugUnitTest --console=plain
.\gradlew.bat lintDebug --console=plain
.\gradlew.bat assembleDebug --console=plain
.\gradlew.bat assembleRelease --console=plain
.\gradlew.bat bundleRelease --console=plain
```

The portable Gradle install under `tools/gradle-9.6.1/bin/gradle.bat` also still works
identically (same version) if you prefer not to use the wrapper.

Run `connectedDebugAndroidTest` only when a physical device or emulator is connected.

## Manual Device Checklist

- Fresh install opens without crash.
- Existing save loads and preserves gold, XP, stars, stock, milestones, and assembled PC.
- First lesson grants expected gold/XP/star feedback.
- Chest with 299 gold fails without deduction.
- Chest with 300 gold succeeds and leaves 0.
- Chest with 780 gold succeeds and leaves 480.
- Open 5 low-level chests and confirm no EPIC/LEGENDARY.
- Complete an early module and confirm reward respects level gating.
- Incomplete PC boot shows missing components without crash.
- Valid PC boot grants first-build bonus only once.
- Stock detail dialog opens for owned items.
- Concept Matcher timeout closes the round without reward.
- Technical Diagnosis completes all cases and does not loop automatically.

## P2 Manual Device Checklist (v1.6 — text/font/audio are subjective, need a real device)

- Settings screen opens from the gear icon in the header.
- Each text scale (Small/Medium/Large) × each font (Sans/Serif/Mono) renders without
  clipped, overlapping, or off-button text on a small phone AND a large screen.
- Toggling haptics/music/SFX off actually silences them; volume sliders audibly change level.
- Music pauses when the app is backgrounded/locked and resumes only if still enabled.
- Music ducks/pauses when another app plays audio (phone call, other music app), and this
  app never changes the device's system volume.
- "Restablecer ajustes" resets text/font/audio/haptics but leaves gold/XP/stock untouched.
- "Acerca de / Legal" is reachable from inside Settings (moved off the header icon row).
- Milestones screen (trophy icon) shows correct progress for a fresh save AND an advanced
  save; completed milestones show at the bottom.
- Two consecutive Technical Diagnosis turns show no repeated case within the same turn.
- Resolving a case a second time (replay) shows no additional gold/XP.
- Rotating/recreating the activity mid-turn does not silently reset the active turn.
- ⚠️ **Blocked until real audio files are in `assets/audio/`** (see `LEGAL.md`): confirm
  actual sound plays for click/correct/error/chest/level-up and the music loop.

## P3 Manual Device Checklist (v1.7 — Workshop with Purpose)

- Start from a fresh save AND an advanced save; confirm contract lock/unlock is linear
  (each contract requires the previous one + its level, never skippable).
- Complete `abso_01_office` (or any early contract) and confirm the reward is exactly
  gold+XP as listed in the catalog, credited once.
- Deliver the same contract again — confirm no additional gold/XP, only a possible new
  record if the score improved.
- Rapid double-tap the "Entregar a Abso" button — confirm no duplicate payout.
- Assemble a build that boots but does NOT meet a contract's requirements — confirm the
  delivery result lists the specific pending requirements, and nothing is paid.
- Save, rename, replace, load, and delete all 5 build slots; confirm every destructive
  action (replace/load/delete) asks for confirmation first.
- Try to load a slot after removing/losing a piece it references (if reachable) — confirm
  it's rejected without touching the current workbench.
- Restart the app and confirm: active contract, completed contracts, all 5 slots, and the
  personal record all survive.
- Verify the record score shown with a lower, equal, and higher score than the current
  best — only strictly higher should ever change it.
- Review the Workshop (all 3 sub-views: Armar/Encargos/Mis Builds) at all 3 text sizes ×
  3 fonts — no clipped/overlapping text or buttons.

## P4 Manual Device Checklist (Economy, Workshop Integrity, RC v1.8 gate) — NOT DONE YET

- Complete an advanced lesson, back out to the route, and confirm it returns to the exact
  same scroll position (not the top, not auto-advanced to the next level).
- Rotate/recreate the Activity while mid-scroll on the route and confirm the position survives.
- Deliver a workshop contract while holding a duplicate of one installed piece — confirm
  exactly 1 unit of each installed piece is removed and the duplicate + unused stock survive.
- Confirm the pre-delivery dialog lists the exact pieces about to be removed, and canceling
  it changes nothing.
- Deliver a contract a second time (repeat): confirm it requires reselecting the contract
  and re-arming the full build, pays 70% (floor) of the original reward, and closes the
  order again afterward.
- Confirm a rejected delivery (unmet requirements) never changes gold/inventory/build/active order.
- Sell one duplicate and confirm the exact gold amount is credited and 1 copy remains;
  sell all duplicates and confirm exactly 1 copy remains, never 0.
- Confirm the last copy of an item can never be sold (button/flow does not allow it).
- Confirm chest boundaries: 299 fails, 300 buys and leaves 0, 780 leaves 480.
- Confirm the lesson summary's combo/challenge note reads "Incluye combos y desafíos ya
  ajustados por balance." (not the old "before the reduction" phrasing).
- Confirm a player can open several chests during normal progression (not just at the
  very end of the content) and that Abso's Workshop contracts feel reachable without
  finishing 100% of lessons first.
- Confirm the lesson summary shows the net lesson reward (gold×65%/xp×85%) separately from
  any milestone/module reward, and that stars are never reduced.
- Save a build, then deliver a contract that consumes a piece from that saved build;
  confirm the slot shows "Faltan N componentes" and "Cargar" is disabled.
- Restart the app and confirm all of the above survives: route position is NOT expected to
  survive a cold restart by spec (only mid-session), but gold, inventory, contracts, and
  saved builds must.
- Review Stock (grouped by item with quantity badges) and Workshop (all 3 sub-views) at all
  3 text sizes × 3 fonts — no clipped/overlapping text or buttons.

## Play Store Checklist

- Signed AAB generated.
- Privacy policy published. **Draft text ready**: [`PRIVACY-POLICY.md`](PRIVACY-POLICY.md)
  (P4.3) — needs a real contact email/URL filled in and to be hosted at a public URL
  before submitting; both are user decisions outside this repo.
- Data Safety form: no data collected, assuming no analytics/ads/backend were added.
- App category and age rating completed.
- Screenshots captured from a real device.
- Support email and store listing copy prepared — contact placeholder lives in
  `PRIVACY-POLICY.md`, fill in before publishing.
- Trademark/no-affiliation disclaimer included in listing or policy — **already
  drafted**, see `LEGAL.md` "Trademarks and Brands" (same text is in
  `PRIVACY-POLICY.md`), reuse verbatim.
