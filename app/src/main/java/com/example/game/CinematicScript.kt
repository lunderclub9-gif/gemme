package com.example.game

/**
 * Timeline, subtitles and text plates for RIFT RUNNER's opening cinematic.
 * Pure data so the film can be tested without UI or audio hardware.
 */
enum class CinematicScene { DARKNESS, FALL, NIGHTMARE, ELIAS, SIGNAL, TITLE }

enum class CinematicCueStyle { NARRATION, RADIO, ELIAS, EMERGENCY, SYSTEM }

data class CinematicCue(
    val start: Float,
    val end: Float,
    val style: CinematicCueStyle,
    val speaker: String,
    val text: String,
)

data class CinematicPlate(
    val id: String,
    val start: Float,
    val end: Float,
    val title: String,
    val subtitle: String = "",
)

object CinematicScript {
    const val DARKNESS_END = 5f
    const val FALL_END = 20f
    const val NIGHTMARE_END = 30f
    const val ELIAS_END = 45f
    const val SIGNAL_END = 66f
    const val TOTAL_DURATION = 73f

    // Scene 5 story beats (used by art, subtitles and score).
    const val SIGNAL_MATCH_START = 53.9f
    const val SIGNAL_MATCH_END = 60.2f
    const val SIGNAL_PAUSE_START = 55.4f
    const val SIGNAL_PAUSE_END = 57.0f
    const val DEPLOY_LINE_START = 63.7f

    // Scene 6 title beats.
    const val LOGO_START = 66.35f
    const val TAGLINE_1_START = 67.9f
    const val TAGLINE_2_START = 68.9f
    const val TAGLINE_3_START = 69.9f
    const val TITLE_FADE_START = 72.2f

    val plates: List<CinematicPlate> = listOf(
        CinematicPlate("year", 0.9f, 2.6f, "YEAR 2049"),
        CinematicPlate("location", 2.8f, 4.7f, "KESTREL CITY — SECTOR 09"),
        CinematicPlate("name", 30.9f, 34.4f, "ELIAS VOSS"),
        CinematicPlate("callsign", 31.7f, 34.4f, "CALLSIGN: WRAITH", "RIFT UNIT // SPECIAL OPERATIONS"),
    )

    val taglines: List<Pair<Float, String>> = listOf(
        TAGLINE_1_START to "ONE SIGNAL.",
        TAGLINE_2_START to "ONE MISSION.",
        TAGLINE_3_START to "NO WAY BACK.",
    )

    val cues: List<CinematicCue> = listOf(
        // Scene 2 — narration
        CinematicCue(5.6f, 9.2f, CinematicCueStyle.NARRATION, "NARRATION", "KESTREL CITY. THE CROWN OF THE NEW CENTURY."),
        CinematicCue(9.6f, 13.4f, CinematicCueStyle.NARRATION, "NARRATION", "THEN THE RIFT BREACH TORE REALITY OPEN."),
        CinematicCue(13.8f, 19.3f, CinematicCueStyle.NARRATION, "NARRATION", "IN ONE NIGHT, A MILLION LIVES BECAME A QUARANTINE ZONE."),
        // Scene 3 — collapsing perimeter
        CinematicCue(21.0f, 24.0f, CinematicCueStyle.EMERGENCY, "RADIO // EMERGENCY BAND", "ALL UNITS — PERIMETER IS BREACHING. FALL BACK."),
        CinematicCue(25.1f, 27.5f, CinematicCueStyle.EMERGENCY, "RADIO // EMERGENCY BAND", "FALL BACK. FALL—"),
        CinematicCue(28.2f, 29.8f, CinematicCueStyle.SYSTEM, "SYSTEM", "SIGNAL LOST."),
        // Scene 4 — hero narration
        CinematicCue(40.6f, 44.4f, CinematicCueStyle.NARRATION, "NARRATION", "HE WALKED OUT OF THE BREACH ONCE. NOW IT IS CALLING HIM BACK."),
        // Scene 5 — the last signal
        CinematicCue(45.5f, 50.0f, CinematicCueStyle.RADIO, "RADIO", "Rift Unit, do you copy? We have an unidentified transmission from Sector 09."),
        CinematicCue(50.4f, 52.0f, CinematicCueStyle.ELIAS, "ELIAS VOSS", "Repeat the source."),
        CinematicCue(52.4f, 55.4f, CinematicCueStyle.RADIO, "RADIO", "Signal identification... Lena Voss."),
        CinematicCue(56.8f, 60.4f, CinematicCueStyle.ELIAS, "ELIAS VOSS", "That's impossible. She's been missing since the breach."),
        CinematicCue(60.8f, 63.4f, CinematicCueStyle.RADIO, "RADIO", "Commander requests immediate deployment."),
        CinematicCue(63.7f, 66.0f, CinematicCueStyle.ELIAS, "ELIAS VOSS", "I'm going in."),
    )

    fun sceneAt(t: Float): CinematicScene = when {
        t < DARKNESS_END -> CinematicScene.DARKNESS
        t < FALL_END -> CinematicScene.FALL
        t < NIGHTMARE_END -> CinematicScene.NIGHTMARE
        t < ELIAS_END -> CinematicScene.ELIAS
        t < SIGNAL_END -> CinematicScene.SIGNAL
        else -> CinematicScene.TITLE
    }

    fun cueAt(t: Float): CinematicCue? = cues.firstOrNull { t >= it.start && t < it.end }

    fun isFinished(t: Float): Boolean = t >= TOTAL_DURATION
}
