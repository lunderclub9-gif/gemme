package com.example.game

/**
 * Offline narrative content for RIFT RUNNER's military science-fiction campaign.
 * Kept separate from the simulation engine so story content is pure data and easy to test.
 */

data class CampaignCharacter(
    val name: String,
    val callsign: String,
    val role: String,
    val biography: String,
)

data class CampaignLine(
    val speaker: String,
    val text: String,
    val channel: String = "RADIO",
)

data class EvidenceSpot(
    val id: String,
    val x: Float,
    val title: String,
    val description: String,
)

data class DecisionOption(
    val id: String,
    val label: String,
    val description: String,
)

data class CampaignDecision(
    val id: String,
    val prompt: String,
    val optionA: DecisionOption,
    val optionB: DecisionOption,
)

data class FieldLine(
    val atX: Float,
    val line: CampaignLine,
)

data class EnemyMix(
    val scorpion: Int = 0,
    val bat: Int = 0,
    val stalker: Int = 0,
    val brute: Int = 0,
    val spitter: Int = 0,
    val elite: Int = 0,
) {
    /** Weight for a given enemy type. Bosses are never part of random spawns. */
    fun weightFor(type: EnemyType): Int = when (type) {
        EnemyType.SCORPION -> scorpion
        EnemyType.MUTANT_BAT -> bat
        EnemyType.STALKER -> stalker
        EnemyType.BRUTE -> brute
        EnemyType.SPITTER -> spitter
        EnemyType.ELITE -> elite
        EnemyType.BOSS -> 0
        EnemyType.HUNTER -> 0
        EnemyType.SHIFTER -> 0
        EnemyType.MIMIC -> 0
        EnemyType.GUARDIAN -> 0
        EnemyType.ECHO_STALKER -> 0
    }

    val totalWeight: Int get() = scorpion + bat + stalker + brute + spitter + elite
}

data class CampaignMission(
    val number: Int,
    val id: String,
    val title: String,
    val location: String,
    val briefing: String,
    val objective: String,
    val intel: String,
    val dialogue: List<CampaignLine>,
    val subtitle: String = "",
    val palette: StagePalette,
    val levelLength: Float = GameConstants.LEVEL_LENGTH,
    val extractionX: Float = levelLength - 180f,
    val objectiveType: ObjectiveType = ObjectiveType.REACH,
    val killQuota: Int = 0,
    val surviveSeconds: Float = 0f,
    val arenaMinX: Float = 0f,
    val arenaMaxX: Float = 0f,
    val bossName: String = "",
    val bossHp: Int = 0,
    val escort: Boolean = false,
    val escortHp: Int = 0,
    val evidence: List<EvidenceSpot> = emptyList(),
    val mix: EnemyMix = EnemyMix(scorpion = 6, bat = 3),
    val pressure: Float = 1f,
    val threatLevel: Int = 1,
    val fieldDialogue: List<FieldLine> = emptyList(),
    val aftermath: List<CampaignLine> = emptyList(),
    val decision: CampaignDecision? = null,
    val xpReward: Int = 100,
)

object StagePalettes {
    val CITY_RUINS = StagePalette(
        skyTop = 0xFF0B1220, skyMid = 0xFF16233A, skyBottom = 0xFF2C3E55,
        far = 0xFF141C2B, mid = 0xFF1E2A3D, highlight = 0xFF35506B,
        groundTop = 0xFF8B96A3, groundBody = 0xFF3E4A58, groundShadow = 0xFF151C26,
        accent = 0xFF24F0FF, motif = StageMotif.CITY,
    )
    val ASH_DISTRICT = StagePalette(
        skyTop = 0xFF1B1216, skyMid = 0xFF3A2020, skyBottom = 0xFF7A3B26,
        far = 0xFF2A1A1C, mid = 0xFF3C2424, highlight = 0xFF9C5A3A,
        groundTop = 0xFFB89A84, groundBody = 0xFF5A463C, groundShadow = 0xFF241A18,
        accent = 0xFFFFB627, motif = StageMotif.RUINS,
    )
    val RESEARCH_ANNEX = StagePalette(
        skyTop = 0xFF06131A, skyMid = 0xFF0E2833, skyBottom = 0xFF1B4651,
        far = 0xFF0E2029, mid = 0xFF163541, highlight = 0xFF2C7080,
        groundTop = 0xFF7AA0A8, groundBody = 0xFF2B424A, groundShadow = 0xFF0D1A1F,
        accent = 0xFF24F0FF, motif = StageMotif.LAB,
    )
    val IRON_GATE = StagePalette(
        skyTop = 0xFF10151A, skyMid = 0xFF232B33, skyBottom = 0xFF4B3A2E,
        far = 0xFF1A2026, mid = 0xFF2A333C, highlight = 0xFF6C7A86,
        groundTop = 0xFF9A9388, groundBody = 0xFF474A4E, groundShadow = 0xFF1A1D20,
        accent = 0xFFFFB627, motif = StageMotif.INDUSTRIAL,
    )
    val SHELTER = StagePalette(
        skyTop = 0xFF0D0F14, skyMid = 0xFF1E2029, skyBottom = 0xFF3B2C2A,
        far = 0xFF1A1A20, mid = 0xFF2A2529, highlight = 0xFF6E4B3A,
        groundTop = 0xFFA08A74, groundBody = 0xFF463B32, groundShadow = 0xFF1A1512,
        accent = 0xFFFFE066, motif = StageMotif.RUINS,
    )
    val COMMAND_POST = StagePalette(
        skyTop = 0xFF0A0D16, skyMid = 0xFF1A2030, skyBottom = 0xFF3A2E3E,
        far = 0xFF141826, mid = 0xFF23293B, highlight = 0xFF5C4B6E,
        groundTop = 0xFF8C8899, groundBody = 0xFF3C3A4A, groundShadow = 0xFF16151E,
        accent = 0xFFFF5A36, motif = StageMotif.CITY,
    )
    val FROZEN_STATION = StagePalette(
        skyTop = 0xFF07121C, skyMid = 0xFF123044, skyBottom = 0xFF3E6C82,
        far = 0xFF16303F, mid = 0xFF244A5E, highlight = 0xFFA8D8E8,
        groundTop = 0xFFE6F4FA, groundBody = 0xFF7FA2B4, groundShadow = 0xFF27414F,
        accent = 0xFF8CF0FF, motif = StageMotif.FROZEN,
    )
    val HOLLOW_CITY = StagePalette(
        skyTop = 0xFF0A0A14, skyMid = 0xFF1E152E, skyBottom = 0xFF40265A,
        far = 0xFF161226, mid = 0xFF241C3A, highlight = 0xFF6A4A9A,
        groundTop = 0xFF8F7FA8, groundBody = 0xFF3A3048, groundShadow = 0xFF14101C,
        accent = 0xFFB35CFF, motif = StageMotif.RIFT,
    )
    val REFUGEE_ROAD = StagePalette(
        skyTop = 0xFF131018, skyMid = 0xFF2E1E28, skyBottom = 0xFF6E3A2E,
        far = 0xFF1E1820, mid = 0xFF32262C, highlight = 0xFF8C5A48,
        groundTop = 0xFFB49C86, groundBody = 0xFF56473C, groundShadow = 0xFF1E1814,
        accent = 0xFFFFB627, motif = StageMotif.RUINS,
    )
    val FIRST_BREACH = StagePalette(
        skyTop = 0xFF050A10, skyMid = 0xFF0C222E, skyBottom = 0xFF1E4E5C,
        far = 0xFF0A1A22, mid = 0xFF12303C, highlight = 0xFF2E7480,
        groundTop = 0xFF6E9AA0, groundBody = 0xFF263E44, groundShadow = 0xFF091418,
        accent = 0xFF24F0FF, motif = StageMotif.LAB,
    )
    val DARK_RELAY = StagePalette(
        skyTop = 0xFF06060C, skyMid = 0xFF121020, skyBottom = 0xFF2A2044,
        far = 0xFF0E0C1A, mid = 0xFF1A1630, highlight = 0xFF3E3466,
        groundTop = 0xFF7C7A96, groundBody = 0xFF2E2C44, groundShadow = 0xFF0C0B16,
        accent = 0xFF24F0FF, motif = StageMotif.RIFT,
    )
    val ENDLESS_ARENA = StagePalette(
        skyTop = 0xFF090B16, skyMid = 0xFF1A1630, skyBottom = 0xFF3A2040,
        far = 0xFF13101F, mid = 0xFF1E1832, highlight = 0xFF4A3A72,
        groundTop = 0xFF8A829E, groundBody = 0xFF37304A, groundShadow = 0xFF120F1C,
        accent = 0xFF24F0FF, motif = StageMotif.RIFT,
    )
    val EXTINCTION_CORE = StagePalette(
        skyTop = 0xFF0C0608, skyMid = 0xFF2A0E14, skyBottom = 0xFF5A1A22,
        far = 0xFF1E0E12, mid = 0xFF34161C, highlight = 0xFF8C2E36,
        groundTop = 0xFF9A8088, groundBody = 0xFF3E2A30, groundShadow = 0xFF160C10,
        accent = 0xFFFF5A36, motif = StageMotif.RIFT,
    )
}

