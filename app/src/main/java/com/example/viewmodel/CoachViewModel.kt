package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CoachAiRepository
import com.example.data.EffortRating
import com.example.data.FitnessLevel
import com.example.data.TrainingGoal
import com.example.data.WorkoutSessionBlueprint
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "CoachViewModel"

data class CoachMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val streaming: Boolean = false,
)

sealed interface PlanBuilderState {
    data object Idle : PlanBuilderState
    data object Generating : PlanBuilderState
    data class Ready(val plan: WorkoutSessionBlueprint) : PlanBuilderState
    data class Error(val message: String) : PlanBuilderState
}

sealed interface QuickTipState {
    data object Idle : QuickTipState
    data object Loading : QuickTipState
    data class Ready(val tip: String) : QuickTipState
    data class Error(val message: String) : QuickTipState
}

class CoachViewModel(
    private val aiRepository: CoachAiRepository = CoachAiRepository(),
) : ViewModel() {

    private val conversationHistory = mutableListOf<Content>()

    private val _messages = MutableStateFlow(
        listOf(
            CoachMessage(
                isUser = false,
                text = "Hey, I'm BodyFit. Ask me for form tweaks, warm-ups, soreness modifications, or a custom bodyweight finisher anytime.",
            )
        )
    )
    val messages: StateFlow<List<CoachMessage>> = _messages.asStateFlow()

    private val _isChatBusy = MutableStateFlow(false)
    val isChatBusy: StateFlow<Boolean> = _isChatBusy.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _planState = MutableStateFlow<PlanBuilderState>(PlanBuilderState.Idle)
    val planState: StateFlow<PlanBuilderState> = _planState.asStateFlow()

    private val _quickTipState = MutableStateFlow<QuickTipState>(QuickTipState.Idle)
    val quickTipState: StateFlow<QuickTipState> = _quickTipState.asStateFlow()

    private val _debriefState = MutableStateFlow<QuickTipState>(QuickTipState.Idle)
    val debriefState: StateFlow<QuickTipState> = _debriefState.asStateFlow()

    fun sendMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _isChatBusy.value) return

        _chatError.value = null
        _isChatBusy.value = true

        val userMsg = CoachMessage(isUser = true, text = text)
        val placeholderId = UUID.randomUUID().toString()
        val coachPlaceholder = CoachMessage(id = placeholderId, isUser = false, text = "", streaming = true)
        _messages.value = _messages.value + userMsg + coachPlaceholder

        viewModelScope.launch {
            try {
                val reply = aiRepository.sendChatMessageStream(
                    history = conversationHistory.toList(),
                    userMessage = text,
                    onPartialText = { partial ->
                        _messages.value = _messages.value.map { msg ->
                            if (msg.id == placeholderId) msg.copy(text = partial, streaming = true)
                            else msg
                        }
                    },
                )
                conversationHistory.add(content("user") { this.text(text) })
                conversationHistory.add(content("model") { this.text(reply) })
                _messages.value = _messages.value.map { msg ->
                    if (msg.id == placeholderId) msg.copy(text = reply, streaming = false)
                    else msg
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Coach chat timed out", e)
                removePlaceholder(placeholderId)
                _chatError.value = "Coach took too long to respond. Please tap send to retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Coach chat failed", e)
                removePlaceholder(placeholderId)
                _chatError.value = e.localizedMessage ?: "Couldn't reach BodyFit right now."
            } finally {
                _isChatBusy.value = false
            }
        }
    }

    private fun removePlaceholder(id: String) {
        _messages.value = _messages.value.filterNot { it.id == id && it.text.isBlank() }
    }

    fun dismissChatError() {
        _chatError.value = null
    }

    fun resetChat() {
        conversationHistory.clear()
        _chatError.value = null
        _messages.value = listOf(
            CoachMessage(
                isUser = false,
                text = "Fresh session started. What are we training today?",
            )
        )
    }

    fun generatePlan(
        goal: TrainingGoal,
        level: FitnessLevel,
        durationMinutes: Int,
        notes: String,
    ) {
        if (_planState.value is PlanBuilderState.Generating) return
        _planState.value = PlanBuilderState.Generating
        viewModelScope.launch {
            try {
                val plan = aiRepository.generateWorkoutPlan(goal, level, durationMinutes, notes)
                _planState.value = PlanBuilderState.Ready(plan)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Plan generation timed out", e)
                _planState.value = PlanBuilderState.Error("Plan generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Plan generation failed", e)
                _planState.value = PlanBuilderState.Error(
                    e.localizedMessage ?: "Unable to build a workout plan right now."
                )
            }
        }
    }

    fun requestQuickFormTip(exerciseName: String, currentCue: String, goal: String) {
        _quickTipState.value = QuickTipState.Loading
        viewModelScope.launch {
            try {
                val tip = aiRepository.generateQuickFormCue(exerciseName, currentCue, goal)
                _quickTipState.value = QuickTipState.Ready(tip)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Quick form tip timed out", e)
                _quickTipState.value = QuickTipState.Error("Tip timed out — check your connection.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Quick form tip failed", e)
                _quickTipState.value = QuickTipState.Error(e.localizedMessage ?: "Could not load tip.")
            }
        }
    }

    fun clearQuickTip() {
        _quickTipState.value = QuickTipState.Idle
    }

    fun requestDebrief(
        title: String,
        focusArea: String,
        durationSeconds: Int,
        exercisesCompleted: Int,
        effort: EffortRating,
    ) {
        _debriefState.value = QuickTipState.Loading
        viewModelScope.launch {
            try {
                val debrief = aiRepository.generateWorkoutDebrief(
                    title = title,
                    focusArea = focusArea,
                    durationSeconds = durationSeconds,
                    exercisesCompleted = exercisesCompleted,
                    effort = effort,
                )
                _debriefState.value = QuickTipState.Ready(debrief)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Debrief timed out", e)
                _debriefState.value = QuickTipState.Error("Debrief timed out.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Debrief failed", e)
                _debriefState.value = QuickTipState.Error(e.localizedMessage ?: "Debrief unavailable.")
            }
        }
    }

    fun clearDebrief() {
        _debriefState.value = QuickTipState.Idle
    }
}
