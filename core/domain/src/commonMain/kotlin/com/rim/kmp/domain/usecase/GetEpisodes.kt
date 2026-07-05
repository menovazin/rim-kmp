package com.rim.kmp.domain.usecase

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.repository.EpisodeRepository
import kotlinx.coroutines.flow.Flow

class GetEpisodes(
    private val repository: EpisodeRepository,
) {
    operator fun invoke(): Flow<PagingData<Episode>> = repository.getEpisodesStream()
}
