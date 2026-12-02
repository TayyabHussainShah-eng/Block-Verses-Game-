package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pulse Blocks", appName)
    }

    @Test
    fun `home screen launches and navigates to game and pause menu`() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("play_button").assertIsDisplayed()
        composeRule.onNodeWithTag("mode_arcade_card").assertIsDisplayed()
        composeRule.onNodeWithTag("mode_blitz_card").assertIsDisplayed()

        // Open settings modal and close it
        composeRule.onNodeWithTag("settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("close_settings_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Start game
        composeRule.onNodeWithTag("play_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("score_value").assertIsDisplayed()
        composeRule.onNodeWithTag("tray_slot_0").assertIsDisplayed()
        composeRule.onNodeWithTag("pause_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("GAME PAUSED").assertIsDisplayed()
        composeRule.onNodeWithTag("home_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("play_button").assertIsDisplayed()
    }
}
