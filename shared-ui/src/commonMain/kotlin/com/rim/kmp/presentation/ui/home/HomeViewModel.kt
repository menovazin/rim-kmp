package com.rim.kmp.presentation.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.StateFlow

private const val KEY_SELECTED_SECTION = "selected_section"

class HomeViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val section: StateFlow<Section> = savedStateHandle.getStateFlow(
        KEY_SELECTED_SECTION,
        Section.CHARACTERS,
    )

    fun selectSection(section: Section) {
        savedStateHandle[KEY_SELECTED_SECTION] = section
    }
}
