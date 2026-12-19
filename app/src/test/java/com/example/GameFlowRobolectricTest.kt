package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.game.AppScreen
import com.example.game.GameMode
import com.example.game.GameScene
import com.example.game.GameViewModel
import com.example.game.SaveRepository
import com.example.game.SoldierProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w800dp-h360dp-land")
class GameFlowRobolectricTest {
    private val dt = 1f / 60f
    private fun app(): Application = ApplicationProvider.getApplicationContext()

    @org.junit.Before
    fun clearLocalData() {
        ClearAppDataRule.clearAppData()
    }

    private fun deployBriefing(vm: GameViewModel, clicks: Int) {
        repeat(clicks) { vm.onBriefingNext() }
    }

    @Test
    fun campaignVictoryAwardsProgressPersistsUpgradesAndResumesCheckpoint() {
        val application = app()
        val vm = GameViewModel(application)
        // Fresh install opens on the cinematic introduction; skip it to reach the first briefing.
        assertEquals(AppScreen.CINEMATIC, vm.uiState.value.screen)
        vm.onSkipCinematic()
        assertEquals(AppScreen.BRIEFING, vm.uiState.value.screen)
        assertEquals(1, vm.uiState.value.selectedChapter)
        assertFalse(vm.uiState.value.campaign.started)

        vm.onRequestNewCampaign()
        assertEquals(AppScreen.BRIEFING, vm.uiState.value.screen)
        assertEquals(1, vm.uiState.value.selectedChapter)
        deployBriefing(vm, 6)
        assertEquals(AppScreen.MISSION, vm.uiState.value.screen)
        assertTrue(vm.uiState.value.pendingTutorial)
        vm.onTutorialDismiss()
        assertFalse(vm.uiState.value.pendingTutorial)
        assertTrue(vm.uiState.value.campaign.started)

        // Walk chapter 1 to the relay, keeping the route clear for a deterministic run.
        vm.onJoystickMove(1f)
        var frames = 0
        while (vm.uiState.value.screen == AppScreen.MISSION && frames < 1500) {
            vm.engine.enemies.clear()
            vm.tickFrame(dt)
            frames++
        }
        val afterVictory = vm.uiState.value
        assertEquals(AppScreen.AFTERMATH, afterVictory.screen)
        val outcome = afterVictory.outcome
        assertNotNull(outcome)
        assertTrue(outcome!!.victory)
        assertEquals(1, outcome.chapter)
        assertEquals(2, outcome.nextChapter)
        assertTrue(outcome.reward!!.xpAwarded >= 100)
        assertTrue(afterVictory.campaign.completedChapters.contains(1))
        assertEquals(2, afterVictory.campaign.chapter)
        assertTrue(afterVictory.campaign.unlockedChapters.contains(2))
        assertTrue(afterVictory.campaign.soldier.xp >= 100)
        assertTrue(afterVictory.campaign.soldier.points >= 1)
        assertTrue("Chapter 1 evidence is persisted", afterVictory.campaign.evidence.contains("ch1_log"))

        // Save file matches in-memory state.
        val repository = SaveRepository(application.filesDir)
        assertEquals(afterVictory.campaign, repository.loadCampaign().data)

        // Spend an upgrade point and verify it changes real bullet damage in the next chapter.
        val beforeSoldier = afterVictory.campaign.soldier
        vm.onUpgradeSoldier("WEAPON")
        val upgraded = vm.uiState.value.campaign.soldier
        assertEquals(beforeSoldier.weapon + 1, upgraded.weapon)
        assertEquals(beforeSoldier.points - 1, upgraded.points)
        assertTrue(upgraded.points >= 0)

        vm.onOutcomeContinue()
        assertEquals(AppScreen.BRIEFING, vm.uiState.value.screen)
        assertEquals(2, vm.uiState.value.selectedChapter)
        // Chapter 2 briefing has four lines + DEPLOY.
        deployBriefing(vm, 5)
        assertEquals(AppScreen.MISSION, vm.uiState.value.screen)
        assertEquals(2, vm.engine.chapter)
        assertEquals(GameMode.CAMPAIGN, vm.engine.mode)

        vm.onShootButtonChanged(true)
        vm.tickFrame(dt)
        vm.onShootButtonChanged(false)
        assertEquals(1 + upgraded.weapon, vm.engine.bullets.first().damage)

        // Advance into chapter 2, trigger a checkpoint, pause the app and rebuild the ViewModel.
        vm.onJoystickMove(1f)
        frames = 0
        while (vm.uiState.value.campaign.checkpointX < 700f && frames < 600) {
            vm.engine.enemies.clear()
            vm.tickFrame(dt)
            frames++
        }
        assertTrue("Checkpoint must be saved while advancing", vm.uiState.value.campaign.checkpointX >= 700f)
        vm.onAppPaused()
        val savedCheckpoint = vm.uiState.value.campaign

        val vm2 = GameViewModel(application)
        assertEquals(AppScreen.MAIN_MENU, vm2.uiState.value.screen)
        assertTrue(vm2.uiState.value.campaign.started)
        assertEquals(savedCheckpoint.chapter, vm2.uiState.value.campaign.chapter)
        assertEquals(savedCheckpoint.checkpointX, vm2.uiState.value.campaign.checkpointX, 0.01f)

        vm2.onContinueCampaign()
        assertEquals(AppScreen.MISSION, vm2.uiState.value.screen)
        assertEquals(2, vm2.engine.chapter)
        assertEquals(savedCheckpoint.checkpointX, vm2.engine.player.x, 0.01f)
        assertEquals(upgraded.weapon, vm2.uiState.value.campaign.soldier.weapon)

        // Finish the chapter 2 escort from the checkpoint.
        vm2.onJoystickMove(1f)
        frames = 0
        while (vm2.uiState.value.screen == AppScreen.MISSION && frames < 4200) {
            vm2.engine.enemies.clear()
            vm2.tickFrame(dt)
            frames++
        }
        val escortOutcome = vm2.uiState.value.outcome
        assertNotNull(escortOutcome)
        assertTrue(escortOutcome!!.victory)
        assertEquals("ch2_evac", escortOutcome.decision?.id)

        // Decision: XP does not continue until a choice is made.
        vm2.onOutcomeContinue()
        assertEquals(AppScreen.AFTERMATH, vm2.uiState.value.screen)
        vm2.onChooseDecision("evac_families")
        val chosen = vm2.uiState.value
        assertEquals("evac_families", chosen.campaign.decisions["ch2_evac"])
        assertTrue(chosen.campaign.rescued.contains("ash_families"))
        assertEquals("evac_families", chosen.outcome!!.decisionChosen)
        assertTrue(chosen.outcome!!.decisionSummary.isNotBlank())
        assertEquals(chosen.campaign, repository.loadCampaign().data)

        vm2.onOutcomeContinue()
        assertEquals(AppScreen.BRIEFING, vm2.uiState.value.screen)
        assertEquals(3, vm2.uiState.value.selectedChapter)
    }

