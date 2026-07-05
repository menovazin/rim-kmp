package com.rim.kmp.presentation.ui.locations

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
import com.rim.kmp.domain.entity.Location
import com.rim.kmp.domain.repository.LocationRepository
import com.rim.kmp.domain.usecase.GetLocations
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
class LocationsScreenTest {

    @Test
    fun `locations screen displays location names`() = runComposeUiTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            val locations = listOf(
                Location(
                    id = 1,
                    name = "Earth (C-137)",
                    type = "Planet",
                    dimension = "Dimension C-137",
                    residentIds = listOf(1, 2, 3),
                ),
                Location(
                    id = 2,
                    name = "Citadel of Ricks",
                    type = "Space station",
                    dimension = "unknown",
                    residentIds = listOf(1, 2),
                ),
            )
            val pagingFlow: Flow<PagingData<Location>> = flowOf(
                PagingData.from(
                    locations,
                    LoadStates(
                        refresh = LoadState.NotLoading(endOfPaginationReached = false),
                        prepend = LoadState.NotLoading(endOfPaginationReached = true),
                        append = LoadState.NotLoading(endOfPaginationReached = true),
                    ),
                ),
            )
            val repository: LocationRepository = mock {
                every { getLocationsStream() } returns pagingFlow
            }
            val viewModel = LocationsViewModel(GetLocations(repository))

            setContent {
                Box(modifier = Modifier.size(400.dp, 800.dp)) {
                    LocationsScreen(
                        viewModel = viewModel,
                        onLocationClick = {},
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            waitForIdle()
            onNodeWithText("Earth (C-137)").assertIsDisplayed()
            onNodeWithText("Citadel of Ricks").assertIsDisplayed()
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `clicking location card invokes onLocationClick`() = runComposeUiTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        try {
            val location = Location(
                id = 3,
                name = "Anatomy Park",
                type = "Microverse",
                dimension = "Dimension C-137",
                residentIds = listOf(1, 2),
            )
            val pagingFlow: Flow<PagingData<Location>> = flowOf(
                PagingData.from(
                    listOf(location),
                    LoadStates(
                        refresh = LoadState.NotLoading(endOfPaginationReached = false),
                        prepend = LoadState.NotLoading(endOfPaginationReached = true),
                        append = LoadState.NotLoading(endOfPaginationReached = true),
                    ),
                ),
            )
            val repository: LocationRepository = mock {
                every { getLocationsStream() } returns pagingFlow
            }
            val viewModel = LocationsViewModel(GetLocations(repository))
            var clickedLocation: Location? = null

            setContent {
                Box(modifier = Modifier.size(400.dp, 800.dp)) {
                    LocationsScreen(
                        viewModel = viewModel,
                        onLocationClick = { clickedLocation = it },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            waitForIdle()
            onNodeWithText("Anatomy Park").performClick()
            assertEquals(location, clickedLocation)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
