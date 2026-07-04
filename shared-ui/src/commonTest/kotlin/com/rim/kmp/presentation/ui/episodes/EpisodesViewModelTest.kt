package com.rim.kmp.presentation.ui.episodes

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.repository.EpisodeRepository
import com.rim.kmp.domain.usecase.GetEpisodes
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertSame
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class EpisodesViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `episodes exposes paging flow from use case`() = runTest {
        val episodes = listOf(
            Episode(
                id = 1,
                name = "Pilot",
                episodeCode = "S01E01",
                airDate = "December 2, 2013",
                characterIds = listOf(1, 2, 3),
            ),
        )
        val pagingFlow: Flow<PagingData<Episode>> =
            flowOf(PagingData.from(episodes))
        val repository: EpisodeRepository = mock {
            every { getEpisodesStream() } returns pagingFlow
        }
        val getEpisodes = GetEpisodes(repository)

        val viewModel = EpisodesViewModel(getEpisodes)

        val first = viewModel.episodes.first()
        val second = viewModel.episodes.first()
        assertSame(first, second)
        verify { repository.getEpisodesStream() }
    }
}
