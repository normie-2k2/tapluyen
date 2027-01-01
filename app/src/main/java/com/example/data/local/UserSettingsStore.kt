package com.example.data.local

import android.content.Context
import com.example.data.AppSettings
import com.example.data.DefaultMuscleGroups
import com.example.reminder.ReminderConfig
import com.example.reminder.WorkoutReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class UserSettingsStore(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _dayPlans = MutableStateFlow(readDayPlans())
    val dayPlans: StateFlow<Map<String, List<Long>>> = _dayPlans.asStateFlow()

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
        val clamped = seconds.coerceIn(5, 180)
        prefs.edit().putInt(KEY_REST_SECONDS, clamped).apply()
        _settings.value = _settings.value.copy(defaultRestSeconds = clamped)
    }

    fun updateDefaultBetweenWorkoutRestSeconds(seconds: Int) {
        val clamped = seconds.coerceIn(10, 300)
        prefs.edit().putInt(KEY_BETWEEN_WORKOUT_REST_SECONDS, clamped).apply()
        _settings.value = _settings.value.copy(defaultBetweenWorkoutRestSeconds = clamped)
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

    fun addCustomMuscleGroup(name: String): Boolean {
        val clean = name.trim().replace("\n", " ").replace("|", "").replace(",", " ").take(30).trim()
        if (clean.isBlank()) return false
        val existing = _settings.value.allMuscleGroups
        if (existing.any { it.equals(clean, ignoreCase = true) }) return false
        val updated = (_settings.value.customMuscleGroups + clean).distinct()
        saveCustomMuscleGroups(updated)
        return true
    }

    fun removeCustomMuscleGroup(name: String) {
        if (DefaultMuscleGroups.items.any { it.equals(name, ignoreCase = true) }) return
        val updated = _settings.value.customMuscleGroups.filterNot { it.equals(name, ignoreCase = true) }
        saveCustomMuscleGroups(updated)
    }

    private fun saveCustomMuscleGroups(groups: List<String>) {
        prefs.edit().putString(KEY_CUSTOM_MUSCLE_GROUPS, groups.joinToString("|")).apply()
        _settings.value = _settings.value.copy(customMuscleGroups = groups)
    }

    fun setDayPlan(dateKey: String, workoutIds: List<Long>) {
        val clean = workoutIds.distinct()
        val updated = _dayPlans.value.toMutableMap()
        if (clean.isEmpty()) {
            updated.remove(dateKey)
        } else {
            updated[dateKey] = clean
        }
        saveDayPlans(updated)
    }

    fun toggleWorkoutInDayPlan(dateKey: String, workoutId: Long): Boolean {
        val current = _dayPlans.value[dateKey].orEmpty()
        val added = workoutId !in current
        val next = if (added) current + workoutId else current.filterNot { it == workoutId }
        setDayPlan(dateKey, next)
        return added
    }

    fun removeWorkoutFromAllDayPlans(workoutId: Long) {
        val updated = _dayPlans.value.mapValues { (_, ids) ->
            ids.filterNot { it == workoutId }
        }.filterValues { it.isNotEmpty() }
        saveDayPlans(updated)
    }

    private fun saveDayPlans(plans: Map<String, List<Long>>) {
        val root = JSONObject()
        plans.forEach { (dateKey, ids) ->
            val arr = JSONArray()
            ids.forEach { arr.put(it) }
            root.put(dateKey, arr)
        }
        prefs.edit().putString(KEY_DAY_PLANS, root.toString()).apply()
        _dayPlans.value = plans
    }

    private fun readDayPlans(): Map<String, List<Long>> {
        val raw = prefs.getString(KEY_DAY_PLANS, "").orEmpty()
        if (raw.isBlank()) return emptyMap()
        return try {
            val root = JSONObject(raw)
            val result = mutableMapOf<String, List<Long>>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val dateKey = keys.next()
                val arr = root.optJSONArray(dateKey) ?: continue
                val ids = mutableListOf<Long>()
                for (i in 0 until arr.length()) {
                    val id = arr.optLong(i, -1L)
                    if (id > 0L) ids.add(id)
                }
                if (ids.isNotEmpty()) {
                    result[dateKey] = ids.distinct()
                }
            }
            result
        } catch (_: Exception) {
            emptyMap()
        }
    }

    private fun readSettings(): AppSettings {
        val rawMuscles = prefs.getString(KEY_CUSTOM_MUSCLE_GROUPS, "").orEmpty()
        val parsedMuscles = rawMuscles.split("|")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        return AppSettings(
            isDarkTheme = prefs.getBoolean(KEY_DARK_THEME, true),
            dailyGoalMinutes = prefs.getInt(KEY_DAILY_GOAL, 20).coerceIn(5, 180),
            defaultWorkSeconds = prefs.getInt(KEY_WORK_SECONDS, 45).coerceIn(15, 180),
            defaultRestSeconds = prefs.getInt(KEY_REST_SECONDS, 15).coerceIn(5, 180),
            defaultBetweenWorkoutRestSeconds = prefs.getInt(KEY_BETWEEN_WORKOUT_REST_SECONDS, 60).coerceIn(10, 300),
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            reminder = WorkoutReminderScheduler.loadLocalConfig(appContext),
            apkDownloadUrl = prefs.getString(KEY_APK_URL, "").orEmpty(),
            customMuscleGroups = parsedMuscles
        )
    }

    companion object {
        private const val PREFS_NAME = "nhiptap_settings_v2"
        private const val KEY_DARK_THEME = "is_dark_theme"
        private const val KEY_DAILY_GOAL = "daily_goal_minutes"
        private const val KEY_WORK_SECONDS = "default_work_seconds"
        private const val KEY_REST_SECONDS = "default_rest_seconds"
        private const val KEY_BETWEEN_WORKOUT_REST_SECONDS = "default_between_workout_rest_seconds"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_APK_URL = "apk_download_url"
        private const val KEY_CUSTOM_MUSCLE_GROUPS = "custom_muscle_groups"
        private const val KEY_DAY_PLANS = "calendar_day_plans_json"
    }
}