    @Test
    fun endlessRunRecordsSeparateHighScoresAndNeverTouchesCampaignSave() {
        val application = app()
        val vm = GameViewModel(application)
        vm.onSkipCinematic()
        // Create a campaign checkpoint first.
        vm.onRequestNewCampaign()
        deployBriefing(vm, 6)
        vm.onTutorialDismiss()
        vm.onJoystickMove(1f)
        var frames = 0
        while (vm.uiState.value.campaign.checkpointX < 700f && frames < 600) {
            vm.engine.enemies.clear()
            vm.tickFrame(dt)
            frames++
        }
        vm.onTogglePause()
        vm.onQuitToMenu()
        val campaignBefore = vm.uiState.value.campaign
        val repository = SaveRepository(application.filesDir)
        val campaignFileBefore = repository.campaignFile().readText()

        vm.onEndlessStart()
        assertEquals(AppScreen.MISSION, vm.uiState.value.screen)
        assertEquals(GameMode.ENDLESS, vm.engine.mode)
        vm.onJoystickMove(0f)
        frames = 0
        var sawWave = false
        while (vm.uiState.value.screen == AppScreen.MISSION && vm.engine.scene == GameScene.DESERT_LEVEL && frames < 60 * 40) {
            vm.tickFrame(dt)
            if (vm.engine.wave >= 1) sawWave = true
            if (vm.engine.enemies.isNotEmpty()) {
                // Kill the wave quickly by weakening nearby enemies through real bullets later; here damage the player to finish the test.
                if (frames > 300) vm.engine.applyDamageToPlayer(60, knockRight = false)
            }
            frames++
        }
        assertTrue(sawWave)
        assertEquals(GameScene.GAME_OVER, vm.engine.scene)
        val state = vm.uiState.value
        val result = state.outcome?.endlessResult
        assertNotNull("Endless run must end with a result summary", result)
        assertTrue(result!!.score >= 0)
        assertTrue(result.wave >= 1)
        assertTrue(result.timeSeconds > 0f)
        assertEquals(1, state.endless.totalRuns)
        assertTrue(state.endless.bestWave >= 1)
        // Campaign untouched.
        assertEquals(campaignBefore, state.campaign)
        assertEquals(campaignFileBefore, repository.campaignFile().readText())
        assertEquals(1, repository.loadEndless().data.totalRuns)

        vm.onEndlessStart()
        assertEquals(AppScreen.MISSION, vm.uiState.value.screen)
        assertEquals(0, vm.engine.wave)
        assertEquals(0, vm.engine.score)
        vm.onQuitToMenu()
        assertEquals(AppScreen.MAIN_MENU, vm.uiState.value.screen)
    }

    @Test
    fun newCampaignRequiresConfirmationOnceProgressExists() {
        val application = app()
        val vm = GameViewModel(application)
        vm.onSkipCinematic()
        vm.onRequestNewCampaign()
        deployBriefing(vm, 6)
        vm.onTutorialDismiss()
        vm.onQuitToMenu()

        // Now progress exists: New Campaign must ask before resetting.
        vm.onRequestNewCampaign()
        assertTrue(vm.uiState.value.showNewCampaignConfirm)
        assertEquals(AppScreen.MAIN_MENU, vm.uiState.value.screen)
        vm.onCancelNewCampaign()
        assertFalse(vm.uiState.value.showNewCampaignConfirm)
        assertTrue(vm.uiState.value.campaign.started)

        vm.onRequestNewCampaign()
        vm.onConfirmNewCampaign()
        assertFalse(vm.uiState.value.showNewCampaignConfirm)
        assertEquals(AppScreen.BRIEFING, vm.uiState.value.screen)
        assertEquals(1, vm.uiState.value.campaign.chapter)
        assertEquals(0, vm.uiState.value.campaign.completedCount)
        assertEquals(SoldierProgress(), vm.uiState.value.campaign.soldier)
    }
}
