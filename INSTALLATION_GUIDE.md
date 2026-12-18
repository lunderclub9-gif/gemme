# RIFT RUNNER V0.1 — Installation & Controls Guide

## App Details
- **App Name**: `RIFT RUNNER`
- **Package ID**: `com.lunder.riftrunner`
- **Orientation**: Landscape (`sensorLandscape`)
- **Mode**: Offline 2D pixel-art side-scrolling action shooter
- **Built APK Path**: `app/build/outputs/apk/debug/app-debug.apk` (26 MB)

## How to Play / Install
1. **Preview in AI Studio**: Open the Streaming Android Emulator right in the AI Studio UI to launch and play RIFT RUNNER immediately.
2. **Export APK**: Use the AI Studio settings/export menu to download the APK (or export the Android project as a ZIP / push to GitHub).
3. **Install on Android Phone/Tablet**:
   - Transfer the APK to your Android device.
   - Tap the APK file and enable **Install unknown apps** if prompted by Android.
   - Launch **RIFT RUNNER** from your home screen or app drawer.

## Controls
### Touchscreen (Android)
- **Left Virtual Joystick**: Drag left or right to run.
- **JUMP**: Tap to jump over Giant Scorpions and hazards (supports coyote time and jump buffering).
- **DUCK**: Hold to crouch and duck beneath swooping Mutant Bats.
- **FIRE**: Tap or hold to fire the plasma pistol (rapid-fire within cooldown).
- **Top-Right Buttons**: Mute/unmute retro audio & Pause game.

### Keyboard (Emulator / External Keyboard)
- `A` / `D` or `Left` / `Right`: Move
- `W` / `Up` / `Space`: Jump
- `S` / `Down`: Crouch
- `J` / `F` / `Enter`: Shoot
- `P`: Pause / Resume

## Unavailable Deliverables (Honest Note)
- **GDevelop Project (`RIFT_RUNNER_PROJECT.zip`)**: Not generated because GDevelop CLI (`gdevelop` / `gdcore`) is not installed in this cloud environment. The complete editable **native Android Kotlin/Compose project** is available directly in the workspace and via AI Studio ZIP export.
- **HTML5 Web Build (`RIFT_RUNNER_WEB.zip`)**: Not generated because neither GDevelop nor Cordova is installed in this cloud environment. Browser-based play is provided via the AI Studio Streaming Android Emulator.
- **AAB**: Not built (debug APK is built for direct installation; release AAB requires your own signing keystore).
