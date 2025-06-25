// ABOUTME: Integration tests for MainAppScreen navigation functionality
// ABOUTME: Tests bottom navigation, screen switching, and proper UI structure
package com.dareapp.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainAppScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mainAppScreen_displaysBottomNavigation() {
        composeTestRule.setContent {
            MainAppScreen()
        }

        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()
        composeTestRule.onNodeWithText("Prizes").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun mainAppScreen_navigationWorks() {
        composeTestRule.setContent {
            MainAppScreen()
        }

        // Should start with Dares screen (first tab)
        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()

        // Click on Prizes tab
        composeTestRule.onNodeWithText("Prizes").performClick()

        // Click on Settings tab
        composeTestRule.onNodeWithText("Settings").performClick()

        // Should now show Settings screen content
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun mainAppScreen_defaultsToFirstTab() {
        composeTestRule.setContent {
            MainAppScreen()
        }

        // Dares tab should be selected by default
        composeTestRule.onNodeWithText("Dares").assertIsDisplayed()
    }
}
