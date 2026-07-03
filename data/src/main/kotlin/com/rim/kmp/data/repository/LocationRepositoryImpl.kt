package com.rim.kmp.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.rim.kmp.data.api.RickAndMortyApi
import com.rim.kmp.data.mapper.toDomain
import com.rim.kmp.data.paging.LocationPagingSource
import com.rim.kmp.data.util.safeApiCall
import com.rim.kmp.domain.entity.Location
import com.rim.kmp.domain.entity.PagedResult
import com.rim.kmp.domain.repository.LocationRepository
import com.rim.kmp.domain.util.Result
import kotlinx.coroutines.flow.Flow

class LocationRepositoryImpl(
    private val api: RickAndMortyApi,
) : LocationRepository {

    override suspend fun getLocations(page: Int): Result<PagedResult<Location>> = safeApiCall {
        val response = api.getLocations(page)
        PagedResult(
            items = response.results.map { it.toDomain() },
            totalPages = response.info.pages,
            nextPage = response.info.next?.let { page + 1 },
        )
    }

    override fun getLocationsStream(): Flow<PagingData<Location>> = Pager(
        config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false),
        pagingSourceFactory = { LocationPagingSource(api) },
    ).flow

    private companion object {
        const val PAGE_SIZE = 20
    }
}
