package com.rim.droid.data.util

import com.google.common.truth.Truth.assertThat
import com.rim.droid.domain.util.Result
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Test
import java.io.IOException

class SafeApiCallTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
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

        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isEqualTo("ok")
    }

    @Test
    fun `returns error for IOException`() = runTest {
        val cause = IOException("network failure")
        val result = safeApiCall { throw cause }

        assertThat(result).isInstanceOf(Result.Error::class.java)
        assertThat((result as Result.Error).error).isEqualTo(cause)
    }

    @Test
    fun `returns error for 4xx response exception`() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.NotFound) }
        val client = clientWithEngine(engine)

        val result = safeApiCall {
            client.get("https://example.com/unknown").bodyAsText()
        }

        assertThat(result).isInstanceOf(Result.Error::class.java)
    }

    @Test
    fun `returns error for 5xx response exception`() = runTest {
        val engine = MockEngine { respondError(HttpStatusCode.InternalServerError) }
        val client = clientWithEngine(engine)

        val result = safeApiCall {
            client.get("https://example.com/boom").bodyAsText()
        }

        assertThat(result).isInstanceOf(Result.Error::class.java)
    }

    @Test
    fun `returns error for generic exception`() = runTest {
        val cause = IllegalStateException("unexpected")
        val result = safeApiCall { throw cause }

        assertThat(result).isInstanceOf(Result.Error::class.java)
        assertThat((result as Result.Error).error).isEqualTo(cause)
    }

    @Test
    fun `returns success for 200 response`() = runTest {
        val engine = MockEngine { respondOk("hello") }
        val client = clientWithEngine(engine)

        val result = safeApiCall {
            client.get("https://example.com/ok").bodyAsText()
        }

        assertThat(result).isInstanceOf(Result.Success::class.java)
        assertThat((result as Result.Success).data).isEqualTo("hello")
    }
}
