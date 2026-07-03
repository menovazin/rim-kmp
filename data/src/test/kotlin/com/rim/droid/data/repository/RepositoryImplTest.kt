package com.rim.droid.data.repository

import com.google.common.truth.Truth.assertThat
import com.rim.droid.data.api.RickAndMortyApi
import com.rim.droid.data.dto.CharacterDto
import com.rim.droid.data.dto.EpisodeDto
import com.rim.droid.data.dto.InfoDto
import com.rim.droid.data.dto.LocationDto
import com.rim.droid.data.dto.NamedRefDto
import com.rim.droid.data.dto.PagedResponseDto
import com.rim.droid.domain.util.Result
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class RepositoryImplTest {

    private val api: RickAndMortyApi = mock()

    @Test
    fun `CharacterRepositoryImpl assembles PagedResult and increments page`() = runTest {
        whenever(api.getCharacters(page = 2)).thenReturn(
            PagedResponseDto(
                info = InfoDto(count = 826, pages = 42, next = "?page=3", prev = null),
                results = listOf(
                    CharacterDto(
                        id = 1,
                        name = "Rick Sanchez",
                        status = "Alive",
                        species = "Human",
                        type = "",
                        gender = "Male",
                        image = "",
                        origin = NamedRefDto(name = "", url = ""),
                        location = NamedRefDto(name = "", url = ""),
                        episode = emptyList(),
                    ),
                ),
            ),
        )

        val repository = CharacterRepositoryImpl(api)
        val result = repository.getCharacters(page = 2)

        assertThat(result).isInstanceOf(Result.Success::class.java)
        val data = (result as Result.Success).data
        assertThat(data.items).hasSize(1)
        assertThat(data.totalPages).isEqualTo(42)
        assertThat(data.nextPage).isEqualTo(3)
    }

    @Test
    fun `EpisodeRepositoryImpl assembles PagedResult`() = runTest {
        whenever(api.getEpisodes(page = 1)).thenReturn(
            PagedResponseDto(
                info = InfoDto(count = 51, pages = 3, next = null, prev = null),
                results = listOf(
                    EpisodeDto(
                        id = 1,
                        name = "Pilot",
                        airDate = "December 2, 2013",
                        episode = "S01E01",
                        characters = emptyList(),
                    ),
                ),
            ),
        )

        val repository = EpisodeRepositoryImpl(api)
        val result = repository.getEpisodes(page = 1)

        assertThat(result).isInstanceOf(Result.Success::class.java)
        val data = (result as Result.Success).data
        assertThat(data.items).hasSize(1)
        assertThat(data.items.first().name).isEqualTo("Pilot")
        assertThat(data.nextPage).isNull()
    }

    @Test
    fun `LocationRepositoryImpl assembles PagedResult`() = runTest {
        whenever(api.getLocations(page = 5)).thenReturn(
            PagedResponseDto(
                info = InfoDto(count = 126, pages = 7, next = "?page=6", prev = null),
                results = listOf(
                    LocationDto(
                        id = 1,
                        name = "Earth (C-137)",
                        type = "Planet",
                        dimension = "Dimension C-137",
                        residents = emptyList(),
                    ),
                ),
            ),
        )

        val repository = LocationRepositoryImpl(api)
        val result = repository.getLocations(page = 5)

        assertThat(result).isInstanceOf(Result.Success::class.java)
        val data = (result as Result.Success).data
        assertThat(data.items).hasSize(1)
        assertThat(data.items.first().name).isEqualTo("Earth (C-137)")
        assertThat(data.nextPage).isEqualTo(6)
    }
}
