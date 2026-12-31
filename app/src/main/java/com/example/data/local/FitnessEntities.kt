package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.WorkoutCategory
import com.example.data.WorkoutItem
import com.example.data.WorkoutLog
import com.example.data.distributeRepsPerSet

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val code: String,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val calories: Int,
    val exercisesSerialized: String,
    val sets: Int = 3,
    val reps: Int = 12,
    val totalReps: Int = 36,
    val workSeconds: Int,
    val restSeconds: Int,
    val betweenWorkoutRestSeconds: Int = 60,
    val muscleGroupsSerialized: String = "",
    val imagePath: String? = null,
    val builtIn: Boolean = false,
    val inPrivateLibrary: Boolean = false,
    val inTodayPlan: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): WorkoutItem = WorkoutItem(
        id = id,
        code = code,
        title = title,
        category = WorkoutCategory.fromRaw(category),
        durationMinutes = durationMinutes,
        calories = calories,
        exercises = exercisesSerialized
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotBlank() },
        sets = sets.coerceIn(1, 20),
        totalReps = totalReps.coerceIn(1, 2000),
        workSeconds = workSeconds,
        restSeconds = restSeconds.coerceIn(5, 180),
        betweenWorkoutRestSeconds = betweenWorkoutRestSeconds.coerceIn(10, 300),
        muscleGroups = muscleGroupsSerialized
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() },
        imagePath = imagePath,
        builtIn = builtIn,
        inPrivateLibrary = inPrivateLibrary,
        inTodayPlan = inTodayPlan,
        createdAtMillis = createdAtMillis
    )
}

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val category: String,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val completedCount: Int,
    val dateKey: String,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun toDomain(): WorkoutLog = WorkoutLog(
        id = id,
        title = title,
        category = WorkoutCategory.fromRaw(category),
        durationMinutes = durationMinutes,
        caloriesBurned = caloriesBurned,
        completedCount = completedCount,
        dateKey = dateKey,
        createdAtMillis = createdAtMillis
    )
}

fun WorkoutItem.toEntity(): WorkoutEntity {
    val safeSets = sets.coerceIn(1, 20)
    val safeTotal = totalReps.coerceIn(1, 2000)
    val firstSetReps = distributeRepsPerSet(safeTotal, safeSets).firstOrNull()?.coerceIn(1, 200) ?: 12
    return WorkoutEntity(
        id = id,
        code = code,
        title = title,
        category = category.name,
        durationMinutes = durationMinutes,
        calories = calories,
        exercisesSerialized = exercises.joinToString("\n"),
        sets = safeSets,
        reps = firstSetReps,
        totalReps = safeTotal,
        workSeconds = workSeconds,
        restSeconds = restSeconds.coerceIn(5, 180),
        betweenWorkoutRestSeconds = betweenWorkoutRestSeconds.coerceIn(10, 300),
        muscleGroupsSerialized = muscleGroups.joinToString(","),
        imagePath = imagePath,
        builtIn = builtIn,
        inPrivateLibrary = inPrivateLibrary,
        inTodayPlan = inTodayPlan,
        createdAtMillis = createdAtMillis
    )
}
