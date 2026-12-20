package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.EffortRating
import com.example.data.FitnessLevel
import com.example.data.TrainingGoal
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.data.WorkoutPlan
import com.example.data.WorkoutRepository
import com.example.data.WorkoutSessionBlueprint
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

private const val TAG = "WorkoutViewModel"
private const val STOP_TIMEOUT_MS = 5_000L

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

data class WeeklyDayStat(
    val label: String,
    val minutes: Int,
    val isToday: Boolean,
)

data class WorkoutStats(
    val totalWorkouts: Int = 0,
    val totalMinutes: Int = 0,
    val currentStreakDays: Int = 0,
    val thisWeekWorkouts: Int = 0,
    val weeklyDays: List<WeeklyDayStat> = emptyList(),
)

class WorkoutViewModel(
    private val repository: WorkoutRepository,
    val currentUserId: String,
    private val initialDisplayName: String,
) : ViewModel() {

    val profileState: StateFlow<DataUiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, DataUiState<UserProfile?>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing profile", root)
            emit(DataUiState.Error(root.localizedMessage ?: "Failed to load profile."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DataUiState.Loading)

    val workoutsState: StateFlow<DataUiState<List<WorkoutLog>>> = repository.observeWorkoutLogs(currentUserId)
        .map<List<WorkoutLog>, DataUiState<List<WorkoutLog>>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing workouts", root)
            emit(DataUiState.Error(root.localizedMessage ?: "Failed to load workout history."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DataUiState.Loading)

    val plansState: StateFlow<DataUiState<List<WorkoutPlan>>> = repository.observePlans(currentUserId)
        .map<List<WorkoutPlan>, DataUiState<List<WorkoutPlan>>> { DataUiState.Success(it) }
        .catch { error ->
            val firestoreError = unwrapFirestoreError(error)
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Failed observing saved plans", root)
            emit(DataUiState.Error(root.localizedMessage ?: "Failed to load saved plans."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DataUiState.Loading)

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureProfileExists(currentUserId, initialDisplayName)
        }
    }

    fun clearMessage() {
        _actionMessage.value = null
    }

    fun logCompletedWorkout(
        blueprint: WorkoutSessionBlueprint,
        durationSeconds: Int,
        exercisesCompleted: Int,
        effortRating: EffortRating,
        coachNote: String?,
        onSaved: () -> Unit,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val intensityMultiplier = when (effortRating) {
                EffortRating.EASY -> 6.0
                EffortRating.SOLID -> 8.0
                EffortRating.TOUGH -> 9.8
                EffortRating.BRUTAL -> 11.2
            }
            val safeDuration = durationSeconds.coerceIn(10, 14400)
            val estimatedCalories = ((safeDuration / 60.0) * intensityMultiplier).toInt().coerceIn(5, 3000)

            val result = repository.logWorkout(
                userId = currentUserId,
                title = blueprint.title,
                focusArea = blueprint.focusArea,
                durationSeconds = safeDuration,
                exercisesCompleted = exercisesCompleted.coerceIn(1, 100),
                estimatedCalories = estimatedCalories,
                effortRating = effortRating,
                coachNote = coachNote,
            )
            _isSaving.value = false
            result.onSuccess {
                _actionMessage.value = "Workout saved to your log!"
                onSaved()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not save workout log."
            }
        }
    }

    fun deleteWorkoutLog(workoutId: String) {
        viewModelScope.launch {
            val result = repository.deleteWorkoutLog(currentUserId, workoutId)
            result.onSuccess {
                _actionMessage.value = "Workout log removed."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not delete workout log."
            }
        }
    }

    fun saveCoachPlan(blueprint: WorkoutSessionBlueprint, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.savePlan(currentUserId, blueprint)
            _isSaving.value = false
            result.onSuccess {
                _actionMessage.value = "Saved \"${blueprint.title}\" to My Plans."
                onSaved()
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not save plan."
            }
        }
    }

    fun deletePlan(planId: String) {
        viewModelScope.launch {
            val result = repository.deletePlan(currentUserId, planId)
            result.onSuccess {
                _actionMessage.value = "Plan deleted."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not delete plan."
            }
        }
    }

    fun updateProfile(
        displayName: String,
        level: FitnessLevel,
        goal: TrainingGoal,
        weeklyGoalDays: Int,
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.updateProfile(
                userId = currentUserId,
                displayName = displayName,
                fitnessLevel = level,
                primaryGoal = goal,
                weeklyGoalDays = weeklyGoalDays,
            )
            _isSaving.value = false
            result.onSuccess {
                _actionMessage.value = "Training profile updated."
            }.onFailure { err ->
                _actionMessage.value = err.localizedMessage ?: "Could not update profile."
            }
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    companion object {
        fun computeStats(logs: List<WorkoutLog>): WorkoutStats {
            val totalWorkouts = logs.size
            val totalMinutes = (logs.sumOf { it.durationSeconds } / 60L).toInt()

            val dayKeys = mutableSetOf<Int>()
            val minutesByDay = mutableMapOf<Int, Int>()

            val cal = Calendar.getInstance()
            val todayKey = dayKeyOf(cal)

            logs.forEach { log ->
                val date = (log.createdAt ?: Timestamp(Date())).toDate()
                cal.time = date
                val key = dayKeyOf(cal)
                dayKeys.add(key)
                minutesByDay[key] = (minutesByDay[key] ?: 0) + (log.durationSeconds / 60L).toInt().coerceAtLeast(1)
            }

            // Calculate consecutive day streak ending today or yesterday
            var streak = 0
            val cursor = Calendar.getInstance()
            if (!dayKeys.contains(dayKeyOf(cursor))) {
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            }
            while (dayKeys.contains(dayKeyOf(cursor))) {
                streak++
                cursor.add(Calendar.DAY_OF_YEAR, -1)
            }

            // Last 7 days bar chart data
            val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
            val weeklyDays = mutableListOf<WeeklyDayStat>()
            val barCursor = Calendar.getInstance()
            barCursor.add(Calendar.DAY_OF_YEAR, -6)
            var weekWorkouts = 0
            repeat(7) {
                val key = dayKeyOf(barCursor)
                val dow = barCursor.get(Calendar.DAY_OF_WEEK) - 1
                weeklyDays.add(
                    WeeklyDayStat(
                        label = dayNames.getOrElse(dow) { "" }.take(1),
                        minutes = minutesByDay[key] ?: 0,
                        isToday = key == todayKey,
                    )
                )
                barCursor.add(Calendar.DAY_OF_YEAR, 1)
            }

            val weekStart = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, -6)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            weekWorkouts = logs.count { log ->
                (log.createdAt ?: Timestamp(Date())).toDate().time >= weekStart
            }

            return WorkoutStats(
                totalWorkouts = totalWorkouts,
                totalMinutes = totalMinutes,
                currentStreakDays = streak,
                thisWeekWorkouts = weekWorkouts,
                weeklyDays = weeklyDays,
            )
        }

        private fun dayKeyOf(cal: Calendar): Int =
            cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }
}