object RiftCampaign {
    const val TITLE = "RIFT RUNNER: EXTINCTION"
    const val YEAR = 2049
    const val CHAPTER_COUNT = 12

    val protagonist = CampaignCharacter(
        name = "Elias Voss",
        callsign = "WRAITH",
        role = "Special operations scout",
        biography = "A quiet reconnaissance specialist who survived the first Rift incident. " +
            "He returns to the Kestrel City quarantine zone after a distress signal carries the voice of his missing younger sister, Lena.",
    )

    val squad = listOf(
        CampaignCharacter(
            name = "Mara Velez",
            callsign = "PATCH",
            role = "Combat medic and field engineer",
            biography = "Keeps the squad alive and can repair field equipment under fire. " +
                "She carries the guilt of an evacuation she could not finish.",
        ),
        CampaignCharacter(
            name = "Jonah Reed",
            callsign = "SPECTER",
            role = "Reconnaissance and marksman",
            biography = "A patient observer whose discoveries about classified orders split the squad.",
        ),
        CampaignCharacter(
            name = "Commander Imani Okafor",
            callsign = "ACTUAL",
            role = "Rift Unit command",
            biography = "Coordinates the operation from a mobile command post. She made a hard decision during the first breach and hides the full truth.",
        ),
    )

    val lena = CampaignCharacter(
        name = "Lena Voss",
        callsign = "SIGNAL",
        role = "Missing signals analyst",
        biography = "Elias's younger sister. Her voice appears in impossible transmissions from inside the Rift.",
    )

    private val chapter1 = CampaignMission(
        number = 1,
        id = "last_signal",
        title = "THE LAST SIGNAL",
        subtitle = "2049 — THE FIRST 36 HOURS",
        location = "Kestrel City  /  Sector 09  /  Quarantine Zone",
        briefing = "2049. Thirty-six hours after the Rift Breach, Kestrel City has gone silent. " +
            "A military distress beacon is still transmitting from inside the quarantine zone.",
        objective = "Reach the evacuation relay and identify the source of the signal.",
        intel = "The beacon's access code belongs to a Rift Unit team officially listed as lost.",
        palette = StagePalettes.CITY_RUINS,
        levelLength = 4400f,
        objectiveType = ObjectiveType.REACH,
        mix = EnemyMix(scorpion = 7, bat = 3),
        pressure = 0.85f,
        threatLevel = 1,
        xpReward = 100,
        evidence = listOf(
            EvidenceSpot("ch1_log", 1180f, "Checkpoint Log", "A street checkpoint log. The last entry is dated six hours before the public breach alarm."),
            EvidenceSpot("ch1_tag", 2860f, "Unit Tag", "A Rift Unit identification tag. The name has been scratched off on purpose."),
        ),
        dialogue = listOf(
            CampaignLine("ACTUAL", "Wraith, this is Actual. Your drop point is inside the quarantine line."),
            CampaignLine("WRAITH", "The city is empty. No evacuation traffic. No friendly transponders."),
            CampaignLine("PATCH", "I'm reading movement under the street. Multiple contacts. They're closing fast."),
            CampaignLine("ACTUAL", "Your orders are simple: reach the relay, recover its data, and get out."),
            CampaignLine("WRAITH", "Actual... that distress signal is using my sister's call sign."),
        ),
        fieldDialogue = listOf(
            FieldLine(900f, CampaignLine("PATCH", "Contacts ahead. Keep moving, Wraith. I'll watch your flank from here.")),
            FieldLine(2300f, CampaignLine("ACTUAL", "Relay is still broadcasting. Something down there is routing its signal.")),
            FieldLine(3500f, CampaignLine("WRAITH", "It knows I'm here. The signal keeps repeating my name.")),
        ),
        aftermath = listOf(
            CampaignLine("PATCH", "Relay data decrypted. The signal came from below the city. Blackridge Annex."),
            CampaignLine("ACTUAL", "Blackridge is sealed. Nobody has had access since the breach."),
            CampaignLine("WRAITH", "Then somebody got in. Patch, what aren't you telling me?"),
            CampaignLine("ACTUAL", "Move to the annex. I'll brief you on the way."),
        ),
    )

