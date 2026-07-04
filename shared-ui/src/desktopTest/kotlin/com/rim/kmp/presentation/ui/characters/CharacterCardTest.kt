package com.rim.kmp.presentation.ui.characters

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.presentation.theme.TestRimTheme
import kotlin.test.Test
import kotlin.test.assertTrue
import org.junit.Rule

class CharacterCardTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `displays name status and species`() {
        val character = Character(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            image = "",
            origin = "Earth (C-137)",
            location = "Citadel of Ricks",
            episodeIds = emptyList(),
        )

        composeTestRule.setContent {
            TestRimTheme {
                CharacterCard(
                    character = character,
                    onClick = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Rick Sanchez").assertIsDisplayed()
        composeTestRule.onNodeWithText("Alive • Human").assertIsDisplayed()
    }

    @Test
    fun `click invokes lambda`() {
        val character = Character(
            id = 2,
            name = "Morty Smith",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            image = "",
            origin = "Earth (C-137)",
            location = "Earth (C-137)",
            episodeIds = emptyList(),
        )
        var clicked = false

        composeTestRule.setContent {
            TestRimTheme {
                CharacterCard(
                    character = character,
                    onClick = { clicked = true },
                )
            }
        }

        composeTestRule.onNodeWithText("Morty Smith").performClick()
        assertTrue(clicked)
    }
}
