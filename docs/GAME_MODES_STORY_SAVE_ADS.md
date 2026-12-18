# RIFT RUNNER — Campaign, Endless Mode, Save System & Fair Monetization

## Product decision
The game opens to a mode-selection menu with two primary modes:
1. **CAMPAIGN / STORY** — a long, finite, chapter-based narrative campaign.
2. **ENDLESS / HIGH SCORE** — an endless survival run with escalating waves and a personal best leaderboard stored locally.
A secondary **SOLDIER PROFILE** entry exposes progression, upgrades, achievements and statistics.

The existing Kotlin + Jetpack Compose 2D side-scrolling engine remains the foundation. Do not replace the game or require a server for core play.

## Campaign story direction
Tone: military science-fiction thriller with emotional drama, grief, loyalty, hope, fear, betrayal, moral choices and consequences. The story should unfold through authored cinematic sequences, radio dialogue, playable objectives, environmental storytelling and chapter-end reveals. Avoid making the campaign a chain of disconnected arena levels.

### Main character and cast
- Elias Voss / WRAITH — original protagonist, special operations scout, haunted by the disappearance of his younger sister Lena during the first breach.
- Mara Velez / PATCH — combat medic and field engineer; protective of civilians, carries guilt from an evacuation she could not complete.
- Jonah Reed / SPECTER — reconnaissance marksman; distrusts command and discovers evidence of the classified experiment.
- Commander Imani Okafor / ACTUAL — Rift Unit commander; made a terrible decision during the first breach and hides the full truth.
- Lena Voss — Elias's missing sister; her voice appears in impossible transmissions. Her fate must be earned through the story, not revealed cheaply.

### Long-form campaign outline (12 chapters)
1. **THE LAST SIGNAL** — Kestrel City: Elias returns to the quarantine zone after hearing Lena's call sign.
2. **ASHES OF KESTREL** — escort survivors through a collapsing district; the player must choose which group can be evacuated.
3. **PROJECT ZERO** — infiltrate Blackridge Annex and discover the military recorded the breach before the public emergency.
4. **NO WAY BACK** — defend Iron Gate while the evacuation convoy escapes; a squad member is lost or separated depending on the player's actions.
5. **THE QUIET ONES** — a residential shelter reveals the human cost of the invasion; rescue evidence and survivors under pressure.
6. **BROKEN ORDERS** — Jonah exposes contradictory command logs; the squad fractures over whether to obey Actual.
7. **THE SILENT ZONE** — cross a frozen listening station where the Rift imitates voices of the dead.
8. **THE HOLLOW CITY** — enter an overrun city district and learn the creatures are reacting to a signal, not simply hunting humans.
9. **LAST LIGHT** — protect a refugee convoy; a major companion sacrifice is possible, based on earlier trust and rescue choices.
10. **THE FIRST BREACH** — descend into the original research site and uncover the human role in opening the Rift.
11. **A NAME IN THE DARK** — confront the truth about Lena and decide whether to trust the voice guiding Elias.
12. **EXTINCTION** — final assault on the breach core with multiple endings shaped by collected evidence, rescued people and key choices.

This is a story target, not a claim that all twelve chapters are currently playable. Each chapter needs a distinct environment, authored objectives, encounter pacing, radio dialogue and at least one memorable set-piece. Build the campaign incrementally; do not pad playtime with repetitive empty distance.

## Campaign save and resume requirements
- Maintain a dedicated campaign save separate from Endless records.
- Persist the current chapter, latest unlocked checkpoint, completed objectives, key choices, collected evidence, rescued companion flags, soldier XP and upgrades.
- Auto-save at safe checkpoints, mission completion, major choices and before returning to the main menu.
- When Android pauses, backgrounds or process-kills the app, save a consistent checkpoint. On next launch show **CONTINUE CAMPAIGN** and resume from the last safe checkpoint, not from the title or the beginning.
- Never save a half-applied state. Write a versioned snapshot atomically; validate it on load and fall back to the last valid checkpoint if corrupted.
- Keep the save local/offline in V1. Cloud sync is not required.
- Explicitly distinguish a checkpoint restart from exact frame-by-frame resume. The intended player experience is resume from the last authored safe checkpoint.

## Endless / High Score requirements
- Endless is a separate mode and never advances or overwrites campaign chapter progress.
- Procedurally increase wave pressure, enemy combinations and hazards over time; provide readable warning and fair reaction windows.
- End the run only on player defeat or explicit quit. There is no final portal or story ending.
- Show current score, personal best, time survived, kills, wave reached and accuracy if measurable.
- Save personal best locally. A future online leaderboard is optional and must not be required for offline play.
- Separate score balancing from campaign XP to prevent endless farming from breaking story progression.