    private val chapter2 = CampaignMission(
        number = 2,
        id = "ashes_of_kestrel",
        title = "ASHES OF KESTREL",
        subtitle = "CHAPTER 02 — THE DISTRICT BURNS SLOWLY",
        location = "Ash District  /  Kestrel City",
        briefing = "A group of survivors is pinned in a collapsed district. Rift Unit can protect only one route out. " +
            "The transport is already rolling, and the creatures have started to swarm.",
        objective = "Escort the survivor transport through Ash District to the evacuation point.",
        intel = "The survivors had access to municipal records. Some of them know what was built under Blackridge.",
        palette = StagePalettes.ASH_DISTRICT,
        levelLength = 4300f,
        objectiveType = ObjectiveType.ESCORT,
        escort = true,
        escortHp = 180,
        mix = EnemyMix(scorpion = 5, bat = 4, stalker = 3),
        pressure = 1.05f,
        threatLevel = 2,
        xpReward = 120,
        evidence = listOf(
            EvidenceSpot("ch2_list", 1450f, "Evacuation List", "A handwritten list of people left behind. The word 'SEALED' is stamped over half the page."),
            EvidenceSpot("ch2_radio", 3050f, "Broken Handset", "A civilian handset looping one message: 'The soldiers said the doors would hold.'"),
        ),
        dialogue = listOf(
            CampaignLine("ACTUAL", "New orders. A civilian transport is pinned in Ash District. Get it to the east gate."),
            CampaignLine("PATCH", "Those people have families, Actual. I'm not leaving them for the dark."),
            CampaignLine("WRAITH", "The transport is slow. Every creature in the district will hear it."),
            CampaignLine("ACTUAL", "Then keep them off it. That transport is the mission now."),
        ),
        fieldDialogue = listOf(
            FieldLine(1200f, CampaignLine("PATCH", "Transport is moving. Stay close and clear the road ahead of it.")),
            FieldLine(2600f, CampaignLine("ACTUAL", "More contacts from both sides. They're trying to drag the convoy into the dark.")),
            FieldLine(3700f, CampaignLine("PATCH", "Last stretch. East gate is open. Do not let them stop now.")),
        ),
        decision = CampaignDecision(
            id = "ch2_evac",
            prompt = "The east gate will close in seconds. There is time for one convoy.",
            optionA = DecisionOption("evac_families", "EVACUATE THE FAMILIES", "Save the families from the residential block. They know the old shelter tunnels."),
            optionB = DecisionOption("evac_clinic", "EVACUATE THE CLINIC", "Save the field clinic and its medical staff. They carry the first samples of the infection."),
        ),
        aftermath = listOf(
            CampaignLine("PATCH", "We got them out. Not all of them. But not zero either."),
            CampaignLine("WRAITH", "Blackridge. The relay data pointed there. Let's finish this."),
            CampaignLine("ACTUAL", "Stay focused. If Blackridge still has power, it has defenses."),
        ),
    )

    private val chapter3 = CampaignMission(
        number = 3,
        id = "project_zero",
        title = "PROJECT ZERO",
        subtitle = "CHAPTER 03 — THE RECORD BEFORE THE BREACH",
        location = "Blackridge Research Annex  /  Sub-level 2",
        briefing = "Beneath Kestrel City sits a sealed military research site. Its logs may explain how the breach began. " +
            "The annex is not empty and its systems still respond to trespass.",
        objective = "Clear the annex of hostile contacts, gather evidence and reach the archive vault.",
        intel = "The first Rift signature was recorded weeks before the public emergency.",
        palette = StagePalettes.RESEARCH_ANNEX,
        levelLength = 4700f,
        objectiveType = ObjectiveType.ELIMINATE,
        killQuota = 14,
        mix = EnemyMix(scorpion = 4, bat = 3, stalker = 2, brute = 2, spitter = 2),
        pressure = 1.1f,
        threatLevel = 3,
        xpReward = 140,
        evidence = listOf(
            EvidenceSpot("ch3_zero", 1250f, "Project Zero Header", "A security briefing marked PROJECT ZERO. The breach date field was typed before it happened."),
            EvidenceSpot("ch3_memo", 2550f, "Okafor Memo", "A memo signed by I. Okafor: 'Containment is failing. Authorize the quarantine line.'"),
            EvidenceSpot("ch3_sample", 3700f, "Containment Cap", "A cracked capsule. Whatever was inside is gone, and the label is in Lena Voss's handwriting."),
        ),
        dialogue = listOf(
            CampaignLine("SPECTER", "Blackridge. The blast doors were opened from the inside."),
            CampaignLine("PATCH", "These containment marks are military. They knew what was down here."),
            CampaignLine("SPECTER", "If this was an experiment, then the breach was never an accident."),
            CampaignLine("WRAITH", "Find the logs. And make sure nothing down here follows us out."),
        ),
        fieldDialogue = listOf(
            FieldLine(1500f, CampaignLine("SPECTER", "Armored contact. Aim for the gaps, bullets will skip off its plates.")),
            FieldLine(2900f, CampaignLine("PATCH", "Something is spitting acid from the catwalks. Keep moving between shots.")),
            FieldLine(4000f, CampaignLine("WRAITH", "Archive vault is ahead. Clear the hostiles and open it.")),
        ),
        aftermath = listOf(
            CampaignLine("SPECTER", "The breach was scheduled. Someone opened a door that was supposed to stay shut."),
            CampaignLine("ACTUAL", "Those records are incomplete. Do not draw conclusions from a fragment."),
            CampaignLine("WRAITH", "Then where is the rest of the record, Actual?"),
            CampaignLine("ACTUAL", "Iron Gate. The garrison there is holding the last road out of the city."),
        ),
    )

