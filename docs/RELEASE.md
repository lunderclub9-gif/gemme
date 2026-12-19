# RIFT RUNNER Release Notes

## Build
- Branch: feature/rift-runner-campaign-v1
- Commit: bbc5bed89501c9b3dbe27d852337248fe9a65d84
- Build date: 2026-12-19
- Package ID: com.lunder.riftrunner
- Version code: 1
- Version name: 1.0

## APK
- Debug: app/build/outputs/apk/debug/app-debug.apk
  - Size: 27,334,677 bytes
  - SHA-256: 71d28300f698d66071f339ebe8e86e44fadbc66ff858cc64a0074490527b5d83
- Release (signed): app/build/outputs/apk/release/app-release.apk
  - Size: 19,560,683 bytes
  - SHA-256: 241a3599f4cfcbc8a401cfabe3fe64946019ce004dd82e71fd7c3a4f81db09d1

## Signing
- A new PKCS12 keystore was generated in the workspace: release.keystore
- Alias: rift-runner
- The keystore password is stored only in local files .keystore_pass and .key_pass.
- Back up release.keystore and its password. Loss means you cannot update the app.

## Tests
- Unit tests: 83 passed, 0 failed.

## Known limitations
- Many campaign systems are engine-level vertical slices. Full UI, authored content, cinematic rendering, and device performance testing are not complete.
- No Android emulator or device was available. Gameplay was not visually verified.
- The GitHub release was created without an attached APK asset because local file upload is not available through the integration tool.
