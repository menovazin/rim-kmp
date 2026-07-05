package com.rim.kmp.domain.usecase

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.repository.CharacterRepository
import kotlinx.coroutines.flow.Flow

/**
 * Exposes the paginated stream of characters to the presentation layer.
 */
class GetCharacters(
    private val repository: CharacterRepository,
) {
    operator fun invoke(): Flow<PagingData<Character>> = repository.getCharactersStream()
}