    private val chapter4 = CampaignMission(
        number = 4,
        id = "no_way_back",
        title = "NO WAY BACK",
        subtitle = "CHAPTER 04 — HOLD THE GATE",
        location = "Iron Gate Forward Base",
        briefing = "Iron Gate is the last open road out of Sector 09. The evacuation convoy needs twenty seconds of clear ground. " +
            "Intel reports one friendly signal inside the hostile perimeter.",
        objective = "Defend the Iron Gate line until the convoy clears the checkpoint.",
        intel = "A friendly IFF signal appears inside the hostile perimeter.",
        palette = StagePalettes.IRON_GATE,
        levelLength = 3000f,
        objectiveType = ObjectiveType.SURVIVE,
        surviveSeconds = 30f,
        arenaMinX = 80f,
        arenaMaxX = 2400f,
        mix = EnemyMix(scorpion = 4, bat = 4, stalker = 2, brute = 2, spitter = 2),
        pressure = 1.15f,
        threatLevel = 4,
        xpReward = 160,
        evidence = listOf(
            EvidenceSpot("ch4_log", 1100f, "Gate Duty Log", "The watch log shows a friendly patrol was ordered to stay outside the gate. It never came back."),
            EvidenceSpot("ch4_signal", 2050f, "Beacon Fragment", "A smashed field beacon still reciting coordinates to a site called the Silent Zone."),
        ),
        dialogue = listOf(
            CampaignLine("ACTUAL", "The convoy is your priority. Do not let the gate fall."),
            CampaignLine("WRAITH", "Then send everything you've got. We're holding this line."),
            CampaignLine("SPECTER", "Contact from the east treeline. Armored. Coming straight for the gate."),
            CampaignLine("PATCH", "Keep firing. I'll keep you on your feet."),
        ),
        fieldDialogue = listOf(
            FieldLine(900f, CampaignLine("SPECTER", "They're testing the gate. Hold your ground.")),
            FieldLine(1900f, CampaignLine("ACTUAL", "Convoy is halfway through. Do not stop now.")),
            FieldLine(2600f, CampaignLine("PATCH", "Almost through the gate! Keep them off the road!")),
        ),
        decision = CampaignDecision(
            id = "ch4_gate",
            prompt = "SPECTER is cut off outside the wire. The gate can still be opened.",
            optionA = DecisionOption("hold_gate", "HOLD THE GATE", "Keep the gate closed and protect the convoy. SPECTER must find another way out."),
            optionB = DecisionOption("open_gate", "OPEN THE GATE", "Open the gate under fire to pull SPECTER back inside."),
        ),
        aftermath = listOf(
            CampaignLine("ACTUAL", "Iron Gate is lost. The convoy made it out. That is what matters."),
            CampaignLine("WRAITH", "The friendly signal led to a shelter in the old residential block. There are people alive down there."),
            CampaignLine("PATCH", "Then we go get them. No arguments."),
        ),
    )

    private val chapter5 = CampaignMission(
        number = 5,
        id = "the_quiet_ones",
        title = "THE QUIET ONES",
        subtitle = "CHAPTER 05 — THOSE WHO WAITED",
        location = "Residential Shelter 12  /  Old Kestrel",
        briefing = "A sealed shelter beneath the old residential block is still holding survivors. " +
            "The door only opens from the inside, and the things outside have learned to wait.",
        objective = "Reach Shelter 12 and hold the approach until the survivors open the bunker.",
        intel = "The shelter residents were told to stay inside until the military returned.",
        palette = StagePalettes.SHELTER,
        levelLength = 3900f,
        objectiveType = ObjectiveType.REACH,
        mix = EnemyMix(scorpion = 4, bat = 3, stalker = 4, spitter = 2, brute = 1),
        pressure = 1.05f,
        threatLevel = 4,
        xpReward = 160,
        evidence = listOf(
            EvidenceSpot("ch5_diary", 1300f, "Shelter Diary", "A survivor wrote: 'Day nine. The soldiers stopped answering the radio. We hear them outside some nights.'"),
            EvidenceSpot("ch5_med", 2650f, "Field Prescription", "A prescription signed by Mara Velez for the old clinic. She has been here before."),
        ),
        dialogue = listOf(
            CampaignLine("PATCH", "Shelter 12. I know this place. I left people here when the evacuation collapsed."),
            CampaignLine("WRAITH", "Then today we finish that evacuation."),
            CampaignLine("ACTUAL", "The shelter door only opens from the inside. They won't open it if they hear combat at the door."),
            CampaignLine("PATCH", "Then clear the street before we knock. Quiet ones, Wraith."),
        ),
        fieldDialogue = listOf(
            FieldLine(1200f, CampaignLine("PATCH", "Fast ones in the wreckage. They circle before they charge.")),
            FieldLine(2700f, CampaignLine("WRAITH", "Shelter sign is still lit. Somebody down there is alive.")),
            FieldLine(3450f, CampaignLine("PATCH", "We're at the door. Give me a minute to call them out.")),
        ),
        decision = CampaignDecision(
            id = "ch5_bunker",
            prompt = "The shelter door is open. Behind it: sixty civilians and a cache of classified samples.",
            optionA = DecisionOption("open_bunker", "GET THEM OUT", "Take the civilians with you. PATCH stays with the group. Rescued: shelter survivors."),
            optionB = DecisionOption("seal_bunker", "SEAL THE BUNKER", "Leave them sealed with the samples. They will survive until the zone is cleared."),
        ),
        aftermath = listOf(
            CampaignLine("PATCH", "Whatever you chose, I'm not going to forget standing at that door."),
            CampaignLine("ACTUAL", "New orders are coming in. Something is interfering with our command channel."),
            CampaignLine("SPECTER", "That's not interference. Those are two different sets of orders."),
        ),
    )

