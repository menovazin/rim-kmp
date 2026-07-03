package com.rim.droid.data.mapper

import com.rim.droid.data.dto.EpisodeDto
import kotlin.test.Test
import kotlin.test.assertEquals

class EpisodeMapperTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = EpisodeDto(
            id = 1,
            name = "Pilot",
            airDate = "December 2, 2013",
            episode = "S01E01",
            characters = listOf(
                "https://rickandmortyapi.com/api/character/1",
                "https://rickandmortyapi.com/api/character/2",
            ),
        )
        val domain = dto.toDomain()
        assertEquals(1, domain.id)
        assertEquals("Pilot", domain.name)
        assertEquals("S01E01", domain.episodeCode)
        assertEquals(listOf(1, 2), domain.characterIds)
    }
}
