package com.screensense.data.settings

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.store by preferencesDataStore("settings")

@Singleton
class SettingsRepository @Inject constructor(@ApplicationContext private val ctx: Context) {
    private val onboarding = booleanPreferencesKey("onboarding_done")
    private val backfill = booleanPreferencesKey("backfill_done")
    private val notifAsked = booleanPreferencesKey("notif_prompt_shown")
    val onboardingDone: Flow<Boolean> = ctx.store.data.map { it[onboarding] ?: false }
    suspend fun setOnboardingDone() { ctx.store.edit { it[onboarding] = true } }
    suspend fun backfillDone() = ctx.store.data.first()[backfill] ?: false
    suspend fun notifPromptShown() = ctx.store.data.first()[notifAsked] ?: false
    suspend fun setNotifPromptShown() { ctx.store.edit { it[notifAsked] = true } }
    suspend fun setBackfillDone() { ctx.store.edit { it[backfill] = true } }
}
