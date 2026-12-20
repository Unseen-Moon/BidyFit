package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.LocalVoiceCoach
import com.example.data.FitnessLevel
import com.example.data.TrainingGoal
import com.example.data.WorkoutSessionBlueprint
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.MetricBadge
import com.example.viewmodel.CoachMessage
import com.example.viewmodel.PlanBuilderState

private val QUICK_PROMPTS = listOf(
    "Grow chest with no weights",
    "Bigger arms using bodyweight",
    "Best 20-min leg split",
    "Optimal rest timer length",
)

private val DURATION_OPTIONS = listOf(10, 20, 30, 45)

@Composable
fun CoachScreen(
    messages: List<CoachMessage>,
    isChatBusy: Boolean,
    chatError: String?,
    planState: PlanBuilderState,
    defaultGoal: TrainingGoal,
    defaultLevel: FitnessLevel,
    isSavingPlan: Boolean,
    onSendMessage: (String) -> Unit,
    onDismissChatError: () -> Unit,
    onResetChat: () -> Unit,
    onGeneratePlan: (TrainingGoal, FitnessLevel, Int, String) -> Unit,
    onSavePlan: (WorkoutSessionBlueprint) -> Unit,
    onStartPlan: (WorkoutSessionBlueprint) -> Unit,
    onPreviewPlan: (WorkoutSessionBlueprint) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val voiceCoach = LocalVoiceCoach.current

    LaunchedEffect(planState) {
        if (planState is PlanBuilderState.Ready) {
            voiceCoach?.speak("Your custom plan ${planState.plan.title} is ready with ${planState.plan.exercises.size} bodyweight exercises.")
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
                .align(Alignment.TopCenter),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(44.dp),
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
                    Column {
                        Text(
                            text = "BodyFit",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Bodyweight bodybuilding coach",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                if (selectedTab == 0) {
                    IconButton(
                        onClick = onResetChat,
                        modifier = Modifier.testTag("coach_reset_chat_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "New coaching thread",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Mode switcher
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            ) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("coach_tab_chat"),
                ) {
                    Text("Coach Chat")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("coach_tab_plan_builder"),
                ) {
                    Text("Plan Builder")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedTab == 0) {
                CoachChatView(
                    messages = messages,
                    isChatBusy = isChatBusy,
                    chatError = chatError,
                    onSendMessage = onSendMessage,
                    onDismissChatError = onDismissChatError,
                    modifier = Modifier.weight(1f),
                )
            } else {
                PlanBuilderView(
                    planState = planState,
                    defaultGoal = defaultGoal,
                    defaultLevel = defaultLevel,
                    isSavingPlan = isSavingPlan,
                    onGeneratePlan = onGeneratePlan,
                    onSavePlan = onSavePlan,
                    onStartPlan = onStartPlan,
                    onPreviewPlan = onPreviewPlan,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun CoachChatView(
    messages: List<CoachMessage>,
    isChatBusy: Boolean,
    chatError: String?,
    onSendMessage: (String) -> Unit,
    onDismissChatError: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(message = msg)
            }
        }

        if (chatError != null) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(14.dp),
                cornerRadius = 14.dp,
                tintColor = MaterialTheme.colorScheme.errorContainer,
                accentBorder = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Row(
                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = chatError,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onDismissChatError) {
                        Text("Dismiss")
                    }
                }
            }
        }

        // Quick prompts row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(QUICK_PROMPTS) { prompt ->
                FilterChip(
                    selected = false,
                    onClick = { onSendMessage(prompt) },
                    enabled = !isChatBusy,
                    label = { Text(prompt, style = MaterialTheme.typography.labelMedium) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("quick_prompt_${prompt.lowercase().replace(' ', '_')}"),
                )
            }
        }

        // Input bar (leaves space for floating Liquid Glass navigation dock)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask about form, sets, recovery...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("coach_chat_input"),
                maxLines = 3,
                shape = RoundedCornerShape(18.dp),
            )
            Surface(
                shape = CircleShape,
                color = if (inputText.isNotBlank() && !isChatBusy) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                IconButton(
                    onClick = {
                        val toSend = inputText
                        inputText = ""
                        onSendMessage(toSend)
                    },
                    enabled = inputText.isNotBlank() && !isChatBusy,
                    modifier = Modifier
                        .size(52.dp)
                        .testTag("coach_send_button"),
                ) {
                    if (isChatBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = stringResource(R.string.cd_send),
                            tint = if (inputText.isNotBlank()) MaterialTheme.colorScheme.onPrimary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(message: CoachMessage) {
    val voiceCoach = LocalVoiceCoach.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (message.isUser) 18.dp else 4.dp,
                bottomEnd = if (message.isUser) 4.dp else 18.dp,
            ),
            cornerRadius = 18.dp,
            tintColor = if (message.isUser) MaterialTheme.colorScheme.primaryContainer else null,
            accentBorder = if (message.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.65f) else null,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            if (message.streaming && message.text.isBlank()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    Text(
                        text = "Thinking...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (message.isUser) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 15.dp, vertical = 11.dp),
                )
            }
        }
        if (!message.isUser && !message.streaming && message.text.isNotBlank()) {
            IconButton(
                onClick = { voiceCoach?.speakExplicit(message.text) },
                modifier = Modifier.testTag("speak_coach_msg_${message.id}"),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen to coach reply",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun PlanBuilderView(
    planState: PlanBuilderState,
    defaultGoal: TrainingGoal,
    defaultLevel: FitnessLevel,
    isSavingPlan: Boolean,
    onGeneratePlan: (TrainingGoal, FitnessLevel, Int, String) -> Unit,
    onSavePlan: (WorkoutSessionBlueprint) -> Unit,
    onStartPlan: (WorkoutSessionBlueprint) -> Unit,
    onPreviewPlan: (WorkoutSessionBlueprint) -> Unit,
    modifier: Modifier = Modifier,
) {
    var goal by remember(defaultGoal) { mutableStateOf(defaultGoal) }
    var level by remember(defaultLevel) { mutableStateOf(defaultLevel) }
    var duration by remember { mutableIntStateOf(20) }
    var notes by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(22.dp),
            cornerRadius = 22.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Build a Custom Bodyweight Plan",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Focus Goal", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TrainingGoal.entries) { item ->
                            FilterChip(
                                selected = goal == item,
                                onClick = { goal = item },
                                label = { Text(item.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier.testTag("plan_goal_${item.key}"),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Experience Level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FitnessLevel.entries.forEach { item ->
                            FilterChip(
                                selected = level == item,
                                onClick = { level = item },
                                label = { Text(item.label, maxLines = 1) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("plan_level_${item.key}"),
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Duration", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DURATION_OPTIONS.forEach { mins ->
                            FilterChip(
                                selected = duration == mins,
                                onClick = { duration = mins },
                                label = { Text("${mins}m") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("plan_duration_$mins"),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 200) notes = it },
                    label = { Text("Preferences / constraints (optional)") },
                    placeholder = { Text("e.g., quiet apartment, knee-friendly, no jumping") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("plan_notes_input"),
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                )

                Button(
                    onClick = { onGeneratePlan(goal, level, duration, notes) },
                    enabled = planState !is PlanBuilderState.Generating,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("generate_plan_button"),
                ) {
                    if (planState is PlanBuilderState.Generating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.5.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Building Your Plan...")
                    } else {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Plan", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        when (planState) {
            PlanBuilderState.Idle -> Unit
            PlanBuilderState.Generating -> Unit
            is PlanBuilderState.Error -> {
                LiquidGlassSurface(
                    shape = RoundedCornerShape(16.dp),
                    cornerRadius = 16.dp,
                    tintColor = MaterialTheme.colorScheme.errorContainer,
                    accentBorder = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = planState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
            is PlanBuilderState.Ready -> {
                val plan = planState.plan
                LiquidGlassSurface(
                    shape = RoundedCornerShape(22.dp),
                    cornerRadius = 22.dp,
                    accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("generated_plan_card"),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricBadge(
                                label = "READY TO TRAIN",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            MetricBadge(label = "${plan.estimatedMinutes} min")
                            MetricBadge(label = "${plan.exercises.size} moves")
                        }
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = plan.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            plan.exercises.take(4).forEachIndexed { idx, ex ->
                                Text(
                                    text = "${idx + 1}. ${ex.name} · ${ex.durationSeconds}s / ${ex.restSeconds}s rest",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (plan.exercises.size > 4) {
                                Text(
                                    text = "+ ${plan.exercises.size - 4} more moves",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartPlan(plan) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("generated_plan_start_button"),
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Start Now")
                            }
                            OutlinedButton(
                                onClick = { onSavePlan(plan) },
                                enabled = !isSavingPlan,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("generated_plan_save_button"),
                            ) {
                                Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSavingPlan) "Saving..." else "Save Plan")
                            }
                        }

                        TextButton(
                            onClick = { onPreviewPlan(plan) },
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .height(48.dp)
                                .testTag("generated_plan_preview_button"),
                        ) {
                            Text("Preview all moves & form cues")
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(104.dp))
    }
}
