package com.rim.kmp.data.dto

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class ApiJsonDeserializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    @Test
    fun `character page fixture deserializes with correct field mapping`() {
        val response = json.decodeFromString<PagedResponseDto<CharacterDto>>(CHARACTERS_PAGE)

        assertEquals(826, response.info.count)
        assertEquals(42, response.info.pages)
        assertTrue("?page=2" in response.info.next.orEmpty())
        assertNull(response.info.prev)
        assertTrue(response.results.isNotEmpty())

        val first = response.results.first()
        assertEquals(1, first.id)
        assertEquals("Rick Sanchez", first.name)
        assertEquals("Alive", first.status)
        assertEquals("Human", first.species)
        assertTrue(first.type.isEmpty())
        assertEquals("Male", first.gender)
        assertTrue("avatar/1.jpeg" in first.image)
        assertEquals("Earth (C-137)", first.origin.name)
        assertTrue("/location/1" in first.origin.url)
        assertEquals("Citadel of Ricks", first.location.name)
        assertTrue("/location/3" in first.location.url)
        assertTrue("https://alpha.syazy.com:1180/api/episode/1" in first.episode)
    }

    @Test
    fun `episode page fixture deserializes air_date to airDate`() {
        val response = json.decodeFromString<PagedResponseDto<EpisodeDto>>(EPISODES_PAGE)

        assertTrue(response.info.count > 0)
        assertTrue(response.results.isNotEmpty())

        val first = response.results.first()
        assertEquals(1, first.id)
        assertEquals("Pilot", first.name)
        assertEquals("December 2, 2013", first.airDate)
        assertEquals("S01E01", first.episode)
        assertTrue("https://alpha.syazy.com:1180/api/character/1" in first.characters)
    }

    @Test
    fun `location page fixture deserializes residents`() {
        val response = json.decodeFromString<PagedResponseDto<LocationDto>>(LOCATIONS_PAGE)

        assertTrue(response.info.count > 0)
        assertTrue(response.results.isNotEmpty())

        val first = response.results.first()
        assertEquals(1, first.id)
        assertEquals("Earth (C-137)", first.name)
        assertEquals("Planet", first.type)
        assertEquals("Dimension C-137", first.dimension)
        assertTrue("https://alpha.syazy.com:1180/api/character/38" in first.residents)
    }

    @Test
    fun `unknown fields are ignored during deserialization`() {
        val payload = """
            {
                "id": 1,
                "name": "Test",
                "status": "Alive",
                "species": "Human",
                "type": "",
                "gender": "Male",
                "image": "",
                "origin": {"name":"","url":""},
                "location": {"name":"","url":""},
                "episode": [],
                "unknown_future_field": "ignored"
            }
        """.trimIndent()

        val character = json.decodeFromString(CharacterDto.serializer(), payload)
        assertEquals(1, character.id)
        assertEquals("Test", character.name)
    }

    @Test
    fun `missing optional field falls back to default value`() {
        val payload = """
            {
                "id": 2,
                "name": "Missing Type",
                "status": "Alive",
                "species": "Human",
                "gender": "Male",
                "image": "",
                "origin": {"name":"","url":""},
                "location": {"name":"","url":""},
                "episode": []
            }
        """.trimIndent()

        val character = json.decodeFromString(CharacterDto.serializer(), payload)
        assertTrue(character.type.isEmpty())
    }

    @Test
    fun `missing required character id fails deserialization`() {
        val payload = """
            {
                "name": "No Id",
                "status": "Alive",
                "species": "Human",
                "gender": "Male",
                "image": "",
                "origin": {"name":"","url":""},
                "location": {"name":"","url":""},
                "episode": []
            }
        """.trimIndent()

        assertFailsWith<SerializationException> {
            json.decodeFromString(CharacterDto.serializer(), payload)
        }
    }

    @Test
    fun `missing required character name fails deserialization`() {
        val payload = """
            {
                "id": 1,
                "status": "Alive",
                "species": "Human",
                "gender": "Male",
                "image": "",
                "origin": {"name":"","url":""},
                "location": {"name":"","url":""},
                "episode": []
            }
        """.trimIndent()

        assertFailsWith<SerializationException> {
            json.decodeFromString(CharacterDto.serializer(), payload)
        }
    }

    @Test
    fun `info null cursors are preserved`() {
        val payload = """
            {
                "count": 826,
                "pages": 42,
                "next": null,
                "prev": null
            }
        """.trimIndent()

        val info = json.decodeFromString(InfoDto.serializer(), payload)
        assertEquals(826, info.count)
        assertEquals(42, info.pages)
        assertNull(info.next)
        assertNull(info.prev)
    }

    private companion object {
        const val CHARACTERS_PAGE = """{
            "info": {"count":826,"pages":42,"next":"?page=2","prev":null},
            "results": [
                {"id":1,"name":"Rick Sanchez","status":"Alive","species":"Human","type":"","gender":"Male",
                "origin":{"name":"Earth (C-137)","url":"https://alpha.syazy.com:1180/api/location/1"},
                "location":{"name":"Citadel of Ricks","url":"https://alpha.syazy.com:1180/api/location/3"},
                "image":"https://alpha.syazy.com:1180/api/character/avatar/1.jpeg",
                "episode":["https://alpha.syazy.com:1180/api/episode/1"],"url":"","created":""}
            ]
        }"""

        const val EPISODES_PAGE = """{
            "info": {"count":51,"pages":3,"next":"?page=2","prev":null},
            "results": [
                {"id":1,"name":"Pilot","air_date":"December 2, 2013","episode":"S01E01",
                "characters":["https://alpha.syazy.com:1180/api/character/1"],"url":"","created":""}
            ]
        }"""

        const val LOCATIONS_PAGE = """{
            "info": {"count":126,"pages":7,"next":"?page=2","prev":null},
            "results": [
                {"id":1,"name":"Earth (C-137)","type":"Planet","dimension":"Dimension C-137",
                "residents":["https://alpha.syazy.com:1180/api/character/38"],"url":"","created":""}
            ]
        }"""
    }
}
