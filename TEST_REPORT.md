# RIFT RUNNER — Build & Test Report (Campaign v1 + Cinematic Intro)

All results below were produced by running the commands in this environment on branch `feature/rift-runner-campaign-v1`. No results are estimated or copied from earlier runs.

## 1. Build environment
- JDK 21 (Eclipse Adoptium) at `/tmp/tools/jdk21`
- Android SDK platform 36, build-tools 36.0.0 at `/tmp/tools/sdk`
- Gradle wrapper from the repository (`./gradlew`)

## 2. Unit + Robolectric test run
Command: `./gradlew :app:testDebugUnitTest --no-daemon --rerun-tasks`
Result: **BUILD SUCCESSFUL — 74 tests, 74 passed, 0 failed, 0 skipped.**

| Suite | Tests | Result |
|---|---|---|
| `RiftCampaignTest` | 9 | PASS — 12 chapters, distinct objectives/palettes/enemy mixes, decisions, ending resolution, evidence totals |
| `CampaignEngineTest` | 8 | PASS — checkpoints and restore, REACH, ELIMINATE quota/reinforcements, SURVIVE timer, ESCORT fail/complete, BOSS spawn/enrage/kill, enemy archetypes (armor, speed, projectiles) |
| `EndlessModeTest` | 5 | PASS — wave start, escalating difficulty/variety, boss every 5 waves, timer/kills/wave tracked, endless does not grant campaign XP |
| `RiftRunnerEngineTest` | 11 | PASS — legacy engine regression: movement, jump, crouch, shooting cooldown, enemy AI, damage, game over, pause/restart, victory at 4220, checkpoints |
| `GameEngineProgressionTest` | 3 | PASS — upgrade bonuses applied by the engine |
| `SoldierProgressTest` | 6 | PASS — XP/level/points, upgrade costs, max rank, invalid upgrade rejection, sanitize |
| `SaveSystemTest` | 6 | PASS — codec roundtrip and checksum tamper rejection, full campaign save roundtrip, endless/settings isolation, backup recovery, corrupt-to-defaults, clamp of invalid fields |
| `AchievementsAndAdsTest` | 3 | PASS — achievement unlock/sync/idempotence, ad frequency policy, ads disabled by default |
| `CinematicTest` | 5 | PASS — 60–90 s timeline and six scenes, plates/taglines, readable non-overlapping subtitles with required dialogue, synthesized score covers full film and is audible, mute/volume gain rules |
| `CinematicFlowRobolectricTest` | 5 | PASS — first launch opens film and skip opens first briefing once + persists `introSeen`, full playthrough opens briefing, pause/app interruption freezes film, back press resumes when paused else skips, replay from menu returns to menu and mute persists |
| `CinematicScreenRobolectricTest` | 3 | PASS — subtitles/skip visible during signal scene, pause/skip callbacks and plates at their times, title logo/taglines and paused overlay with resume |
| `CinematicLaunchRobolectricTest` | 1 | PASS — first-launch Compose UI shows film controls, pause works, skip reaches briefing |
| `GameFlowRobolectricTest` | 3 | PASS — chapter 1 victory → XP/points/evidence saved, WEAPON upgrade changes real bullet damage in chapter 2, checkpoint persisted and restored in a new ViewModel instance, chapter 2 escort victory + decision saved, endless run records local highscores without touching campaign save, New Campaign confirmation/reset (skips the intro at start) |
| `RiftRunnerRobolectricTest` | 4 | PASS — Compose UI: app metadata/package, menu/navigation, New Campaign (after skipping first-launch film) → briefing → tutorial → HUD/controls → pause → main menu, Endless starts independently and returns to menu |
| `ExampleUnitTest`, `ExampleRobolectricTest` | 2 | PASS — existing template tests |

