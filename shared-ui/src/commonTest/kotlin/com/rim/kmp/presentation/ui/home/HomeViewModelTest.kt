package com.rim.kmp.presentation.ui.home

import androidx.lifecycle.SavedStateHandle
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial section defaults to CHARACTERS`() = runTest(testDispatcher) {
        val viewModel = HomeViewModel(SavedStateHandle())

        assertEquals(Section.CHARACTERS, viewModel.section.value)
    }

    @Test
    fun `selectSection updates active section`() = runTest(testDispatcher) {
        val viewModel = HomeViewModel(SavedStateHandle())

        viewModel.selectSection(Section.EPISODES)

        assertEquals(Section.EPISODES, viewModel.section.value)
    }

    @Test
    fun `section is restored from SavedStateHandle`() = runTest(testDispatcher) {
        val savedState = SavedStateHandle()
        savedState["selected_section"] = Section.LOCATIONS.name

        val viewModel = HomeViewModel(savedState)

        assertEquals(Section.LOCATIONS, viewModel.section.value)
    }
}
