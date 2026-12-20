package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.LocalVoiceCoach
import com.example.data.EffortRating
import com.example.data.WorkoutSessionBlueprint
import com.example.ui.components.ExerciseAnimator
import com.example.ui.components.ExerciseMotion
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MetricBadge
import com.example.ui.components.RadialTimerRing
import com.example.ui.components.formatDurationSeconds
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.QuickTipState
import kotlinx.coroutines.delay

private enum class WorkoutPhase { PREP, WORK, REST, COMPLETE }

@Composable
fun ActiveWorkoutScreen(
    workout: WorkoutSessionBlueprint,
    goalLabel: String,
    isSaving: Boolean,
    voiceEnabled: Boolean,
    onToggleVoice: () -> Unit,
    quickTipState: QuickTipState,
    debriefState: QuickTipState,
    onRequestQuickTip: (exerciseName: String, currentCue: String, goal: String) -> Unit,
    onClearQuickTip: () -> Unit,
    onRequestDebrief: (title: String, focus: String, durationSeconds: Int, completed: Int, effort: EffortRating) -> Unit,
    onClearDebrief: () -> Unit,
    onSaveLog: (durationSeconds: Int, exercisesCompleted: Int, effort: EffortRating, note: String?) -> Unit,
    onExit: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    val voiceCoach = LocalVoiceCoach.current
    val exercises = workout.exercises
    var showExitConfirm by remember { mutableStateOf(false) }

    var phase by remember { mutableStateOf(WorkoutPhase.PREP) }
    var exerciseIndex by remember { mutableIntStateOf(0) }
    var isPaused by remember { mutableStateOf(false) }
    var hapticsEnabled by remember { mutableStateOf(true) }
    var totalElapsedSeconds by remember { mutableIntStateOf(0) }

    val currentExercise = exercises.getOrElse(exerciseIndex) { exercises.first() }
    val nextExercise = exercises.getOrNull(exerciseIndex + 1)

    var phaseDuration by remember { mutableIntStateOf(5) }
    var secondsLeft by remember { mutableIntStateOf(5) }

    fun triggerHaptic() {
        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    // Speak prep intro once when workout opens
    LaunchedEffect(workout.id) {
        val first = exercises.firstOrNull()
        if (first != null) {
            voiceCoach?.speak("Get ready for ${workout.title}. First up, ${first.name}. ${first.formCue}")
        }
    }

    // Read AI Coach quick form tip aloud when ready
    LaunchedEffect(quickTipState) {
        if (quickTipState is QuickTipState.Ready) {
            voiceCoach?.speak("Coach tip: ${quickTipState.tip}")
        }
    }

    // Read AI debrief aloud when ready
    LaunchedEffect(debriefState) {
        if (debriefState is QuickTipState.Ready) {
            voiceCoach?.speak("Workout debrief: ${debriefState.tip}")
        }
    }

    fun startWorkPhase(index: Int) {
        exerciseIndex = index.coerceIn(0, exercises.lastIndex)
        val ex = exercises[exerciseIndex]
        phase = WorkoutPhase.WORK
        phaseDuration = ex.durationSeconds.coerceAtLeast(10)
        secondsLeft = phaseDuration
        onClearQuickTip()
        triggerHaptic()
        voiceCoach?.speak("Go! ${ex.name}. ${ex.formCue}")
    }

    fun startRestPhase() {
        val rest = currentExercise.restSeconds.coerceAtLeast(15)
        phase = WorkoutPhase.REST
        phaseDuration = rest
        secondsLeft = rest
        triggerHaptic()
        val upcoming = exercises.getOrNull(exerciseIndex + 1)
        if (upcoming != null) {
            voiceCoach?.speak("Rest for $rest seconds. Breathe slow. Next exercise is ${upcoming.name}.")
        } else {
            voiceCoach?.speak("Rest for $rest seconds.")
        }
    }

    fun advancePhase() {
        when (phase) {
            WorkoutPhase.PREP -> startWorkPhase(0)
            WorkoutPhase.WORK -> {
                if (exerciseIndex >= exercises.lastIndex) {
                    phase = WorkoutPhase.COMPLETE
                    triggerHaptic()
                    voiceCoach?.speak("Workout complete! Incredible job finishing ${workout.title}.")
                } else {
                    startRestPhase()
                }
            }
            WorkoutPhase.REST -> startWorkPhase(exerciseIndex + 1)
            WorkoutPhase.COMPLETE -> Unit
        }
    }

    LaunchedEffect(phase, isPaused) {
        if (phase == WorkoutPhase.COMPLETE || isPaused) return@LaunchedEffect
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            if (phase != WorkoutPhase.PREP) {
                totalElapsedSeconds += 1
            }
            if (phase == WorkoutPhase.WORK && phaseDuration >= 30 && secondsLeft == phaseDuration / 2) {
                val motion = ExerciseMotion.fromExerciseName(currentExercise.name)
                if (motion.unilateral || currentExercise.formCue.contains("halfway", ignoreCase = true)) {
                    voiceCoach?.speak("Halfway! Switch sides cleanly.")
                } else {
                    voiceCoach?.speak("Halfway there. Stay controlled and keep tension.")
                }
            }
            if (secondsLeft in 1..3) {
                if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                voiceCoach?.speak(secondsLeft.toString())
            }
        }
        advancePhase()
    }

    BackHandler {
        if (phase == WorkoutPhase.COMPLETE) {
            onClearDebrief()
            onExit()
        } else {
            showExitConfirm = true
        }
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("End session?") },
            text = { Text("Your progress won't be saved unless you finish the workout.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitConfirm = false
                        onClearQuickTip()
                        onClearDebrief()
                        onExit()
                    },
                    modifier = Modifier.testTag("confirm_exit_workout_button"),
                ) {
                    Text("End Workout", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text("Keep Going")
                }
            },
        )
    }

    if (phase == WorkoutPhase.COMPLETE) {
        WorkoutCompleteView(
            workout = workout,
            totalElapsedSeconds = totalElapsedSeconds.coerceAtLeast(15),
            isSaving = isSaving,
            debriefState = debriefState,
            onRequestDebrief = { effort ->
                onRequestDebrief(
                    workout.title,
                    workout.focusArea,
                    totalElapsedSeconds.coerceAtLeast(15),
                    exercises.size,
                    effort,
                )
            },
            onSaveLog = { effort, note ->
                onSaveLog(totalElapsedSeconds.coerceAtLeast(15), exercises.size, effort, note)
            },
            onDismiss = {
                onClearDebrief()
                onExit()
            },
        )
        return
    }

    val phaseColor by animateColorAsState(
        targetValue = when (phase) {
            WorkoutPhase.PREP -> MaterialTheme.colorScheme.tertiary
            WorkoutPhase.WORK -> MaterialTheme.colorScheme.primary
            WorkoutPhase.REST -> MaterialTheme.colorScheme.secondary
            WorkoutPhase.COMPLETE -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(260),
        label = "phaseColor",
    )

    val displayedExercise = if (phase == WorkoutPhase.REST && nextExercise != null) nextExercise else currentExercise
    val displayedMotion = remember(displayedExercise.name) { ExerciseMotion.fromExerciseName(displayedExercise.name) }

    val rawProgress = if (phaseDuration > 0) secondsLeft.toFloat() / phaseDuration.toFloat() else 0f
    val smoothProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 320),
        label = "timerProgress",
    )

    val overallProgress = ((exerciseIndex + if (phase == WorkoutPhase.REST) 1f else 0.5f) / exercises.size.toFloat())
        .coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .widthIn(max = 620.dp)
                .align(Alignment.Center)
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top bar inside glass strip
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    LiquidGlassSurface(shape = CircleShape, cornerRadius = 24.dp) {
                        IconButton(
                            onClick = { showExitConfirm = true },
                            modifier = Modifier.testTag("active_close_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = workout.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (phase == WorkoutPhase.REST) "Recover before move ${exerciseIndex + 2}"
                            else "Move ${exerciseIndex + 1} of ${exercises.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = phaseColor,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidGlassSurface(shape = CircleShape, cornerRadius = 24.dp) {
                            IconButton(
                                onClick = {
                                    onToggleVoice()
                                    if (!voiceEnabled) voiceCoach?.speakExplicit("Voice coach enabled.")
                                },
                                modifier = Modifier.testTag("active_voice_toggle"),
                            ) {
                                Icon(
                                    imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp
                                    else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = if (voiceEnabled) "Mute voice coach" else "Enable voice coach",
                                    tint = if (voiceEnabled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                )
                            }
                        }
                        LiquidGlassSurface(shape = CircleShape, cornerRadius = 24.dp) {
                            IconButton(
                                onClick = { hapticsEnabled = !hapticsEnabled },
                                modifier = Modifier.testTag("active_haptics_toggle"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Vibration,
                                    contentDescription = stringResource(R.string.cd_sound_toggle),
                                    tint = if (hapticsEnabled) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                )
                            }
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { overallProgress },
                    color = phaseColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                )
            }

            // Central scrollable workout + animated person stage
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 10.dp),
            ) {
                MetricBadge(
                    label = when (phase) {
                        WorkoutPhase.PREP -> "GET READY"
                        WorkoutPhase.WORK -> "WORK · ${currentExercise.durationSeconds}S"
                        WorkoutPhase.REST -> "REST TIMER · RECOVERY"
                        WorkoutPhase.COMPLETE -> "DONE"
                    },
                    containerColor = phaseColor.copy(alpha = 0.18f),
                    contentColor = phaseColor,
                )

                Text(
                    text = if (phase == WorkoutPhase.REST && nextExercise != null) "Up Next: ${nextExercise.name}"
                    else currentExercise.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )

                // Liquid Glass Animated Person Stage (shows live form during WORK & preview of NEXT move during REST)
                LiquidGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    cornerRadius = 24.dp,
                    accentBorder = phaseColor.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(228.dp),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        ExerciseAnimator(
                            exerciseName = displayedExercise.name,
                            accentColor = phaseColor,
                            bodyColor = MaterialTheme.colorScheme.onSurface,
                            muscleGlowColor = MaterialTheme.colorScheme.tertiary,
                            showHud = true,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                        )
                        MetricBadge(
                            label = if (phase == WorkoutPhase.REST) "PREVIEW NEXT · ${displayedMotion.muscleLabel.uppercase()}"
                            else displayedMotion.muscleLabel.uppercase(),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
                            contentColor = phaseColor,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp),
                        )
                    }
                }

                // Compact glowing Radial Countdown Ring
                RadialTimerRing(
                    progress = smoothProgress,
                    accentColor = phaseColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f),
                    strokeWidth = 12.dp,
                    modifier = Modifier.size(164.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = secondsLeft.toString().padStart(2, '0'),
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 48.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = when {
                                phase == WorkoutPhase.REST -> "sec rest"
                                currentExercise.reps > 0 && phase == WorkoutPhase.WORK -> "~${currentExercise.reps} reps"
                                else -> "seconds"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = phaseColor,
                        )
                    }
                }

                // Rest Timer Adjuster Strip (explicitly shown during REST phase before next move!)
                if (phase == WorkoutPhase.REST) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = {
                                secondsLeft = (secondsLeft - 10).coerceAtLeast(1)
                                voiceCoach?.speak("Minus 10 seconds.")
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("rest_minus_10_button"),
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("10s")
                        }
                        OutlinedButton(
                            onClick = {
                                secondsLeft += 15
                                phaseDuration += 15
                                voiceCoach?.speak("Added 15 seconds rest.")
                            },
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("active_add_rest_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("15s Rest")
                        }
                        Button(
                            onClick = {
                                voiceCoach?.speak("Let's go!")
                                advancePhase()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondary,
                                contentColor = MaterialTheme.colorScheme.onSecondary,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("rest_skip_to_next_button"),
                        ) {
                            Text("Go Now")
                        }
                    }
                }

                // Liquid Glass Form Cue Card
                LiquidGlassSurface(
                    shape = RoundedCornerShape(20.dp),
                    cornerRadius = 20.dp,
                    accentBorder = phaseColor.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = if (phase == WorkoutPhase.REST) "RECOVERY & BREATHING" else "HYPERTROPHY FORM CUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = phaseColor,
                            )
                            TextButton(
                                onClick = {
                                    onRequestQuickTip(
                                        displayedExercise.name,
                                        displayedExercise.formCue,
                                        goalLabel,
                                    )
                                },
                                enabled = quickTipState !is QuickTipState.Loading,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("live_coach_tip_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Coach Tip", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Text(
                            text = if (phase == WorkoutPhase.REST) {
                                "Inhale through your nose for 4s, exhale slowly for 4s. Shake out working muscles and study the next animated form preview above."
                            } else currentExercise.formCue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        when (quickTipState) {
                            QuickTipState.Idle -> Unit
                            QuickTipState.Loading -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                    )
                                    Text(
                                        "Coach is dialing in a cue...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            is QuickTipState.Ready -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        text = quickTipState.tip,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.padding(12.dp),
                                    )
                                }
                            }
                            is QuickTipState.Error -> {
                                Text(
                                    text = quickTipState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Liquid Glass tactile control dock
            LiquidGlassSurface(
                shape = RoundedCornerShape(36.dp),
                cornerRadius = 36.dp,
                accentBorder = phaseColor.copy(alpha = 0.45f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = {
                            if (exerciseIndex > 0) startWorkPhase(exerciseIndex - 1)
                            else startWorkPhase(0)
                        },
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("active_prev_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous_move),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Button(
                        onClick = {
                            isPaused = !isPaused
                            voiceCoach?.speak(if (isPaused) "Workout paused." else "Resuming ${currentExercise.name}.")
                        },
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = phaseColor,
                            contentColor = Color(0xFF101500),
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(68.dp)
                            .testTag("active_play_pause_button"),
                    ) {
                        Icon(
                            imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            modifier = Modifier.size(34.dp),
                        )
                    }

                    IconButton(
                        onClick = { advancePhase() },
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("active_next_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = stringResource(R.string.cd_next_move),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutCompleteView(
    workout: WorkoutSessionBlueprint,
    totalElapsedSeconds: Int,
    isSaving: Boolean,
    debriefState: QuickTipState,
    onRequestDebrief: (EffortRating) -> Unit,
    onSaveLog: (EffortRating, String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedEffort by remember { mutableStateOf(EffortRating.SOLID) }
    var note by remember { mutableStateOf("") }

    val estCalories = ((totalElapsedSeconds / 60.0) * when (selectedEffort) {
        EffortRating.EASY -> 6.0
        EffortRating.SOLID -> 8.0
        EffortRating.TOUGH -> 9.8
        EffortRating.BRUTAL -> 11.2
    }).toInt().coerceAtLeast(10)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        LiquidGlassSurface(
            shape = CircleShape,
            cornerRadius = 44.dp,
            accentBorder = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(86.dp),
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(48.dp),
                )
            }
        }
        Text(
            text = "Session Complete!",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = workout.title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SummaryMetricBox(formatDurationSeconds(totalElapsedSeconds), "Time", Modifier.weight(1f))
            SummaryMetricBox("${workout.exercises.size}", "Moves", Modifier.weight(1f))
            SummaryMetricBox("$estCalories", "Est. kcal", Modifier.weight(1f))
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "How did that feel?",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                EffortRating.entries.forEach { effort ->
                    val selected = selectedEffort == effort
                    FilterChip(
                        selected = selected,
                        onClick = { selectedEffort = effort },
                        label = { Text(effort.label, style = MaterialTheme.typography.labelMedium, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("effort_chip_${effort.key}"),
                    )
                }
            }
        }

        LiquidGlassSurface(
            shape = RoundedCornerShape(20.dp),
            cornerRadius = 20.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Coach Debrief", style = MaterialTheme.typography.titleSmall)
                    TextButton(
                        onClick = { onRequestDebrief(selectedEffort) },
                        enabled = debriefState !is QuickTipState.Loading,
                        modifier = Modifier.testTag("request_debrief_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Analyze")
                    }
                }
                when (debriefState) {
                    QuickTipState.Idle -> Text(
                        text = "Tap Analyze for an instant hypertrophy recovery debrief.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    QuickTipState.Loading -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Text("Writing your debrief...", style = MaterialTheme.typography.bodySmall)
                    }
                    is QuickTipState.Ready -> Text(
                        text = debriefState.tip,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    is QuickTipState.Error -> Text(
                        text = debriefState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { if (it.length <= 500) note = it },
            label = { Text("Session note (optional)") },
            placeholder = { Text("e.g., Full control on diamond push-ups") },
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .testTag("workout_note_input"),
            minLines = 2,
            maxLines = 4,
            shape = RoundedCornerShape(16.dp),
        )

        Button(
            onClick = {
                val finalNote = note.ifBlank { (debriefState as? QuickTipState.Ready)?.tip }
                onSaveLog(selectedEffort, finalNote)
            },
            enabled = !isSaving,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .height(56.dp)
                .testTag("save_workout_log_button"),
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.5.dp,
                )
            } else {
                Text("Save Workout Log", style = MaterialTheme.typography.labelLarge)
            }
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .height(48.dp)
                .testTag("skip_save_workout_button"),
        ) {
            Text("Done without saving", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SummaryMetricBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSurface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        cornerRadius = 18.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = value,
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
