package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SubscriptionTier
import com.example.data.model.SupportedLanguage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.creatorDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "creator_studio_prefs"
)

data class UserPreferencesState(
    val isDarkTheme: Boolean = true,
    val defaultLanguage: String = SupportedLanguage.ENGLISH.displayName,
    val offlineMode: Boolean = false,
    val autoFailoverOnRateLimit: Boolean = true,
    val creatorName: String = "Creator",
    val subscriptionTier: SubscriptionTier = SubscriptionTier.FREE,
    val dailyGenerationsUsed: Int = 0,
    val lastUsageDate: String = ""
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val AUTO_FAILOVER = booleanPreferencesKey("auto_failover")
        val CREATOR_NAME = stringPreferencesKey("creator_name")
        val SUBSCRIPTION_TIER = stringPreferencesKey("subscription_tier")
        val DAILY_GENERATIONS_USED = intPreferencesKey("daily_generations_used")
        val LAST_USAGE_DATE = stringPreferencesKey("last_usage_date")
    }

    val state: Flow<UserPreferencesState> = context.creatorDataStore.data.map { prefs ->
        val today = todayString()
        val storedDate = prefs[Keys.LAST_USAGE_DATE].orEmpty()
        val usedToday = if (storedDate == today) prefs[Keys.DAILY_GENERATIONS_USED] ?: 0 else 0
        UserPreferencesState(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            defaultLanguage = prefs[Keys.DEFAULT_LANGUAGE] ?: SupportedLanguage.ENGLISH.displayName,
            offlineMode = prefs[Keys.OFFLINE_MODE] ?: false,
            autoFailoverOnRateLimit = prefs[Keys.AUTO_FAILOVER] ?: true,
            creatorName = prefs[Keys.CREATOR_NAME]?.takeIf { it.isNotBlank() } ?: "Creator",
            subscriptionTier = SubscriptionTier.fromName(prefs[Keys.SUBSCRIPTION_TIER] ?: "FREE"),
            dailyGenerationsUsed = usedToday,
            lastUsageDate = today
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.creatorDataStore.edit { it[Keys.IS_DARK_THEME] = enabled }
    }

    suspend fun setDefaultLanguage(language: String) {
        context.creatorDataStore.edit { it[Keys.DEFAULT_LANGUAGE] = language }
    }

    suspend fun setOfflineMode(enabled: Boolean) {
        context.creatorDataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    }

    suspend fun setAutoFailover(enabled: Boolean) {
        context.creatorDataStore.edit { it[Keys.AUTO_FAILOVER] = enabled }
    }

    suspend fun setCreatorName(name: String) {
        context.creatorDataStore.edit { it[Keys.CREATOR_NAME] = name.trim().ifBlank { "Creator" } }
    }

    suspend fun setSubscriptionTier(tier: SubscriptionTier) {
        context.creatorDataStore.edit { it[Keys.SUBSCRIPTION_TIER] = tier.name }
    }

    suspend fun incrementDailyUsage() {
        val today = todayString()
        context.creatorDataStore.edit { prefs ->
            val current = if (prefs[Keys.LAST_USAGE_DATE] == today) {
                prefs[Keys.DAILY_GENERATIONS_USED] ?: 0
            } else {
                0
            }
            prefs[Keys.LAST_USAGE_DATE] = today
            prefs[Keys.DAILY_GENERATIONS_USED] = current + 1
        }
    }

    private fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
}
