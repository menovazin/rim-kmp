package com.rim.kmp.presentation.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val KEY_SELECTED_SECTION = "selected_section"

class HomeViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    // Persist the section as its enum name: the multiplatform SavedStateHandle
    // only supports primitives/String, not arbitrary enum instances.
    private val _section = MutableStateFlow(
        runCatching {
            Section.valueOf(savedStateHandle[KEY_SELECTED_SECTION] ?: Section.CHARACTERS.name)
        }.getOrDefault(Section.CHARACTERS),
    )
    val section: StateFlow<Section> = _section.asStateFlow()

    fun selectSection(section: Section) {
        savedStateHandle[KEY_SELECTED_SECTION] = section.name
        _section.value = section
    }
}
