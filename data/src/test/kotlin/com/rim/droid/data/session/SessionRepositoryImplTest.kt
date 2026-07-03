package com.rim.droid.data.session

import com.google.common.truth.Truth.assertThat
import com.russhwolf.settings.MapSettings
import org.junit.Before
import org.junit.Test

class SessionRepositoryImplTest {

    private lateinit var settings: MapSettings
    private lateinit var repository: SessionRepositoryImpl

    @Before
    fun setUp() {
        settings = MapSettings()
        repository = SessionRepositoryImpl(settings)
    }

    @Test
    fun `no stored token returns null and hasToken is false`() {
        assertThat(repository.getToken()).isNull()
        assertThat(repository.hasToken()).isFalse()
    }

    @Test
    fun `saveToken stores token and getToken returns it`() {
        repository.saveToken("fake-token")

        assertThat(repository.getToken()).isEqualTo("fake-token")
        assertThat(repository.hasToken()).isTrue()
    }

    @Test
    fun `clear removes stored token`() {
        repository.saveToken("fake-token")
        repository.clear()

        assertThat(repository.getToken()).isNull()
        assertThat(repository.hasToken()).isFalse()
    }
}
