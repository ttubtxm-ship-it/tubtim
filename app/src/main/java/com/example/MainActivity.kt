package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.CatProfile
import com.example.data.reminder.ReminderReceiver
import com.example.ui.MeowCareViewModel
import com.example.ui.components.ProfileEditorSheet
import com.example.ui.screens.AiCareScreen
import com.example.ui.screens.FeedingScreen
import com.example.ui.screens.HealthScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MemoriesScreen
import com.example.ui.theme.MeowCareTheme

private enum class MeowTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("หน้าหลัก", Icons.Filled.Home, Icons.Outlined.Home),
    HEALTH("สุขภาพ", Icons.Filled.MedicalServices, Icons.Outlined.MedicalServices),
    FEEDING("อาหาร", Icons.Filled.Restaurant, Icons.Outlined.Restaurant),
    MEMORIES("ความทรงจำ", Icons.Filled.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    AI_CARE("AI ดูแล", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels.
        configureAppCheck(this, intent)

        // STEP 2: Ensure local notification channel exists.
        ReminderReceiver.ensureChannel(this)

        // STEP 3: Enable edge-to-edge layout.
        enableEdgeToEdge()

        setContent {
            MeowCareTheme {
                MeowCareApp()
            }
        }
    }
}

@Composable
fun MeowCareApp(vm: MeowCareViewModel = viewModel()) {
    val profiles by vm.profiles.collectAsStateWithLifecycle()
    val activeProfile by vm.activeProfile.collectAsStateWithLifecycle()
    val weightLogs by vm.weightLogs.collectAsStateWithLifecycle()
    val healthEvents by vm.healthEvents.collectAsStateWithLifecycle()
    val behaviorLogs by vm.behaviorLogs.collectAsStateWithLifecycle()
    val memories by vm.memories.collectAsStateWithLifecycle()
    val qaMessages by vm.qaMessages.collectAsStateWithLifecycle()
    val behaviorAiState by vm.behaviorAiState.collectAsStateWithLifecycle()
    val qaAiState by vm.qaAiState.collectAsStateWithLifecycle()
    val snackbarMessage by vm.snackbarMessage.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(MeowTab.HOME) }
    var aiInitialTab by remember { mutableIntStateOf(0) }
    var showProfileSheet by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<CatProfile?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            vm.clearSnackbar()
        }
    }

    // Back from secondary tabs returns to Home gracefully.
    if (currentTab != MeowTab.HOME) {
        BackHandler {
            currentTab = MeowTab.HOME
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                windowInsets = WindowInsets.navigationBars
            ) {
                MeowTab.entries.forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                MeowTab.HOME -> HomeScreen(
                    profiles = profiles,
                    activeProfile = activeProfile,
                    weightLogs = weightLogs,
                    healthEvents = healthEvents,
                    memoryCount = memories.size,
                    onSelectCat = vm::selectCat,
                    onAddProfile = {
                        editingProfile = null
                        showProfileSheet = true
                    },
                    onEditProfile = { profile ->
                        editingProfile = profile
                        showProfileSheet = true
                    },
                    onNavigateToHealth = { currentTab = MeowTab.HEALTH },
                    onNavigateToFeeding = { currentTab = MeowTab.FEEDING },
                    onNavigateToMemories = { currentTab = MeowTab.MEMORIES },
                    onNavigateToAiCare = { startWithQa ->
                        aiInitialTab = if (startWithQa) 1 else 0
                        currentTab = MeowTab.AI_CARE
                    },
                    onToggleEventCompleted = vm::toggleHealthEventCompleted
                )

                MeowTab.HEALTH -> HealthScreen(
                    activeProfile = activeProfile,
                    weightLogs = weightLogs,
                    healthEvents = healthEvents,
                    onAddWeight = vm::addWeightLog,
                    onDeleteWeight = vm::deleteWeightLog,
                    onAddEvent = vm::addHealthEvent,
                    onToggleEventCompleted = vm::toggleHealthEventCompleted,
                    onDeleteEvent = vm::deleteHealthEvent,
                    onRequestCreateProfile = {
                        editingProfile = null
                        showProfileSheet = true
                    }
                )

                MeowTab.FEEDING -> FeedingScreen(activeProfile = activeProfile)

                MeowTab.MEMORIES -> MemoriesScreen(
                    activeProfile = activeProfile,
                    memories = memories,
                    onAddMemory = vm::addMemoryPhoto,
                    onUpdateCaption = vm::updateMemoryCaption,
                    onDeleteMemory = vm::deleteMemory,
                    onRequestCreateProfile = {
                        editingProfile = null
                        showProfileSheet = true
                    }
                )

                MeowTab.AI_CARE -> AiCareScreen(
                    activeProfile = activeProfile,
                    initialTab = aiInitialTab,
                    behaviorLogs = behaviorLogs,
                    behaviorAiState = behaviorAiState,
                    qaMessages = qaMessages,
                    qaAiState = qaAiState,
                    onAnalyzeBehavior = vm::analyzeCatBehavior,
                    onResetBehaviorAi = vm::resetBehaviorAiState,
                    onDeleteBehaviorLog = vm::deleteBehaviorLog,
                    onSendQaQuestion = vm::sendQaQuestion,
                    onClearQaChat = vm::clearQaChat
                )
            }
        }
    }

    if (showProfileSheet) {
        ProfileEditorSheet(
            existing = editingProfile,
            onDismiss = { showProfileSheet = false },
            onSave = { name, breed, birthDateMs, avatarUri, notes ->
                vm.saveCatProfile(
                    existing = editingProfile,
                    name = name,
                    breed = breed,
                    birthDateEpochMs = birthDateMs,
                    pickedAvatarUri = avatarUri,
                    notes = notes
                )
            },
            onDelete = if (editingProfile != null) vm::deleteCatProfile else null
        )
    }
}
