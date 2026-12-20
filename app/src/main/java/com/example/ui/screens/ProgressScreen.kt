package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalVoiceCoach
import com.example.data.EffortRating
import com.example.data.FitnessLevel
import com.example.data.TrainingGoal
import com.example.data.UserProfile
import com.example.data.WorkoutLog
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.GlassFinish
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MetricBadge
import com.example.ui.components.StatTile
import com.example.ui.components.formatMinutesLabel
import com.example.ui.theme.MonoFontFamily
import com.example.viewmodel.WeeklyDayStat
import com.example.viewmodel.WorkoutStats
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    email: String?,
    displayName: String,
    profile: UserProfile?,
    logs: List<WorkoutLog>,
    stats: WorkoutStats,
    darkTheme: Boolean,
    glassFinish: GlassFinish,
    voiceEnabled: Boolean,
    isSaving: Boolean,
    onToggleTheme: () -> Unit,
    onSelectGlassFinish: (GlassFinish) -> Unit,
    onToggleVoice: () -> Unit,
    onUpdateProfile: (String, FitnessLevel, TrainingGoal, Int) -> Unit,
    onDeleteLog: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val voiceCoach = LocalVoiceCoach.current
    var pendingDeleteId by remember { mutableStateOf<String?>(null) }

    var selectedLevel by remember(profile?.fitnessLevel) {
        mutableStateOf(FitnessLevel.fromKey(profile?.fitnessLevel))
    }
    var selectedGoal by remember(profile?.primaryGoal) {
        mutableStateOf(TrainingGoal.fromKey(profile?.primaryGoal))
    }
    var weeklyTarget by remember(profile?.weeklyGoalDays) {
        mutableIntStateOf((profile?.weeklyGoalDays ?: 4L).toInt().coerceIn(1, 7))
    }

    if (pendingDeleteId != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = { Text("Delete workout log?") },
            text = { Text("This removes the session from your history and streak calculation.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = pendingDeleteId
                        pendingDeleteId = null
                        if (id != null) {
                            onDeleteLog(id)
                            voiceCoach?.speak("Workout log deleted.")
                        }
                    },
                    modifier = Modifier.testTag("confirm_delete_log_button"),
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "PERFORMANCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Your Progress",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    MetricBadge(
                        label = "${stats.thisWeekWorkouts}/$weeklyTarget wk",
                        icon = Icons.Filled.CheckCircle,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // Key Stat Tiles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    StatTile(
                        value = stats.currentStreakDays.toString(),
                        label = "Day Streak",
                        icon = Icons.Filled.LocalFireDepartment,
                        accent = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = stats.totalWorkouts.toString(),
                        label = "Sessions",
                        icon = Icons.Filled.FitnessCenter,
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = stats.totalMinutes.toString(),
                        label = "Active Min",
                        icon = Icons.Filled.Timer,
                        accent = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Weekly Consistency Bar Chart
            item {
                WeeklyActivityChartCard(
                    weeklyDays = stats.weeklyDays,
                    weeklyTarget = weeklyTarget,
                    thisWeekWorkouts = stats.thisWeekWorkouts,
                )
            }

            // Goal Profile Editor
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "Training Profile",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(TrainingGoal.entries) { goal ->
                                FilterChip(
                                    selected = selectedGoal == goal,
                                    onClick = { selectedGoal = goal },
                                    label = { Text(goal.label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier.testTag("profile_goal_${goal.key}"),
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FitnessLevel.entries.forEach { lvl ->
                                FilterChip(
                                    selected = selectedLevel == lvl,
                                    onClick = { selectedLevel = lvl },
                                    label = { Text(lvl.label, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_level_${lvl.key}"),
                                )
                            }
                        }
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "Weekly Goal",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "$weeklyTarget days / week",
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Slider(
                                value = weeklyTarget.toFloat(),
                                onValueChange = { weeklyTarget = it.toInt().coerceIn(1, 7) },
                                valueRange = 1f..7f,
                                steps = 5,
                                modifier = Modifier.testTag("weekly_goal_slider"),
                            )
                        }
                        Button(
                            onClick = {
                                onUpdateProfile(
                                    profile?.displayName ?: displayName,
                                    selectedLevel,
                                    selectedGoal,
                                    weeklyTarget,
                                )
                                voiceCoach?.speak("Training goals saved. Targeting $weeklyTarget days per week.")
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_profile_button"),
                        ) {
                            Text(if (isSaving) "Saving..." else "Save Training Goals")
                        }
                    }
                }
            }

            // History header
            item {
                Text(
                    text = "Workout History",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            if (logs.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Filled.FitnessCenter,
                        title = "No workouts logged yet",
                        subtitle = "Complete your first guided session on the Train tab to build your streak and chart.",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            } else {
                items(logs, key = { it.id }) { log ->
                    WorkoutHistoryCard(
                        log = log,
                        onDelete = { pendingDeleteId = log.id },
                    )
                }
            }

            // Account & Appearance
            item {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    cornerRadius = 22.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = if (darkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode,
                                    contentDescription = stringResource(R.string.cd_theme_toggle),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                Text("Dark Obsidian Theme", style = MaterialTheme.typography.bodyLarge)
                            }
                            Switch(
                                checked = darkTheme,
                                onCheckedChange = { onToggleTheme() },
                                modifier = Modifier.testTag("theme_switch"),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp
                                    else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = "Voice coach toggle",
                                    tint = MaterialTheme.colorScheme.secondary,
                                )
                                Column {
                                    Text("Voice Coach", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = "Spoken form cues, rest timers & replies",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Switch(
                                checked = voiceEnabled,
                                onCheckedChange = {
                                    onToggleVoice()
                                    if (!voiceEnabled) voiceCoach?.speakExplicit("Voice coach is active and ready to train.")
                                },
                                modifier = Modifier.testTag("voice_coach_switch"),
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                voiceCoach?.speakExplicit("BodyFit voice check. Keep your core tight, control every lowering rep, and breathe steadily during rest timers.")
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("test_voice_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Voice Coach")
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Liquid Glass Finish",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                GlassFinish.entries.forEach { option ->
                                    val selected = option == glassFinish
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectGlassFinish(option) },
                                        label = { Text(option.label, maxLines = 1) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("glass_finish_${option.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                        if (!email.isNullOrBlank()) {
                            Text(
                                text = "Signed in as $email",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sign_out_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.sign_out))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyActivityChartCard(
    weeklyDays: List<WeeklyDayStat>,
    weeklyTarget: Int,
    thisWeekWorkouts: Int,
) {
    val barActiveColor = MaterialTheme.colorScheme.primary
    val barInactiveColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val maxMinutes = remember(weeklyDays) {
        (weeklyDays.maxOfOrNull { it.minutes } ?: 0).coerceAtLeast(20)
    }

    LiquidGlassSurface(
        shape = RoundedCornerShape(22.dp),
        cornerRadius = 22.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Last 7 Days",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "$thisWeekWorkouts of $weeklyTarget goal days",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            if (weeklyDays.isNotEmpty()) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                ) {
                    val count = weeklyDays.size
                    val slotWidth = size.width / count
                    val barWidth = (slotWidth * 0.48f).coerceAtMost(32.dp.toPx())
                    val maxHeight = size.height - 8.dp.toPx()

                    weeklyDays.forEachIndexed { idx, day ->
                        val ratio = if (day.minutes > 0) (day.minutes.toFloat() / maxMinutes.toFloat()).coerceIn(0.18f, 1f)
                        else 0.10f
                        val barHeight = maxHeight * ratio
                        val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                        val top = size.height - barHeight
                        drawRoundRect(
                            color = if (day.minutes > 0) barActiveColor else barInactiveColor,
                            topLeft = Offset(left, top),
                            size = Size(barWidth, barHeight),
                            cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth()) {
                    weeklyDays.forEach { day ->
                        Text(
                            text = day.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (day.isToday) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryCard(
    log: WorkoutLog,
    onDelete: () -> Unit,
) {
    val dateFormatter = remember { SimpleDateFormat("MMM d · h:mm a", Locale.getDefault()) }
    val dateLabel = remember(log.createdAt) {
        dateFormatter.format((log.createdAt?.toDate()) ?: Date())
    }
    val effort = EffortRating.fromKey(log.effortRating)

    LiquidGlassSurface(
        shape = RoundedCornerShape(18.dp),
        cornerRadius = 18.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_card_${log.id}"),
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                MetricBadge(
                    label = effort.label,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_log_${log.id}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "${formatMinutesLabel(log.durationSeconds)} · ${log.exercisesCompleted} moves · ${log.estimatedCalories} kcal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            if (!log.coachNote.isNullOrBlank()) {
                Text(
                    text = log.coachNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(end = 10.dp),
                )
            }
        }
    }
}
