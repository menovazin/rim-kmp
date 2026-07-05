package com.rim.kmp.presentation.ui.locations

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Location
import com.rim.kmp.domain.repository.LocationRepository
import com.rim.kmp.domain.usecase.GetLocations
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
class LocationsViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `locations exposes paging flow from use case`() = runTest {
        val locations = listOf(
            Location(
                id = 1,
                name = "Earth (C-137)",
                type = "Planet",
                dimension = "Dimension C-137",
                residentIds = listOf(1, 2, 3),
            ),
        )
        val pagingFlow: Flow<PagingData<Location>> =
            flowOf(PagingData.from(locations))
        val repository: LocationRepository = mock {
            every { getLocationsStream() } returns pagingFlow
        }
        val getLocations = GetLocations(repository)

        val viewModel = LocationsViewModel(getLocations)

        val first = viewModel.locations.first()
        val second = viewModel.locations.first()
        assertSame(first, second)
        verify { repository.getLocationsStream() }
    }
}
