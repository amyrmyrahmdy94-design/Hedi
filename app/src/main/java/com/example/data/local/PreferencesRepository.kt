package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pildarDataStore: DataStore<Preferences> by preferencesDataStore(name = "pildar_prefs")

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val funnyMessagesEnabled: Boolean = true,
    val showRialInsteadOfToman: Boolean = false,
    val usePersianDigits: Boolean = false,
    val hideBalances: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val budgetAlertsEnabled: Boolean = true,
    val goalRemindersEnabled: Boolean = true,
    val recurringRemindersEnabled: Boolean = true,
    val priceAlertsEnabled: Boolean = true,
    val selectedCity: String = "تهران",
    val authorizedPriceProviderUrl: String = "",
    val cashOffsetToman: Long = 0L,
    val hasCompletedInitialBalanceOnboarding: Boolean = false
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FUNNY_MESSAGES = booleanPreferencesKey("funny_messages_enabled")
        val SHOW_RIAL = booleanPreferencesKey("show_rial")
        val PERSIAN_DIGITS = booleanPreferencesKey("persian_digits_v2")
        val HIDE_BALANCES = booleanPreferencesKey("hide_balances")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val BUDGET_ALERTS = booleanPreferencesKey("budget_alerts")
        val GOAL_REMINDERS = booleanPreferencesKey("goal_reminders")
        val RECURRING_REMINDERS = booleanPreferencesKey("recurring_reminders")
        val PRICE_ALERTS = booleanPreferencesKey("price_alerts")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val PRICE_PROVIDER_URL = stringPreferencesKey("price_provider_url")
        val CASH_OFFSET_TOMAN = longPreferencesKey("cash_offset_toman")
        val INITIAL_BALANCE_ONBOARDING_DONE = booleanPreferencesKey("initial_balance_onboarding_done")
    }

    val settingsFlow: Flow<UserSettings> = context.pildarDataStore.data.map { prefs ->
        UserSettings(
            themeMode = AppThemeMode.fromName(prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK.name),
            funnyMessagesEnabled = prefs[Keys.FUNNY_MESSAGES] ?: true,
            showRialInsteadOfToman = prefs[Keys.SHOW_RIAL] ?: false,
            usePersianDigits = prefs[Keys.PERSIAN_DIGITS] ?: false,
            hideBalances = prefs[Keys.HIDE_BALANCES] ?: false,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            budgetAlertsEnabled = prefs[Keys.BUDGET_ALERTS] ?: true,
            goalRemindersEnabled = prefs[Keys.GOAL_REMINDERS] ?: true,
            recurringRemindersEnabled = prefs[Keys.RECURRING_REMINDERS] ?: true,
            priceAlertsEnabled = prefs[Keys.PRICE_ALERTS] ?: true,
            selectedCity = prefs[Keys.SELECTED_CITY] ?: "تهران",
            authorizedPriceProviderUrl = prefs[Keys.PRICE_PROVIDER_URL] ?: "",
            cashOffsetToman = prefs[Keys.CASH_OFFSET_TOMAN] ?: 0L,
            hasCompletedInitialBalanceOnboarding = prefs[Keys.INITIAL_BALANCE_ONBOARDING_DONE] ?: false
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.pildarDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setFunnyMessagesEnabled(enabled: Boolean) {
        context.pildarDataStore.edit { it[Keys.FUNNY_MESSAGES] = enabled }
    }

    suspend fun setShowRial(showRial: Boolean) {
        context.pildarDataStore.edit { it[Keys.SHOW_RIAL] = showRial }
    }

    suspend fun setUsePersianDigits(enabled: Boolean) {
        context.pildarDataStore.edit { it[Keys.PERSIAN_DIGITS] = enabled }
    }

    suspend fun setHideBalances(hide: Boolean) {
        context.pildarDataStore.edit { it[Keys.HIDE_BALANCES] = hide }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.pildarDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setBudgetAlertsEnabled(enabled: Boolean) {
        context.pildarDataStore.edit { it[Keys.BUDGET_ALERTS] = enabled }
    }

    suspend fun setGoalRemindersEnabled(enabled: Boolean) {
        context.pildarDataStore.edit { it[Keys.GOAL_REMINDERS] = enabled }
    }

    suspend fun setRecurringRemindersEnabled(enabled: Boolean) {
        context.pildarDataStore.edit { it[Keys.RECURRING_REMINDERS] = enabled }
    }

    suspend fun setPriceAlertsEnabled(enabled: Boolean) {
        context.pildarDataStore.edit { it[Keys.PRICE_ALERTS] = enabled }
    }

    suspend fun setSelectedCity(city: String) {
        context.pildarDataStore.edit { it[Keys.SELECTED_CITY] = city }
    }

    suspend fun setAuthorizedPriceProviderUrl(url: String) {
        context.pildarDataStore.edit { it[Keys.PRICE_PROVIDER_URL] = url.trim() }
    }

    suspend fun setCashOffsetToman(offsetToman: Long) {
        context.pildarDataStore.edit { it[Keys.CASH_OFFSET_TOMAN] = offsetToman }
    }

    suspend fun setInitialBalanceOnboardingDone(done: Boolean) {
        context.pildarDataStore.edit { it[Keys.INITIAL_BALANCE_ONBOARDING_DONE] = done }
    }

    suspend fun resetDefaults() {
        context.pildarDataStore.edit { it.clear() }
    }
}
