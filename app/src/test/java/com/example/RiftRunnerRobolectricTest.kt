package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.rules.RuleChain
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w800dp-h360dp-land")
class RiftRunnerRobolectricTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(ClearAppDataRule()).around(composeRule)

    @Test
    fun appMetadataUsesRiftRunnerNameAndPackage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("RIFT RUNNER", context.getString(R.string.app_name))
        assertEquals("com.lunder.riftrunner", context.packageName)
    }

    @Test
    fun mainMenuOpensMainMenuButtonsAndNavigationToSettings() {
        composeRule.mainClock.autoAdvance = false
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("cinematic_skip_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("briefing_back_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("menu_new_campaign_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_continue_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_intro_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_endless_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_profile_button").assertIsDisplayed()
        composeRule.onNodeWithTag("menu_settings_button").assertIsDisplayed()

        composeRule.onNodeWithTag("menu_settings_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("settings_back_button").assertIsDisplayed()
        composeRule.onNodeWithTag("settings_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("menu_profile_button").assertIsDisplayed()

        composeRule.onNodeWithTag("menu_profile_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("profile_achievements_button").assertIsDisplayed()
        composeRule.onNodeWithTag("profile_back_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("menu_settings_button").assertIsDisplayed()
    }

    @Test
    fun newCampaignRunsBriefingTutorialGameplayAndPauseToMenu() {
        composeRule.mainClock.autoAdvance = false
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("cinematic_skip_button").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("cinematic_skip_button").performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        // Chapter 1 briefing: step through every radio transmission until DEPLOY.
        var guard = 0
        while (guard < 10 && composeRule.onAllNodesWithTag("tutorial_dismiss_button").fetchSemanticsNodes().isEmpty()) {
            composeRule.onNodeWithTag("campaign_continue_button").assertIsDisplayed().performClick()
            composeRule.mainClock.advanceTimeBy(60L)
            guard++
        }
        assertTrue("Briefing must deploy into the tutorial", guard < 10)

        // First deployment opens the field manual tutorial.
        composeRule.onNodeWithTag("tutorial_dismiss_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(80L)

        // HUD + touch controls are mounted during active gameplay.
        composeRule.onNodeWithTag("score_display").assertIsDisplayed()
        composeRule.onNodeWithTag("objective_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("joystick_control").assertIsDisplayed()
        composeRule.onNodeWithTag("jump_button").assertIsDisplayed()
        composeRule.onNodeWithTag("crouch_button").assertIsDisplayed()
        composeRule.onNodeWithTag("shoot_button").assertIsDisplayed()
        composeRule.onNodeWithTag("echo_button").assertIsDisplayed()
        composeRule.onNodeWithTag("echo_meter").assertIsDisplayed()

        composeRule.onNodeWithTag("pause_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("resume_button").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_restart_button").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_menu_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("menu_continue_button").assertIsDisplayed()
    }

    @Test
    fun endlessSurvivalStartsIndependentlyAndCanReturnToMenu() {
        composeRule.mainClock.autoAdvance = false
        composeRule.waitForIdle()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.waitForIdle()

        // Leave the first-launch cinematic and briefing, then start Endless from the menu.
        composeRule.onNodeWithTag("cinematic_skip_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("briefing_back_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("menu_endless_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("score_display").assertIsDisplayed()
        composeRule.onNodeWithTag("objective_panel").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)
        composeRule.onNodeWithTag("resume_button").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_menu_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(100L)

        composeRule.onNodeWithTag("menu_new_campaign_button").assertIsDisplayed()
    }
}
