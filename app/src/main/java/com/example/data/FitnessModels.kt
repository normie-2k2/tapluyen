package com.example.data

import com.example.reminder.ReminderConfig

enum class WorkoutCategory(val labelVi: String) {
    FULL_BODY("Toàn thân"),
    CARDIO("Cardio"),
    CORE("Bụng"),
    STRETCH("Giãn cơ");

    companion object {
        fun fromRaw(raw: String?): WorkoutCategory =
            entries.firstOrNull { it.name == raw } ?: FULL_BODY
    }
}

object DefaultMuscleGroups {
    val items: List<String> = listOf(
        "Ngực",
        "Lưng",
        "Vai",
        "Tay",
        "Chân",
        "Bụng",
        "Mông"
    )
}

data class WorkoutItem(
    val id: Long = 0L,
    val code: String = "",
    val title: String,
    val category: WorkoutCategory,
    val durationMinutes: Int,
    val calories: Int,
    val exercises: List<String>,
    val sets: Int = 3,
    val reps: Int = 12,
    val workSeconds: Int = 45,
    val restSeconds: Int = 15,
    val muscleGroups: List<String> = emptyList(),
    val imagePath: String? = null,
    val builtIn: Boolean = false,
    val inPrivateLibrary: Boolean = false,
    val inTodayPlan: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class WorkoutLog(
    val id: Long = 0L,
    val title: String,
    val category: WorkoutCategory,
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val completedCount: Int,
    val dateKey: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class AppSettings(
    val isDarkTheme: Boolean = true,
    val dailyGoalMinutes: Int = 20,
    val defaultWorkSeconds: Int = 45,
    val defaultRestSeconds: Int = 15,
    val soundEnabled: Boolean = true,
    val reminder: ReminderConfig = ReminderConfig(),
    val apkDownloadUrl: String = "",
    val customMuscleGroups: List<String> = emptyList()
) {
    val allMuscleGroups: List<String>
        get() = (DefaultMuscleGroups.items + customMuscleGroups).distinct()
}
