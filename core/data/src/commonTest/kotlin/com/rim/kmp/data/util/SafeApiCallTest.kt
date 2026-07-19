package com.rim.kmp.data.util

import com.rim.kmp.domain.util.Result
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.errors.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json

class SafeApiCallTest {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private fun clientWithEngine(engine: MockEngine): HttpClient = HttpClient(engine) {
        install(ContentNegotiation) {
            json(json)
        }
        expectSuccess = true
    }

    @Test
    fun `returns success for successful call`() = runTest {
        val result = safeApiCall { "ok" }

        assertIs<Result.Success<String>>(result)
        assertEquals("ok", result.data)
    }

    @Test
    fun `returns error for IOException`() = runTest {
        val cause = IOException("network failure")
        val result = safeApiCall { throw cause }

        assertIs<Result.Error>(result)
        assertEquals(cause, result.error)
    }

    @Test
    fun `returns error for 4xx response exception`() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.NotFound) }
        val client = clientWithEngine(engine)

        val result = safeApiCall {
            client.get("https://example.com/unknown").bodyAsText()
        }

        assertIs<Result.Error>(result)
    }

    @Test
    fun `returns error for 5xx response exception`() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.InternalServerError) }
        val client = clientWithEngine(engine)

        val result = safeApiCall {
            client.get("https://example.com/boom").bodyAsText()
        }

        assertIs<Result.Error>(result)
    }

    @Test
    fun `returns error for generic exception`() = runTest {
        val cause = IllegalStateException("unexpected")
        val result = safeApiCall { throw cause }

        assertIs<Result.Error>(result)
        assertEquals(cause, result.error)
    }

    @Test
    fun `rethrows cancellation instead of wrapping as error`() = runTest {
        assertFailsWith<CancellationException> {
            safeApiCall<String> { throw CancellationException("cancelled") }
        }
    }

    @Test
    fun `returns success for 200 response`() = runTest {
        val engine = MockEngine { respondOk("hello") }
        val client = clientWithEngine(engine)

        val result = safeApiCall {
            client.get("https://example.com/ok").bodyAsText()
        }

        assertIs<Result.Success<String>>(result)
        assertEquals("hello", result.data)
    }
}
