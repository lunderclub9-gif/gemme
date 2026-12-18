# RIFT RUNNER: EXTINCTION — Campaign narrative foundation

## Approved direction
- Military science-fiction campaign, told through briefings, radio chatter, field intel and chapter-end reveals.
- Keep the current 2D side-scrolling Kotlin/Compose game and its offline runtime.
- Original protagonist: Elias Voss, callsign WRAITH.
- Difficulty direction: Nightmare; difficult but readable and fair.

## Story premise
In 2049, a dimensional breach devastates Kestrel City. Former special-operations scout Elias Voss returns to the quarantine zone after a military distress beacon transmits the call sign of his missing sister. The operation begins as a rescue and becomes an investigation into a classified military experiment.

## Main cast
- Elias Voss / WRAITH — protagonist and reconnaissance specialist.
- Mara Velez / PATCH — combat medic and field engineer.
- Jonah Reed / SPECTER — recon and marksman.
- Commander Imani Okafor / ACTUAL — Rift Unit command.

## Campaign chapters
1. THE LAST SIGNAL — Sector 9, Kestrel City. Reach the evacuation relay and identify the signal.
2. PROJECT ZERO — Blackridge Research Annex. Recover the original breach experiment logs.
3. NO WAY BACK — Iron Gate Forward Base. Defend the evacuation convoy.
4. THE SILENT ZONE — Northline Listening Station. Trace the voice beneath the interference.
5. EXTINCTION — The First Breach. Reach the breach core; the finale is planned to branch into multiple endings.

## Implementation sequence
1. Add and test the offline campaign content model (this change).
2. Add an intro/briefing screen and mission-to-level transitions without removing existing gameplay.
3. Integrate radio dialogue and objective prompts into gameplay.
4. Build the first mission's authored encounters and a boss encounter.
5. Add later mission environments, branching finale and shareable offline score cards.

## Scope and honesty
This commit establishes narrative data only. It does not yet implement cutscene playback, voice acting, mission progression UI, new levels, boss AI or branching endings. Those must be implemented and tested in later changes. All story data is local; no server or paid service is required.


## Opening sequence and progression implementation
- The PLAY action now opens the opening mission briefing before gameplay.
- The briefing presents the 2049 incident, mission objective and five radio transmissions; the player advances each transmission and then deploys.
- Mission completion awards local XP and an upgrade point. Elias can improve Vitality, Weapon and Tactics, each capped at three ranks.
- Soldier XP and upgrades persist locally using app preferences.
- The briefing is a lightweight text-led cinematic presentation with radio-style dialogue. It is not yet a rendered movie, animated cutscene or recorded voice performance; those require original visual/audio assets and are planned for a later cinematic pass.
