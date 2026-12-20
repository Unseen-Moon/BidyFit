package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.ProvideVoiceCoach
import com.example.core.configureAppCheck
import com.example.core.signOutUser
import com.example.data.FitnessLevel
import com.example.data.TrainingGoal
import com.example.data.WorkoutRepository
import com.example.data.WorkoutSessionBlueprint
import com.example.ui.components.GlassFinish
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.ProvideGlassFinish
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CoachScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.TrainScreen
import com.example.ui.screens.WorkoutDetailScreen
import com.example.ui.theme.FormCoachTheme
import com.example.viewmodel.CoachViewModel
import com.example.viewmodel.DataUiState
import com.example.viewmodel.WorkoutViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    TRAIN(R.string.nav_train, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter, "nav_train"),
    COACH(R.string.nav_coach, Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_coach"),
    PROGRESS(R.string.nav_progress, Icons.Filled.Insights, Icons.Outlined.Insights, "nav_progress"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            var darkTheme by remember { mutableStateOf(true) }
            var glassFinish by remember { mutableStateOf(GlassFinish.FROSTED) }
            var voiceEnabled by remember { mutableStateOf(true) }
            FormCoachTheme(darkTheme = darkTheme) {
                ProvideVoiceCoach(enabled = voiceEnabled) {
                    ProvideGlassFinish(glassFinish) {
                        LiquidGlassBackdrop {
                            AppContent(
                                darkTheme = darkTheme,
                                glassFinish = glassFinish,
                                voiceEnabled = voiceEnabled,
                                onToggleTheme = { darkTheme = !darkTheme },
                                onSelectGlassFinish = { glassFinish = it },
                                onToggleVoice = { voiceEnabled = !voiceEnabled },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppContent(
    darkTheme: Boolean,
    glassFinish: GlassFinish,
    voiceEnabled: Boolean,
    onToggleTheme: () -> Unit,
    onSelectGlassFinish: (GlassFinish) -> Unit,
    onToggleVoice: () -> Unit,
) {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "Athlete",
                userEmail = user.email,
                darkTheme = darkTheme,
                glassFinish = glassFinish,
                voiceEnabled = voiceEnabled,
                onToggleTheme = onToggleTheme,
                onSelectGlassFinish = onSelectGlassFinish,
                onToggleVoice = onToggleVoice,
            )
        }
    }
}

@Composable
private fun AuthenticatedShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String?,
    darkTheme: Boolean,
    glassFinish: GlassFinish,
    voiceEnabled: Boolean,
    onToggleTheme: () -> Unit,
    onSelectGlassFinish: (GlassFinish) -> Unit,
    onToggleVoice: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val workoutViewModel: WorkoutViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                WorkoutViewModel(
                    repository = WorkoutRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName,
                )
            }
        },
    )

    val coachViewModel: CoachViewModel = viewModel(
        key = "coach_$currentUserId",
        factory = viewModelFactory {
            initializer { CoachViewModel() }
        },
    )

    val profileState by workoutViewModel.profileState.collectAsStateWithLifecycle()
    val workoutsState by workoutViewModel.workoutsState.collectAsStateWithLifecycle()
    val plansState by workoutViewModel.plansState.collectAsStateWithLifecycle()
    val isSaving by workoutViewModel.isSaving.collectAsStateWithLifecycle()
    val actionMessage by workoutViewModel.actionMessage.collectAsStateWithLifecycle()

    val coachMessages by coachViewModel.messages.collectAsStateWithLifecycle()
    val isChatBusy by coachViewModel.isChatBusy.collectAsStateWithLifecycle()
    val chatError by coachViewModel.chatError.collectAsStateWithLifecycle()
    val planState by coachViewModel.planState.collectAsStateWithLifecycle()
    val quickTipState by coachViewModel.quickTipState.collectAsStateWithLifecycle()
    val debriefState by coachViewModel.debriefState.collectAsStateWithLifecycle()

    val profile = (profileState as? DataUiState.Success)?.data
    val logs = (workoutsState as? DataUiState.Success)?.data.orEmpty()
    val savedPlans = (plansState as? DataUiState.Success)?.data.orEmpty()
    val stats = remember(logs) { WorkoutViewModel.computeStats(logs) }

    var activeTab by remember { mutableStateOf(MainTab.TRAIN) }
    var previewWorkout by remember { mutableStateOf<WorkoutSessionBlueprint?>(null) }
    var activeWorkout by remember { mutableStateOf<WorkoutSessionBlueprint?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(actionMessage) {
        val msg = actionMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        workoutViewModel.clearMessage()
    }

    // Full-screen Active Guided Workout Overlay
    val running = activeWorkout
    if (running != null) {
        ActiveWorkoutScreen(
            workout = running,
            goalLabel = TrainingGoal.fromKey(profile?.primaryGoal).label,
            isSaving = isSaving,
            voiceEnabled = voiceEnabled,
            onToggleVoice = onToggleVoice,
            quickTipState = quickTipState,
            debriefState = debriefState,
            onRequestQuickTip = { name, cue, goal ->
                coachViewModel.requestQuickFormTip(name, cue, goal)
            },
            onClearQuickTip = coachViewModel::clearQuickTip,
            onRequestDebrief = { title, focus, secs, count, effort ->
                coachViewModel.requestDebrief(title, focus, secs, count, effort)
            },
            onClearDebrief = coachViewModel::clearDebrief,
            onSaveLog = { secs, count, effort, note ->
                workoutViewModel.logCompletedWorkout(
                    blueprint = running,
                    durationSeconds = secs,
                    exercisesCompleted = count,
                    effortRating = effort,
                    coachNote = note,
                    onSaved = {
                        coachViewModel.clearDebrief()
                        activeWorkout = null
                        activeTab = MainTab.PROGRESS
                    },
                )
            },
            onExit = { activeWorkout = null },
        )
        return
    }

    // Full-screen Workout Detail Overlay
    val preview = previewWorkout
    if (preview != null) {
        WorkoutDetailScreen(
            workout = preview,
            isSaving = isSaving,
            onBack = { previewWorkout = null },
            onStartWorkout = {
                previewWorkout = null
                activeWorkout = preview
            },
            onSavePlan = if (!preview.fromSavedPlan && preview.id.startsWith("ai_")) {
                { workoutViewModel.saveCoachPlan(preview) }
            } else null,
        )
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (useRail) 8.dp else 88.dp),
                )
            },
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(24.dp),
                        cornerRadius = 24.dp,
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(start = 10.dp, top = 12.dp, bottom = 12.dp),
                    ) {
                        NavigationRail(
                            containerColor = Color.Transparent,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { activeTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = stringResource(tab.labelRes),
                                        )
                                    },
                                    label = { Text(stringResource(tab.labelRes)) },
                                    modifier = Modifier.testTag(tab.tag),
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                ) {
                    Crossfade(targetState = activeTab, label = "tabCrossfade") { tab ->
                        when (tab) {
                            MainTab.TRAIN -> TrainScreen(
                                displayName = profile?.displayName ?: userDisplayName,
                                stats = stats,
                                savedPlans = savedPlans,
                                onSelectWorkout = { previewWorkout = it },
                                onStartWorkout = { activeWorkout = it },
                                onDeletePlan = workoutViewModel::deletePlan,
                                onOpenCoach = { activeTab = MainTab.COACH },
                            )
                            MainTab.COACH -> CoachScreen(
                                messages = coachMessages,
                                isChatBusy = isChatBusy,
                                chatError = chatError,
                                planState = planState,
                                defaultGoal = TrainingGoal.fromKey(profile?.primaryGoal),
                                defaultLevel = FitnessLevel.fromKey(profile?.fitnessLevel),
                                isSavingPlan = isSaving,
                                onSendMessage = coachViewModel::sendMessage,
                                onDismissChatError = coachViewModel::dismissChatError,
                                onResetChat = coachViewModel::resetChat,
                                onGeneratePlan = coachViewModel::generatePlan,
                                onSavePlan = { plan -> workoutViewModel.saveCoachPlan(plan) },
                                onStartPlan = { activeWorkout = it },
                                onPreviewPlan = { previewWorkout = it },
                            )
                            MainTab.PROGRESS -> ProgressScreen(
                                email = userEmail,
                                displayName = userDisplayName,
                                profile = profile,
                                logs = logs,
                                stats = stats,
                                darkTheme = darkTheme,
                                glassFinish = glassFinish,
                                voiceEnabled = voiceEnabled,
                                isSaving = isSaving,
                                onToggleTheme = onToggleTheme,
                                onSelectGlassFinish = onSelectGlassFinish,
                                onToggleVoice = onToggleVoice,
                                onUpdateProfile = workoutViewModel::updateProfile,
                                onDeleteLog = workoutViewModel::deleteWorkoutLog,
                                onSignOut = {
                                    signOutUser(credentialManager, scope)
                                },
                            )
                        }
                    }
                }
            }
        }

        if (!useRail) {
            LiquidGlassNavDock(
                activeTab = activeTab,
                onSelectTab = { activeTab = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}

@Composable
private fun LiquidGlassNavDock(
    activeTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlassSurface(
        shape = RoundedCornerShape(28.dp),
        cornerRadius = 28.dp,
        accentBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 420.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MainTab.entries.forEach { tab ->
                val selected = activeTab == tab
                val contentColor = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                            else Color.Transparent
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = MaterialTheme.colorScheme.primary),
                            onClick = { onSelectTab(tab) },
                        )
                        .testTag(tab.tag),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = stringResource(tab.labelRes),
                            tint = contentColor,
                            modifier = Modifier.size(22.dp),
                        )
                        Text(
                            text = stringResource(tab.labelRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = contentColor,
                        )
                    }
                }
            }
        }
    }
}
