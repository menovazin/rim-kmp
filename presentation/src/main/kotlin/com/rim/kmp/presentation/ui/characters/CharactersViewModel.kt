package com.rim.kmp.presentation.ui.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.usecase.GetCharacters
import kotlinx.coroutines.flow.Flow

class CharactersViewModel(
    getCharacters: GetCharacters,
) : ViewModel() {

    val characters: Flow<PagingData<Character>> = getCharacters()
        .cachedIn(viewModelScope)
}
