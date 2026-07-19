package com.rim.kmp.data.api

import com.rim.kmp.data.dto.CharacterDto
import com.rim.kmp.data.dto.PagedResponseDto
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

    private val baseUrl = "https://alpha.syazy.com:1180/api/"

    @Test
    fun `getCharacters requests character page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/character") && it.url.parameters["page"] == "2" },
        responseBody = CHARACTERS_PAGE,
    ) { api ->
        val response = api.getCharacters(page = 2)
        assertTrue(response.results.isNotEmpty())
    }

    @Test
    fun `getCharacter requests character by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/character/42") },
        responseBody = CHARACTER_42,
    ) { api ->
        val character = api.getCharacter(id = 42)
        assertEquals(42, character.id)
        assertEquals("Mr. Meeseeks", character.name)
    }

    @Test
    fun `getEpisodes requests episode page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/episode") && it.url.parameters["page"] == "1" },
        responseBody = EPISODES_PAGE,
    ) { api ->
        val response = api.getEpisodes(page = 1)
        assertTrue(response.results.isNotEmpty())
    }

    @Test
    fun `getEpisode requests episode by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/episode/10") },
        responseBody = EPISODE_10,
    ) { api ->
        val episode = api.getEpisode(id = 10)
        assertEquals(10, episode.id)
    }

    @Test
    fun `getLocations requests location page with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/location") && it.url.parameters["page"] == "5" },
        responseBody = LOCATIONS_PAGE,
    ) { api ->
        val response = api.getLocations(page = 5)
        assertTrue(response.results.isNotEmpty())
    }

    @Test
    fun `getLocation requests location by id with GET`() = runWithMockEngine(
        requestMatcher = { it.url.encodedPath.endsWith("/location/3") },
        responseBody = LOCATION_3,
    ) { api ->
        val location = api.getLocation(id = 3)
        assertEquals(3, location.id)
    }

    @Test
    fun `response is parsed into typed DTO`() = runWithMockEngine(
        requestMatcher = { true },
        responseBody = CHARACTERS_PAGE,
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

    private companion object {
        const val CHARACTERS_PAGE = """{
            "info": {"count":826,"pages":42,"next":"?page=2","prev":null},
            "results": [
                {"id":1,"name":"Rick Sanchez","status":"Alive","species":"Human","type":"","gender":"Male",
                "origin":{"name":"Earth (C-137)","url":"https://alpha.syazy.com:1180/api/location/1"},
                "location":{"name":"Citadel of Ricks","url":"https://alpha.syazy.com:1180/api/location/3"},
                "image":"https://alpha.syazy.com:1180/api/character/avatar/1.jpeg","episode":[],"url":"","created":""}
            ]
        }"""

        const val CHARACTER_42 = """{
            "id":42,"name":"Mr. Meeseeks","status":"unknown","species":"Humanoid","type":"Meeseeks","gender":"Male",
            "origin":{"name":"Mr. Meeseeks Box","url":"https://alpha.syazy.com:1180/api/location/53"},
            "location":{"name":"Earth (Replacement Dimension)","url":"https://alpha.syazy.com:1180/api/location/20"},
            "image":"https://alpha.syazy.com:1180/api/character/avatar/42.jpeg","episode":[],"url":"","created":""
        }"""

        const val EPISODES_PAGE = """{
            "info": {"count":51,"pages":3,"next":"?page=2","prev":null},
            "results": [
                {"id":1,"name":"Pilot","air_date":"December 2, 2013","episode":"S01E01","characters":[],"url":"","created":""}
            ]
        }"""

        const val EPISODE_10 = """{
            "id":10,"name":"Close Rick-counters of the Rick Kind","air_date":"April 7, 2014","episode":"S01E10",
            "characters":[],"url":"","created":""
        }"""

        const val LOCATIONS_PAGE = """{
            "info": {"count":126,"pages":7,"next":"?page=2","prev":null},
            "results": [
                {"id":1,"name":"Earth (C-137)","type":"Planet","dimension":"Dimension C-137","residents":[],"url":"","created":""}
            ]
        }"""

        const val LOCATION_3 = """{
            "id":3,"name":"Citadel of Ricks","type":"Space station","dimension":"unknown",
            "residents":[],"url":"","created":""
        }"""
    }
}
