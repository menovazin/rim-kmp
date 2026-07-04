package com.rim.kmp.presentation.ui.episodes

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Episode
import com.rim.kmp.domain.repository.EpisodeRepository
import com.rim.kmp.domain.usecase.GetEpisodes
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.mock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTestApi::class)
class EpisodesScreenTest {

    @Test
    fun `episodes screen displays episode names`() = runComposeUiTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            val episodes = listOf(
                Episode(
                    id = 1,
                    name = "Pilot",
                    episodeCode = "S01E01",
                    airDate = "December 2, 2013",
                    characterIds = listOf(1, 2, 3),
                ),
                Episode(
                    id = 2,
                    name = "Lawnmower Dog",
                    episodeCode = "S02E02",
                    airDate = "December 9, 2013",
                    characterIds = listOf(1, 2),
                ),
            )
            val pagingFlow: Flow<PagingData<Episode>> = flowOf(
                PagingData.from(
                    episodes,
                    LoadStates(
                        refresh = LoadState.NotLoading(endOfPaginationReached = false),
                        prepend = LoadState.NotLoading(endOfPaginationReached = true),
                        append = LoadState.NotLoading(endOfPaginationReached = true),
                    ),
                ),
            )
            val repository: EpisodeRepository = mock {
                every { getEpisodesStream() } returns pagingFlow
            }
            val viewModel = EpisodesViewModel(GetEpisodes(repository))

            setContent {
                Box(modifier = Modifier.size(400.dp, 800.dp)) {
                    EpisodesScreen(
                        viewModel = viewModel,
                        onEpisodeClick = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            waitForIdle()
            onNodeWithText("S01").assertIsDisplayed()
            onNodeWithText("E01").assertIsDisplayed()
            onNodeWithText("Pilot").assertIsDisplayed()
            onNodeWithText("Lawnmower Dog").assertIsDisplayed()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `clicking episode card invokes onEpisodeClick`() = runComposeUiTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            val episode = Episode(
                id = 3,
                name = "Anatomy Park",
                episodeCode = "S01E03",
                airDate = "December 16, 2013",
                characterIds = listOf(1, 2),
            )
            val pagingFlow: Flow<PagingData<Episode>> = flowOf(
                PagingData.from(
                    listOf(episode),
                    LoadStates(
                        refresh = LoadState.NotLoading(endOfPaginationReached = false),
                        prepend = LoadState.NotLoading(endOfPaginationReached = true),
                        append = LoadState.NotLoading(endOfPaginationReached = true),
                    ),
                ),
            )
            val repository: EpisodeRepository = mock {
                every { getEpisodesStream() } returns pagingFlow
            }
            val viewModel = EpisodesViewModel(GetEpisodes(repository))
            var clickedEpisode: Episode? = null

            setContent {
                Box(modifier = Modifier.size(400.dp, 800.dp)) {
                    EpisodesScreen(
                        viewModel = viewModel,
                        onEpisodeClick = { clickedEpisode = it },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            waitForIdle()
            onNodeWithText("Anatomy Park").performClick()
            assertEquals(episode, clickedEpisode)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
