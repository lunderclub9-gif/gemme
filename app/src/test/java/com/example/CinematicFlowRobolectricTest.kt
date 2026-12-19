package com.example

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.example.game.AppScreen
import com.example.game.GameViewModel
import com.example.game.SaveRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w800dp-h360dp-land")
class CinematicFlowRobolectricTest {
    private fun app(): Application = ApplicationProvider.getApplicationContext()

    @org.junit.Before
    fun clearLocalData() {
        ClearAppDataRule.clearAppData()
    }

    private fun advance(vm: GameViewModel, seconds: Float) {
        val frames = (seconds * 60f).toInt()
        repeat(frames) { vm.tickFrame(1f / 60f) }
    }

    @Test
    fun firstLaunchShowsCinematicAndSkipOpensFirstBriefingOnce() {
        val application = app()
        val vm = GameViewModel(application)
        assertEquals(AppScreen.CINEMATIC, vm.uiState.value.screen)
        assertFalse(vm.uiState.value.settings.introSeen)
        assertEquals(0f, vm.cinematicTime, 0.0001f)

        vm.onSkipCinematic()
        assertEquals(AppScreen.BRIEFING, vm.uiState.value.screen)
        assertEquals(1, vm.uiState.value.selectedChapter)
        assertTrue(vm.uiState.value.settings.introSeen)
        assertTrue("Watched state must be stored locally", SaveRepository(application.filesDir).loadSettings().data.introSeen)

        // Next session opens on the main menu, not on the film again.
        val vm2 = GameViewModel(application)
        assertEquals(AppScreen.MAIN_MENU, vm2.uiState.value.screen)
        // Starting a campaign does not replay an intro that was already watched.
        vm2.onRequestNewCampaign()
        assertEquals(AppScreen.BRIEFING, vm2.uiState.value.screen)
        assertEquals(1, vm2.uiState.value.selectedChapter)
        // Continue Campaign never opens the cinematic.
        vm2.onContinueCampaign()
        assertTrue(vm2.uiState.value.screen != AppScreen.CINEMATIC)
    }

    @Test
    fun cinematicPlaysThroughAllScenesThenOpensBriefing() {
        val vm = GameViewModel(app())
        assertEquals(AppScreen.CINEMATIC, vm.uiState.value.screen)
        var sawFallNarration = false
        var sawLenaLine = false
        var sawGoingIn = false
        var frames = 0
        while (vm.uiState.value.screen == AppScreen.CINEMATIC && frames < 60 * 80) {
            vm.tickFrame(1f / 60f)
            val cue = vm.uiState.value.cinematicCue
            if (cue?.text?.contains("RIFT BREACH") == true) sawFallNarration = true
            if (cue?.text?.contains("Lena Voss") == true) sawLenaLine = true
            if (cue?.text == "I'm going in.") sawGoingIn = true
            frames++
        }
        assertEquals(AppScreen.BRIEFING, vm.uiState.value.screen)
        assertEquals(73f, vm.cinematicTime, 0.01f)
        assertTrue("Film must play for its full duration", frames >= 60 * 73 - 2)
        assertTrue(sawFallNarration)
        assertTrue("Signal identification subtitle must appear", sawLenaLine)
        assertTrue(sawGoingIn)
        assertTrue(vm.uiState.value.settings.introSeen)
        assertNull(vm.uiState.value.cinematicCue)
    }

    @Test
    fun pauseAndAppInterruptionFreezeTheFilm() {
        val vm = GameViewModel(app())
        advance(vm, 2f)
        val beforePause = vm.cinematicTime
        assertTrue(beforePause > 1.5f)
        vm.onToggleCinematicPause()
        assertTrue(vm.uiState.value.cinematicPaused)
        advance(vm, 2f)
        assertEquals(beforePause, vm.cinematicTime, 0.0001f)
        vm.onToggleCinematicPause()
        assertFalse(vm.uiState.value.cinematicPaused)
        advance(vm, 1f)
        assertTrue(vm.cinematicTime > beforePause + 0.5f)

        val beforeAppPause = vm.cinematicTime
        vm.onAppPaused()
        advance(vm, 2f)
        assertEquals(beforeAppPause, vm.cinematicTime, 0.0001f)
        vm.onAppResumed()
        advance(vm, 1f)
        assertTrue(vm.cinematicTime > beforeAppPause + 0.5f)
        assertEquals(AppScreen.CINEMATIC, vm.uiState.value.screen)
    }

    @Test
    fun replayFromMenuReturnsToMenuAndMuteIsPersisted() {
        val application = app()
        val vm = GameViewModel(application)
        vm.onSkipCinematic()
        // Briefing -> back to the main menu.
        assertTrue(vm.onBackPressed())
        assertEquals(AppScreen.MAIN_MENU, vm.uiState.value.screen)
        // Replay from the menu.
        vm.onOpenCinematic()
        assertEquals(AppScreen.CINEMATIC, vm.uiState.value.screen)
        assertTrue(vm.uiState.value.cinematicReturnsToMenu)
        // Mute during the film applies and persists immediately.
        assertFalse(vm.uiState.value.settings.muted)
        vm.onToggleMute()
        assertTrue(vm.uiState.value.settings.muted)
        assertTrue(SaveRepository(application.filesDir).loadSettings().data.muted)
        vm.onSkipCinematic()
        assertEquals(AppScreen.MAIN_MENU, vm.uiState.value.screen)
        // Watching or replaying the film never touches campaign save data.
        assertFalse(SaveRepository(application.filesDir).loadCampaign().data.started)
        // A new session with the saved settings still opens on the main menu.
        assertEquals(AppScreen.MAIN_MENU, GameViewModel(application).uiState.value.screen)
    }

    @Test
    fun backPressResumesWhenPausedOtherwiseSkips() {
        val vm = GameViewModel(app())
        advance(vm, 1f)
        vm.onToggleCinematicPause()
        assertTrue(vm.uiState.value.cinematicPaused)
        assertTrue(vm.onBackPressed())
        assertFalse(vm.uiState.value.cinematicPaused)
        assertEquals(AppScreen.CINEMATIC, vm.uiState.value.screen)
        assertTrue(vm.onBackPressed())
        assertEquals(AppScreen.BRIEFING, vm.uiState.value.screen)
    }
}
