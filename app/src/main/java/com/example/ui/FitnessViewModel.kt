package com.example.ui

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.FitnessRepository
import com.example.data.WorkoutCategory
import com.example.data.WorkoutItem
import com.example.data.WorkoutLog
import com.example.reminder.ReminderConfig
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.ceil

data class SessionExercise(
    val id: String,
    val title: String,
    val category: WorkoutCategory,
    val sets: Int = 3,
    val reps: Int = 12,
    val workSeconds: Int,
    val restSeconds: Int,
    val imagePath: String? = null,
    val completed: Boolean = false
)

data class ActiveSessionState(
    val sessionTitle: String,
    val primaryCategory: WorkoutCategory,
    val totalCaloriesEstimate: Int,
    val items: List<SessionExercise>,
    val currentIndex: Int = 0,
    val isRestPhase: Boolean = false,
    val remainingSeconds: Int,
    val phaseTotalSeconds: Int,
    val elapsedSeconds: Int = 0,
    val isRunning: Boolean = true
)

data class DashboardState(
    val settings: AppSettings,
    val allWorkouts: List<WorkoutItem>,
    val todayWorkouts: List<WorkoutItem>,
    val privateWorkouts: List<WorkoutItem>,
    val builtInWorkouts: List<WorkoutItem>,
    val logs: List<WorkoutLog>,
    val todayMinutes: Int,
    val todayCalories: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val minutesByDate: Map<String, Int>,
    val logsByDate: Map<String, List<WorkoutLog>>
)

