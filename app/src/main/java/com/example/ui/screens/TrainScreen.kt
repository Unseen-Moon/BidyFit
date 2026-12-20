package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalVoiceCoach
import com.example.data.WorkoutLibrary
import com.example.data.WorkoutPlan
import com.example.data.WorkoutSessionBlueprint
import com.example.ui.components.ExerciseAnimator
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MetricBadge
import com.example.viewmodel.WorkoutStats

private val FOCUS_FILTERS = listOf("All", "Chest & Arms", "Back & Arms", "Shoulders", "Legs", "Core", "Full Body")

@Composable
fun TrainScreen(
    displayName: String,
    stats: WorkoutStats,
    savedPlans: List<WorkoutPlan>,
    onSelectWorkout: (WorkoutSessionBlueprint) -> Unit,
    onStartWorkout: (WorkoutSessionBlueprint) -> Unit,
    onDeletePlan: (String) -> Unit,
    onOpenCoach: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedFocus by remember { mutableStateOf("All") }

    val featured = remember(savedPlans) {
        if (savedPlans.isNotEmpty()) WorkoutLibrary.fromPlan(savedPlans.first())
        else WorkoutLibrary.all.first()
    }

    val filteredLibrary = remember(selectedFocus) {
        if (selectedFocus == "All") WorkoutLibrary.all
        else WorkoutLibrary.all.filter { it.focusArea.equals(selectedFocus, ignoreCase = true) }
    }

    val voiceCoach = LocalVoiceCoach.current
    val firstName = remember(displayName) {
        displayName.trim().substringBefore(" ").ifBlank { "Athlete" }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // Top greeting + streak header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NO-EQUIPMENT BODYBUILDING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hey, $firstName",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MetricBadge(
                            label = "${stats.currentStreakDays}d streak",
                            icon = Icons.Filled.LocalFireDepartment,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.85f),
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        LiquidGlassSurface(
                            onClick = onOpenCoach,
                            shape = CircleShape,
                            cornerRadius = 24.dp,
                            accentBorder = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("header_coach_avatar"),
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_coach_avatar),
                                contentDescription = stringResource(R.string.cd_coach_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                            )
                        }
                    }
                }
            }

            // Hero Featured Session Card
            item {
                HeroWorkoutCard(
                    workout = featured,
                    onStart = {
                        voiceCoach?.speak("Starting ${featured.title}.")
                        onStartWorkout(featured)
                    },
                    onPreview = {
                        voiceCoach?.speak("Opening ${featured.title}. ${featured.exercises.size} bodyweight exercises.")
                        onSelectWorkout(featured)
                    },
                )
            }

            // Saved AI Coach Plans section
            item {
                AnimatedVisibility(visible = savedPlans.isNotEmpty(), enter = fadeIn()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmark,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Your Coach Plans",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = "${savedPlans.size} saved",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        savedPlans.forEach { plan ->
                            val blueprint = remember(plan) { WorkoutLibrary.fromPlan(plan) }
                            SavedPlanCard(
                                blueprint = blueprint,
                                onSelect = { onSelectWorkout(blueprint) },
                                onStart = { onStartWorkout(blueprint) },
                                onDelete = { onDeletePlan(plan.id) },
                            )
                        }
                    }
                }
            }

            // Focus filter chips + library heading
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Bodyweight Splits",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        LiquidGlassSurface(
                            onClick = onOpenCoach,
                            shape = RoundedCornerShape(14.dp),
                            cornerRadius = 14.dp,
                            accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("build_custom_plan_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = "Ask Coach",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(FOCUS_FILTERS) { filter ->
                            val selected = selectedFocus == filter
                            FilterChip(
                                selected = selected,
                                onClick = { selectedFocus = filter },
                                label = { Text(filter, style = MaterialTheme.typography.labelMedium) },
                                shape = RoundedCornerShape(12.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.55f),
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = Color.Transparent,
                                ),
                                modifier = Modifier.testTag("filter_chip_${filter.lowercase().replace(' ', '_')}"),
                            )
                        }
                    }
                }
            }

            // Library items
            items(filteredLibrary, key = { it.id }) { workout ->
                WorkoutLibraryCard(
                    workout = workout,
                    onClick = {
                        voiceCoach?.speak("Opening ${workout.title}.")
                        onSelectWorkout(workout)
                    },
                    onQuickStart = {
                        voiceCoach?.speak("Starting ${workout.title}.")
                        onStartWorkout(workout)
                    },
                )
            }
        }
    }
}

@Composable
private fun HeroWorkoutCard(
    workout: WorkoutSessionBlueprint,
    onStart: () -> Unit,
    onPreview: () -> Unit,
) {
    LiquidGlassSurface(
        onClick = onPreview,
        shape = RoundedCornerShape(26.dp),
        cornerRadius = 26.dp,
        accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hero_workout_card"),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(216.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_home_banner),
                contentDescription = stringResource(R.string.cd_home_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            0.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                            0.62f to MaterialTheme.colorScheme.background.copy(alpha = 0.70f),
                            1.0f to MaterialTheme.colorScheme.background.copy(alpha = 0.20f),
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricBadge(
                        label = if (workout.fromSavedPlan) "COACH PICK" else "TODAY'S SESSION",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    MetricBadge(
                        label = "${workout.estimatedMinutes} min",
                        icon = Icons.Filled.Timer,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = workout.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${workout.exercises.size} moves · ${workout.focusArea} · ${workout.level.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onStart,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("hero_start_workout_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Now", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedPlanCard(
    blueprint: WorkoutSessionBlueprint,
    onSelect: () -> Unit,
    onStart: () -> Unit,
    onDelete: () -> Unit,
) {
    LiquidGlassSurface(
        onClick = onSelect,
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.50f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("saved_plan_card_${blueprint.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    MetricBadge(
                        label = "AI PLAN",
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    Text(
                        text = "${blueprint.estimatedMinutes} min · ${blueprint.exercises.size} moves",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = blueprint.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = blueprint.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onStart,
                modifier = Modifier.testTag("saved_plan_start_${blueprint.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Start ${blueprint.title}",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("saved_plan_delete_${blueprint.id}"),
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun WorkoutLibraryCard(
    workout: WorkoutSessionBlueprint,
    onClick: () -> Unit,
    onQuickStart: () -> Unit,
) {
    val accentColor = when (workout.focusArea) {
        "Core" -> MaterialTheme.colorScheme.secondary
        "Shoulders", "Legs" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val previewExercise = workout.exercises.firstOrNull()?.name ?: workout.title

    LiquidGlassSurface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        cornerRadius = 22.dp,
        accentBorder = accentColor.copy(alpha = 0.35f),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("library_card_${workout.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                ExerciseAnimator(
                    exerciseName = previewExercise,
                    accentColor = accentColor,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp),
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = workout.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${workout.focusArea} · ${workout.estimatedMinutes} min · ${workout.level.label}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = onQuickStart,
                modifier = Modifier.testTag("quick_start_${workout.id}"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Open ${workout.title}",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