## Soldier progression
- Campaign rewards are based on chapter completion, rescued survivors, optional objectives and evidence.
- Upgrade tracks: Vitality, Weapon, Tactics, plus future unlockable equipment/abilities.
- Endless may grant cosmetic/stat tracking rewards only, or a tightly capped progression reward; it must not become the fastest way to farm campaign power.
- Keep upgrades meaningful but bounded; difficulty must remain fair and encounters must account for upgraded stats.

## Respectful advertising policy
Preferred provider: Google AdMob, subject to account approval, applicable law and privacy setup.
- No ads during gameplay, combat, boss fights, dialogue, cutscenes, loading screens, pause menus or immediately after a player death.
- No forced app-open ads.
- No persistent banner covering the game canvas or touch controls.
- Optional rewarded video only when the player explicitly chooses it, for example: one extra retry at a checkpoint or a modest post-mission bonus. Clearly explain the reward before showing the ad; grant it only after the SDK confirms the reward.
- If interstitial ads are used at all, show only at natural chapter transitions after a completed mission, never after every mission; apply a conservative frequency cap (initial proposal: no more than one every three completed chapters and at least ten minutes between interstitials). Make the exact cap configurable and measure retention.
- Do not interrupt the first session or the first chapter. Never show an ad before the player understands the game.
- If ads are unavailable, consent is declined, the device is offline, or loading fails, continue the game normally without blocking.
- Integrate UMP consent/privacy flow before requesting ads where required. Provide a privacy options entry point when required.
- Development must use Google's official test ad unit IDs only. Replace with the user's real app/ad unit IDs only after AdMob setup and before release.
- Do not encourage ad clicks or give rewards for clicking. Rewards are for verified completed rewarded-ad views only.

## Monetization implementation dependencies
Actual live ads cannot be activated until the owner creates/approves an AdMob account, registers the Android app and supplies the AdMob App ID plus the relevant ad unit IDs. The SDK integration must include consent handling and use test IDs during development. Ads are not guaranteed to fill or generate a particular income.

## Implementation status (current build)
- **Mode menu**: Continue Campaign, New Campaign (with reset confirmation), Endless Survival, Soldier Profile, Settings. Every button performs its action.
- **Campaign**: 12 chapters with five objective types (reach, eliminate, survive, boss, escort), 7 story decisions, optional evidence, field radio dialogue, aftermath reports and 4 endings.
- **Endless**: separate arena mode with waves, intermissions, escalating enemy pools, boss every 5 waves, timer/kill/wave counters, local best records and a run-result overlay. It never writes campaign data and never grants campaign XP.
- **Save system**: local files `campaign.sav`, `endless.sav`, `settings.sav` written atomically with a `.bak` backup and a checksum. Corrupt main files recover from backup or fall back to defaults. Checkpoints are saved while advancing, on pause, on app background and on mission completion. Continue Campaign resumes from the last safe checkpoint (not an exact frame snapshot).
- **Progression**: XP, levels, upgrade points, Vitality (+15 HP/rank), Weapon (+1 damage/rank) and Tactics (-8% cooldown/rank), max rank 3, persisted locally. Endless gives no campaign rewards.
- **Ads**: **not enabled**. No AdMob SDK, App ID or ad unit IDs are configured or fabricated. `AdGate`/`AdPolicy` define the integration point and the frequency cap (1 per 3 completed chapters, 10 minute gap); `DisabledAdGate` is always used, so no ad is ever requested or shown. Retry from checkpoint is free and does not depend on ads.
- **Audio**: procedural AudioTrack synthesizer with 4 music themes, separate music/SFX volume, mute, and separate SFX for the new enemies, boss, evidence, checkpoints, waves and UI.
- **No online services, no network calls, no background services.**

## Release gates
- Mode-selection UI has separate Campaign and Endless entries.
- Campaign save survives force-stop/relaunch and resumes at the last safe checkpoint.
- Endless can run past the original portal/level boundary without victory and records a local high score.
- Campaign and Endless scores/progression are isolated as specified.
- Ad-free gameplay remains fully functional.
- Ad placement tests verify that no ad appears during active gameplay, dialogue or cutscenes.
- Test offline, ad-unavailable, consent-denied and process-recreation paths.
- Run unit tests, Robolectric tests and Android APK build; then perform real-device acceptance tests.
