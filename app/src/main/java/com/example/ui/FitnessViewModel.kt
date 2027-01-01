package com.example.ui

import android.media.AudioManager
import android.media.ToneGenerator
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettings
import com.example.data.FitnessRepository
import com.example.data.WorkoutCategory
import com.example.data.WorkoutItem
import com.example.data.WorkoutLog
import com.example.data.distributeRepsPerSet
import com.example.data.local.PrivateWorkoutBackup
import com.example.reminder.ReminderConfig
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class SessionPhase {
    WORK,
    SET_REST,
    WORKOUT_REST,
    COMPLETED
}

data class SessionExercise(
    val id: String,
    val title: String,
    val category: WorkoutCategory,
    val sets: Int = 3,
    val totalReps: Int = 36,
    val setTargets: List<Int> = distributeRepsPerSet(totalReps, sets),
    val completedSets: List<Boolean> = List(sets.coerceIn(1, 20)) { false },
    val workSeconds: Int = 45,
    val setRestSeconds: Int = 15,
    val betweenWorkoutRestSeconds: Int = 60,
    val imagePath: String? = null
) {
    val completed: Boolean
        get() = completedSets.isNotEmpty() && completedSets.all { it }
    val completedSetCount: Int
        get() = completedSets.count { it }
}

data class ActiveSessionState(
    val sessionTitle: String,
    val primaryCategory: WorkoutCategory,
    val totalCaloriesEstimate: Int,
    val items: List<SessionExercise>,
    val currentIndex: Int = 0,
    val currentSetIndex: Int = 0,
    val phase: SessionPhase = SessionPhase.WORK,
    val setElapsedSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val phaseTotalSeconds: Int = 1,
    val totalElapsedSeconds: Int = 0,
    val isRunning: Boolean = true
) {
    val isRestPhase: Boolean
        get() = phase == SessionPhase.SET_REST || phase == SessionPhase.WORKOUT_REST
    val totalSetsCount: Int
        get() = items.sumOf { it.sets }
    val completedSetsTotal: Int
        get() = items.sumOf { it.completedSetCount }
}

