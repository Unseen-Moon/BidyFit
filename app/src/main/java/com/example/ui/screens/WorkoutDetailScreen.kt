package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalVoiceCoach
import com.example.data.ExerciseItem
import com.example.data.WorkoutSessionBlueprint
import com.example.ui.components.ExerciseAnimator
import com.example.ui.components.ExerciseMotion
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MetricBadge
import com.example.ui.theme.MonoFontFamily

@Composable
fun WorkoutDetailScreen(
    workout: WorkoutSessionBlueprint,
    isSaving: Boolean,
    onBack: () -> Unit,
    onStartWorkout: () -> Unit,
    onSavePlan: (() -> Unit)? = null,
) {
    BackHandler(onBack = onBack)

    var expandedIndex by remember { mutableStateOf<Int?>(0) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(bottom = 128.dp),
        ) {
            // Header artwork
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(248.dp),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_workout_studio),
                        contentDescription = stringResource(R.string.cd_workout_studio),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                                    0.55f to Color.Transparent,
                                    1.0f to MaterialTheme.colorScheme.background,
                                )
                            )
                    )
                    LiquidGlassSurface(
                        shape = CircleShape,
                        cornerRadius = 24.dp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(start = 16.dp, top = 8.dp),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back),
                                tint = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricBadge(
                                label = workout.focusArea.uppercase(),
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            MetricBadge(
                                label = workout.level.label,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = workout.title,
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Summary & stats row
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text(
                        text = workout.summary,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MetricBadge(
                            label = "${workout.estimatedMinutes} min",
                            icon = Icons.Filled.Timer,
                        )
                        MetricBadge(
                            label = "${workout.exercises.size} moves",
                            icon = Icons.Filled.FitnessCenter,
                        )
                        MetricBadge(label = "No Equipment")
                    }

                    if (onSavePlan != null) {
                        OutlinedButton(
                            onClick = onSavePlan,
                            enabled = !isSaving,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("detail_save_plan_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.BookmarkBorder,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isSaving) "Saving..." else "Save to My Plans")
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Animated Exercises & Rest Flow",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Exercise preview cards with animated person + explicit rest separator
            itemsIndexed(workout.exercises) { index, exercise ->
                ExercisePreviewRow(
                    index = index + 1,
                    exercise = exercise,
                    expanded = expandedIndex == index,
                    onToggle = { expandedIndex = if (expandedIndex == index) null else index },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                )
                if (index < workout.exercises.lastIndex) {
                    RestSeparatorPill(
                        restSeconds = exercise.restSeconds,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 2.dp),
                    )
                }
            }
        }

        // Sticky bottom Liquid Glass CTA bar
        LiquidGlassSurface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            cornerRadius = 28.dp,
            accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Button(
                    onClick = onStartWorkout,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .height(56.dp)
                        .testTag("detail_start_button"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Start Guided Workout",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun RestSeparatorPill(
    restSeconds: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.HourglassBottom,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = "${restSeconds}s REST TIMER BEFORE NEXT EXERCISE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
private fun ExercisePreviewRow(
    index: Int,
    exercise: ExerciseItem,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = remember(exercise.name) { ExerciseMotion.fromExerciseName(exercise.name) }
    val voiceCoach = LocalVoiceCoach.current

    LiquidGlassSurface(
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        accentBorder = if (expanded) MaterialTheme.colorScheme.primary else null,
        onClick = onToggle,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Live animated mini-demonstration thumbnail
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                    modifier = Modifier.size(62.dp),
                ) {
                    ExerciseAnimator(
                        exerciseName = exercise.name,
                        accentColor = MaterialTheme.colorScheme.primary,
                        bodyColor = MaterialTheme.colorScheme.onSurface,
                        muscleGlowColor = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(4.dp),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = index.toString().padStart(2, '0'),
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = motion.muscleLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = buildString {
                            append("${exercise.durationSeconds}s work")
                            if (exercise.reps > 0) append(" (~${exercise.reps} reps)")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Collapse details" else "Expand details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // Large live animated demo stage with telemetry HUD
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.68f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(216.dp),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            ExerciseAnimator(
                                exerciseName = exercise.name,
                                accentColor = MaterialTheme.colorScheme.primary,
                                bodyColor = MaterialTheme.colorScheme.onSurface,
                                muscleGlowColor = MaterialTheme.colorScheme.tertiary,
                                showHud = true,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                            )
                            MetricBadge(
                                label = motion.muscleLabel.uppercase(),
                                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                            )
                            LiquidGlassSurface(
                                shape = CircleShape,
                                cornerRadius = 24.dp,
                                onClick = {
                                    val script = buildString {
                                        append("${exercise.name}. ")
                                        append(exercise.formCue)
                                        if (exercise.easierMod.isNotBlank()) {
                                            append(" Easier option: ${exercise.easierMod}")
                                        }
                                    }
                                    voiceCoach?.speakExplicit(script)
                                },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp)
                                    .size(48.dp)
                                    .testTag("listen_exercise_${index}"),
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Listen to ${exercise.name} instructions",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "FORM CUE: ${exercise.formCue}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    if (exercise.easierMod.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "EASIER OPTION: ${exercise.easierMod}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
