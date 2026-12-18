# RIFT RUNNER — Installation & Controls Guide

## App Details
- **App Name**: `RIFT RUNNER`
- **Package ID**: `com.lunder.riftrunner`
- **Orientation**: Landscape (`sensorLandscape`)
- **Mode**: Offline 2D pixel-art side-scrolling military sci-fi action shooter
- **Built APK Path**: `app/build/outputs/apk/debug/app-debug.apk`
- **Signing**: debug keystore (test build; not a store-ready release signature)

## Install on an Android Phone/Tablet
1. Download the APK from the latest pre-release `rift-runner-campaign-*` on GitHub Releases, or from the `RIFT-RUNNER-Campaign-Verification-APK` GitHub Actions artifact of the latest `verify-campaign` run.
2. Transfer the APK to the device if needed.
3. Tap the APK and allow **Install unknown apps** for the file manager/browser when Android asks.
4. Launch **RIFT RUNNER** from the home screen or app drawer.
5. No Google account, no network connection and no ads configuration are needed. The game runs fully offline.

## Main Menu
- **CONTINUE CAMPAIGN** — resumes the last safe checkpoint (disabled until a campaign has started).
- **NEW CAMPAIGN** — asks for confirmation before resetting campaign progress; achievements stay unlocked.
- **ENDLESS SURVIVAL** — separate arena mode with its own local best score/wave/time records. Never grants campaign XP or overwrites campaign saves.
- **SOLDIER PROFILE** — XP, level, upgrade points, service record, achievements, and VITALITY / WEAPON / TACTICS upgrades.
- **SETTINGS** — music volume, SFX volume, mute, haptics, graphics quality, control size, control transparency, screen shake, tutorial reset.
- Speaker button — quick mute toggle.

## Campaign Flow
Chapter select (for unlocked chapters) → briefing with radio transmissions → mission deployment → HUD with live objective → checkpoints saved automatically while advancing, on pause/background, and on chapter completion → aftermath report → decision (where present) → Soldier Profile rewards and next chapter.

Up to 12 chapters with distinct objectives: reach, escort, eliminate, survive, boss, and final boss/extinction. Endings depend on decisions, rescued companions and collected evidence.

## Controls
### Touchscreen
- **Left virtual joystick**: drag left/right to run.
- **JUMP**: jump (coyote time and jump buffering supported).
- **DUCK**: hold to crouch under flying enemies and bolts.
- **FIRE**: tap or hold to shoot.
- **Top-right buttons**: mute toggle and pause. Pause offers Resume, Restart Chapter, and Quit to Menu (Quit saves the current progress safely).
- HUD also shows health, objective progress, score, timer/kills/wave in Endless, boss health, convoy health, and radio subtitle lines.

### Keyboard (emulator / external keyboard)
- `A` / `D` or `Left` / `Right`: move
- `W` / `Up` / `Space`: jump
- `S` / `Down`: crouch
- `J` / `F` / `Enter`: shoot
- `P` or `Esc`: pause / back

## Save Data
- Stored locally as `campaign.sav`, `endless.sav`, `settings.sav` (plus `.bak` backups) in the app's private files directory.
- Saves use a versioned text format with a checksum and atomic write + backup. A corrupt main file recovers from its backup; fully unreadable data falls back to safe defaults without crashing and without deleting the other save files.

## Ads
- Ads are **disabled** in this build (`DisabledAdGate`). No ad SDK, App ID or ad unit ID is bundled. See `docs/GAME_MODES_STORY_SAVE_ADS.md` for the integration point and policy if ads are added later with real AdMob credentials. Retrying a failed chapter from its checkpoint is free.

## Unavailable / Not Done
- **Production-signed release APK/AAB**: not built because no release signing keystore is available. The provided APK is signed with the debug keystore.
- **Live AdMob integration**: not enabled because there is no AdMob account, App ID, or ad unit IDs; no fabricated IDs were used.
- **Physical-device testing** (HONOR X9d or any phone): not performed in this environment. Verification was done with Gradle unit tests, Robolectric Compose UI tests, and an APK build.
