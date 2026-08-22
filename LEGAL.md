# Legal and Compliance Notes — Tech Game

*Updated: 2026-08-04 — reviewed during P4 gate; STILL BLOCKING, nothing changed here*

## Audio (P2) — BLOCKS RELEASE until filled in

Re-checked during the 2026-08-04 P4 documentation pass: `assets/audio/` still contains
only the README, no `.ogg` files were provided, and the table below is still entirely
`*(pending)*`. This blocks the real v1.8 RC regardless of code/test status.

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

- Public privacy policy, even if it states that no personal data is collected.
- Data Safety form aligned with the shipped APK/AAB.
- Support contact.
- Age rating questionnaire.
- Store listing disclaimer for brands and educational use.

## Trademarks and Brands

The app uses hardware/software names such as Intel, AMD, NVIDIA, Ryzen, Core, Radeon, GeForce, RTX, DLSS, FSR, Windows, and Linux for descriptive educational content.

Required disclaimer:

Tech Game / Aprende Computación is an independent educational project. Product names, trademarks, and brand names are used only for identification and educational explanation. The app is not affiliated with, endorsed by, sponsored by, or approved by the respective trademark holders.

Do not use official logos, product images, marketing screenshots, or brand trade dress without permission.

## Assets and Content

- Launcher and UI assets should have recorded origin.
- Any generated art must be marked as generated/internal asset.
- Third-party fonts, sounds, music, icons, or images require license/attribution review before release.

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
