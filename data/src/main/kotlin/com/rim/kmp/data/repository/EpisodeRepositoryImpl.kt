package com.rim.kmp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.rim.kmp.data.api.RickAndMortyApi
import com.rim.kmp.data.mapper.toDomain
import com.rim.kmp.data.paging.EpisodePagingSource
import com.rim.kmp.data.util.safeApiCall
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.entity.PagedResult
import com.rim.kmp.domain.repository.EpisodeRepository
import com.rim.kmp.domain.util.Result
import kotlinx.coroutines.flow.Flow

class EpisodeRepositoryImpl(
    private val api: RickAndMortyApi,
) : EpisodeRepository {

    override suspend fun getEpisodes(page: Int): Result<PagedResult<Episode>> = safeApiCall {
        val response = api.getEpisodes(page)
        PagedResult(
            items = response.results.map { it.toDomain() },
            totalPages = response.info.pages,
            nextPage = response.info.next?.let { page + 1 },
        )
    }

    override fun getEpisodesStream(): Flow<PagingData<Episode>> = Pager(
        config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
        pagingSourceFactory = { EpisodePagingSource(api) },
    ).flow

    private companion object {
        const val PAGE_SIZE = 20
    }
}