data class DashboardState(
    val settings: AppSettings,
    val allWorkouts: List<WorkoutItem>,
    val todayWorkouts: List<WorkoutItem>,
    val privateWorkouts: List<WorkoutItem>,
    val builtInWorkouts: List<WorkoutItem>,
    val logs: List<WorkoutLog>,
    val todayMinutes: Int,
    val todayCalories: Int,
    val todaySessionsCount: Int,
    val currentStreak: Int,
    val bestStreak: Int,
    val minutesByDate: Map<String, Int>,
    val logsByDate: Map<String, List<WorkoutLog>>,
    val dayPlans: Map<String, List<Long>>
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
        repository.observeWorkoutLogs(),
        repository.observeDayPlans()
    ) { settings, workouts, logs, dayPlans ->
        buildDashboard(settings, workouts, logs, dayPlans)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = buildDashboard(
            settings = repository.observeSettings().value,
            workouts = emptyList(),
            logs = emptyList(),
            rawDayPlans = repository.observeDayPlans().value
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
            val todayKey = todayDateKey()
            val nextIds = dashboard.value.todayWorkouts.map { it.id }.toMutableList()
            if (target) {
                if (item.id !in nextIds) nextIds.add(item.id)
            } else {
                nextIds.removeAll { it == item.id }
            }
            repository.setDayPlan(todayKey, nextIds)
            _toastEvents.tryEmit(if (target) "Đã thêm vào Hôm nay" else "Đã bỏ khỏi Hôm nay")
        }
    }

    fun toggleWorkoutForDate(dateKey: String, item: WorkoutItem) {
        viewModelScope.launch {
            val todayKey = todayDateKey()
            if (dateKey == todayKey) {
                val target = !item.inTodayPlan
                repository.setInTodayPlan(item.id, target)
                val nextIds = dashboard.value.todayWorkouts.map { it.id }.toMutableList()
                if (target) {
                    if (item.id !in nextIds) nextIds.add(item.id)
                } else {
                    nextIds.removeAll { it == item.id }
                }
                repository.setDayPlan(todayKey, nextIds)
            } else {
                repository.toggleWorkoutInDayPlan(dateKey, item.id)
            }
        }
    }

    fun setAllWorkoutsForDate(dateKey: String, selectAll: Boolean) {
        viewModelScope.launch {
            val privateList = dashboard.value.privateWorkouts
            val targetIds = if (selectAll) privateList.map { it.id } else emptyList()
            val todayKey = todayDateKey()
            if (dateKey == todayKey) {
                privateList.forEach { workout ->
                    if (workout.inTodayPlan != selectAll) {
                        repository.setInTodayPlan(workout.id, selectAll)
                    }
                }
                if (!selectAll) {
                    dashboard.value.todayWorkouts.forEach { workout ->
                        if (workout.inTodayPlan) {
                            repository.setInTodayPlan(workout.id, false)
                        }
                    }
                }
            }
            repository.setDayPlan(dateKey, targetIds)
        }
    }

    fun adjustWorkoutTotalReps(item: WorkoutItem, delta: Int) {
        viewModelScope.launch {
            val next = (item.totalReps + delta).coerceIn(1, 2000)
            if (next != item.totalReps) {
                repository.saveWorkout(item.copy(totalReps = next))
            }
        }
    }

    fun importPrivateWorkouts(context: Context, rawJson: String) {
        viewModelScope.launch {
            val parsed = withContext(Dispatchers.IO) {
                runCatching { PrivateWorkoutBackup.parseFromJson(context, rawJson) }.getOrDefault(emptyList())
            }
            if (parsed.isEmpty()) {
                _toastEvents.tryEmit("Tệp không có bài tập hợp lệ")
                return@launch
            }
            val existingAll = dashboard.value.allWorkouts
            val byCode = existingAll.associateBy { it.code }
            val byTitle = existingAll.associateBy { it.title.trim().lowercase(Locale.ROOT) }
            val todayIds = dashboard.value.todayWorkouts.map { it.id }.toMutableList()
            var importedCount = 0

            parsed.forEach { incoming ->
                val matched = byCode[incoming.code]
                    ?: byTitle[incoming.title.trim().lowercase(Locale.ROOT)]
                val target = if (matched != null) {
                    matched.copy(
                        title = incoming.title,
                        category = incoming.category,
                        durationMinutes = incoming.durationMinutes,
                        calories = incoming.calories,
                        sets = incoming.sets,
                        totalReps = incoming.totalReps,
                        workSeconds = incoming.workSeconds,
                        restSeconds = incoming.restSeconds,
                        betweenWorkoutRestSeconds = incoming.betweenWorkoutRestSeconds,
                        muscleGroups = incoming.muscleGroups,
                        exercises = incoming.exercises,
                        imagePath = incoming.imagePath ?: matched.imagePath,
                        inPrivateLibrary = true,
                        inTodayPlan = matched.inTodayPlan || incoming.inTodayPlan
                    )
                } else {
                    WorkoutItem(
                        id = 0L,
                        code = incoming.code.ifBlank { "custom_${System.currentTimeMillis()}_$importedCount" },
                        title = incoming.title,
                        category = incoming.category,
                        durationMinutes = incoming.durationMinutes,
                        calories = incoming.calories,
                        sets = incoming.sets,
                        totalReps = incoming.totalReps,
                        workSeconds = incoming.workSeconds,
                        restSeconds = incoming.restSeconds,
                        betweenWorkoutRestSeconds = incoming.betweenWorkoutRestSeconds,
                        muscleGroups = incoming.muscleGroups,
                        exercises = incoming.exercises,
                        imagePath = incoming.imagePath,
                        builtIn = false,
                        inPrivateLibrary = true,
                        inTodayPlan = incoming.inTodayPlan
                    )
                }
                val savedId = repository.saveWorkout(target)
                val finalId = if (matched != null) matched.id else savedId
                if (target.inTodayPlan && finalId > 0L && finalId !in todayIds) {
                    todayIds.add(finalId)
                }
                importedCount++
            }
            if (todayIds.isNotEmpty()) {
                repository.setDayPlan(todayDateKey(), todayIds)
            }
            _toastEvents.tryEmit("Đã nhập $importedCount bài tập vào kho riêng")
        }
    }

    fun startWorkoutsForDate(dateKey: String) {
        val current = dashboard.value
        val plannedIds = current.dayPlans[dateKey].orEmpty()
        val byId = current.allWorkouts.associateBy { it.id }
        val workouts = plannedIds.mapNotNull { byId[it] }
        if (workouts.isEmpty()) return
        if (workouts.size == 1) {
            startWorkoutPlan(workouts.first())
            return
        }
        val settings = current.settings
        val items = workouts.mapIndexed { idx, wk ->
            val safeSets = wk.sets.coerceIn(1, 20)
            val safeTotalReps = wk.totalReps.coerceIn(1, 2000)
            val targets = distributeRepsPerSet(safeTotalReps, safeSets)
            val setRestSec = wk.restSeconds.takeIf { it >= 5 } ?: settings.defaultRestSeconds
            val workoutRestSec = settings.defaultBetweenWorkoutRestSeconds.coerceIn(10, 300)
            SessionExercise(
                id = "day_${dateKey}_${wk.id}_$idx",
                title = wk.title,
                category = wk.category,
                sets = safeSets,
                totalReps = safeTotalReps,
                setTargets = targets,
                completedSets = List(safeSets) { false },
                workSeconds = wk.workSeconds.takeIf { it >= 10 } ?: settings.defaultWorkSeconds,
                setRestSeconds = setRestSec,
                betweenWorkoutRestSeconds = workoutRestSec,
                imagePath = wk.imagePath
            )
        }
        val parts = dateKey.split("-")
        val label = if (dateKey == todayDateKey()) {
            "Hôm nay"
        } else if (parts.size == 3) {
            "Lịch ${parts[2]}/${parts[1]}"
        } else {
            dateKey
        }
        beginSession(
            title = label,
            category = workouts.first().category,
            caloriesEstimate = workouts.sumOf { it.calories },
            exercises = items
        )
    }

    fun createOrUpdateWorkout(
        existing: WorkoutItem? = null,
        title: String,
        category: WorkoutCategory,
        durationMinutes: Int,
        exercises: List<String>,
        sets: Int,
        totalReps: Int,
        workSeconds: Int,
        restSeconds: Int,
        betweenWorkoutRestSeconds: Int,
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
                    sets = sets.coerceIn(1, 20),
                    totalReps = totalReps.coerceIn(1, 2000),
                    workSeconds = workSeconds,
                    restSeconds = restSeconds.coerceIn(5, 180),
                    betweenWorkoutRestSeconds = betweenWorkoutRestSeconds.coerceIn(10, 300),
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
                    sets = sets.coerceIn(1, 20),
                    totalReps = totalReps.coerceIn(1, 2000),
                    workSeconds = workSeconds,
                    restSeconds = restSeconds.coerceIn(5, 180),
                    betweenWorkoutRestSeconds = betweenWorkoutRestSeconds.coerceIn(10, 300),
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

    fun updateDefaultBetweenWorkoutRestSeconds(seconds: Int) {
        repository.updateDefaultBetweenWorkoutRestSeconds(seconds)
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
        val setRestSec = workout.restSeconds.takeIf { it >= 5 } ?: settings.defaultRestSeconds
        val workoutRestSec = settings.defaultBetweenWorkoutRestSeconds.coerceIn(10, 300)
        val safeSets = workout.sets.coerceIn(1, 20)
        val safeTotalReps = workout.totalReps.coerceIn(1, 2000)
        val targets = distributeRepsPerSet(safeTotalReps, safeSets)
        val item = SessionExercise(
            id = "${workout.id}_0",
            title = workout.title,
            category = workout.category,
            sets = safeSets,
            totalReps = safeTotalReps,
            setTargets = targets,
            completedSets = List(safeSets) { false },
            workSeconds = workSec,
            setRestSeconds = setRestSec,
            betweenWorkoutRestSeconds = workoutRestSec,
            imagePath = workout.imagePath
        )
        beginSession(
            title = workout.title,
            category = workout.category,
            caloriesEstimate = workout.calories,
            exercises = listOf(item)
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
            val safeSets = wk.sets.coerceIn(1, 20)
            val safeTotalReps = wk.totalReps.coerceIn(1, 2000)
            val targets = distributeRepsPerSet(safeTotalReps, safeSets)
            val setRestSec = wk.restSeconds.takeIf { it >= 5 } ?: settings.defaultRestSeconds
            val workoutRestSec = settings.defaultBetweenWorkoutRestSeconds.coerceIn(10, 300)
            SessionExercise(
                id = "today_${wk.id}_$idx",
                title = wk.title,
                category = wk.category,
                sets = safeSets,
                totalReps = safeTotalReps,
                setTargets = targets,
                completedSets = List(safeSets) { false },
                workSeconds = wk.workSeconds.takeIf { it >= 10 } ?: settings.defaultWorkSeconds,
                setRestSeconds = setRestSec,
                betweenWorkoutRestSeconds = workoutRestSec,
                imagePath = wk.imagePath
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
        if (exercises.isEmpty()) return
        _activeSession.value = ActiveSessionState(
            sessionTitle = title,
            primaryCategory = category,
            totalCaloriesEstimate = caloriesEstimate,
            items = exercises,
            currentIndex = 0,
            currentSetIndex = 0,
            phase = SessionPhase.WORK,
            setElapsedSeconds = 0,
            remainingSeconds = 0,
            phaseTotalSeconds = 1,
            totalElapsedSeconds = 0,
            isRunning = true
        )
        restartTimerLoop()
    }

    fun toggleSessionPlayPause() {
        val s = _activeSession.value ?: return
        if (s.phase == SessionPhase.COMPLETED) return
        val nextRunning = !s.isRunning
        _activeSession.value = s.copy(isRunning = nextRunning)
        if (nextRunning) restartTimerLoop() else timerJob?.cancel()
    }

    fun completeCurrentSet() {
        val s = _activeSession.value ?: return
        when (s.phase) {
            SessionPhase.SET_REST, SessionPhase.WORKOUT_REST -> {
                skipRest()
                return
            }
            SessionPhase.COMPLETED -> {
                finishAndSaveSession()
                return
            }
            SessionPhase.WORK -> Unit
        }
        val current = s.items.getOrNull(s.currentIndex) ?: return
        val setIdx = s.currentSetIndex.coerceIn(0, current.sets - 1)
        val updatedSets = current.completedSets.mapIndexed { idx, done ->
            if (idx == setIdx) true else done
        }
        val updatedItem = current.copy(completedSets = updatedSets)
        val updatedItems = s.items.mapIndexed { idx, ex ->
            if (idx == s.currentIndex) updatedItem else ex
        }

        // 1. Check for remaining incomplete set in the same exercise
        val nextSetInSame = ((setIdx + 1) until updatedItem.sets)
            .firstOrNull { !updatedSets[it] }
            ?: updatedSets.indexOfFirst { !it }.takeIf { it >= 0 }

        if (nextSetInSame != null) {
            playBeep(short = true)
            val restSec = updatedItem.setRestSeconds
            if (restSec > 0) {
                _activeSession.value = s.copy(
                    items = updatedItems,
                    currentSetIndex = nextSetInSame,
                    phase = SessionPhase.SET_REST,
                    setElapsedSeconds = 0,
                    remainingSeconds = restSec,
                    phaseTotalSeconds = restSec,
                    isRunning = true
                )
            } else {
                _activeSession.value = s.copy(
                    items = updatedItems,
                    currentSetIndex = nextSetInSame,
                    phase = SessionPhase.WORK,
                    setElapsedSeconds = 0,
                    remainingSeconds = 0,
                    phaseTotalSeconds = 1,
                    isRunning = true
                )
            }
            restartTimerLoop()
            return
        }

        // 2. Current exercise finished -> find next exercise with incomplete sets
        val nextExIdx = ((s.currentIndex + 1) until updatedItems.size)
            .firstOrNull { !updatedItems[it].completed }
            ?: updatedItems.indexOfFirst { !it.completed }.takeIf { it >= 0 }

        if (nextExIdx != null) {
            playBeep(short = true)
            val nextEx = updatedItems[nextExIdx]
            val nextExSetIdx = nextEx.completedSets.indexOfFirst { !it }.coerceAtLeast(0)
            val workoutRestSec = updatedItem.betweenWorkoutRestSeconds
            if (workoutRestSec > 0) {
                _activeSession.value = s.copy(
                    items = updatedItems,
                    currentIndex = nextExIdx,
                    currentSetIndex = nextExSetIdx,
                    phase = SessionPhase.WORKOUT_REST,
                    setElapsedSeconds = 0,
                    remainingSeconds = workoutRestSec,
                    phaseTotalSeconds = workoutRestSec,
                    isRunning = true
                )
            } else {
                _activeSession.value = s.copy(
                    items = updatedItems,
                    currentIndex = nextExIdx,
                    currentSetIndex = nextExSetIdx,
                    phase = SessionPhase.WORK,
                    setElapsedSeconds = 0,
                    remainingSeconds = 0,
                    phaseTotalSeconds = 1,
                    isRunning = true
                )
            }
            restartTimerLoop()
            return
        }

        // 3. All sets of all exercises completed!
        timerJob?.cancel()
        playBeep(short = false)
        _activeSession.value = s.copy(
            items = updatedItems,
            phase = SessionPhase.COMPLETED,
            remainingSeconds = 0,
            isRunning = false
        )
    }

    fun skipRest() {
        val s = _activeSession.value ?: return
        if (!s.isRestPhase) return
        playBeep(short = true)
        _activeSession.value = s.copy(
            phase = SessionPhase.WORK,
            setElapsedSeconds = 0,
            remainingSeconds = 0,
            phaseTotalSeconds = 1,
            isRunning = true
        )
        restartTimerLoop()
    }

    fun addRestSeconds(deltaSeconds: Int = 10) {
        val s = _activeSession.value ?: return
        if (!s.isRestPhase) return
        val nextRem = (s.remainingSeconds + deltaSeconds).coerceIn(5, 600)
        _activeSession.value = s.copy(
            remainingSeconds = nextRem,
            phaseTotalSeconds = maxOf(s.phaseTotalSeconds, nextRem)
        )
    }

    fun onTapSessionSet(setIndex: Int) {
        val s = _activeSession.value ?: return
        val current = s.items.getOrNull(s.currentIndex) ?: return
        if (setIndex !in 0 until current.sets) return

        // Tapping the active incomplete set during WORK completes it immediately
        if (s.phase == SessionPhase.WORK && setIndex == s.currentSetIndex && !current.completedSets[setIndex]) {
            completeCurrentSet()
            return
        }

        // Tapping a completed set unchecks it and focuses it so the user can redo it
        if (current.completedSets[setIndex]) {
            val updatedSets = current.completedSets.mapIndexed { idx, done ->
                if (idx == setIndex) false else done
            }
            val updatedItems = s.items.mapIndexed { idx, ex ->
                if (idx == s.currentIndex) ex.copy(completedSets = updatedSets) else ex
            }
            _activeSession.value = s.copy(
                items = updatedItems,
                currentSetIndex = setIndex,
                phase = SessionPhase.WORK,
                setElapsedSeconds = 0,
                remainingSeconds = 0,
                phaseTotalSeconds = 1,
                isRunning = true
            )
            restartTimerLoop()
            return
        }

        // Otherwise jump to that set in WORK mode
        _activeSession.value = s.copy(
            currentSetIndex = setIndex,
            phase = SessionPhase.WORK,
            setElapsedSeconds = 0,
            remainingSeconds = 0,
            phaseTotalSeconds = 1,
            isRunning = true
        )
        restartTimerLoop()
    }

    fun selectSessionExercise(index: Int) {
        val s = _activeSession.value ?: return
        val target = s.items.getOrNull(index) ?: return
        val firstOpenSet = target.completedSets.indexOfFirst { !it }.let { if (it >= 0) it else 0 }
        _activeSession.value = s.copy(
            currentIndex = index,
            currentSetIndex = firstOpenSet,
            phase = SessionPhase.WORK,
            setElapsedSeconds = 0,
            remainingSeconds = 0,
            phaseTotalSeconds = 1,
            isRunning = true
        )
        restartTimerLoop()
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
        val completedExercises = s.items.count { it.completed }
        val completedSets = s.completedSetsTotal
        val totalSets = s.totalSetsCount.coerceAtLeast(1)
        val completedCount = completedExercises.coerceAtLeast(if (completedSets > 0) 1 else 1)
        val elapsedSeconds = s.totalElapsedSeconds.coerceAtLeast(1)
        val totalMinutes = ((elapsedSeconds + 30) / 60).coerceIn(1, 360)
        val timeLabel = String.format(Locale.US, "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)
        val completionRatio = (completedSets.toFloat() / totalSets.toFloat()).coerceIn(0.2f, 1f)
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
            _toastEvents.tryEmit("Đã lưu $timeLabel · +${totalMinutes}p")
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
                if (!s.isRunning || s.phase == SessionPhase.COMPLETED) break

                when (s.phase) {
                    SessionPhase.WORK -> {
                        _activeSession.value = s.copy(
                            setElapsedSeconds = s.setElapsedSeconds + 1,
                            totalElapsedSeconds = s.totalElapsedSeconds + 1
                        )
                    }
                    SessionPhase.SET_REST, SessionPhase.WORKOUT_REST -> {
                        if (s.remainingSeconds > 1) {
                            _activeSession.value = s.copy(
                                remainingSeconds = s.remainingSeconds - 1,
                                totalElapsedSeconds = s.totalElapsedSeconds + 1
                            )
                        } else {
                            playBeep(short = true)
                            _activeSession.value = s.copy(
                                phase = SessionPhase.WORK,
                                setElapsedSeconds = 0,
                                remainingSeconds = 0,
                                phaseTotalSeconds = 1,
                                totalElapsedSeconds = s.totalElapsedSeconds + 1
                            )
                        }
                    }
                    SessionPhase.COMPLETED -> break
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
        logs: List<WorkoutLog>,
        rawDayPlans: Map<String, List<Long>>
    ): DashboardState {
        val todayKey = todayDateKey()
        val minutesByDate = mutableMapOf<String, Int>()
        val logsByDate = mutableMapOf<String, MutableList<WorkoutLog>>()
        var todayMinutes = 0
        var todayCalories = 0
        var todaySessionsCount = 0

        for (log in logs) {
            minutesByDate[log.dateKey] = (minutesByDate[log.dateKey] ?: 0) + log.durationMinutes
            logsByDate.getOrPut(log.dateKey) { mutableListOf() }.add(log)
            if (log.dateKey == todayKey) {
                todayMinutes += log.durationMinutes
                todayCalories += log.caloriesBurned
                todaySessionsCount += 1
            }
        }

        val activeDates = minutesByDate.filterValues { it > 0 }.keys
        val currentStreak = computeCurrentStreak(activeDates)
        val bestStreak = computeBestStreak(activeDates).coerceAtLeast(currentStreak)

        val validWorkoutIds = workouts.map { it.id }.toSet()
        val todayWorkouts = workouts.filter { it.inTodayPlan }
        val normalizedDayPlans = rawDayPlans.mapValues { (_, ids) ->
            ids.filter { it in validWorkoutIds }.distinct()
        }.filterValues { it.isNotEmpty() }.toMutableMap()

        val todayPlanIds = todayWorkouts.map { it.id }
        if (todayPlanIds.isNotEmpty()) {
            normalizedDayPlans[todayKey] = todayPlanIds
        } else {
            normalizedDayPlans.remove(todayKey)
        }

        return DashboardState(
            settings = settings,
            allWorkouts = workouts,
            todayWorkouts = todayWorkouts,
            privateWorkouts = workouts.filter { it.inPrivateLibrary },
            builtInWorkouts = workouts.filter { it.builtIn },
            logs = logs,
            todayMinutes = todayMinutes,
            todayCalories = todayCalories,
            todaySessionsCount = todaySessionsCount,
            currentStreak = currentStreak,
            bestStreak = bestStreak,
            minutesByDate = minutesByDate,
            logsByDate = logsByDate,
            dayPlans = normalizedDayPlans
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
