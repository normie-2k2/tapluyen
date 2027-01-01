package com.example.data.local

import android.content.Context
import com.example.data.WorkoutCategory
import com.example.data.WorkoutItem
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ImportedPrivateWorkout(
    val code: String,
    val title: String,
    val category: WorkoutCategory,
    val durationMinutes: Int,
    val calories: Int,
    val sets: Int,
    val totalReps: Int,
    val workSeconds: Int,
    val restSeconds: Int,
    val betweenWorkoutRestSeconds: Int,
    val muscleGroups: List<String>,
    val exercises: List<String>,
    val inTodayPlan: Boolean,
    val imagePath: String?
)

object PrivateWorkoutBackup {
    private const val MAX_IMPORT_WORKOUTS = 200

    fun suggestedFileName(): String {
        val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        return "nhiptap-kho-rieng-$stamp.json"
    }

    fun exportToJson(workouts: List<WorkoutItem>): String {
        val root = JSONObject()
        root.put("app", "NhipTap")
        root.put("version", 1)
        root.put(
            "exportedAt",
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).format(Date())
        )
        val array = JSONArray()
        workouts.forEach { wk ->
            val obj = JSONObject()
            obj.put("code", wk.code)
            obj.put("title", wk.title)
            obj.put("category", wk.category.name)
            obj.put("durationMinutes", wk.durationMinutes)
            obj.put("calories", wk.calories)
            obj.put("sets", wk.sets)
            obj.put("totalReps", wk.totalReps)
            obj.put("workSeconds", wk.workSeconds)
            obj.put("restSeconds", wk.restSeconds)
            obj.put("betweenWorkoutRestSeconds", wk.betweenWorkoutRestSeconds)
            obj.put("inTodayPlan", wk.inTodayPlan)

            val musclesArr = JSONArray()
            wk.muscleGroups.forEach { musclesArr.put(it) }
            obj.put("muscleGroups", musclesArr)

            val exArr = JSONArray()
            wk.exercises.forEach { exArr.put(it) }
            obj.put("exercises", exArr)

            val imageBase64 = ImageStorageHelper.encodeImageToDataUrl(wk.imagePath)
            if (!imageBase64.isNullOrBlank()) {
                obj.put("imageBase64", imageBase64)
            }
            array.put(obj)
        }
        root.put("workouts", array)
        return root.toString(2)
    }

    fun parseFromJson(context: Context, rawJson: String): List<ImportedPrivateWorkout> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return emptyList()
        val array: JSONArray = when {
            trimmed.startsWith("[") -> JSONArray(trimmed)
            trimmed.startsWith("{") -> {
                val root = JSONObject(trimmed)
                root.optJSONArray("workouts") ?: return emptyList()
            }
            else -> return emptyList()
        }

        val results = mutableListOf<ImportedPrivateWorkout>()
        val count = minOf(array.length(), MAX_IMPORT_WORKOUTS)
        for (i in 0 until count) {
            val obj = array.optJSONObject(i) ?: continue
            val title = obj.optString("title", "").trim().take(60)
            if (title.isBlank()) continue

            val code = obj.optString("code", "").trim().take(80)
            val catRaw = obj.optString("category", WorkoutCategory.FULL_BODY.name)
            val category = WorkoutCategory.entries.firstOrNull {
                it.name.equals(catRaw, ignoreCase = true)
            } ?: WorkoutCategory.FULL_BODY

            val sets = obj.optInt("sets", 3).coerceIn(1, 20)
            val totalReps = if (obj.has("totalReps")) {
                obj.optInt("totalReps", sets * 12)
            } else {
                obj.optInt("reps", 12) * sets
            }.coerceIn(1, 2000)
            val workSec = obj.optInt("workSeconds", 45).coerceIn(10, 300)
            val restSec = obj.optInt("restSeconds", 15).coerceIn(5, 180)
            val betweenSec = obj.optInt("betweenWorkoutRestSeconds", 60).coerceIn(10, 300)
            val durationMin = obj.optInt("durationMinutes", 10).coerceIn(1, 180)
            val calories = obj.optInt("calories", durationMin * 8).coerceIn(1, 3000)
            val inToday = obj.optBoolean("inTodayPlan", false)

            val muscles = mutableListOf<String>()
            val musclesArr = obj.optJSONArray("muscleGroups")
            if (musclesArr != null) {
                for (m in 0 until minOf(musclesArr.length(), 20)) {
                    val label = musclesArr.optString(m, "").trim().replace(",", " ").take(30)
                    if (label.isNotBlank() && muscles.none { it.equals(label, ignoreCase = true) }) {
                        muscles.add(label)
                    }
                }
            }

            val exercises = mutableListOf<String>()
            val exArr = obj.optJSONArray("exercises")
            if (exArr != null) {
                for (e in 0 until minOf(exArr.length(), 50)) {
                    val exName = exArr.optString(e, "").trim().take(60)
                    if (exName.isNotBlank()) exercises.add(exName)
                }
            }
            if (exercises.isEmpty()) exercises.add(title)

            val imageRaw = obj.optString("imageBase64", "")
                .ifBlank { obj.optString("imageData", "") }
            val savedImagePath = ImageStorageHelper.saveBase64ImageToInternal(context, imageRaw)

            results.add(
                ImportedPrivateWorkout(
                    code = code,
                    title = title,
                    category = category,
                    durationMinutes = durationMin,
                    calories = calories,
                    sets = sets,
                    totalReps = totalReps,
                    workSeconds = workSec,
                    restSeconds = restSec,
                    betweenWorkoutRestSeconds = betweenSec,
                    muscleGroups = muscles,
                    exercises = exercises,
                    inTodayPlan = inToday,
                    imagePath = savedImagePath
                )
            )
        }
        return results
    }
}
