# RIFT RUNNER V0.1 — Environment Audit & QA Test Report

## 1. Environment Audit (PROMPT 00)

Verified directly in the cloud build container:

| # | Capability | Verified Status | Details / Cost |
|---|---|---|---|
| 1 | Create and edit files | YES | Free (workspace file tools) |
| 2 | Run terminal commands | YES | Free (Linux container shell) |
| 3 | Install or use GDevelop CLI | NO | `gdevelop` / `gdcore` not installed (`GDEVELOP_NOT_FOUND`) |
| 4 | Create valid GDevelop `.json` project | NOT USED | Built natively for Android with Kotlin + Jetpack Compose because GDevelop CLI and Cordova are unavailable |
| 5 | Generate original images & audio | YES | Free (`generate_image` pixel-art assets + procedural Kotlin `AudioTrack` PCM synthesizer) |
| 6 | Run browser-based game previews | VIA STREAMING EMULATOR | Native Android preview via AI Studio Streaming Emulator (no standalone HTML5 web build) |
| 7 | Run GDevelop gameplay tests | NO | GDevelop CLI unavailable; replaced with real JUnit + Robolectric JVM automated tests |
| 8 | Android SDK, Java, and Gradle | YES | OpenJDK `21.0.13.1`, `ANDROID_SDK_ROOT=/opt/android/sdk`, Gradle `9.3.1` + `./gradlew` |
| 9 | Build APK files | YES | Free (`compile_applet` / Gradle debug APK verified) |
| 10 | Provide downloadable artifacts | VIA AI STUDIO EXPORT | APK / ZIP export available through AI Studio UI; no external fake links generated |

### Free Development & Packaging Strategy Selected
Native offline **Kotlin + Jetpack Compose + custom 60 FPS Canvas pixel-art game engine** compiled directly to an installable Android APK (`com.lunder.riftrunner`) with zero paid subscriptions, zero external runtime APIs, zero ads, and offline synthesized audio.

---

## 2. Automated Test Execution (PROMPT 02)

Command executed: `./gradlew :app:testDebugUnitTest`
Result: **15 tests completed, 15 passed, 0 failed, 0 skipped.**

Suites:
- `com.example.RiftRunnerEngineTest` — 11/11 passed (0.018s)
- `com.example.RiftRunnerRobolectricTest` — 2/2 passed (9.253s)
- `com.example.ExampleRobolectricTest` — 1/1 passed (0.032s)
- `com.example.ExampleUnitTest` — 1/1 passed (0.000s)

---

## 3. Feature Verification Checklist (20 Items)

| # | Check | Status | Verification Method |
|---|---|---|---|
| 1 | Project opens | PASS | `compile_applet` + `RiftRunnerRobolectricTest` launches `MainActivity` |
| 2 | Main menu works | PASS | `play_button` verified displayed in `RiftRunnerRobolectricTest` |
| 3 | Start game works | PASS | `startNewGame()` unit test + UI click transitions to `DESERT_LEVEL` |
| 4 | Player movement works | PASS | `playerHorizontalMovementAndFacingWork` |
| 5 | Jump works | PASS | `playerJumpAndGravityLandingWork` (including gravity & ground landing) |
| 6 | Crouch works | PASS | `playerCrouchReducesHeightAndLocksFeetToGround` |
| 7 | Shooting works | PASS | `pistolRespectsCooldownAndSpawnsProjectiles` |
| 8 | Bullets collide correctly | PASS | `bulletsHitScorpionDealDamageKillAndAwardScore` & bat test |
| 9 | Scorpion AI works | PASS | Patrol, lunge range logic, collision, damage, death verified in `RiftRunnerEngineTest` |
| 10 | Bat AI works | PASS | `mutantBatAiFliesAndCanBeShotDown` |
| 11 | Enemy damage works | PASS | Hit flash, knockback, and HP reduction verified |
| 12 | Enemy death works | PASS | Enemy removed, kill count incremented, score awarded |
| 13 | Player damage works | PASS | `playerDamageHealthInvulnerabilityAndGameOverWork` |
| 14 | Health system works | PASS | HP deduction, 1.0s invulnerability frames, medkit healing verified |
| 15 | Game over works | PASS | Lethal hit transitions to `GAME_OVER` after death delay |
| 16 | Restart works | PASS | `pauseFreezesSimulationAndRestartResetsState` resets HP, score, kills, position |
| 17 | Victory works | PASS | `reachingRiftPortalTriggersVictoryAndHpBonus` |
| 18 | Pause works | PASS | Freeze verified in unit test + Pause overlay UI verified in Robolectric |
| 19 | Score works | PASS | Enemy kills, Rift Shard pickups, HP victory bonus, high score tracking |
| 20 | Mobile touch controls implemented | PASS | `joystick_control`, `jump_button`, `crouch_button`, `shoot_button` verified mounted and displayed |

### Real Device Checks — Honest Status
| Check | Status | Reason |
|---|---|---|
| Live physical Android device / ADB launch test | NOT TESTED | No Android Emulator or ADB device attached in this server-side build container |
| 60 FPS frame timing on physical phone hardware | NOT TESTED | Requires real device profiling; engine uses zero-allocation `FilterQuality.None` sprite blits |
| Audio playback loudness on device speakers | NOT TESTED | Headless JVM skips hardware `AudioTrack` output |

---

## 4. Bugs Found & Fixed During QA

1. **Bullet list iteration mutation (`GameEngine.kt`)** — Replaced `iterator()` + `bullets.indexOf(b)` with `listIterator()` + `it.set(...)` for safe O(1) bullet updates.
2. **Low bat altitude vs. crouch dodging (`GameEngine.kt`)** — Raised low-flying `MUTANT_BAT` base height from `GROUND_Y - 82f` to `GROUND_Y - 114f` so crouching cleanly ducks under swooping bats.
3. **HUD horizontal width on compact viewports (`Screens.kt`)** — Reduced HP bar (`156dp -> 112dp`) and Rift distance bar (`160dp -> 118dp`) so HUD elements never crowd or clip on compact landscape screens.
4. **Robolectric test configuration (`RiftRunnerRobolectricTest.kt`)** — Configured realistic landscape qualifiers (`w800dp-h360dp-land`) and deterministic manual `mainClock` advancement to test the continuous 60 FPS `withFrameNanos` game loop cleanly.

---

## 5. Build Verification (PROMPT 04)

- **Artifact**: `app/build/outputs/apk/debug/app-debug.apk`
- **File size**: `26 MB`
- **Package ID (`aapt2`)**: `com.lunder.riftrunner`
- **Application Label (`aapt2`)**: `RIFT RUNNER`
- **Orientation (`aapt2`)**: `screenOrientation=6` (`sensorLandscape`)
- **Min SDK / Target SDK**: API 24 / API 37
- **Notes**: Merged manifest includes `INTERNET` and `ACCESS_NETWORK_STATE` transitively from template libraries (unused at runtime). RIFT RUNNER performs zero network requests and runs completely offline.
- **Unproduced artifacts**: `RIFT_RUNNER_WEB.zip` (no GDevelop/HTML5 build tool in container) and GDevelop `.json` project (GDevelop CLI unavailable).
