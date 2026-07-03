package com.rim.kmp.presentation.ui.episodes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.usecase.GetEpisodes
import kotlinx.coroutines.flow.Flow

class EpisodesViewModel(
    getEpisodes: GetEpisodes,
) : ViewModel() {

    val episodes: Flow<PagingData<Episode>> = getEpisodes()
        .cachedIn(viewModelScope)
}
