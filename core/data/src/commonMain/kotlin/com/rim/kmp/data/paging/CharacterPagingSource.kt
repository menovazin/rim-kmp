package com.rim.kmp.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.rim.kmp.data.api.RickAndMortyApi
import com.rim.kmp.data.mapper.toDomain
import com.rim.kmp.domain.entity.Character
import kotlin.coroutines.cancellation.CancellationException

/**
 * Paging source backed by the `?page=N` Rick and Morty character endpoint.
 */
class CharacterPagingSource(
    private val api: RickAndMortyApi,
) : PagingSource<Int, Character>() {

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? =
        state.anchorPosition?.let { anchor ->
            val page = state.closestPageToPosition(anchor)
            page?.prevKey?.plus(1) ?: page?.nextKey?.minus(1)
        }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        val page = params.key ?: FIRST_PAGE
        return try {
            val response = api.getCharacters(page)
            val items = response.results.map { it.toDomain() }
            LoadResult.Page(
                data = items,
                prevKey = if (page == FIRST_PAGE) null else page - 1,
                nextKey = if (response.info.next == null) null else page + 1,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
