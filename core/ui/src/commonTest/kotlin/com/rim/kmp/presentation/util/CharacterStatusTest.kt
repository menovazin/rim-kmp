package com.rim.kmp.presentation.util

import androidx.compose.ui.graphics.Color
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.presentation.theme.RimBaseColors
import kotlin.test.Test
import kotlin.test.assertEquals

class CharacterStatusTest {

    @Test
    fun `statusColor returns sunset peach for alive ignoring case`() {
        val char = stub(status = "Alive")
        assertEquals(RimBaseColors.sunsetPeach, char.statusColor())
        assertEquals(RimBaseColors.sunsetPeach, "alive".statusColor())
        assertEquals(RimBaseColors.sunsetPeach, "ALIVE".statusColor())
    }

    @Test
    fun `statusColor returns error for dead ignoring case`() {
        val char = stub(status = "Dead")
        assertEquals(RimBaseColors.error, char.statusColor())
        assertEquals(RimBaseColors.error, "dead".statusColor())
        assertEquals(RimBaseColors.error, "DEAD".statusColor())
    }

    @Test
    fun `statusColor returns white for unknown or any other value`() {
        val char = stub(status = "unknown")
        assertEquals(RimBaseColors.white, char.statusColor())
        assertEquals(RimBaseColors.white, "".statusColor())
        assertEquals(RimBaseColors.white, "Other".statusColor())
    }

    private fun stub(status: String): Character = Character(
        id = 1,
        name = "",
        status = status,
        species = "",
        type = "",
        gender = "",
        image = "",
        origin = "",
        location = "",
        episodeIds = emptyList(),
    )
}
