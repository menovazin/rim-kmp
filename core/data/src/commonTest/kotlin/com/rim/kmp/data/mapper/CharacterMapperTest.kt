package com.rim.kmp.data.mapper

import com.rim.kmp.data.api.ApiConstants
import com.rim.kmp.data.dto.CharacterDto
import com.rim.kmp.data.dto.NamedRefDto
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
            origin = NamedRefDto("Earth", "https://alpha.syazy.com:1180/api/location/1"),
            location = NamedRefDto("Citadel of Ricks", "https://alpha.syazy.com:1180/api/location/3"),
            episode = listOf(
                "https://alpha.syazy.com:1180/api/episode/1",
                "https://alpha.syazy.com:1180/api/episode/2",
            ),
        )
        val domain = dto.toDomain()
        assertEquals(1, domain.id)
        assertEquals("Rick Sanchez", domain.name)
        assertEquals("https://example.com/1.jpeg", domain.image)
        assertEquals("Earth", domain.origin)
        assertEquals("Citadel of Ricks", domain.location)
        assertEquals(listOf(1, 2), domain.episodeIds)
    }

    @Test
    fun `toDomain fixes relative image url using base url`() {
        val dto = CharacterDto(
            id = 1,
            name = "Rick",
            status = "Alive",
            species = "Human",
            gender = "Male",
            image = "/character/avatar/1.jpeg",
            origin = NamedRefDto(name = "", url = ""),
            location = NamedRefDto(name = "", url = ""),
            episode = emptyList(),
        )

        val domain = dto.toDomain()

        assertEquals("${ApiConstants.BASE_URL.trimEnd('/')}/character/avatar/1.jpeg", domain.image)
    }

    @Test
    fun `toDomain handles empty episode list`() {
        val dto = CharacterDto(
            id = 2,
            name = "Test",
            status = "Alive",
            species = "Human",
            gender = "Male",
            image = "",
            origin = NamedRefDto(name = "", url = ""),
            location = NamedRefDto(name = "", url = ""),
            episode = emptyList(),
        )
        assertTrue(dto.toDomain().episodeIds.isEmpty())
    }
}
