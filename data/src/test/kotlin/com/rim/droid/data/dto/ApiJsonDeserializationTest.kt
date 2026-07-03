package com.rim.droid.data.dto

import com.google.common.truth.Truth.assertThat
import kotlinx.serialization.json.Json
import org.junit.Test

class ApiJsonDeserializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    @Test
    fun `character page fixture deserializes with correct field mapping`() {
        val response = decodeResource<PagedResponseDto<CharacterDto>>("characters_page_1.json")

        assertThat(response.info.count).isEqualTo(826)
        assertThat(response.info.pages).isEqualTo(42)
        assertThat(response.info.next).contains("?page=2")
        assertThat(response.info.prev).isNull()
        assertThat(response.results).isNotEmpty()

        val first = response.results.first()
        assertThat(first.id).isEqualTo(1)
        assertThat(first.name).isEqualTo("Rick Sanchez")
        assertThat(first.status).isEqualTo("Alive")
        assertThat(first.species).isEqualTo("Human")
        assertThat(first.type).isEmpty()
        assertThat(first.gender).isEqualTo("Male")
        assertThat(first.image).contains("avatar/1.jpeg")
        assertThat(first.origin.name).isEqualTo("Earth (C-137)")
        assertThat(first.origin.url).contains("/location/1")
        assertThat(first.location.name).isEqualTo("Citadel of Ricks")
        assertThat(first.location.url).contains("/location/3")
        assertThat(first.episode).contains("https://rickandmortyapi.com/api/episode/1")
    }

    @Test
    fun `episode page fixture deserializes air_date to airDate`() {
        val response = decodeResource<PagedResponseDto<EpisodeDto>>("episodes_page_1.json")

        assertThat(response.info.count).isGreaterThan(0)
        assertThat(response.results).isNotEmpty()

        val first = response.results.first()
        assertThat(first.id).isEqualTo(1)
        assertThat(first.name).isEqualTo("Pilot")
        assertThat(first.airDate).isEqualTo("December 2, 2013")
        assertThat(first.episode).isEqualTo("S01E01")
        assertThat(first.characters).contains("https://rickandmortyapi.com/api/character/1")
    }

    @Test
    fun `location page fixture deserializes residents`() {
        val response = decodeResource<PagedResponseDto<LocationDto>>("locations_page_1.json")

        assertThat(response.info.count).isGreaterThan(0)
        assertThat(response.results).isNotEmpty()

        val first = response.results.first()
        assertThat(first.id).isEqualTo(1)
        assertThat(first.name).isEqualTo("Earth (C-137)")
        assertThat(first.type).isEqualTo("Planet")
        assertThat(first.dimension).isEqualTo("Dimension C-137")
        assertThat(first.residents).contains("https://rickandmortyapi.com/api/character/38")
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
        assertThat(character.id).isEqualTo(1)
        assertThat(character.name).isEqualTo("Test")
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
        assertThat(character.type).isEmpty()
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
        assertThat(info.count).isEqualTo(826)
        assertThat(info.pages).isEqualTo(42)
        assertThat(info.next).isNull()
        assertThat(info.prev).isNull()
    }

    private inline fun <reified T> decodeResource(fileName: String): T {
        val stream = checkNotNull(javaClass.classLoader?.getResourceAsStream(fileName)) {
            "Fixture not found: $fileName"
        }
        val text = stream.bufferedReader().use { it.readText() }
        return json.decodeFromString(text)
    }
}