class FitnessViewModel(
    private val repository: FitnessRepository
) : ViewModel() {

    private val _activeSession = MutableStateFlow<ActiveSessionState?>(null)
    val activeSession: StateFlow<ActiveSessionState?> = _activeSession.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents = _toastEvents.asSharedFlow()

    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val dashboard: StateFlow<DashboardState> = combine(
        repository.observeSettings(),
        repository.observeAllWorkouts(),
        repository.observeWorkoutLogs()
    ) { settings, workouts, logs ->
        buildDashboard(settings, workouts, logs)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = buildDashboard(
            settings = repository.observeSettings().value,
            workouts = emptyList(),
            logs = emptyList()
        )
    )

    // --- Workout Library & Today Plan ---

    fun togglePrivateLibrary(item: WorkoutItem) {
        viewModelScope.launch {
            val target = !item.inPrivateLibrary
            repository.setInPrivateLibrary(item.id, target)
            _toastEvents.tryEmit(if (target) "Đã thêm vào kho riêng" else "Đã bỏ khỏi kho riêng")
        }
    }

    fun toggleTodayPlan(item: WorkoutItem) {
        viewModelScope.launch {
            val target = !item.inTodayPlan
            repository.setInTodayPlan(item.id, target)
            _toastEvents.tryEmit(if (target) "Đã thêm vào Hôm nay" else "Đã bỏ khỏi Hôm nay")
        }
    }

    fun createOrUpdateWorkout(
        existing: WorkoutItem? = null,
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        exercises: List<String>,
        sets: Int,
        reps: Int,
        workSeconds: Int,
        restSeconds: Int,
        muscleGroups: List<String>,
        imagePath: String?,
        addToToday: Boolean
    ) {
        viewModelScope.launch {
            val estimatedCalories = (durationMinutes * 8).coerceIn(10, 2500)
            val savedItem = if (existing != null) {
                existing.copy(
                    title = title,
                    category = category,
                    durationMinutes = durationMinutes,
                    calories = estimatedCalories,
                    exercises = exercises,
                    sets = sets,
                    reps = reps.coerceIn(1, 200),
                    workSeconds = workSeconds,
                    restSeconds = restSeconds,
                    muscleGroups = muscleGroups,
                    imagePath = imagePath,
                    inTodayPlan = addToToday,
                    inPrivateLibrary = if (addToToday) true else existing.inPrivateLibrary
                )
            } else {
                WorkoutItem(
                    id = 0L,
                    title = title,
                    category = category,
                    durationMinutes = durationMinutes,
                    calories = estimatedCalories,
                    exercises = exercises,
                    sets = sets,
                    reps = reps.coerceIn(1, 200),
                    workSeconds = workSeconds,
                    restSeconds = restSeconds,
                    muscleGroups = muscleGroups,
                    imagePath = imagePath,
                    builtIn = false,
                    inPrivateLibrary = true,
                    inTodayPlan = addToToday
                )
            }
            repository.saveWorkout(savedItem)
            _toastEvents.tryEmit(if (existing != null) "Đã cập nhật" else "Đã lưu bài tập")
        }
    }

    fun deleteCustomWorkout(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomWorkout(id)
            _toastEvents.tryEmit("Đã xóa")
        }
    }

    fun deleteWorkoutLog(id: Long) {
        viewModelScope.launch {
            repository.deleteWorkoutLog(id)
        }
    }

    // --- Settings ---

    fun setDarkTheme(isDark: Boolean) {
        repository.setDarkTheme(isDark)
    }

    fun updateDailyGoal(minutes: Int) {
        repository.updateDailyGoal(minutes)
    }

    fun updateDefaultWorkSeconds(seconds: Int) {
        repository.updateDefaultWorkSeconds(seconds)
    }

    fun updateDefaultRestSeconds(seconds: Int) {
        repository.updateDefaultRestSeconds(seconds)
    }

    fun setSoundEnabled(enabled: Boolean) {
        repository.setSoundEnabled(enabled)
    }

    fun updateReminder(config: ReminderConfig) {
        repository.updateReminder(config)
        _toastEvents.tryEmit(if (config.enabled) "Đã lưu nhắc nhở" else "Đã tắt nhắc nhở")
    }

    fun updateApkDownloadUrl(url: String) {
        repository.updateApkDownloadUrl(url)
        _toastEvents.tryEmit("Đã lưu liên kết APK")
    }

    fun addCustomMuscleGroup(name: String): Boolean {
        val added = repository.addCustomMuscleGroup(name)
        _toastEvents.tryEmit(if (added) "Đã thêm nhóm cơ" else "Nhóm cơ đã tồn tại")
        return added
    }

    fun removeCustomMuscleGroup(name: String) {
        repository.removeCustomMuscleGroup(name)
        _toastEvents.tryEmit("Đã xóa nhóm cơ")
    }

    // --- Active Landscape Workout Session ---

    fun startWorkoutPlan(workout: WorkoutItem) {
        val settings = dashboard.value.settings
        val workSec = workout.workSeconds.takeIf { it >= 10 } ?: settings.defaultWorkSeconds
        val restSec = workout.restSeconds.takeIf { it >= 5 } ?: settings.defaultRestSeconds
        val totalSets = workout.sets.coerceIn(1, 20)
        val totalReps = workout.reps.coerceIn(1, 200)
        val list = workout.exercises.ifEmpty { listOf(workout.title) }.mapIndexed { idx, name ->
            SessionExercise(
                id = "${workout.id}_$idx",
                title = name,
                category = workout.category,
                sets = totalSets,
                reps = totalReps,
                workSeconds = workSec,
                restSeconds = if (idx == workout.exercises.lastIndex) 0 else restSec,
                imagePath = workout.imagePath,
                completed = false
            )
        }
        beginSession(
            title = workout.title,
            category = workout.category,
            caloriesEstimate = workout.calories,
            exercises = list
        )
    }

    fun startTodayCombinedSession() {
        val current = dashboard.value
        val todayList = current.todayWorkouts
        if (todayList.isEmpty()) {
            val fallback = current.allWorkouts.firstOrNull() ?: return
            startWorkoutPlan(fallback)
            return
        }
        if (todayList.size == 1) {
            startWorkoutPlan(todayList.first())
            return
        }
        val settings = current.settings
        val items = todayList.mapIndexed { idx, wk ->
            val approxWork = (wk.durationMinutes * 60).coerceIn(30, 1800)
            SessionExercise(
                id = "today_${wk.id}_$idx",
                title = wk.title,
                category = wk.category,
                sets = wk.sets.coerceIn(1, 20),
                reps = wk.reps.coerceIn(1, 200),
                workSeconds = approxWork,
                restSeconds = if (idx == todayList.lastIndex) 0 else settings.defaultRestSeconds,
                imagePath = wk.imagePath,
                completed = false
            )
        }
        beginSession(
            title = "Hôm nay",
            category = todayList.first().category,
            caloriesEstimate = todayList.sumOf { it.calories },
            exercises = items
        )
    }

    private fun beginSession(
        title: String,
        category: WorkoutCategory,
        caloriesEstimate: Int,
        exercises: List<SessionExercise>
    ) {
        val first = exercises.firstOrNull() ?: return
        _activeSession.value = ActiveSessionState(
            sessionTitle = title,
            primaryCategory = category,
            totalCaloriesEstimate = caloriesEstimate,
            items = exercises,
            currentIndex = 0,
            isRestPhase = false,
            remainingSeconds = first.workSeconds,
            phaseTotalSeconds = first.workSeconds,
            elapsedSeconds = 0,
            isRunning = true
        )
        restartTimerLoop()
    }

    fun toggleSessionPlayPause() {
        val s = _activeSession.value ?: return
        _activeSession.value = s.copy(isRunning = !s.isRunning)
        if (!s.isRunning) restartTimerLoop() else timerJob?.cancel()
    }

    fun selectSessionExercise(index: Int) {
        val s = _activeSession.value ?: return
        val target = s.items.getOrNull(index) ?: return
        _activeSession.value = s.copy(
            currentIndex = index,
            isRestPhase = false,
            remainingSeconds = target.workSeconds,
            phaseTotalSeconds = target.workSeconds
        )
    }

    fun toggleSessionExerciseCompleted(index: Int) {
        val s = _activeSession.value ?: return
        if (index !in s.items.indices) return
        val updated = s.items.mapIndexed { idx, ex ->
            if (idx == index) ex.copy(completed = !ex.completed) else ex
        }
        _activeSession.value = s.copy(items = updated)
        if (updated[index].completed) {
            playBeep(short = true)
        }
    }

    fun stepPreviousExercise() {
        val s = _activeSession.value ?: return
        val newIdx = (s.currentIndex - 1).coerceAtLeast(0)
        selectSessionExercise(newIdx)
    }

    fun stepNextExercise() {
        val s = _activeSession.value ?: return
        if (s.currentIndex < s.items.lastIndex) {
            selectSessionExercise(s.currentIndex + 1)
        } else {
            finishAndSaveSession()
        }
    }

    fun finishAndSaveSession() {
        val s = _activeSession.value ?: return
        timerJob?.cancel()
        val completedCount = s.items.count { it.completed }.coerceAtLeast(1)
        val totalMinutes = if (s.elapsedSeconds >= 30) {
            ceil(s.elapsedSeconds / 60.0).toInt()
        } else {
            ceil(s.items.sumOf { it.workSeconds } / 60.0).toInt()
        }.coerceIn(1, 240)
        val completionRatio = (completedCount.toFloat() / s.items.size.coerceAtLeast(1)).coerceIn(0.2f, 1f)
        val cals = (s.totalCaloriesEstimate * completionRatio).toInt().coerceIn(5, 3000)

        viewModelScope.launch {
            repository.logSession(
                title = s.sessionTitle,
                category = s.primaryCategory,
                durationMinutes = totalMinutes,
                caloriesBurned = cals,
                completedCount = completedCount,
                dateKey = todayDateKey()
            )
            playBeep(short = false)
            _toastEvents.tryEmit("Đã lưu +${totalMinutes}p")
        }
        _activeSession.value = null
    }

    fun discardSession() {
        timerJob?.cancel()
        _activeSession.value = null
    }

    private fun restartTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val s = _activeSession.value ?: break
                if (!s.isRunning) break

                if (s.remainingSeconds > 1) {
                    _activeSession.value = s.copy(
                        remainingSeconds = s.remainingSeconds - 1,
                        elapsedSeconds = s.elapsedSeconds + 1
                    )
                } else {
                    playBeep(short = true)
                    val current = s.items.getOrNull(s.currentIndex)
                    if (!s.isRestPhase && current != null && current.restSeconds > 0 && s.currentIndex < s.items.lastIndex) {
                        val marked = s.items.mapIndexed { idx, ex ->
                            if (idx == s.currentIndex) ex.copy(completed = true) else ex
                        }
                        _activeSession.value = s.copy(
                            items = marked,
                            isRestPhase = true,
                            remainingSeconds = current.restSeconds,
                            phaseTotalSeconds = current.restSeconds,
                            elapsedSeconds = s.elapsedSeconds + 1
                        )
                    } else if (s.currentIndex < s.items.lastIndex) {
                        val marked = s.items.mapIndexed { idx, ex ->
                            if (idx == s.currentIndex && !s.isRestPhase) ex.copy(completed = true) else ex
                        }
                        val nextIdx = s.currentIndex + 1
                        val nextSec = marked[nextIdx].workSeconds
                        _activeSession.value = s.copy(
                            items = marked,
                            currentIndex = nextIdx,
                            isRestPhase = false,
                            remainingSeconds = nextSec,
                            phaseTotalSeconds = nextSec,
                            elapsedSeconds = s.elapsedSeconds + 1
                        )
                    } else {
                        val marked = s.items.mapIndexed { idx, ex ->
                            if (idx == s.currentIndex) ex.copy(completed = true) else ex
                        }
                        _activeSession.value = s.copy(
                            items = marked,
                            remainingSeconds = 0,
                            isRunning = false,
                            elapsedSeconds = s.elapsedSeconds + 1
                        )
                        break
                    }
                }
            }
        }
    }

    private fun playBeep(short: Boolean) {
        if (!dashboard.value.settings.soundEnabled) return
        try {
            val tone = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
            tone.startTone(
                if (short) ToneGenerator.TONE_PROP_BEEP else ToneGenerator.TONE_PROP_ACK,
                if (short) 130 else 280
            )
        } catch (_: Exception) {
            // Audio not available in headless environment
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    // --- Aggregation Helpers ---

    private fun buildDashboard(
        settings: AppSettings,
        workouts: List<WorkoutItem>,
        logs: List<WorkoutLog>
    ): DashboardState {
        val todayKey = todayDateKey()
        val minutesByDate = mutableMapOf<String, Int>()
        val logsByDate = mutableMapOf<String, MutableList<WorkoutLog>>()
        var todayMinutes = 0
        var todayCalories = 0

        for (log in logs) {
            minutesByDate[log.dateKey] = (minutesByDate[log.dateKey] ?: 0) + log.durationMinutes
            logsByDate.getOrPut(log.dateKey) { mutableListOf() }.add(log)
            if (log.dateKey == todayKey) {
                todayMinutes += log.durationMinutes
                todayCalories += log.caloriesBurned
            }
        }

        val activeDates = minutesByDate.filterValues { it > 0 }.keys
        val currentStreak = computeCurrentStreak(activeDates)
        val bestStreak = computeBestStreak(activeDates).coerceAtLeast(currentStreak)

        return DashboardState(
            settings = settings,
            allWorkouts = workouts,
            todayWorkouts = workouts.filter { it.inTodayPlan },
            privateWorkouts = workouts.filter { it.inPrivateLibrary },
            builtInWorkouts = workouts.filter { it.builtIn },
            logs = logs,
            todayMinutes = todayMinutes,
            todayCalories = todayCalories,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            minutesByDate = minutesByDate,
            logsByDate = logsByDate
        )
    }

    private fun computeCurrentStreak(activeDates: Set<String>): Int {
        if (activeDates.isEmpty()) return 0
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val today = fmt.format(cal.time)
        if (today !in activeDates) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (fmt.format(cal.time) !in activeDates) return 0
        }
        var count = 0
        while (fmt.format(cal.time) in activeDates) {
            count += 1
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return count
    }

    private fun computeBestStreak(activeDates: Set<String>): Int {
        if (activeDates.isEmpty()) return 0
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val times = activeDates.mapNotNull {
            try { fmt.parse(it)?.time } catch (_: Exception) { null }
        }.sorted()
        if (times.isEmpty()) return 0
        var best = 1
        var cur = 1
        val dayMs = 86_400_000L
        for (i in 1 until times.size) {
            val diff = ((times[i] - times[i - 1]) + dayMs / 2) / dayMs
            if (diff == 1L) {
                cur += 1
                if (cur > best) best = cur
            } else if (diff > 1L) {
                cur = 1
            }
        }
        return best
    }

    companion object {
        fun todayDateKey(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
    }
}
