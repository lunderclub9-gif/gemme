package com.example.game

/**
 * Offline narrative content for RIFT RUNNER's military sci-fi campaign.
 * Kept separate from the simulation engine so story content is cheap to load and easy to test.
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

data class CampaignMission(
    val number: Int,
    val id: String,
    val title: String,
    val location: String,
    val briefing: String,
    val objective: String,
    val intel: String,
    val dialogue: List<CampaignLine>,
)

object RiftCampaign {
    const val TITLE = "RIFT RUNNER: EXTINCTION"
    const val YEAR = 2049

    val protagonist = CampaignCharacter(
        name = "Elias Voss",
        callsign = "WRAITH",
        role = "Former special operations scout",
        biography = "A quiet reconnaissance specialist who survived the first Rift incident. " +
            "He returns to the quarantine zone after a distress signal carries the voice of his missing sister.",
    )

    val squad = listOf(
        CampaignCharacter(
            name = "Mara Velez",
            callsign = "PATCH",
            role = "Combat medic and field engineer",
            biography = "Keeps the squad alive and can repair field equipment under fire.",
        ),
        CampaignCharacter(
            name = "Jonah Reed",
            callsign = "SPECTER",
            role = "Reconnaissance and marksman",
            biography = "A patient observer who distrusts the official story behind the Rift.",
        ),
        CampaignCharacter(
            name = "Commander Imani Okafor",
            callsign = "ACTUAL",
            role = "Rift Unit command",
            biography = "Coordinates the operation from a mobile command post and knows more than she admits.",
        ),
    )

    val missions = listOf(
        CampaignMission(
            number = 1,
            id = "last_signal",
            title = "THE LAST SIGNAL",
            location = "Sector 9 — Kestrel City",
            briefing = "2049. Thirty-six hours after the first breach, Kestrel City has gone silent. " +
                "A military distress beacon is still transmitting from the quarantine zone.",
            objective = "Reach the evacuation relay and identify the source of the signal.",
            intel = "The beacon's access code belongs to a Rift Unit team officially listed as lost.",
            dialogue = listOf(
                CampaignLine("ACTUAL", "Wraith, this is Actual. Your drop point is inside the quarantine line."),
                CampaignLine("WRAITH", "The city is empty. No evacuation traffic. No friendly transponders."),
                CampaignLine("PATCH", "I'm reading movement under the street. Multiple contacts. They're closing fast."),
                CampaignLine("ACTUAL", "Your orders are simple: reach the relay, recover its data, and get out."),
                CampaignLine("WRAITH", "Actual... that distress signal is using my sister's call sign."),
            ),
        ),
        CampaignMission(
            number = 2,
            id = "project_zero",
            title = "PROJECT ZERO",
            location = "Blackridge Research Annex",
            briefing = "The relay points to a sealed military research site beneath the city.",
            objective = "Enter the annex and recover the original breach experiment logs.",
            intel = "The first Rift signature was recorded weeks before the public emergency.",
            dialogue = listOf(
                CampaignLine("SPECTER", "This place was evacuated from the inside. Look at the blast doors."),
                CampaignLine("PATCH", "These containment marks are military. They knew what was down here."),
            ),
        ),
        CampaignMission(
            number = 3,
            id = "no_way_back",
            title = "NO WAY BACK",
            location = "Iron Gate Forward Base",
            briefing = "A surviving garrison is holding the last road out of the city.",
            objective = "Defend the base long enough to launch its evacuation convoy.",
            intel = "A friendly IFF signal appears inside the hostile perimeter.",
            dialogue = listOf(
                CampaignLine("ACTUAL", "The convoy is your priority. Do not let the gate fall."),
                CampaignLine("WRAITH", "Then send everything you've got. We're holding this line."),
            ),
        ),
        CampaignMission(
            number = 4,
            id = "silent_zone",
            title = "THE SILENT ZONE",
            location = "Northline Listening Station",
            briefing = "The source of the signal lies beyond a frozen communications dead zone.",
            objective = "Restore the listening station and trace the voice beneath the interference.",
            intel = "The signal responds to Wraith's voice before he transmits.",
            dialogue = listOf(
                CampaignLine("PATCH", "Radio's dead. I can still hear someone counting down."),
                CampaignLine("WRAITH", "Nobody answers that voice. We find the source and leave."),
            ),
        ),
        CampaignMission(
            number = 5,
            id = "extinction",
            title = "EXTINCTION",
            location = "The First Breach",
            briefing = "The recovered logs reveal a human-made trigger at the heart of the invasion.",
            objective = "Reach the breach core and decide the fate of the remaining evacuation fleet.",
            intel = "The final operation contains a choice that determines the campaign ending.",
            dialogue = listOf(
                CampaignLine("ACTUAL", "Once you cross that threshold, there may be no return."),
                CampaignLine("WRAITH", "There was no world to return to. Not since the first signal."),
            ),
        ),
    )

    fun mission(number: Int): CampaignMission? = missions.firstOrNull { it.number == number }
}
