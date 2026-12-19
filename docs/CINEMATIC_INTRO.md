# RIFT RUNNER — Cinematic Introduction Film

The opening cinematic is an **in-engine animated film** (not a text panel and not a video file).
It runs at a logical 480×270 resolution, cover-scaled to the screen with nearest-neighbour
filtering, and renders on device every frame with Jetpack Compose `Canvas`. The soundtrack is
synthesized on device in Kotlin and streamed through a single `AudioTrack`. No video library,
no large media assets and no network access are used.

## 1. Timeline (73 seconds total)

| # | Scene | Time | Content |
|---|---|---|---|
| 1 | The Darkness | 0 – 5 s | Black screen, drifting dust, faint emergency alarm glow. Plates: `YEAR 2049` (0.9–2.6 s), `KESTREL CITY — SECTOR 09` (2.8–4.7 s). Wind, radio static and alarm in the score. |
| 2 | The Fall of Kestrel | 5 – 20 s | Ruined skyline, burning towers, smoke columns, abandoned vehicles, evacuation lights, a distant dimensional Rift; slow camera pan/zoom, drifting embers and rain. Narration subtitles explain the Rift Breach and the quarantine zone. |
| 3 | The Nightmare | 20 – 30 s | Retreating soldiers, collapsing perimeter barriers, searchlights, smoke silhouette of a large creature, emergency band transmissions and `SIGNAL LOST.` |
| 4 | Elias Voss | 30 – 45 s | Gear close-up on the Rift Unit rifle, 36×40 pixel portrait of Elias (same palette as the in-game sprite), hero shot using the real in-game `PixelSprites.playerIdle` silhouette, rain and lightning. Plates: `ELIAS VOSS` / `CALLSIGN: WRAITH` (30.9–34.4 s). |
| 5 | The Last Signal | 45 – 66 s | Radio console close-up, waveform matching the distress signal, Elias portrait reacting, dialogue subtitles (RADIO / ELIAS VOSS), battlefield glimpse inserts. |
| 6 | The Title | 66 – 73 s | RIFT RUNNER logo with cyan/red glow, taglines `ONE SIGNAL.` / `ONE MISSION.` / `NO WAY BACK.`, fade out into the chapter 1 briefing. |

Subtitles are Compose overlays anchored in the letterbox area with a speaker tag; they are
driven by the same cue list that drives the score and the art.

## 2. Visual assets and code

| File | Role |
|---|---|
| `app/src/main/java/com/example/game/CinematicScript.kt` | Pure timeline data: scene boundaries, 13 subtitle cues, 4 plates, 3 taglines; helpers `sceneAt`, `cueAt`, `isFinished`. |
| `app/src/main/java/com/example/game/ui/CinematicArt.kt` | Procedural pixel-art renderer: `drawCinematicFrame(time, sprites)` draws all six scenes (city, fires, smoke, rain, dropship, searchlight, soldiers, brute silhouette, gear close-up, Elias portrait, hero, console, logo), plus letterbox bars, grain, scanlines, cut fades and vignette. Camera moves are time-based pans/zooms. |
| `app/src/main/java/com/example/game/ui/CinematicScreen.kt` | Compose film UI: full-screen `Canvas` reading a time lambda in the draw phase (no per-frame recomposition), SKIP / PAUSE / mute buttons, subtitle panel, plates, logo/taglines, paused overlay (RESUME / SKIP). Test tags: `cinematic_screen`, `cinematic_skip_button`, `cinematic_pause_button`, `cinematic_mute_button`, `cinematic_paused_overlay`, `cinematic_resume_button`, `cinematic_skip_paused_button`, `cinematic_subtitle`, `cinematic_plate_*`, `cinematic_signal_match`, `cinematic_logo`, `cinematic_tagline_1..3`. |
| `app/src/main/java/com/example/game/PixelSprites.kt` | Existing sprite sheet; added `eliasPortrait` (36×40 bitmap, colours matched to the in-game Elias sprite). |
| `app/src/main/java/com/example/game/CinematicScore.kt` | Procedural score: 73 s at 22050 Hz mono float → 16-bit PCM: pads, melody, impacts, wind/noise beds, sirens, risers, heartbeat thumps, creature growls, shimmer, console clicks and radio garble/beeps synced to the dialogue cues. Normalised to 0.90 peak, 0.4 s fade-in, fade-out from 72.4 s. |
| `app/src/main/java/com/example/game/CinematicAudioEngine.kt` | `AudioTrack` in `MODE_STREAM` playing the synthesised buffer; `start(positionSeconds, gain)`, `pause`, `resume`, `stop`, `release`, `setGain`. Starts streaming from the current film position. Any audio failure falls back to silent playback without crashing. `gainFor(settings)` mixes music (70 %) and SFX (30 %) volume and returns 0 when muted. |