    private val chapter6 = CampaignMission(
        number = 6,
        id = "broken_orders",
        title = "BROKEN ORDERS",
        subtitle = "CHAPTER 06 — TWO SETS OF ORDERS",
        location = "Kestrel Command Relay  /  Sector 07",
        briefing = "SPECTER has pulled two sets of command logs from the relay. One orders Rift Unit to close the quarantine. " +
            "The other orders the recovery of a single asset: Lena Voss. The squad wants answers.",
        objective = "Clear the command relay of hostile contacts and recover the conflicting logs.",
        intel = "One log is signed by ACTUAL. The other is signed by someone with higher authority.",
        palette = StagePalettes.COMMAND_POST,
        levelLength = 4800f,
        objectiveType = ObjectiveType.ELIMINATE,
        killQuota = 16,
        mix = EnemyMix(scorpion = 3, bat = 3, stalker = 3, brute = 2, spitter = 3, elite = 1),
        pressure = 1.15f,
        threatLevel = 5,
        xpReward = 180,
        evidence = listOf(
            EvidenceSpot("ch6_order_a", 1200f, "Order 17-A", "'Seal Sector 09. No evacuations. Asset Lena Voss is to be recovered and silenced.'"),
            EvidenceSpot("ch6_order_b", 2500f, "Order 17-B", "'Rift Unit is expendable. Commander Okafor is authorized to use them as bait for the asset.'"),
            EvidenceSpot("ch6_log", 3850f, "Wraith Service Record", "Elias Voss requested this mission himself. ACTUAL approved it before the distress signal was verified."),
        ),
        dialogue = listOf(
            CampaignLine("SPECTER", "This place was evacuated from the inside. Look at the blast doors."),
            CampaignLine("SPECTER", "Actual knew about Project Zero. She signed the quarantine order before the breach was public."),
            CampaignLine("ACTUAL", "Watch your tone, Specter. You do not have the full picture."),
            CampaignLine("WRAITH", "Then give us the full picture. Or we take the logs ourselves."),
        ),
        fieldDialogue = listOf(
            FieldLine(1400f, CampaignLine("SPECTER", "Elite contact. That is a command guard. It knows we're here.")),
            FieldLine(2800f, CampaignLine("ACTUAL", "Do not read those logs on an open channel.")),
            FieldLine(4200f, CampaignLine("WRAITH", "Relay is ahead. Let's end this argument with evidence.")),
        ),
        decision = CampaignDecision(
            id = "ch6_orders",
            prompt = "SPECTER wants to broadcast the logs to every unit in the sector. ACTUAL orders silence.",
            optionA = DecisionOption("trust_jonah", "TRUST SPECTER", "Back SPECTER and copy the logs. The squad stays together. Rescued: SPECTER."),
            optionB = DecisionOption("follow_actual", "FOLLOW ACTUAL", "Hold the logs for now and hear ACTUAL out in private."),
        ),
        aftermath = listOf(
            CampaignLine("ACTUAL", "The next signal is coming from the Silent Zone. Northline listening station."),
            CampaignLine("WRAITH", "And Lena?"),
            CampaignLine("ACTUAL", "If she is transmitting, that is where she is transmitting from. Be ready for what you find."),
        ),
    )

    private val chapter7 = CampaignMission(
        number = 7,
        id = "the_silent_zone",
        title = "THE SILENT ZONE",
        subtitle = "CHAPTER 07 — DO NOT ANSWER THE VOICE",
        location = "Northline Listening Station  /  Frozen Dead Zone",
        briefing = "Northline has been dark for three years. Its antenna is still turning. " +
            "Radio contact dies at the perimeter, and the crews report hearing voices between bursts of static.",
        objective = "Cross the frozen station and silence the thing that is speaking in the static.",
        intel = "The signal responds to Wraith's voice before he transmits.",
        palette = StagePalettes.FROZEN_STATION,
        levelLength = 4200f,
        objectiveType = ObjectiveType.BOSS,
        bossName = "THE QUIET",
        bossHp = 30,
        mix = EnemyMix(bat = 4, stalker = 4, spitter = 3, brute = 2, elite = 1),
        pressure = 1.1f,
        threatLevel = 6,
        xpReward = 200,
        evidence = listOf(
            EvidenceSpot("ch7_tape", 1100f, "Reel 04", "A voice reel dated 2046: 'Subject Lena Voss is bonded to the signal. She can hear the door.'"),
            EvidenceSpot("ch7_frost", 2400f, "Frozen Note", "A note in the frost: 'It repeats what we lost so we open the door.'"),
        ),
        dialogue = listOf(
            CampaignLine("PATCH", "Radio's dead. I can still hear someone counting down."),
            CampaignLine("WRAITH", "Nobody answers that voice. We find the source and leave."),
            CampaignLine("SPECTER", "It's not counting down. It's counting us. Three voices, then two."),
            CampaignLine("ACTUAL", "Northline is holding something in its lower ring. Put it down."),
        ),
        fieldDialogue = listOf(
            FieldLine(1000f, CampaignLine("PATCH", "The voice is using your name, Wraith. Don't answer it.")),
            FieldLine(2500f, CampaignLine("WRAITH", "It sounds like Lena. It sounds exactly like her.")),
            FieldLine(3300f, CampaignLine("ACTUAL", "Lower ring is ahead. Whatever is waiting, it has been waiting for you.")),
        ),
        aftermath = listOf(
            CampaignLine("PATCH", "It's silent. The whole station is silent now."),
            CampaignLine("WRAITH", "It wasn't lying. That voice remembered things only Lena would know."),
            CampaignLine("SPECTER", "Then the creatures aren't just hunting. They're listening to something."),
        ),
    )

    private val chapter8 = CampaignMission(
        number = 8,
        id = "the_hollow_city",
        title = "THE HOLLOW CITY",
        subtitle = "CHAPTER 08 — THE SIGNAL IN THE HIVE",
        location = "Hollow District  /  Kestrel City",
        briefing = "The creatures are converging on the ruined district around the first breach site. " +
            "Not to hunt. To gather. SPECTER believes they are answering a signal.",
        objective = "Cut through the Hollow District and destroy the signal relays that call the swarm.",
        intel = "Three signal relays are feeding the creatures orders. They are guarded.",
        palette = StagePalettes.HOLLOW_CITY,
        levelLength = 5100f,
        objectiveType = ObjectiveType.ELIMINATE,
        killQuota = 18,
        mix = EnemyMix(scorpion = 2, bat = 3, stalker = 3, brute = 3, spitter = 3, elite = 2),
        pressure = 1.2f,
        threatLevel = 7,
        xpReward = 220,
        evidence = listOf(
            EvidenceSpot("ch8_signal", 1300f, "Signal Map", "A map of Kestrel City with lines drawn between every breach point. All lines meet under the old lab."),
            EvidenceSpot("ch8_husk", 2700f, "Creature Husk", "The creature has a military serial printed into its shell. It was grown from something human."),
            EvidenceSpot("ch8_echo", 4100f, "Lena's Log", "'If you're reading this, Eli, I'm still inside. Don't trust the commander's version of the first breach.'"),
        ),
        dialogue = listOf(
            CampaignLine("SPECTER", "They're not attacking at random. Watch them move. They're following the signal."),
            CampaignLine("PATCH", "So if we break the signal, they stop coming?" ),
            CampaignLine("WRAITH", "Or they get angrier. Either way, we take the relays down."),
            CampaignLine("ACTUAL", "The relays are your targets. After that, the first breach site will be open to us."),
        ),
        fieldDialogue = listOf(
            FieldLine(1400f, CampaignLine("SPECTER", "First relay's down. The swarm is shifting. They felt that.")),
            FieldLine(2900f, CampaignLine("WRAITH", "Lena's writing. She was here. She walked this street.")),
            FieldLine(4400f, CampaignLine("ACTUAL", "Last relay is ahead. Cut it and the path to the breach is clear.")),
        ),
        aftermath = listOf(
            CampaignLine("SPECTER", "Relays are dead. The swarm is pulling back toward the breach site."),
            CampaignLine("WRAITH", "Then that's where we go. Lena was there. She wants us to see the truth."),
            CampaignLine("ACTUAL", "A refugee convoy is moving through the old road. They won't make it alone."),
        ),
    )

