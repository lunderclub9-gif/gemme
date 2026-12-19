# RIFT RUNNER — ECHO SHIFT / THE LIVING RIFT (v1)

ECHO SHIFT is the gameplay core of THE LIVING RIFT. Elias shifts into the Rift for four
seconds. His last three seconds replay as a cyan ghost, and the creatures around him slow down.
Every use also feeds the Rift: enemies adapt and move faster for the rest of the run.

## Rules
- **Meter:** 0 to 100 per run. Gains: +6 per bullet hit, +18 per kill, +10 per Rift Shard.
  Echo bolts from the ghost never refill the meter.
- **Activation:** when the meter is full, press the `ECHO` touch button (keyboard `Q`).
  Activation uses the whole meter. The meter does not fill again until the shift ends.
- **Shift:** 4.0 seconds. Elias moves, jumps, crouches and shoots at normal speed. Enemies,
  enemy bullets, spawn timers, wave timers and convoy movement run at 30% speed. Bosses resist:
  they run at 55% speed.
- **Echo ghost:** the ghost replays the recorded last 3.0 seconds of movement (30 samples per
  second). It fires cyan echo bolts at the same times and places where Elias fired. Echo bolts
  deal the same damage as the recorded shot and can kill enemies for score and kills.
- **Living Rift cost:** each activation adds one Adapt stack, up to 3 per run. Each stack makes
  all enemies 8% faster for the rest of the run (enemy HP is unchanged). A short radio line from
  THE LIVING RIFT plays after each activation; the text changes at stacks 1, 2 and 3.
- **Reset:** chapter start, checkpoint restore, new campaign, Endless start and app mission
  restart clear the meter, active shift, ghost and Adapt stacks. Save files and their format do
  not change.

## Modes
- Campaign and Endless use the same rules. Endless still gives no campaign XP.
- The game stays offline and procedural. No new assets, libraries or network calls.

## Implementation map
| File | Role |
|---|---|
| `game/GameModels.kt` | Constants, `echoHeld` input, `EchoGhost`, HUD echo fields, `SoundEvent.ECHO_SHIFT`, `Bullet.isEcho` |
| `game/GameEngine.kt` | Meter, activation, time scaling, echo history/playback, Adapt stacks, Rift radio lines |
| `game/GameViewModel.kt` | Echo touch/key input, field-line drain for both modes, HUD diffing |
| `game/RetroAudioEngine.kt` | Procedural `ECHO_SHIFT` sound |
| `game/ui/TouchControls.kt` | `echo_button` control (keyboard `Q`) |
| `game/ui/CampaignScreens.kt` | HUD meter (`echo_meter`), Adapt pips, tutorial line |
| `game/ui/GameCanvas.kt` | Cyan ghost sprite, echo bolts, shift tint and scanlines |
| `MainActivity.kt` | Key map for `Q` and new control callback |

## Tests
- `EchoShiftTest` (JVM): meter gains and cap, activation rules and HUD state, enemy and boss
  slowdown, projectile slowdown, ghost movement and shot replay, echo damage without meter
  refill, Adapt cap and speed-up, reset on chapter/checkpoint/Endless, Endless clock behaviour.
- `RiftRunnerRobolectricTest`: `echo_button` and `echo_meter` are mounted in active gameplay.

## Not verified on hardware
No Android device or emulator was available. Ghost visuals, tint, slow-motion feel, touch
comfort of the extra button and sound were not checked on a physical phone.
