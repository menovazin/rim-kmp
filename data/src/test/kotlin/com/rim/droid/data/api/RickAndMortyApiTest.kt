package com.rim.droid.data.api

import com.google.common.truth.Truth.assertThat
import com.rim.droid.data.dto.CharacterDto
import com.rim.droid.data.dto.PagedResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.HttpRequestData
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.headersOf
import io.ktor.http.takeFrom
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Test

class RickAndMortyApiTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val baseUrl = "https://rickandmortyapi.com/api/"

    @Test
    fun `getCharacters requests character page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/character") && it.url.parameters["page"] == "2" },
        responseBody = readResource("characters_page_1.json"),
    ) { api ->
        val response = api.getCharacters(page = 2)
        assertThat(response.results).isNotEmpty()
    }

    @Test
    fun `getCharacter requests character by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/character/42") },
        responseBody = readResource("character_42.json"),
    ) { api ->
        val character = api.getCharacter(id = 42)
        assertThat(character.id).isEqualTo(42)
        assertThat(character.name).isEqualTo("Mr. Meeseeks")
    }

    @Test
    fun `getEpisodes requests episode page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/episode") && it.url.parameters["page"] == "1" },
        responseBody = readResource("episodes_page_1.json"),
    ) { api ->
        val response = api.getEpisodes(page = 1)
        assertThat(response.results).isNotEmpty()
    }

    @Test
    fun `getEpisode requests episode by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/episode/10") },
        responseBody = readResource("episode_10.json"),
    ) { api ->
        val episode = api.getEpisode(id = 10)
        assertThat(episode.id).isEqualTo(10)
    }

    @Test
    fun `getLocations requests location page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/location") && it.url.parameters["page"] == "5" },
        responseBody = readResource("locations_page_1.json"),
    ) { api ->
        val response = api.getLocations(page = 5)
        assertThat(response.results).isNotEmpty()
    }

    @Test
    fun `getLocation requests location by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/location/3") },
        responseBody = readResource("location_3.json"),
    ) { api ->
        val location = api.getLocation(id = 3)
        assertThat(location.id).isEqualTo(3)
    }

    @Test
    fun `response is parsed into typed DTO`() = runWithMockEngine(
        requestMatcher = { true },
        responseBody = readResource("characters_page_1.json"),
    ) { api ->
        val response: PagedResponseDto<CharacterDto> = api.getCharacters(page = 1)

        assertThat(response.info.count).isEqualTo(826)
        assertThat(response.info.pages).isEqualTo(42)
        assertThat(response.results.first().id).isEqualTo(1)
        assertThat(response.results.first().name).isEqualTo("Rick Sanchez")
    }

    private fun runWithMockEngine(
        requestMatcher: (HttpRequestData) -> Boolean,
        responseBody: String,
        block: suspend (RickAndMortyApi) -> Unit,
    ) = runTest {
        val capturedRequests = mutableListOf<HttpRequestData>()
        val engine = MockEngine { request ->
            capturedRequests.add(request)
            if (requestMatcher(request)) {
                respond(
                    content = responseBody,
                    status = io.ktor.http.HttpStatusCode.OK,
                    headers = headersOf(HttpHeaders.ContentType to listOf(ContentType.Application.Json.toString())),
                )
            } else {
                respond(
                    content = "Not found",
                    status = io.ktor.http.HttpStatusCode.NotFound,
                )
            }
        }

        val client = HttpClient(engine) {
            defaultRequest {
                url { takeFrom(baseUrl) }
            }
            install(ContentNegotiation) {
                json(json)
            }
        }

        block(RickAndMortyApi(client))

        assertThat(capturedRequests).hasSize(1)
        assertThat(capturedRequests.first().method).isEqualTo(HttpMethod.Get)
    }

    private fun readResource(fileName: String): String {
        val stream = checkNotNull(javaClass.classLoader?.getResourceAsStream(fileName)) {
            "Fixture not found: $fileName"
        }
        return stream.bufferedReader().use { it.readText() }
    }
}
