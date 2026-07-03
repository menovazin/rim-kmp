package com.rim.droid.data.api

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
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json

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
        assertTrue(response.results.isNotEmpty())
    }

    @Test
    fun `getCharacter requests character by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/character/42") },
        responseBody = readResource("character_42.json"),
    ) { api ->
        val character = api.getCharacter(id = 42)
        assertEquals(42, character.id)
        assertEquals("Mr. Meeseeks", character.name)
    }

    @Test
    fun `getEpisodes requests episode page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/episode") && it.url.parameters["page"] == "1" },
        responseBody = readResource("episodes_page_1.json"),
    ) { api ->
        val response = api.getEpisodes(page = 1)
        assertTrue(response.results.isNotEmpty())
    }

    @Test
    fun `getEpisode requests episode by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/episode/10") },
        responseBody = readResource("episode_10.json"),
    ) { api ->
        val episode = api.getEpisode(id = 10)
        assertEquals(10, episode.id)
    }

    @Test
    fun `getLocations requests location page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/location") && it.url.parameters["page"] == "5" },
        responseBody = readResource("locations_page_1.json"),
    ) { api ->
        val response = api.getLocations(page = 5)
        assertTrue(response.results.isNotEmpty())
    }

    @Test
    fun `getLocation requests location by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/location/3") },
        responseBody = readResource("location_3.json"),
    ) { api ->
        val location = api.getLocation(id = 3)
        assertEquals(3, location.id)
    }

    @Test
    fun `response is parsed into typed DTO`() = runWithMockEngine(
        requestMatcher = { true },
        responseBody = readResource("characters_page_1.json"),
    ) { api ->
        val response: PagedResponseDto<CharacterDto> = api.getCharacters(page = 1)

        assertEquals(826, response.info.count)
        assertEquals(42, response.info.pages)
        assertEquals(1, response.results.first().id)
        assertEquals("Rick Sanchez", response.results.first().name)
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

        block(RickAndMortyApiImpl(client))

        assertEquals(1, capturedRequests.size)
        assertEquals(HttpMethod.Get, capturedRequests.first().method)
    }

    private fun readResource(fileName: String): String {
        val stream = checkNotNull(javaClass.classLoader?.getResourceAsStream(fileName)) {
            "Fixture not found: $fileName"
        }
        return stream.bufferedReader().use { it.readText() }
    }
}
