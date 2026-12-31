package com.example.data.local

import android.content.Context
import com.example.data.AppSettings
import com.example.reminder.ReminderConfig
import com.example.reminder.WorkoutReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserSettingsStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun setDarkTheme(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
        _settings.value = _settings.value.copy(isDarkTheme = isDark)
    }

    fun updateDailyGoal(minutes: Int) {
        val clamped = minutes.coerceIn(5, 180)
        prefs.edit().putInt(KEY_DAILY_GOAL, clamped).apply()
        _settings.value = _settings.value.copy(dailyGoalMinutes = clamped)
    }

    fun updateDefaultWorkSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(15, 180)
        prefs.edit().putInt(KEY_WORK_SECONDS, clamped).apply()
        _settings.value = _settings.value.copy(defaultWorkSeconds = clamped)
    }

    fun updateDefaultRestSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(5, 90)
        prefs.edit().putInt(KEY_REST_SECONDS, clamped).apply()
        _settings.value = _settings.value.copy(defaultRestSeconds = clamped)
    }

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
        _settings.value = _settings.value.copy(soundEnabled = enabled)
    }

    fun updateReminder(config: ReminderConfig) {
        val sanitized = config.copy(
            hour = config.hour.coerceIn(0, 23),
            minute = config.minute.coerceIn(0, 59),
            days = config.days.filter { it in 1..7 }.distinct().sorted(),
            message = config.message.trim().ifBlank { "Đến giờ tập!" }.take(140)
        )
        WorkoutReminderScheduler.saveAndSchedule(appContext, sanitized)
        _settings.value = _settings.value.copy(reminder = sanitized)
    }

    fun updateApkDownloadUrl(url: String) {
        val trimmed = url.trim().take(400)
        prefs.edit().putString(KEY_APK_URL, trimmed).apply()
        _settings.value = _settings.value.copy(apkDownloadUrl = trimmed)
    }

    private fun readSettings(): AppSettings = AppSettings(
        isDarkTheme = prefs.getBoolean(KEY_DARK_THEME, true),
        dailyGoalMinutes = prefs.getInt(KEY_DAILY_GOAL, 20).coerceIn(5, 180),
        defaultWorkSeconds = prefs.getInt(KEY_WORK_SECONDS, 45).coerceIn(15, 180),
        defaultRestSeconds = prefs.getInt(KEY_REST_SECONDS, 15).coerceIn(5, 90),
        soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
        reminder = WorkoutReminderScheduler.loadLocalConfig(appContext),
        apkDownloadUrl = prefs.getString(KEY_APK_URL, "").orEmpty()
    )

    companion object {
        private const val PREFS_NAME = "nhiptap_settings_v2"
        private const val KEY_DARK_THEME = "is_dark_theme"
        private const val KEY_DAILY_GOAL = "daily_goal_minutes"
        private const val KEY_WORK_SECONDS = "default_work_seconds"
        private const val KEY_REST_SECONDS = "default_rest_seconds"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_APK_URL = "apk_download_url"
    }
}
