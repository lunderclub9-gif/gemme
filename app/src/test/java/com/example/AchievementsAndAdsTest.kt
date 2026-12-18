package com.example

import com.example.game.Achievements
import com.example.game.AdPolicy
import com.example.game.CampaignSave
import com.example.game.DisabledAdGate
import com.example.game.EndlessSave
import com.example.game.SoldierProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AchievementsAndAdsTest {
    @Test
    fun achievementsUnlockFromTrackedStats() {
        val fresh = Achievements.evaluate(CampaignSave(), EndlessSave())
        assertTrue(fresh.none { it.unlocked })

        val campaign = CampaignSave(
            started = true,
            missionsCompleted = 1,
            completedChapters = setOf(1),
            evidence = (1..10).map { "ev_$it" }.toSet(),
            perfectExtractions = 1,
            soldier = SoldierProgress(xp = 1200, level = 5, points = 3),
        )
        val endless = EndlessSave(bestWave = 5, bestTimeSeconds = 135f, highScore = 4200, bestKills = 30)
        val evaluated = Achievements.evaluate(campaign, endless)
        val unlocked = evaluated.filter { it.unlocked }.map { it.id }.toSet()
        assertTrue(Achievements.FIRST_DEPLOYMENT in unlocked)
        assertTrue(Achievements.FIRST_VICTORY in unlocked)
        assertTrue(Achievements.SURVIVOR in unlocked)
        assertTrue(Achievements.EVIDENCE_HUNTER in unlocked)
        assertTrue(Achievements.PERFECT_EXTRACTION in unlocked)
        assertTrue(Achievements.ENDLESS_SURVIVOR in unlocked)
        assertTrue(Achievements.VETERAN in unlocked)
        assertFalse(Achievements.RIFT_CLOSED in unlocked)

        val (synced, newly) = Achievements.sync(campaign, endless)
        assertEquals(7, newly.size)
        assertEquals(unlocked, synced.achievements)

        val (again, secondPass) = Achievements.sync(synced, endless)
        assertTrue("Already unlocked achievements must not repeat", secondPass.isEmpty())
        assertEquals(synced, again)
    }

    @Test
    fun adPolicyNeverBreaksGameplayRules() {
        // No interstitial in the first chapters.
        assertFalse(AdPolicy.isNaturalChapterTransition(1))
        assertFalse(AdPolicy.isNaturalChapterTransition(2))
        assertTrue(AdPolicy.isNaturalChapterTransition(3))
        assertTrue(AdPolicy.isNaturalChapterTransition(6))
        assertFalse(AdPolicy.canShowInterstitial(2, 0L, 1_000_000L))
        assertTrue(AdPolicy.canShowInterstitial(3, 0L, 1_000_000L))
        // Ten minute minimum gap.
        val shownAt = 1_000_000L
        assertFalse(AdPolicy.canShowInterstitial(6, shownAt, shownAt + 60_000L))
        assertTrue(AdPolicy.canShowInterstitial(6, shownAt, shownAt + 10 * 60 * 1000L))
        // Clock rollback must not open an ad.
        assertFalse(AdPolicy.canShowInterstitial(6, shownAt, shownAt - 5_000L))
    }

    @Test
    fun adsAreDisabledByDefaultSoNothingIsEverShown() {
        assertFalse(DisabledAdGate.adsEnabled)
        assertFalse(DisabledAdGate.onChapterCompleted(3, 1_000_000L))
        assertFalse(DisabledAdGate.onChapterCompleted(6, 9_000_000L))
    }
}
