package com.rim.kmp.domain.repository

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Location
import com.rim.kmp.domain.entity.PagedResult
import com.rim.kmp.domain.util.Result
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    suspend fun getLocations(page: Int): Result<PagedResult<Location>>

    fun getLocationsStream(): Flow<PagingData<Location>>
}
