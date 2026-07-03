package com.rim.droid.data.mapper

import com.rim.droid.data.dto.CharacterDto
import com.rim.droid.data.dto.NamedRefDto
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CharacterMapperTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = CharacterDto(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            image = "https://example.com/1.jpeg",
            origin = NamedRefDto("Earth", "https://rickandmortyapi.com/api/location/1"),
            location = NamedRefDto("Citadel of Ricks", "https://rickandmortyapi.com/api/location/3"),
            episode = listOf(
                "https://rickandmortyapi.com/api/episode/1",
                "https://rickandmortyapi.com/api/episode/2",
            ),
        )
        val domain = dto.toDomain()
        assertEquals(1, domain.id)
        assertEquals("Rick Sanchez", domain.name)
        assertEquals("Earth", domain.origin)
        assertEquals("Citadel of Ricks", domain.location)
        assertEquals(listOf(1, 2), domain.episodeIds)
    }

    @Test
    fun `toDomain handles empty episode list`() {
        val dto = CharacterDto(id = 2, name = "Test", episode = emptyList())
        assertTrue(dto.toDomain().episodeIds.isEmpty())
    }
}
