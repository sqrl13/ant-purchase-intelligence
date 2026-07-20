package com.ant.intelligence.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.antDataStore by preferencesDataStore("ant_preferences")

@Singleton
class PreferencesRepository @Inject constructor(@ApplicationContext private val context: Context) {
    private val onboardingKey = booleanPreferencesKey("onboarding_complete")
    private val analyticsKey = booleanPreferencesKey("analytics_consent")
    private val crashKey = booleanPreferencesKey("crash_consent")
    private val syncKey = booleanPreferencesKey("cloud_sync_consent")
    val onboardingComplete: Flow<Boolean> = context.antDataStore.data.map { it[onboardingKey] ?: false }
    val analyticsConsent: Flow<Boolean> = context.antDataStore.data.map { it[analyticsKey] ?: false }
    val crashConsent: Flow<Boolean> = context.antDataStore.data.map { it[crashKey] ?: false }
    val cloudSyncConsent: Flow<Boolean> = context.antDataStore.data.map { it[syncKey] ?: false }
    suspend fun completeOnboarding() { context.antDataStore.edit { it[onboardingKey] = true } }
    suspend fun resetOnboarding() { context.antDataStore.edit { it.remove(onboardingKey) } }
    suspend fun setAnalyticsConsent(value: Boolean) { context.antDataStore.edit { it[analyticsKey] = value }; runtime().edit().putBoolean("analytics", value).apply() }
    suspend fun setCrashConsent(value: Boolean) { context.antDataStore.edit { it[crashKey] = value }; runtime().edit().putBoolean("crash", value).apply() }
    suspend fun setCloudSyncConsent(value: Boolean) { context.antDataStore.edit { it[syncKey] = value } }
    fun crashConsentNow(): Boolean = runtime().getBoolean("crash", false)
    private fun runtime() = context.getSharedPreferences("ant_privacy_runtime", Context.MODE_PRIVATE)
}
