package com.rim.droid.presentation.navigation

import com.rim.droid.domain.entity.Character
import com.rim.droid.domain.entity.Episode
import com.rim.droid.domain.entity.Location
import kotlin.test.Test
import kotlin.test.assertEquals

class NavTypeSerializerTest {

    @Test
    fun `round-trips Character entity`() {
        val character = Character(
            id = 1,
            name = "Rick Sanchez",
            status = "Alive",
            species = "Human",
            type = "",
            gender = "Male",
            image = "https://example.com/rick.png",
            origin = "Earth (C-137)",
            location = "Citadel of Ricks",
            episodeIds = listOf(1, 2, 3),
        )

        val encoded = NavTypeSerializer.encode(character, Character.serializer())
        val decoded = NavTypeSerializer.decode(encoded, Character.serializer())

        assertEquals(character, decoded)
    }

    @Test
    fun `round-trips Episode entity`() {
        val episode = Episode(
            id = 1,
            name = "Pilot",
            episodeCode = "S01E01",
            airDate = "December 2, 2013",
            characterIds = listOf(1, 2, 3),
        )

        val encoded = NavTypeSerializer.encode(episode, Episode.serializer())
        val decoded = NavTypeSerializer.decode(encoded, Episode.serializer())

        assertEquals(episode, decoded)
    }

    @Test
    fun `round-trips Location entity`() {
        val location = Location(
            id = 1,
            name = "Earth (C-137)",
            type = "Planet",
            dimension = "Dimension C-137",
            residentIds = listOf(1, 2, 3),
        )

        val encoded = NavTypeSerializer.encode(location, Location.serializer())
        val decoded = NavTypeSerializer.decode(encoded, Location.serializer())

        assertEquals(location, decoded)
    }
}
