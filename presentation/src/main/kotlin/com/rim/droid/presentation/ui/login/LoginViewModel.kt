package com.rim.droid.presentation.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rim.droid.domain.repository.SessionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

class LoginViewModel(
    private val sessionRepository: SessionRepository,
) : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(sessionRepository.hasToken())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    fun onLogin(name: String) {
        if (_isSubmitting.value) return
        _isSubmitting.value = true
        viewModelScope.launch {
            val token = generateToken()
            sessionRepository.saveToken(token)
            _isLoggedIn.value = true
        }
    }
}

private fun generateToken(): String =
    Random.nextBytes(16)
        .joinToString("") { byte -> "%02x".format(byte) }
