package com.grameenlight.util

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceManager @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    companion object {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LOGGED_IN = booleanPreferencesKey("logged_in")
        val USERNAME = stringPreferencesKey("username")
    }

    val isOnboardingDone: Flow<Boolean> = dataStore.data.map { it[ONBOARDING_DONE] ?: false }
    val isLoggedIn: Flow<Boolean> = dataStore.data.map { it[LOGGED_IN] ?: false }
    val username: Flow<String> = dataStore.data.map { it[USERNAME] ?: "" }

    suspend fun setOnboardingDone() {
        dataStore.edit { it[ONBOARDING_DONE] = true }
    }

    suspend fun login(name: String) {
        dataStore.edit {
            it[LOGGED_IN] = true
            it[USERNAME] = name
        }
    }

    suspend fun logout() {
        dataStore.edit {
            it[LOGGED_IN] = false
            it[USERNAME] = ""
        }
    }
}
