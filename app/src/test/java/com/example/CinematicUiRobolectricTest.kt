package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.game.CinematicScript
import com.example.game.ui.CinematicScreen
import com.example.ui.theme.RiftRunnerTheme
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w800dp-h360dp-land")
class CinematicScreenRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun subtitleAndSkipButtonAreVisibleDuringTheSignalScene() {
        val cue = CinematicScript.cueAt(47f)!!
        composeRule.setContent {
            RiftRunnerTheme {
                CinematicScreen(
                    time = { 47f },
                    cue = cue,
                    paused = false,
                    muted = false,
                    onSkip = {},
                    onTogglePause = {},
                    onToggleMute = {},
                )
            }
        }
        composeRule.onNodeWithTag("cinematic_skip_button").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_pause_button").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_subtitle").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_subtitle").assertTextContains("RADIO", substring = true)
        composeRule.onNodeWithTag("cinematic_subtitle").assertTextContains("unidentified transmission from Sector 09", substring = true)
    }

    @Test
    fun titleSceneShowsLogoAndTaglinesAndPausedOverlayShowsResume() {
        composeRule.setContent {
            RiftRunnerTheme {
                CinematicScreen(
                    time = { 70.6f },
                    cue = null,
                    paused = true,
                    muted = true,
                    onSkip = {},
                    onTogglePause = {},
                    onToggleMute = {},
                )
            }
        }
        composeRule.onNodeWithTag("cinematic_logo").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_tagline_1").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_tagline_2").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_tagline_3").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_paused_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_resume_button").assertIsDisplayed()
    }

    @Test
    fun pauseAndSkipCallbacksWorkAndPlatesAppearAtTheirTimes() {
        var skipped = 0
        var toggled = 0
        composeRule.setContent {
            RiftRunnerTheme {
                CinematicScreen(
                    time = { 1.4f },
                    cue = null,
                    paused = false,
                    muted = false,
                    onSkip = { skipped++ },
                    onTogglePause = { toggled++ },
                    onToggleMute = {},
                )
            }
        }
        composeRule.onNodeWithTag("cinematic_plate_year").assertIsDisplayed().assertTextContains("YEAR 2049")
        composeRule.onNodeWithTag("cinematic_pause_button").performClick()
        composeRule.onNodeWithTag("cinematic_skip_button").performClick()
        assert(toggled == 1)
        assert(skipped == 1)
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w800dp-h360dp-land")
class CinematicLaunchRobolectricTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(ClearAppDataRule()).around(composeRule)

    @Test
    fun firstLaunchShowsFilmControlsPauseAndSkipReachesBriefing() {
        composeRule.mainClock.autoAdvance = false
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cinematic_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_skip_button").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_pause_button").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_mute_button").assertIsDisplayed()

        // Scene 1 title card appears about one second into the film.
        composeRule.mainClock.advanceTimeBy(1300L)
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cinematic_plate_year").assertIsDisplayed()

        // Pause shows the overlay and resume hides it.
        composeRule.onNodeWithTag("cinematic_pause_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("cinematic_paused_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("cinematic_resume_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        assert(composeRule.onAllNodesWithTag("cinematic_paused_overlay").fetchSemanticsNodes().isEmpty())

        // Skip goes straight to the chapter 1 briefing.
        composeRule.onNodeWithTag("cinematic_skip_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("campaign_continue_button").assertIsDisplayed()
        assert(composeRule.onAllNodesWithTag("cinematic_screen").fetchSemanticsNodes().isEmpty())
    }
}