Test isolation note: Robolectric can reuse the first test's `Application`/`filesDir` across tests in one JVM. `TestRules.kt` (`ClearAppDataRule`) clears local saves/prefs in the current app dir and in earlier Robolectric temp dirs before each test launches the activity, so every test starts like a fresh install.

## 3. APK build
Command: `./gradlew :app:assembleDebug --no-daemon --workers=1`
Result: **BUILD SUCCESSFUL** — debug APK produced and verified (see section 6).

## 4. What the automated tests do and do not cover
Covered by automated tests:
- Engine simulation for all five objective types + boss, checkpoints, enemy types, endless waves.
- Local save roundtrip, checksum tamper rejection, backup recovery, corrupt fallback, isolation between modes.
- Progression math and real engine effect of upgrades.
- ViewModel navigation, rewards, decisions, New Campaign reset confirmation, checkpoint persistence/restore across ViewModel recreation.
- Cinematic timeline/subtitles/plates/taglines data, synthesized soundtrack levels, mute/volume gain math, audio mute setting persistence.
- Cinematic flow: first-launch playback, skip → first briefing, watched state persisted, Continue never replaying, replay from menu, pause/resume, back press, app pause/resume.
- Compose semantics and clicks for the film (skip, pause, resume, mute, subtitles, plates, logo, taglines) and the existing menu/briefing/tutorial/HUD/pause/endless flows.
- Debug APK assembly and package identity via `aapt2`, signature via `apksigner`.

Not covered / not done:
- No physical Android device or emulator was available: frame rate, real touch input, haptics, speaker audio and lifecycle on the HONOR X9d or any phone were **not** tested.
- The cinematic's rendered frames and audio waveform were **not viewed or heard** on a device; only its data, logic, Compose UI structure under Robolectric and APK packaging were checked. Verify smoothness and sound on device.
- No human playtest of chapter difficulty/balance; difficulty was only checked logically in engine tests.
- Ads were not tested because no ad SDK/account is configured (ads are disabled by design).
- Release signing (AAB/APK signed with a release key) was not done; only the debug-signed APK exists.

## 5. Fixes made while bringing this branch to green
- Fixed chapter checkpoint restore leaving the route empty: restored checkpoints now seed local encounters ahead of the player (`seedCheckpointEncounters`).
- Fixed ViewModel not publishing updated campaign state to UI after a checkpoint or evidence pickup (`persistCheckpoint`, `drainEvidence`).
- Fixed Soldier Profile and Briefing layouts on short landscape viewports by making the stats/text areas scroll while keeping action buttons pinned on screen.
- Corrected test expectations (points/vitality math, lingering bullet killing the test spitter, briefing click count) without weakening implementation behavior.
- Cinematic: first-launch flow state is refreshed from memory before opening the briefing (`finishCinematic`), cinematic subtitle panel merges semantics for accessibility/tests, and the subtitle pause assertion was moved into the actual pause window (56.2 s).

## 6. APK verification
- Path: `app/build/outputs/apk/debug/app-debug.apk`
- Size: 27,170,979 bytes (~25.9 MiB)
- SHA-256: `725332dc2404b98ae81c83d50b923b69ea01e0982aaf81990be697a20165a6bc`
- Package (`aapt2 dump badging`): `com.lunder.riftrunner`, versionCode 1, versionName 1.0
- Application label: `RIFT RUNNER`
- Launchable activity: `com.example.MainActivity` (kept for continuity with the existing project and the connected PR/branch; package ID is `com.lunder.riftrunner`)
- Target SDK: 36 (compile SDK 36)
- Native code: arm64-v8a, armeabi-v7a, x86, x86_64
- Signature: signed with the local debug keystore (test build; not release-signed); signer DN `CN=Android Debug, O=Android, C=US`
- Permissions in final manifest: only `com.lunder.riftrunner.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`. The app has no network permission.
- The APK contains no video or audio media files; the cinematic is rendered and synthesized on device (see `docs/CINEMATIC_INTRO.md`).
