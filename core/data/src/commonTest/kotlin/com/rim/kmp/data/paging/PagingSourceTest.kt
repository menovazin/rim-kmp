package com.rim.kmp.data.paging

import androidx.paging.PagingSource
import com.rim.kmp.data.api.RickAndMortyApi
import com.rim.kmp.data.dto.CharacterDto
import com.rim.kmp.data.dto.EpisodeDto
import com.rim.kmp.data.dto.InfoDto
import com.rim.kmp.data.dto.LocationDto
import com.rim.kmp.data.dto.NamedRefDto
import com.rim.kmp.data.dto.PagedResponseDto
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.entity.Location
import dev.mokkery.answering.throws
import dev.mokkery.answering.returns
import dev.mokkery.everySuspend
import dev.mokkery.mock
import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest

class PagingSourceTest {

    private val api: RickAndMortyApi = mock()

    @Test
    fun `CharacterPagingSource first page has null prevKey and correct nextKey`() = runTest {
        everySuspend { api.getCharacters(page = 1) } returns characterPage(
            next = "?page=2",
            prev = null,
        )

        val source = CharacterPagingSource(api)
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, Character>>(result)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
        assertEquals(1, page.data.size)
    }

    @Test
    fun `CharacterPagingSource middle page has correct prevKey and nextKey`() = runTest {
        everySuspend { api.getCharacters(page = 2) } returns characterPage(
            next = "?page=3",
            prev = "?page=1",
        )

        val source = CharacterPagingSource(api)
        val result = source.load(PagingSource.LoadParams.Append(key = 2, loadSize = 20, placeholdersEnabled = false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, Character>>(result)
        assertEquals(1, page.prevKey)
        assertEquals(3, page.nextKey)
    }

    @Test
    fun `CharacterPagingSource last page has null nextKey`() = runTest {
        everySuspend { api.getCharacters(page = 42) } returns characterPage(
            next = null,
            prev = "?page=41",
        )

        val source = CharacterPagingSource(api)
        val result = source.load(PagingSource.LoadParams.Append(key = 42, loadSize = 20, placeholdersEnabled = false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, Character>>(result)
        assertEquals(41, page.prevKey)
        assertNull(page.nextKey)
    }

    @Test
    fun `CharacterPagingSource returns error on API failure`() = runTest {
        val error = RuntimeException("network error")
        everySuspend { api.getCharacters(page = 1) } throws error

        val source = CharacterPagingSource(api)
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

        assertIs<PagingSource.LoadResult.Error<Int, Character>>(result)
    }

    @Test
    fun `CharacterPagingSource rethrows cancellation instead of LoadResult Error`() = runTest {
        everySuspend { api.getCharacters(page = 1) } throws CancellationException("cancelled")

        val source = CharacterPagingSource(api)
        assertFailsWith<CancellationException> {
            source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))
        }
    }

    @Test
    fun `EpisodePagingSource first page has null prevKey and correct nextKey`() = runTest {
        everySuspend { api.getEpisodes(page = 1) } returns episodePage(next = "?page=2", prev = null)

        val source = EpisodePagingSource(api)
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, Episode>>(result)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun `EpisodePagingSource returns error on API failure`() = runTest {
        val error = RuntimeException("network error")
        everySuspend { api.getEpisodes(page = 1) } throws error

        val source = EpisodePagingSource(api)
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

        assertIs<PagingSource.LoadResult.Error<Int, Episode>>(result)
    }

    @Test
    fun `LocationPagingSource first page has null prevKey and correct nextKey`() = runTest {
        everySuspend { api.getLocations(page = 1) } returns locationPage(next = "?page=2", prev = null)

        val source = LocationPagingSource(api)
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

        val page = assertIs<PagingSource.LoadResult.Page<Int, Location>>(result)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun `LocationPagingSource returns error on API failure`() = runTest {
        val error = RuntimeException("network error")
        everySuspend { api.getLocations(page = 1) } throws error

        val source = LocationPagingSource(api)
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 20, placeholdersEnabled = false))

        assertIs<PagingSource.LoadResult.Error<Int, Location>>(result)
    }

    private fun characterPage(next: String?, prev: String?): PagedResponseDto<CharacterDto> =
        PagedResponseDto(
            info = InfoDto(count = 826, pages = 42, next = next, prev = prev),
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

    private fun episodePage(next: String?, prev: String?): PagedResponseDto<EpisodeDto> =
        PagedResponseDto(
            info = InfoDto(count = 51, pages = 3, next = next, prev = prev),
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

    private fun locationPage(next: String?, prev: String?): PagedResponseDto<LocationDto> =
        PagedResponseDto(
            info = InfoDto(count = 126, pages = 7, next = next, prev = prev),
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
}
