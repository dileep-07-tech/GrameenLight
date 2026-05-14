package com.grameenlight.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grameenlight.data.repository.PoleRepository
import com.grameenlight.util.PreferenceManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SplashDestination {
    object Loading : SplashDestination()
    object Onboarding : SplashDestination()
    object Login : SplashDestination()
    object Home : SplashDestination()
}

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val prefs: PreferenceManager,
    private val poleRepository: PoleRepository
) : ViewModel() {

    private val _destination = MutableStateFlow<SplashDestination>(SplashDestination.Loading)
    val destination: StateFlow<SplashDestination> = _destination

    init {
        viewModelScope.launch {
            poleRepository.seedSampleData()
            val onboardingDone = prefs.isOnboardingDone.first()
            val loggedIn = prefs.isLoggedIn.first()
            _destination.value = when {
                !onboardingDone -> SplashDestination.Onboarding
                !loggedIn -> SplashDestination.Login
                else -> SplashDestination.Home
            }
        }
    }
}
