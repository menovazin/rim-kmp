package com.rim.kmp.presentation.ui.common

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.rim.kmp.presentation.theme.TestRimTheme
import kotlin.test.Test
import org.junit.Rule

class DetailWidgetsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `DetailInfoRow displays label and value`() {
        composeTestRule.setContent {
            TestRimTheme {
                DetailInfoRow(label = "Species", value = "Human")
            }
        }

        composeTestRule.onNodeWithText("Species").assertIsDisplayed()
        composeTestRule.onNodeWithText("Human").assertIsDisplayed()
    }

    @Test
    fun `DetailInfoRow displays em dash for empty value`() {
        composeTestRule.setContent {
            TestRimTheme {
                DetailInfoRow(label = "Type", value = "")
            }
        }

        composeTestRule.onNodeWithText("Type").assertIsDisplayed()
        composeTestRule.onNodeWithText("—").assertIsDisplayed()
    }

    @Test
    fun `DetailSectionTitle displays title`() {
        composeTestRule.setContent {
            TestRimTheme {
                DetailSectionTitle(title = "Episodes (5)")
            }
        }

        composeTestRule.onNodeWithText("Episodes (5)").assertIsDisplayed()
    }

    @Test
    fun `DetailChip displays label`() {
        composeTestRule.setContent {
            TestRimTheme {
                DetailChip(label = "E01")
            }
        }

        composeTestRule.onNodeWithText("E01").assertIsDisplayed()
    }
}
