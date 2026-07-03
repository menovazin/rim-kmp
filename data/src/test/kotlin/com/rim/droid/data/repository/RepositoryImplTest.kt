package com.rim.droid.data.repository

import com.rim.droid.data.api.RickAndMortyApi
import com.rim.droid.data.dto.CharacterDto
import com.rim.droid.data.dto.EpisodeDto
import com.rim.droid.data.dto.InfoDto
import com.rim.droid.data.dto.LocationDto
import com.rim.droid.data.dto.NamedRefDto
import com.rim.droid.data.dto.PagedResponseDto
import com.rim.droid.domain.entity.Character
import com.rim.droid.domain.entity.Episode
import com.rim.droid.domain.entity.Location
import com.rim.droid.domain.entity.PagedResult
import com.rim.droid.domain.util.Result
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class RepositoryImplTest {

    private val api: RickAndMortyApi = mock()

    @Test
    fun `CharacterRepositoryImpl assembles PagedResult and increments page`() = runTest {
        everySuspend { api.getCharacters(page = 2) } returns PagedResponseDto(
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
        )

        val repository = CharacterRepositoryImpl(api)
        val result = repository.getCharacters(page = 2)

        assertIs<Result.Success<PagedResult<Character>>>(result)
        assertEquals(1, result.data.items.size)
        assertEquals(42, result.data.totalPages)
        assertEquals(3, result.data.nextPage)
    }

    @Test
    fun `EpisodeRepositoryImpl assembles PagedResult`() = runTest {
        everySuspend { api.getEpisodes(page = 1) } returns PagedResponseDto(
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
        )

        val repository = EpisodeRepositoryImpl(api)
        val result = repository.getEpisodes(page = 1)

        assertIs<Result.Success<PagedResult<Episode>>>(result)
        assertEquals(1, result.data.items.size)
        assertEquals("Pilot", result.data.items.first().name)
        assertNull(result.data.nextPage)
    }

    @Test
    fun `LocationRepositoryImpl assembles PagedResult`() = runTest {
        everySuspend { api.getLocations(page = 5) } returns PagedResponseDto(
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
        )

        val repository = LocationRepositoryImpl(api)
        val result = repository.getLocations(page = 5)

        assertIs<Result.Success<PagedResult<Location>>>(result)
        assertEquals(1, result.data.items.size)
        assertEquals("Earth (C-137)", result.data.items.first().name)
        assertEquals(6, result.data.nextPage)
    }
}
