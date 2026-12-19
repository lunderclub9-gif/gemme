package com.example

import com.example.game.EnemyType
import com.example.game.ObjectiveType
import com.example.game.RiftCampaign
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RiftCampaignTest {
    @Test
    fun campaignHasTwelveOrderedChapters() {
        assertEquals(12, RiftCampaign.missions.size)
        assertEquals(12, RiftCampaign.CHAPTER_COUNT)
        assertEquals((1..12).toList(), RiftCampaign.missions.map { it.number })
        assertEquals(12, RiftCampaign.missions.map { it.id }.distinct().size)
        assertEquals(12, RiftCampaign.missions.map { it.title }.distinct().size)
        assertEquals(12, RiftCampaign.missions.map { it.palette.motif to it.palette.skyTop }.distinct().size)
    }

    @Test
    fun customProtagonistAndSquadHaveDistinctCallsigns() {
        assertEquals("Elias Voss", RiftCampaign.protagonist.name)
        assertEquals("WRAITH", RiftCampaign.protagonist.callsign)
        assertEquals("Lena Voss", RiftCampaign.lena.name)
        val callsigns = (RiftCampaign.squad + RiftCampaign.protagonist).map { it.callsign }
        assertEquals(callsigns.size, callsigns.distinct().size)
    }

    @Test
    fun openingChapterTitleAndBriefingMatchTheStorySpec() {
        val first = RiftCampaign.mission(1)
        assertNotNull(first)
        assertEquals("THE LAST SIGNAL", first!!.title)
        assertTrue(first.briefing.contains("Kestrel City"))
        assertTrue(first.dialogue.size >= 4)
        assertTrue(first.dialogue.all { it.speaker.isNotBlank() && it.text.isNotBlank() })
    }

    @Test
    fun chaptersUseVariedObjectiveTypesNotIdenticalMissions() {
        val types = RiftCampaign.missions.map { it.objectiveType }.toSet()
        assertEquals(setOf(ObjectiveType.REACH, ObjectiveType.ELIMINATE, ObjectiveType.SURVIVE, ObjectiveType.BOSS, ObjectiveType.ESCORT), types)
        assertTrue(RiftCampaign.missions.count { it.objectiveType == ObjectiveType.BOSS } >= 3)
        assertTrue(RiftCampaign.missions.count { it.objectiveType == ObjectiveType.ESCORT } >= 2)
        assertTrue(RiftCampaign.missions.all { it.briefing.isNotBlank() && it.objective.isNotBlank() && it.intel.isNotBlank() })
        assertTrue(RiftCampaign.missions.all { it.aftermath.isNotEmpty() && it.fieldDialogue.isNotEmpty() })
        assertTrue(RiftCampaign.missions.all { it.evidence.isNotEmpty() })
    }

    @Test
    fun enemyRosterUnlocksProgressivelyAcrossChapters() {
        val typesIn = { chapter: Int ->
            val mix = RiftCampaign.mission(chapter)!!.mix
            EnemyType.values().filter { mix.weightFor(it) > 0 }.toSet()
        }
        assertEquals(setOf(EnemyType.SCORPION, EnemyType.MUTANT_BAT), typesIn(1))
        assertTrue(EnemyType.STALKER in typesIn(2))
        assertTrue(EnemyType.BRUTE in typesIn(3))
        assertTrue(EnemyType.SPITTER in typesIn(3))
        assertTrue(EnemyType.ELITE in typesIn(6))
        assertEquals(0, RiftCampaign.mission(3)!!.mix.weightFor(EnemyType.BOSS))
    }

    @Test
    fun storyDecisionsAndEndingsResolveFromPlayerChoices() {
        assertEquals(7, RiftCampaign.missions.mapNotNull { it.decision }.map { it.id }.distinct().size)
        assertEquals("ch12_final", RiftCampaign.mission(12)!!.decision!!.id)
        assertFalse(RiftCampaign.resolveEnding(emptyMap(), 0, emptySet(), allChaptersComplete = false).id == "last_light")

        val best = RiftCampaign.resolveEnding(
            decisions = mapOf("ch11_lena" to "trust_lena", "ch12_final" to "seal_rift"),
            evidenceCount = 16,
            rescued = setOf("patch", "specter", "refugees"),
            allChaptersComplete = true,
        )
        assertEquals("last_light", best.id)

        val cold = RiftCampaign.resolveEnding(
            decisions = mapOf("ch11_lena" to "destroy_signal", "ch12_final" to "seal_rift"),
            evidenceCount = 4,
            rescued = emptySet(),
            allChaptersComplete = true,
        )
        assertEquals("cold_peace", cold.id)

        val other = RiftCampaign.resolveEnding(
            decisions = mapOf("ch11_lena" to "trust_lena", "ch12_final" to "enter_rift"),
            evidenceCount = 12,
            rescued = setOf("patch"),
            allChaptersComplete = true,
        )
        assertEquals("other_side", other.id)

        val dark = RiftCampaign.resolveEnding(
            decisions = mapOf("ch11_lena" to "destroy_signal", "ch12_final" to "enter_rift"),
            evidenceCount = 2,
            rescued = emptySet(),
            allChaptersComplete = true,
        )
        assertEquals("extinction", dark.id)
    }

    @Test
    fun decisionOutcomeRecordsRescuedCharacters() {
        assertTrue("specter" in RiftCampaign.decisionOutcome("ch4_gate", "open_gate").addRescued)
        assertTrue("shelter_survivors" in RiftCampaign.decisionOutcome("ch5_bunker", "open_bunker").addRescued)
        assertTrue("patch" in RiftCampaign.decisionOutcome("ch9_convoy", "stay_with_convoy").addRescued)
        assertTrue(RiftCampaign.decisionOutcome("ch9_convoy", "extract_patch").summary.isNotBlank())
    }

    @Test
    fun chapterUnlockAndNextChapterRulesWork() {
        assertTrue(RiftCampaign.isChapterUnlocked(1, emptySet()))
        assertFalse(RiftCampaign.isChapterUnlocked(2, emptySet()))
        assertTrue(RiftCampaign.isChapterUnlocked(2, setOf(1)))
        assertTrue(RiftCampaign.isChapterUnlocked(1, setOf(1)))
        assertEquals(2, RiftCampaign.nextChapter(1))
        assertEquals(null, RiftCampaign.nextChapter(12))
    }

    @Test
    fun missionLookupReturnsNullForUnknownChapter() {
        assertEquals(null, RiftCampaign.mission(99))
        assertEquals(null, RiftCampaign.mission(0))
    }
}
