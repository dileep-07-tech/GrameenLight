package com.grameenlight.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.util.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val prefs: PreferenceManager
) : ViewModel() {

    private val _loginSuccess = MutableStateFlow(false)
    val loginSuccess: StateFlow<Boolean> = _loginSuccess

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun login(name: String, pin: String) {
        if (name.isBlank()) {
            _error.value = "Please enter your name"
            return
        }
        if (pin.length < 4) {
            _error.value = "PIN must be at least 4 digits"
            return
        }
        viewModelScope.launch {
            prefs.login(name.trim())
            _loginSuccess.value = true
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefs.setOnboardingDone() }
    }

    fun clearError() { _error.value = null }
}