There are no binary video or audio assets in the APK; the film is original procedural pixel art
and original procedural sound. The radio "voices" are comms garble, beeps and subtitles — there
are no real recorded or generated voices.

## 3. Game flow integration

- `GameSettings.introSeen` (saved in `settings.sav`, key `intro`) stores the watched state locally.
- Fresh install (no save, `introSeen == false`): app opens on `AppScreen.CINEMATIC`.
- Finishing or skipping the film marks `introSeen = true`, persists settings, and calls
  `openBriefing(1)` so the player goes straight into the chapter 1 briefing.
- Existing saves (or `introSeen == true`) open on the main menu. **CONTINUE CAMPAIGN never plays
  the film.**
- `NEW CAMPAIGN` on an install that has not watched the film plays it first; otherwise it goes
  to the briefing.
- Main menu button `CINEMATIC INTRO` (`menu_intro_button`) replays the film and returns to the
  main menu when it finishes or is skipped.
- Pause: `PAUSE` button pauses both the clock and the audio; `RESUME` continues. `onAppPaused`
  pauses the film and audio and persists settings; `onAppResumed` resumes audio if it was not
  manually paused. Back press resumes when paused, otherwise skips the film.
- Mute button toggles the existing `settings.muted`; gain changes are applied live through
  `CinematicAudioEngine.setGain`.
- `onCleared` stops and releases the audio engine; the `AudioTrack` is bounded (streaming
  buffer, not a 6.4 MB whole-track allocation beyond the PCM array) and released on exit.

## 4. Tests

| Suite | Tests | What it checks |
|---|---|---|
| `CinematicTest` | 5 | 60–90 s timeline with all six scenes, plates and taglines present, subtitle cues readable/non-overlapping/required dialogue present, synthesised score covers the whole film and is audible, mute/volume gain rules. |
| `CinematicFlowRobolectricTest` | 5 | First launch shows the film and skip opens the first briefing once and persists `introSeen`; the film plays through all scenes and opens briefing; pause and app interruption freeze/resume the film; back press resumes when paused else skips; replay from menu returns to menu and mute is persisted. |
| `CinematicUiRobolectricTest` | 4 | Compose UI: film controls (skip/pause/mute), subtitles, plates, logo and taglines, paused overlay and callbacks, pause/skip clicks, and first-launch skip reaching the briefing. |
| `RiftRunnerRobolectricTest` | 4 | Existing UI flows updated for the first-launch film (skip it at start): menu/navigation, New Campaign → briefing → tutorial → gameplay → pause → menu, Endless flow. |
| `GameFlowRobolectricTest` | 3 | Existing save/progression flows (skip intro at start). |

Full suite: **74 tests, 74 passed** (see `TEST_REPORT.md`).

## 5. Not verified on hardware

No Android device or emulator was available in this environment. The film's visual frames and
audio waveform were not viewed or listened to on a device; automated tests cover timeline data,
score synthesis, gain rules, state flow, persistence and Compose semantics/clicks under
Robolectric. Smoothness on a real phone and speaker output should be checked on device.
