package com.rim.kmp.presentation.ui.login

import com.rim.kmp.domain.repository.SessionRepository
import dev.mokkery.MockMode
import dev.mokkery.answering.returns
import dev.mokkery.every
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var sessionRepository: SessionRepository

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        sessionRepository = mock(MockMode.autoUnit) {
            every { hasToken() } returns false
        }
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `isLoggedIn is false when no token exists`() {
        every { sessionRepository.hasToken() } returns false

        val viewModel = LoginViewModel(sessionRepository)

        assertFalse(viewModel.isLoggedIn.value)
    }

    @Test
    fun `isLoggedIn is true when token already exists`() {
        every { sessionRepository.hasToken() } returns true

        val viewModel = LoginViewModel(sessionRepository)

        assertTrue(viewModel.isLoggedIn.value)
    }

    @Test
    fun `onLogin saves token and sets isLoggedIn`() = runTest(testDispatcher) {
        every { sessionRepository.hasToken() } returns false

        val viewModel = LoginViewModel(sessionRepository)

        viewModel.onLogin("Rick")
        advanceUntilIdle()

        assertTrue(viewModel.isLoggedIn.value)
        assertFalse(viewModel.isSubmitting.value)
        verify { sessionRepository.saveToken(any()) }
    }

    @Test
    fun `onLogin ignores duplicate submissions`() = runTest(testDispatcher) {
        every { sessionRepository.hasToken() } returns false

        val viewModel = LoginViewModel(sessionRepository)

        viewModel.onLogin("Rick")
        viewModel.onLogin("Morty")
        advanceUntilIdle()

        verify { sessionRepository.saveToken(any()) }
    }
}
