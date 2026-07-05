package com.rim.kmp.domain.usecase

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Location
import com.rim.kmp.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow

class GetLocations(
    private val repository: LocationRepository,
) {
    operator fun invoke(): Flow<PagingData<Location>> = repository.getLocationsStream()
}
