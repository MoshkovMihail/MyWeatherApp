package com.example.myweatherapp.onboarding

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "onboarding_prefs")

@Singleton
class FirstLaunchInfoManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val onboardingKey = booleanPreferencesKey("has_seen_onboarding")

    fun shouldShowOnboarding(): Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[onboardingKey] != true
        }

    fun markOnboardingAsSeen() {
        CoroutineScope(Dispatchers.IO).launch {
            context.dataStore.edit { preferences ->
                preferences[onboardingKey] = true
            }
        }
    }
}