    private val chapter9 = CampaignMission(
        number = 9,
        id = "last_light",
        title = "LAST LIGHT",
        subtitle = "CHAPTER 09 — NOBODY GETS LEFT BEHIND",
        location = "Old Kestrel Road  /  Refugee Corridor",
        briefing = "A refugee convoy is crawling along the old road toward the city limits. " +
            "It is the largest group still alive in Sector 09, and the swarm has started to follow it.",
        objective = "Protect the refugee convoy until it reaches the city limits.",
        intel = "PATCH wants to stay with the stragglers. ACTUAL wants the convoy abandoned at the bridge.",
        palette = StagePalettes.REFUGEE_ROAD,
        levelLength = 4900f,
        objectiveType = ObjectiveType.ESCORT,
        escort = true,
        escortHp = 220,
        mix = EnemyMix(scorpion = 2, bat = 4, stalker = 4, brute = 3, spitter = 3, elite = 2),
        pressure = 1.25f,
        threatLevel = 8,
        xpReward = 260,
        evidence = listOf(
            EvidenceSpot("ch9_roster", 1600f, "Convoy Roster", "A roster of three hundred and twelve names. Sixty-one are children."),
            EvidenceSpot("ch9_order", 3450f, "Bridge Order", "An order from ACTUAL: 'If the convoy slows you down, leave it.' It was never sent."),
        ),
        dialogue = listOf(
            CampaignLine("ACTUAL", "The convoy is slow and it is loud. You cannot save everyone, Wraith."),
            CampaignLine("PATCH", "We can save these ones. I'm not leaving them on the road."),
            CampaignLine("WRAITH", "Nobody gets left behind. Not today. Move with the convoy."),
            CampaignLine("SPECTER", "They're coming from the rear. Keep that bus moving!"),
        ),
        fieldDialogue = listOf(
            FieldLine(1400f, CampaignLine("PATCH", "Convoy's rolling. Brutes are trying to block the road ahead!")),
            FieldLine(3000f, CampaignLine("SPECTER", "Rear guard is down! They're hitting the last bus!")),
            FieldLine(4300f, CampaignLine("PATCH", "The bridge is close. I can get the stragglers through. Trust me.")),
        ),
        decision = CampaignDecision(
            id = "ch9_convoy",
            prompt = "The stragglers are trapped at the bridge. PATCH can bring them through, or you can pull her out now.",
            optionA = DecisionOption("stay_with_convoy", "LET PATCH HOLD THE REAR", "PATCH stays with the stragglers. She is hurt, but the convoy makes it through."),
            optionB = DecisionOption("extract_patch", "ORDER PATCH OUT", "Order PATCH to fall back. The stragglers are lost, but PATCH survives."),
        ),
        aftermath = listOf(
            CampaignLine("ACTUAL", "The convoy is through the city limits. The first breach site is now within reach."),
            CampaignLine("WRAITH", "No more detours. We end this at the source."),
        ),
    )

    private val chapter10 = CampaignMission(
        number = 10,
        id = "the_first_breach",
        title = "THE FIRST BREACH",
        subtitle = "CHAPTER 10 — THE DOOR THEY OPENED",
        location = "First Breach Site  /  Deep Research Ring",
        briefing = "Beneath Kestrel City lies the original research site where the first door was opened. " +
            "The logs show a team of researchers, a military order, and a trigger that was pulled on purpose.",
        objective = "Descend into the first breach site and destroy the thing that guards the original door.",
        intel = "The breach did not start as an accident. Someone wanted to see what was on the other side.",
        palette = StagePalettes.FIRST_BREACH,
        levelLength = 4700f,
        objectiveType = ObjectiveType.BOSS,
        bossName = "THE ARCHITECT",
        bossHp = 34,
        mix = EnemyMix(stalker = 4, brute = 3, spitter = 3, elite = 2, bat = 2),
        pressure = 1.25f,
        threatLevel = 9,
        xpReward = 300,
        evidence = listOf(
            EvidenceSpot("ch10_trigger", 1300f, "Trigger Record", "A signed authorization for the first breach test. The signature is legible. It belongs to ACTUAL."),
            EvidenceSpot("ch10_team", 2650f, "Research Team", "The team list includes Lena Voss as a signals analyst and Elias Voss as a security liaison."),
            EvidenceSpot("ch10_offer", 3800f, "Research Note", "'The door opens for a voice it recognizes. Subject Lena Voss is the key.'"),
        ),
        dialogue = listOf(
            CampaignLine("WRAITH", "I remember this place. I was posted on the surface. I never knew what was below."),
            CampaignLine("ACTUAL", "You were never supposed to know. None of you were."),
            CampaignLine("SPECTER", "Then say it, Commander. You gave the order to open the door."),
            CampaignLine("ACTUAL", "I gave the order to contain it. There is a difference. Go and see what my signature really bought."),
        ),
        fieldDialogue = listOf(
            FieldLine(1400f, CampaignLine("PATCH", "These walls are warm. The whole site is breathing.")),
            FieldLine(2800f, CampaignLine("SPECTER", "There's a shape on the scanners. It's guarding the original door.")),
            FieldLine(3700f, CampaignLine("WRAITH", "Whatever is down here, it knew my name before I arrived.")),
        ),
        aftermath = listOf(
            CampaignLine("WRAITH", "Lena opened the door. They made her do it, and then they sealed her on the other side."),
            CampaignLine("SPECTER", "There's one relay left. A deep signal node. It's using her voice."),
            CampaignLine("ACTUAL", "The next transmission is coming from a place we never mapped. A name in the dark."),
        ),
    )

