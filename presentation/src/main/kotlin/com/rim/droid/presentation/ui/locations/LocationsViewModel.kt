package com.rim.droid.presentation.ui.locations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rim.droid.domain.entity.Location
import com.rim.droid.domain.usecase.GetLocations
import kotlinx.coroutines.flow.Flow

class LocationsViewModel(
    getLocations: GetLocations,
) : ViewModel() {

    val locations: Flow<PagingData<Location>> = getLocations()
        .cachedIn(viewModelScope)
}
