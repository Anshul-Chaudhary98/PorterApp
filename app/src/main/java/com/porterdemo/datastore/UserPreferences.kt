package com.porterdemo.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "porter_prefs")

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_ONBOARDING_DONE = booleanPreferencesKey("is_onboarding_done")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_ID = stringPreferencesKey("user_id")
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val IS_ON_DUTY = booleanPreferencesKey("is_on_duty")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val IS_DEMO_DATA_SEEDED = booleanPreferencesKey("is_demo_data_seeded")
    }

    val isLoggedIn: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[IS_LOGGED_IN] ?: false }

    val isOnboardingDone: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[IS_ONBOARDING_DONE] ?: false }

    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[IS_DARK_MODE] ?: false }

    val isOnDuty: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[IS_ON_DUTY] ?: false }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[NOTIFICATIONS_ENABLED] ?: true }

    val isDemoDataSeeded: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[IS_DEMO_DATA_SEEDED] ?: false }

    val userPhone: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[USER_PHONE] ?: "" }

    val userName: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[USER_NAME] ?: "" }

    suspend fun setLoggedIn(isLoggedIn: Boolean) {
        context.dataStore.edit { it[IS_LOGGED_IN] = isLoggedIn }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[IS_ONBOARDING_DONE] = done }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.dataStore.edit { it[IS_DARK_MODE] = isDark }
    }

    suspend fun setOnDuty(isOnDuty: Boolean) {
        context.dataStore.edit { it[IS_ON_DUTY] = isOnDuty }
    }

    suspend fun setUserPhone(phone: String) {
        context.dataStore.edit { it[USER_PHONE] = phone }
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun setUserId(id: String) {
        context.dataStore.edit { it[USER_ID] = id }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDemoDataSeeded(seeded: Boolean) {
        context.dataStore.edit { it[IS_DEMO_DATA_SEEDED] = seeded }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}