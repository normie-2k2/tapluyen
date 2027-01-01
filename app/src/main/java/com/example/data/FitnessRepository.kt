package com.example.data

import com.example.data.local.FitnessDao
import com.example.data.local.UserSettingsStore
import com.example.data.local.WorkoutLogEntity
import com.example.data.local.toEntity
import com.example.reminder.ReminderConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map

class FitnessRepository(
    private val dao: FitnessDao,
    private val settingsStore: UserSettingsStore
) {
    fun observeSettings(): StateFlow<AppSettings> = settingsStore.settings

    fun observeDayPlans(): StateFlow<Map<String, List<Long>>> = settingsStore.dayPlans

    fun observeAllWorkouts(): Flow<List<WorkoutItem>> =
        dao.observeAllWorkouts().map { list -> list.map { it.toDomain() } }

    fun observeWorkoutLogs(): Flow<List<WorkoutLog>> =
        dao.observeWorkoutLogs().map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        if (dao.countWorkouts() == 0) {
            dao.insertWorkouts(WorkoutCatalog.builtInSeeds.map { it.toEntity() })
        }
    }

    suspend fun setInPrivateLibrary(workoutId: Long, inPrivate: Boolean) {
        dao.setInPrivateLibrary(workoutId, inPrivate)
    }

    suspend fun setInTodayPlan(workoutId: Long, inToday: Boolean) {
        if (inToday) {
            dao.setInPrivateLibrary(workoutId, true)
        }
        dao.setInTodayPlan(workoutId, inToday)
    }

    suspend fun saveWorkout(item: WorkoutItem): Long {
        val safeTitle = item.title.trim().take(60)
        val safeExercises = item.exercises
            .map { it.trim().take(60) }
            .filter { it.isNotBlank() }
            .ifEmpty { listOf(safeTitle) }
        val duration = item.durationMinutes.coerceIn(1, 180)
        val calories = item.calories.coerceIn(1, 3000)
        val safeSets = item.sets.coerceIn(1, 20)
        val safeTotalReps = item.totalReps.coerceIn(1, 2000)
        val safeWork = item.workSeconds.coerceIn(10, 300)
        val safeRest = item.restSeconds.coerceIn(5, 180)
        val safeBetweenRest = item.betweenWorkoutRestSeconds.coerceIn(10, 300)
        val safeMuscles = item.muscleGroups
            .map { it.trim().replace(",", " ").take(30) }
            .filter { it.isNotBlank() }
            .distinct()
        return dao.insertWorkout(
            item.copy(
                code = item.code.ifBlank { "custom_${System.currentTimeMillis()}" },
                title = safeTitle,
                exercises = safeExercises,
                sets = safeSets,
                totalReps = safeTotalReps,
                workSeconds = safeWork,
                restSeconds = safeRest,
                betweenWorkoutRestSeconds = safeBetweenRest,
                muscleGroups = safeMuscles,
                durationMinutes = duration,
                calories = calories,
                inPrivateLibrary = if (item.inTodayPlan) true else item.inPrivateLibrary
            ).toEntity()
        )
    }

    suspend fun deleteCustomWorkout(workoutId: Long) {
        dao.deleteCustomWorkout(workoutId)
        settingsStore.removeWorkoutFromAllDayPlans(workoutId)
    }

    suspend fun logSession(
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        caloriesBurned: Int,
        completedCount: Int,
        dateKey: String
    ): Long {
        return dao.insertWorkoutLog(
            WorkoutLogEntity(
                title = title.trim().ifBlank { "Buổi tập" }.take(80),
                category = category.name,
                durationMinutes = durationMinutes.coerceIn(1, 240),
                caloriesBurned = caloriesBurned.coerceIn(0, 3000),
                completedCount = completedCount.coerceIn(1, 100),
                dateKey = dateKey,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteWorkoutLog(logId: Long) {
        dao.deleteWorkoutLogById(logId)
    }

    fun setDarkTheme(isDark: Boolean) = settingsStore.setDarkTheme(isDark)
    fun updateDailyGoal(minutes: Int) = settingsStore.updateDailyGoal(minutes)
    fun updateDefaultWorkSeconds(seconds: Int) = settingsStore.updateDefaultWorkSeconds(seconds)
    fun updateDefaultRestSeconds(seconds: Int) = settingsStore.updateDefaultRestSeconds(seconds)
    fun updateDefaultBetweenWorkoutRestSeconds(seconds: Int) = settingsStore.updateDefaultBetweenWorkoutRestSeconds(seconds)
    fun setSoundEnabled(enabled: Boolean) = settingsStore.setSoundEnabled(enabled)
    fun updateReminder(config: ReminderConfig) = settingsStore.updateReminder(config)
    fun updateApkDownloadUrl(url: String) = settingsStore.updateApkDownloadUrl(url)
    fun addCustomMuscleGroup(name: String): Boolean = settingsStore.addCustomMuscleGroup(name)
    fun removeCustomMuscleGroup(name: String) = settingsStore.removeCustomMuscleGroup(name)
    fun setDayPlan(dateKey: String, workoutIds: List<Long>) = settingsStore.setDayPlan(dateKey, workoutIds)
    fun toggleWorkoutInDayPlan(dateKey: String, workoutId: Long): Boolean =
        settingsStore.toggleWorkoutInDayPlan(dateKey, workoutId)
}
