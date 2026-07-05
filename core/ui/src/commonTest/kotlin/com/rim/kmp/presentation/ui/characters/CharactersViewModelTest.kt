package com.rim.kmp.presentation.ui.characters

import androidx.paging.PagingData
import com.rim.kmp.domain.entity.Character
import com.rim.kmp.domain.repository.CharacterRepository
import com.rim.kmp.domain.usecase.GetCharacters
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
class CharactersViewModelTest {

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `characters exposes paging flow from use case`() = runTest {
        val characters = listOf(
            Character(
                id = 1,
                name = "Rick Sanchez",
                status = "Alive",
                species = "Human",
                type = "",
                gender = "Male",
                image = "",
                origin = "Earth (C-137)",
                location = "Citadel of Ricks",
                episodeIds = listOf(1, 2),
            ),
        )
        val pagingFlow: Flow<PagingData<Character>> =
            flowOf(PagingData.from(characters))
        val repository: CharacterRepository = mock {
            every { getCharactersStream() } returns pagingFlow
        }
        val getCharacters = GetCharacters(repository)

        val viewModel = CharactersViewModel(getCharacters)

        val first = viewModel.characters.first()
        val second = viewModel.characters.first()
        assertSame(first, second)
        verify { repository.getCharactersStream() }
    }
}
