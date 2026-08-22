# Legal and Compliance Notes — Tech Game

*Updated: 2026-08-22 — P4.3 (audio/legal/release quality gate). Audio itself still
BLOCKING (user has not provided the 6 `.ogg` files or their licenses); release build
now FAILS HARD automatically if this stays true (`validateReleaseAudioAssets` Gradle
task) instead of relying on someone remembering to check this file. Debug builds are
unaffected — assets stay optional there by design.*

## Audio (P2/P4.3) — BLOCKS RELEASE until filled in

Re-checked 2026-08-22: `assets/audio/` still contains only the README, no `.ogg` files
were provided, and the table below is still entirely `*(pending)*`. This blocks the real
v1.8 RC regardless of code/test status — **and is now enforced automatically**:
`assembleRelease`/`bundleRelease` depend on `validateReleaseAudioAssets`, which fails the
build if any of the 6 files is missing/empty, or if this table still says `(pending)` for
any of them. Debug builds do not depend on this task — missing assets stay silent there,
by design (see `SoundManager.kt`).

P2 added a real audio pipeline (`ui/sound/SoundManager.kt`) but shipped WITHOUT real audio
files — `assets/audio/` only has a README describing what's expected. Missing files play
silently (by design, never crash), but the app must not ship to the Play Store with:

- No license recorded for `music_loop.ogg` (must be original or explicitly licensed for
  commercial distribution — 90-120s instrumental, no vocals).
- No license recorded for each `sfx_*.ogg` (click, correct, error, chest, level-up).

**Before public release:** fill in the table below for every file actually placed in
`assets/audio/`.

| File | Source | License | Attribution required? |
|---|---|---|---|
| `music_loop.ogg` | *(pending)* | *(pending)* | *(pending)* |
| `sfx_click.ogg` | *(pending)* | *(pending)* | *(pending)* |
| `sfx_correct.ogg` | *(pending)* | *(pending)* | *(pending)* |
| `sfx_error.ogg` | *(pending)* | *(pending)* | *(pending)* |
| `sfx_chest.ogg` | *(pending)* | *(pending)* | *(pending)* |
| `sfx_levelup.ogg` | *(pending)* | *(pending)* | *(pending)* |

**Pipeline readiness (verified 2026-08-22, P4.3):** `SoundManager` already supports
everything needed the moment real files land — no code changes required, only dropping
the `.ogg` files in and filling this table:
- Decoding real audio via `MediaPlayer` (music) / `SoundPool` (SFX) — not stubs.
- Music loop (`MediaPlayer.isLooping = true`).
- Independent music/SFX volume from `AppPreferences` (0–100%, applied on every play).
- Pause/resume: `onAppBackground`/`onAppForeground` (Activity lifecycle) pause and
  resume music; SFX are one-shot, nothing to pause.
- Real Android `AudioFocusRequest` (API 26+) / legacy focus listener (below): pauses on
  `AUDIOFOCUS_LOSS`, ducks on `..._CAN_DUCK`, resumes on `AUDIOFOCUS_GAIN` — never
  touches the device's global volume.
- Missing asset in debug: `IOException` caught, logged, silent — never crashes. This is
  intentional and stays true in debug even after real files are added (protects against
  a future missing/renamed file), but release is blocked by the gate above regardless.

## Vibration (P2)