    private val chapter11 = CampaignMission(
        number = 11,
        id = "a_name_in_the_dark",
        title = "A NAME IN THE DARK",
        subtitle = "CHAPTER 11 — WHAT THE VOICE REMEMBERS",
        location = "Deep Signal Node  /  Below Sector 09",
        briefing = "The final relay is still broadcasting in Lena's voice. The signal insists she is alive on the other side of the door. " +
            "ACTUAL wants the relay destroyed. Elias must decide who to trust.",
        objective = "Reach the deep signal node and silence the voice that guards it.",
        intel = "The voice knows things only Lena could know. It also tells lies.",
        palette = StagePalettes.DARK_RELAY,
        levelLength = 4450f,
        objectiveType = ObjectiveType.BOSS,
        bossName = "THE VOICE",
        bossHp = 40,
        mix = EnemyMix(bat = 2, stalker = 4, brute = 3, spitter = 3, elite = 3),
        pressure = 1.3f,
        threatLevel = 10,
        xpReward = 340,
        evidence = listOf(
            EvidenceSpot("ch11_mem", 1250f, "Memory Fragment", "A recording of Lena: 'Eli, if you hear this, I stayed because the door needed a voice to hold it closed.'"),
            EvidenceSpot("ch11_code", 3050f, "Node Code", "The node is not making the signal. It is quieting one. Destroying it will wake whatever is on the other side."),
        ),
        dialogue = listOf(
            CampaignLine("LENA", "Eli. You came. I knew you would come.", "SIGNAL"),
            CampaignLine("WRAITH", "Lena. Is that really you?"),
            CampaignLine("LENA", "I'm holding the door closed. ACTUAL wants to break the relay. If you break it, I can't hold it anymore.", "SIGNAL"),
            CampaignLine("ACTUAL", "That voice is not your sister. It is the breach wearing her memories. Make your choice, Wraith."),
        ),
        fieldDialogue = listOf(
            FieldLine(1300f, CampaignLine("LENA", "You used to count the stairs when you were scared. You still do, don't you?", "SIGNAL")),
            FieldLine(2700f, CampaignLine("SPECTER", "Whatever it is, it's pulling the creatures to it. Stay sharp.")),
            FieldLine(3600f, CampaignLine("LENA", "It's almost over, Eli. You decide what happens next.", "SIGNAL")),
        ),
        decision = CampaignDecision(
            id = "ch11_lena",
            prompt = "The voice says the relay is a seal, not a weapon. ACTUAL says it is a trap.",
            optionA = DecisionOption("trust_lena", "TRUST LENA", "Believe the voice. Preserve the signal's memories and carry them into the final assault."),
            optionB = DecisionOption("destroy_signal", "TRUST ACTUAL", "Treat the voice as a breach construct. Cut the signal to nothing."),
        ),
        aftermath = listOf(
            CampaignLine("ACTUAL", "The breach core is exposed. This is the last operation."),
            CampaignLine("WRAITH", "One way or another, this ends tonight."),
            CampaignLine("SPECTER", "We're with you, Wraith. To the end."),
        ),
    )

    private val chapter12 = CampaignMission(
        number = 12,
        id = "extinction",
        title = "EXTINCTION",
        subtitle = "CHAPTER 12 — THE FINAL ASSAULT",
        location = "The Breach Core  /  Kestrel City",
        briefing = "The breach core has stopped hiding. It is pulling every creature in the zone into one last assault. " +
            "Rift Unit has one chance to end it. What is left of the truth, and who is still standing, will shape the ending.",
        objective = "Break through the breach core, destroy WARDEN PRIME and make the final choice.",
        intel = "The final operation contains a choice that determines the campaign ending.",
        palette = StagePalettes.EXTINCTION_CORE,
        levelLength = 4800f,
        objectiveType = ObjectiveType.BOSS,
        bossName = "WARDEN PRIME",
        bossHp = 52,
        mix = EnemyMix(stalker = 3, brute = 4, spitter = 4, elite = 4, bat = 2),
        pressure = 1.35f,
        threatLevel = 12,
        xpReward = 400,
        evidence = listOf(
            EvidenceSpot("ch12_core", 1300f, "Core Schematic", "The breach core is stable only while a human voice holds its frequency."),
            EvidenceSpot("ch12_empty", 3900f, "Empty Capsule", "Lena's capsule. It is open from the inside."),
        ),
        dialogue = listOf(
            CampaignLine("ACTUAL", "Once you cross that threshold, there may be no return."),
            CampaignLine("WRAITH", "There was no world to return to. Not since the first signal."),
            CampaignLine("PATCH", "We finish this together. Whatever you decide, Wraith, we're behind you."),
            CampaignLine("SPECTER", "Warden is down there. All of it is down there. Let's end this."),
        ),
        fieldDialogue = listOf(
            FieldLine(1300f, CampaignLine("SPECTER", "Everything in the zone is coming this way. Keep moving.")),
            FieldLine(2600f, CampaignLine("PATCH", "I'm still with you, Wraith. Don't you dare stop now.")),
            FieldLine(3600f, CampaignLine("ACTUAL", "The core is ahead. Make your choice count.")),
        ),
        decision = CampaignDecision(
            id = "ch12_final",
            prompt = "The core is open. Lena's voice is still inside. The choice is yours.",
            optionA = DecisionOption("seal_rift", "SEAL THE RIFT", "Close the breach for good. What is on the other side stays there."),
            optionB = DecisionOption("enter_rift", "ENTER THE RIFT", "Step through the core to find Lena and end the signal from within."),
        ),
        aftermath = listOf(
            CampaignLine("WRAITH", "It's done. Kestrel is quiet."),
            CampaignLine("PATCH", "We made it, Wraith. We actually made it."),
        ),
    )

    val missions: List<CampaignMission> = listOf(
        chapter1, chapter2, chapter3, chapter4, chapter5, chapter6,
        chapter7, chapter8, chapter9, chapter10, chapter11, chapter12,
    )

    fun mission(number: Int): CampaignMission? = missions.firstOrNull { it.number == number }

    fun nextChapter(number: Int): Int? = if (number in 1 until CHAPTER_COUNT) number + 1 else null

    fun isChapterUnlocked(chapter: Int, completed: Set<Int>): Boolean = chapter == 1 || chapter in completed || (chapter - 1) in completed

    fun totalEvidenceCount(): Int = missions.sumOf { it.evidence.size }

    data class DecisionOutcome(
        val addRescued: Set<String> = emptySet(),
        val addEvidence: Set<String> = emptySet(),
        val summary: String = "",
    )

