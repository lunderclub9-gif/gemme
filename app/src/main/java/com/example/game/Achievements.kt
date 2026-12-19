package com.example.game

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progressText: String,
)

/**
 * Local achievements. Every achievement maps to a value that is genuinely tracked in the saves.
 */
object Achievements {
    const val FIRST_DEPLOYMENT = "first_deployment"
    const val FIRST_VICTORY = "first_victory"
    const val SURVIVOR = "survivor"
    const val EVIDENCE_HUNTER = "evidence_hunter"
    const val PERFECT_EXTRACTION = "perfect_extraction"
    const val ENDLESS_SURVIVOR = "endless_survivor"
    const val VETERAN = "veteran"
    const val RIFT_CLOSED = "rift_closed"

    fun evaluate(campaign: CampaignSave, endless: EndlessSave): List<Achievement> = listOf(
        Achievement(
            FIRST_DEPLOYMENT,
            "FIRST DEPLOYMENT",
            "Enter the Kestrel City quarantine zone.",
            campaign.started,
            if (campaign.started) "Deployed" else "Not deployed",
        ),
        Achievement(
            FIRST_VICTORY,
            "FIRST VICTORY",
            "Complete any campaign chapter.",
            campaign.missionsCompleted >= 1,
            "${campaign.missionsCompleted.coerceAtMost(1)}/1 chapter",
        ),
        Achievement(
            SURVIVOR,
            "SURVIVOR",
            "Reach wave 5 in Endless Survival.",
            endless.bestWave >= 5,
            "Best wave ${endless.bestWave}/5",
        ),
        Achievement(
            EVIDENCE_HUNTER,
            "EVIDENCE HUNTER",
            "Discover 10 pieces of evidence in the campaign.",
            campaign.evidence.size >= 10,
            "${campaign.evidence.size.coerceAtMost(10)}/10 evidence",
        ),
        Achievement(
            PERFECT_EXTRACTION,
            "PERFECT EXTRACTION",
            "Complete a campaign chapter without taking damage.",
            campaign.perfectExtractions >= 1,
            "${campaign.perfectExtractions.coerceAtMost(1)}/1 clean chapter",
        ),
        Achievement(
            ENDLESS_SURVIVOR,
            "ENDLESS SURVIVOR",
            "Survive 120 seconds in a single Endless run.",
            endless.bestTimeSeconds >= 120f,
            "${endless.bestTimeSeconds.toInt().coerceAtMost(120)}/120 s",
        ),
        Achievement(
            VETERAN,
            "VETERAN",
            "Reach soldier level 5.",
            campaign.soldier.level >= 5,
            "Level ${campaign.soldier.level.coerceAtMost(5)}/5",
        ),
        Achievement(
            RIFT_CLOSED,
            "RIFT CLOSED",
            "Complete all 12 campaign chapters.",
            campaign.completedChapters.size >= RiftCampaign.CHAPTER_COUNT,
            "${campaign.completedChapters.size.coerceAtMost(RiftCampaign.CHAPTER_COUNT)}/${RiftCampaign.CHAPTER_COUNT} chapters",
        ),
    )

    /** Returns the campaign save with any newly earned achievement IDs recorded. */
    fun sync(campaign: CampaignSave, endless: EndlessSave): Pair<CampaignSave, List<Achievement>> {
        val evaluated = evaluate(campaign, endless)
        val unlockedNow = evaluated.filter { it.unlocked }.map { it.id }.toSet()
        val newly = evaluated.filter { it.unlocked && it.id !in campaign.achievements }
        val updated = if (unlockedNow == campaign.achievements) campaign
        else campaign.copy(achievements = campaign.achievements + unlockedNow)
        return updated to newly
    }
}
