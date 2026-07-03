package com.rim.kmp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.rim.kmp.data.api.RickAndMortyApi
import com.rim.kmp.data.mapper.toDomain
import com.rim.kmp.data.util.safeApiCall
import com.rim.kmp.data.paging.CharacterPagingSource
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.entity.PagedResult
import com.rim.kmp.domain.repository.CharacterRepository
import com.rim.kmp.domain.util.Result
import kotlinx.coroutines.flow.Flow

class CharacterRepositoryImpl(
    private val api: RickAndMortyApi,
) : CharacterRepository {

    override suspend fun getCharacters(page: Int): Result<PagedResult<Character>> = safeApiCall {
        val response = api.getCharacters(page)
        PagedResult(
            items = response.results.map { it.toDomain() },
            totalPages = response.info.pages,
            nextPage = response.info.next?.let { page + 1 },
        )
    }

    override fun getCharactersStream(): Flow<PagingData<Character>> = Pager(
        config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
        pagingSourceFactory = { CharacterPagingSource(api) },
    ).flow

    private companion object {
        const val PAGE_SIZE = 20
    }
}