    /** Applies the narrative consequence of a decision. Pure function; persisted by the caller. */
    fun decisionOutcome(decisionId: String, optionId: String): DecisionOutcome = when (decisionId) {
        "ch2_evac" -> when (optionId) {
            "evac_families" -> DecisionOutcome(addRescued = setOf("ash_families"), summary = "The families from the residential block are alive. They know the shelter tunnels.")
            "evac_clinic" -> DecisionOutcome(addEvidence = setOf("ch2_clinic"), summary = "The field clinic is safe. Its staff brought the first infection samples.")
            else -> DecisionOutcome()
        }
        "ch4_gate" -> when (optionId) {
            "hold_gate" -> DecisionOutcome(summary = "The gate held. SPECTER is missing outside the wire.")
            "open_gate" -> DecisionOutcome(addRescued = setOf("specter"), summary = "The gate opened under fire. SPECTER is back inside.")
            else -> DecisionOutcome()
        }
        "ch5_bunker" -> when (optionId) {
            "open_bunker" -> DecisionOutcome(addRescued = setOf("shelter_survivors", "patch"), summary = "Sixty civilians are with Rift Unit. PATCH stays with them.")
            "seal_bunker" -> DecisionOutcome(summary = "The bunker stays sealed. The survivors wait for a better day.")
            else -> DecisionOutcome()
        }
        "ch6_orders" -> when (optionId) {
            "trust_jonah" -> DecisionOutcome(addRescued = setOf("specter"), summary = "SPECTER copies the logs. The squad holds together.")
            "follow_actual" -> DecisionOutcome(summary = "The logs stay sealed. ACTUAL keeps control of the story.")
            else -> DecisionOutcome()
        }
        "ch9_convoy" -> when (optionId) {
            "stay_with_convoy" -> DecisionOutcome(addRescued = setOf("patch", "refugees"), summary = "PATCH brings the stragglers through. She is hurt but alive.")
            "extract_patch" -> DecisionOutcome(addRescued = setOf("refugees"), summary = "PATCH falls back on orders. The stragglers are lost at the bridge.")
            else -> DecisionOutcome()
        }
        "ch11_lena" -> when (optionId) {
            "trust_lena" -> DecisionOutcome(addEvidence = setOf("lena_memory"), summary = "You carry Lena's memories with you into the final assault.")
            "destroy_signal" -> DecisionOutcome(summary = "The voice is cut to silence. ACTUAL says nothing.")
            else -> DecisionOutcome()
        }
        "ch12_final" -> DecisionOutcome(summary = "The final choice has been made.")
        else -> DecisionOutcome()
    }

    data class CampaignEnding(
        val id: String,
        val title: String,
        val tone: String,
        val summary: String,
        val squadFate: String,
    )

    /** Resolves the campaign ending from decisions, evidence and rescued characters. */
    fun resolveEnding(
        decisions: Map<String, String>,
        evidenceCount: Int,
        rescued: Set<String>,
        allChaptersComplete: Boolean,
        corruption: Float = 0f,
        aftertraceCount: Int = 0,
        relationshipTrust: Int = 0,
        worldState: Set<String> = emptySet(),
    ): CampaignEnding {
        if (!allChaptersComplete) {
            return CampaignEnding(
                id = "unfinished",
                title = "OPERATION IN PROGRESS",
                tone = "UNRESOLVED",
                summary = "The campaign is not finished. The ending is not decided yet.",
                squadFate = "",
            )
        }
        val finalChoice = decisions["ch12_final"]
        val trustedLena = decisions["ch11_lena"] == "trust_lena"
        val patchAlive = "patch" in rescued || decisions["ch9_convoy"] == "stay_with_convoy" || decisions["ch5_bunker"] == "open_bunker"
        val specterAlive = "specter" in rescued || decisions["ch6_orders"] == "trust_jonah"
        val squadFate = buildString {
            append("PATCH: ").append(if (patchAlive) "alive" else "missing")
            append("  |  SPECTER: ").append(if (specterAlive) "alive" else "missing")
            append("  |  EVIDENCE: ").append(evidenceCount).append("/").append(totalEvidenceCount())
        }
        // Secret ending has highest priority when its conditions are met.
        val secretUnlocked = allChaptersComplete &&
            trustedLena &&
            evidenceCount >= totalEvidenceCount() - 2 &&
            aftertraceCount >= 5 &&
            corruption >= 40f &&
            relationshipTrust >= 5 &&
            ("patch" in rescued || "specter" in rescued) &&
            ("first_echo" in worldState || aftertraceCount >= 8)
        if (secretUnlocked) {
            return CampaignEnding(
                id = "first_echo",
                title = "THE FIRST ECHO",
                tone = "REVELATION",
                summary = "The Rift was never an invasion. It was a memory trying to return. " +
                    "Elias becomes the first stable bridge between the two sides, and the breach becomes a door.",
                squadFate = squadFate,
            )
        }
        return when {
            finalChoice == "seal_rift" && trustedLena && evidenceCount >= 14 && patchAlive -> CampaignEnding(
                id = "last_light",
                title = "LAST LIGHT",
                tone = "HOPE",
                summary = "The breach closes. Lena's voice holds the seam shut long enough for Elias to walk out. " +
                    "Rift Unit publishes the truth. Kestrel City begins to rebuild.",
                squadFate = squadFate,
            )
            finalChoice == "seal_rift" -> CampaignEnding(
                id = "cold_peace",
                title = "COLD PEACE",
                tone = "BITTERSWEET",
                summary = "The breach closes, but the truth stays buried. Kestrel City is saved. " +
                    "Nobody outside Sector 09 will ever know what it cost.",
                squadFate = squadFate,
            )
            finalChoice == "enter_rift" && trustedLena -> CampaignEnding(
                id = "other_side",
                title = "THE OTHER SIDE",
                tone = "MYSTERY",
                summary = "Elias steps through the core. The signal carries a name back to Rift Unit: his own. " +
                    "Somewhere beyond the breach, Lena is waiting.",
                squadFate = squadFate,
            )
            finalChoice == "enter_rift" -> CampaignEnding(
                id = "extinction",
                title = "EXTINCTION",
                tone = "DARK",
                summary = "Elias enters the core without the signal to guide him. The breach widens. " +
                    "Kestrel City is lost, and the Rift begins to spread.",
                squadFate = squadFate,
            )
            else -> CampaignEnding(
                id = "silence",
                title = "SILENCE",
                tone = "UNCERTAIN",
                summary = "The core falls quiet without a final decision. The signal remains, waiting in the dark.",
                squadFate = squadFate,
            )
        }
    }
}
