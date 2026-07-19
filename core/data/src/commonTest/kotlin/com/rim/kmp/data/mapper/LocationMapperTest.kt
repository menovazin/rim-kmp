package com.rim.kmp.data.mapper

import com.rim.kmp.data.dto.LocationDto
import kotlin.test.Test
import kotlin.test.assertEquals

class LocationMapperTest {

    @Test
    fun `toDomain maps all fields correctly`() {
        val dto = LocationDto(
            id = 1,
            name = "Earth",
            type = "Planet",
            dimension = "Dimension C-137",
            residents = listOf(
                "https://alpha.syazy.com:1180/api/character/1",
                "https://alpha.syazy.com:1180/api/character/2",
            ),
        )
        val domain = dto.toDomain()
        assertEquals(1, domain.id)
        assertEquals("Earth", domain.name)
        assertEquals("Planet", domain.type)
        assertEquals("Dimension C-137", domain.dimension)
        assertEquals(listOf(1, 2), domain.residentIds)
    }
}