Added `android.permission.VIBRATE`. Normal (non-dangerous) permission — no runtime prompt,
no Data Safety form impact (it doesn't collect or transmit anything).

This file is not legal advice. It records the current product assumptions and the minimum publication checklist.

## Privacy

Current app behavior:

- No account system.
- No backend.
- No analytics.
- No ads.
- No in-app purchases.
- No declared network permission.
- Progress is saved locally on the device.

Default Play Store Data Safety position: no data collected. Recheck this if any SDK, ads, analytics, cloud sync, AI service, crash reporting, or billing is added.

## Required Before Public Release

- Public privacy policy, even if it states that no personal data is collected. **Draft
  text ready**: [`PRIVACY-POLICY.md`](PRIVACY-POLICY.md) — publish it at a public URL
  (GitHub Pages, a simple static page, etc.) before Play Console asks for the link; the
  URL itself is a user decision outside this repo.
- Data Safety form aligned with the shipped APK/AAB — stays "no data collected" as long
  as the AAB matches the "Privacy" section above (no network permission, no SDKs added).
- Support contact — **draft text ready** in `PRIVACY-POLICY.md` (Contact section); needs
  a real email/URL filled in by the user before publishing.
- Age rating questionnaire — filled directly in Play Console at submission time, not
  something to pre-draft here (Play's questionnaire is dynamic).
- Store listing disclaimer for brands and educational use — **already drafted**, see
  "Trademarks and Brands" below; reuse verbatim in the store listing description.

## Trademarks and Brands

The app uses hardware/software names such as Intel, AMD, NVIDIA, Ryzen, Core, Radeon, GeForce, RTX, DLSS, FSR, Windows, and Linux for descriptive educational content.

Required disclaimer:

Tech Game / Aprende Computación is an independent educational project. Product names, trademarks, and brand names are used only for identification and educational explanation. The app is not affiliated with, endorsed by, sponsored by, or approved by the respective trademark holders.

Do not use official logos, product images, marketing screenshots, or brand trade dress without permission.

**Verified 2026-08-22 (P4.3) — no logo/affiliation risk found:** audited the full app
(`app/src/main/res/`, all Compose UI code) for bitmap/image assets. Result: **zero**
`.png`/`.jpg`/`.svg` files and zero `Image()`/`painterResource()` calls anywhere in the
codebase besides the launcher icon set (original vector art, see below). All hardware
brand references in lesson content and UI are plain text (`Text()` composables) — never
an official logo, product photo, or trade dress. Nothing to fix; documenting the audit
so this doesn't need re-checking blind next time.

## Assets and Content — provenance (audited 2026-08-22, P4.3)

- **Launcher icon** (`app/src/main/res/drawable/ic_launcher_{background,foreground}.xml`,
  `mipmap-*/ic_launcher*.webp`): original vector artwork for this project (electric-blue
  brand ring + wolf silhouette, matches the "Abso" mentor character) — part of the
  initial Google AI Studio-generated scaffold (see `docs/architecture/ADR-001`), not a
  third-party or stock asset. The raster `mipmap-*/ic_launcher*.webp` fallbacks were
  repaired in P4.2.4 (they were corrupted, not re-created — same original art, byte-exact
  dimensions per density: 48/72/96/144/192px).
- **Fonts**: NONE bundled. `FontFamily.SansSerif`/`.Serif`/`.Monospace` (the 3
  `AppPreferences.FontChoice` options) are Android's built-in generic system font
  families — resolved by the OS at runtime (typically Roboto/Noto Serif/Droid Sans
  Mono depending on device), never a `.ttf`/`.otf` file shipped in the APK. Zero
  third-party font licensing exposure.
- **Educational text/curriculum** (`GameState.kt` → `GameCurriculum`): written for this
  project. References real hardware/software brand NAMES for educational accuracy
  (covered by the disclaimer above) — never brand imagery.
- **Mentor character "Abso"** (wolf mascot, referenced in copy and the launcher icon):
  original character concept for this project.
- **Generated-by-AI content**: the original Android/Compose scaffold (including the
  launcher icon vectors) was generated via Google AI Studio per `docs/architecture/
  ADR-001-native-kotlin-compose-stack.md` — documented there as the authoritative record
  of that origin; not re-duplicated here beyond this pointer.

## Future Compliance Triggers

Reopen this file before adding:

- Ads or monetization
- In-app purchases
- User accounts
- Cloud saves
- Analytics/crash reporting
- AI/network services
- Camera/location/storage permissions
- User-generated content
