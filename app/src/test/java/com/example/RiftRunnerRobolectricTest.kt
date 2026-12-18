package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w800dp-h360dp-land")
class RiftRunnerRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appMetadataUsesRiftRunnerNameAndPackage() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("RIFT RUNNER", context.getString(R.string.app_name))
        assertEquals("com.lunder.riftrunner", context.packageName)
    }

    @Test
    fun mainMenuStartsGameShowsTouchControlsAndSupportsPause() {
        // Pause autoAdvance so the continuous 60 FPS game loop & menu pulse don't stall idle checks
        composeRule.mainClock.autoAdvance = false
        composeRule.mainClock.advanceTimeBy(120L)

        composeRule.onNodeWithTag("play_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(120L)

        // The campaign now opens with five radio transmissions and a final deploy action.
        repeat(6) {
            composeRule.onNodeWithTag("campaign_continue_button").assertIsDisplayed().performClick()
            composeRule.mainClock.advanceTimeBy(60L)
        }

        // HUD + touch controls are mounted only after the briefing is completed.
        composeRule.onNodeWithTag("score_display").assertIsDisplayed()
        composeRule.onNodeWithTag("joystick_control").assertIsDisplayed()
        composeRule.onNodeWithTag("jump_button").assertIsDisplayed()
        composeRule.onNodeWithTag("crouch_button").assertIsDisplayed()
        composeRule.onNodeWithTag("shoot_button").assertIsDisplayed()

        composeRule.onNodeWithTag("pause_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(120L)

        // Pause menu opens cleanly and can return to menu
        composeRule.onNodeWithTag("resume_button").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_menu_button").assertIsDisplayed().performClick()
        composeRule.mainClock.advanceTimeBy(120L)

        composeRule.onNodeWithTag("play_button").assertIsDisplayed()
    }
}
