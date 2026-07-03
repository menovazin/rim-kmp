package com.rim.kmp.domain.repository

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.entity.PagedResult
import com.rim.kmp.domain.util.Result
import kotlinx.coroutines.flow.Flow

interface EpisodeRepository {
    suspend fun getEpisodes(page: Int): Result<PagedResult<Episode>>

    fun getEpisodesStream(): Flow<PagingData<Episode>>
}
