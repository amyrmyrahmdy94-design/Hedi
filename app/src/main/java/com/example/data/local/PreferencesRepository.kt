package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppAccentPalette
import com.example.data.model.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pildarDataStore: DataStore<Preferences> by preferencesDataStore(name = "pildar_prefs")

data class UserSettings(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val accentPalette: AppAccentPalette = AppAccentPalette.COPPER,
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
    val hasCompletedInitialBalanceOnboarding: Boolean = false,
    val splitNeedsPercent: Int = 50,
    val splitWantsPercent: Int = 30,
    val splitSavingsPercent: Int = 20,
    val pomodoroFocusMinutes: Int = 25,
    val pomodoroShortBreakMinutes: Int = 5,
    val pomodoroLongBreakMinutes: Int = 15,
    val pomodoroCompletedSessionsToday: Int = 0,
    val pomodoroSessionDateKey: String = "",
    val updateGithubRepo: String = "",
    val lastNotifiedUpdateTag: String = "",
    val userDisplayName: String = ""
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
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
        val SPLIT_NEEDS_PERCENT = intPreferencesKey("split_needs_percent")
        val SPLIT_WANTS_PERCENT = intPreferencesKey("split_wants_percent")
        val SPLIT_SAVINGS_PERCENT = intPreferencesKey("split_savings_percent")
        val POMODORO_FOCUS_MIN = intPreferencesKey("pomodoro_focus_min")
        val POMODORO_SHORT_BREAK_MIN = intPreferencesKey("pomodoro_short_break_min")
        val POMODORO_LONG_BREAK_MIN = intPreferencesKey("pomodoro_long_break_min")
        val POMODORO_COMPLETED_COUNT = intPreferencesKey("pomodoro_completed_count")
        val POMODORO_SESSION_DATE_KEY = stringPreferencesKey("pomodoro_session_date_key")
        val UPDATE_GITHUB_REPO = stringPreferencesKey("update_github_repo")
        val LAST_NOTIFIED_UPDATE_TAG = stringPreferencesKey("last_notified_update_tag")
        val USER_DISPLAY_NAME = stringPreferencesKey("user_display_name")
    }

    val settingsFlow: Flow<UserSettings> = context.pildarDataStore.data.map { prefs ->
        val rawNeeds = (prefs[Keys.SPLIT_NEEDS_PERCENT] ?: 50).coerceIn(0, 100)
        val rawWants = (prefs[Keys.SPLIT_WANTS_PERCENT] ?: 30).coerceIn(0, 100 - rawNeeds)
        val rawSavings = (100 - rawNeeds - rawWants).coerceIn(0, 100)
        UserSettings(
            themeMode = AppThemeMode.fromName(prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK.name),
            accentPalette = AppAccentPalette.fromName(prefs[Keys.ACCENT_PALETTE] ?: AppAccentPalette.COPPER.name),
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
            hasCompletedInitialBalanceOnboarding = prefs[Keys.INITIAL_BALANCE_ONBOARDING_DONE] ?: false,
            splitNeedsPercent = rawNeeds,
            splitWantsPercent = rawWants,
            splitSavingsPercent = rawSavings,
            pomodoroFocusMinutes = (prefs[Keys.POMODORO_FOCUS_MIN] ?: 25).coerceIn(5, 120),
            pomodoroShortBreakMinutes = (prefs[Keys.POMODORO_SHORT_BREAK_MIN] ?: 5).coerceIn(1, 45),
            pomodoroLongBreakMinutes = (prefs[Keys.POMODORO_LONG_BREAK_MIN] ?: 15).coerceIn(5, 60),
            pomodoroCompletedSessionsToday = (prefs[Keys.POMODORO_COMPLETED_COUNT] ?: 0).coerceAtLeast(0),
            pomodoroSessionDateKey = prefs[Keys.POMODORO_SESSION_DATE_KEY] ?: "",
            updateGithubRepo = prefs[Keys.UPDATE_GITHUB_REPO] ?: "",
            lastNotifiedUpdateTag = prefs[Keys.LAST_NOTIFIED_UPDATE_TAG] ?: "",
            userDisplayName = prefs[Keys.USER_DISPLAY_NAME] ?: ""
        )
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.pildarDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setAccentPalette(palette: AppAccentPalette) {
        context.pildarDataStore.edit { it[Keys.ACCENT_PALETTE] = palette.name }
    }

    suspend fun setIncomeSplitRules(needs: Int, wants: Int, savings: Int) {
        val safeNeeds = needs.coerceIn(0, 100)
        val safeWants = wants.coerceIn(0, 100 - safeNeeds)
        val safeSavings = (100 - safeNeeds - safeWants).coerceIn(0, 100)
        context.pildarDataStore.edit {
            it[Keys.SPLIT_NEEDS_PERCENT] = safeNeeds
            it[Keys.SPLIT_WANTS_PERCENT] = safeWants
            it[Keys.SPLIT_SAVINGS_PERCENT] = safeSavings
        }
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

    suspend fun setPomodoroDurations(focusMinutes: Int, shortBreakMinutes: Int, longBreakMinutes: Int) {
        context.pildarDataStore.edit {
            it[Keys.POMODORO_FOCUS_MIN] = focusMinutes.coerceIn(5, 120)
            it[Keys.POMODORO_SHORT_BREAK_MIN] = shortBreakMinutes.coerceIn(1, 45)
            it[Keys.POMODORO_LONG_BREAK_MIN] = longBreakMinutes.coerceIn(5, 60)
        }
    }

    suspend fun recordCompletedPomodoroSession(todayKey: String) {
        context.pildarDataStore.edit { prefs ->
            val currentDate = prefs[Keys.POMODORO_SESSION_DATE_KEY] ?: ""
            val currentCount = if (currentDate == todayKey) (prefs[Keys.POMODORO_COMPLETED_COUNT] ?: 0) else 0
            prefs[Keys.POMODORO_SESSION_DATE_KEY] = todayKey
            prefs[Keys.POMODORO_COMPLETED_COUNT] = currentCount + 1
        }
    }

    suspend fun setUpdateGithubRepo(repoSlug: String) {
        context.pildarDataStore.edit { it[Keys.UPDATE_GITHUB_REPO] = repoSlug.trim() }
    }

    suspend fun setLastNotifiedUpdateTag(tag: String) {
        context.pildarDataStore.edit { it[Keys.LAST_NOTIFIED_UPDATE_TAG] = tag.trim() }
    }

    suspend fun setUserDisplayName(name: String) {
        context.pildarDataStore.edit { it[Keys.USER_DISPLAY_NAME] = name.trim() }
    }

    suspend fun resetDefaults() {
        context.pildarDataStore.edit { it.clear() }
    }
}
