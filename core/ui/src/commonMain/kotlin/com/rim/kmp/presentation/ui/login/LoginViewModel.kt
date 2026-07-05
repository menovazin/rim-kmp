package com.rim.kmp.presentation.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rim.kmp.domain.repository.SessionRepository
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
            try {
                val token = generateToken()
                sessionRepository.saveToken(token)
                _isLoggedIn.value = true
            } finally {
                _isSubmitting.value = false
            }
        }
    }
}

private fun generateToken(): String =
    Random.nextBytes(16)
        .joinToString("") { byte ->
            (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
        }