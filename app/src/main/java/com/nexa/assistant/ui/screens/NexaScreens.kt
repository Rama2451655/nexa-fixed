package com.nexa.assistant.ui.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.nexa.assistant.core.model.AiEngineMode
import com.nexa.assistant.core.model.AssistantState
import com.nexa.assistant.core.model.ChatMessageEntity
import com.nexa.assistant.core.model.FeatureCategory
import com.nexa.assistant.core.model.FeatureItem
import com.nexa.assistant.core.model.FeatureStatus
import com.nexa.assistant.core.model.NoteReminderEntity
import com.nexa.assistant.core.model.PendingActionProposal
import com.nexa.assistant.core.model.NexaSettings
import com.nexa.assistant.core.model.SavedContactEntity
import com.nexa.assistant.ui.components.AudioVisualizerBars
import com.nexa.assistant.ui.components.FuturisticBackdrop
import com.nexa.assistant.ui.components.GlassCard
import com.nexa.assistant.ui.components.NexaAnimatedOrb
import com.nexa.assistant.ui.components.RoamingParrotsAroundMic
import com.nexa.assistant.ui.theme.GlassSurface
import com.nexa.assistant.ui.theme.NeonCyan
import com.nexa.assistant.ui.theme.NeonPurple
import com.nexa.assistant.ui.theme.NeonViolet
import com.nexa.assistant.ui.theme.TextSecondary
import com.nexa.assistant.ui.viewmodel.NexaViewModel
import kotlinx.coroutines.delay

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val DASHBOARD = "dashboard"
    const val VOICE_LIVE = "voice_live"
    const val DIRECTORY = "directory"
    const val PRODUCTIVITY = "productivity"
    const val HOW_TO_USE = "how_to_use"
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
}

class NexaNavigator(private val navController: NavHostController) {
    fun goHome() {
        val current = navController.currentDestination?.route
        if (current == Routes.DASHBOARD) return
        navController.navigate(Routes.DASHBOARD) {
            popUpTo(Routes.DASHBOARD) { inclusive = false }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun goBack(): Boolean {
        val current = navController.currentDestination?.route
        if (current == Routes.DASHBOARD || current == Routes.SPLASH) return false
        return if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        } else {
            goHome()
            true
        }
    }

    fun resetToOnboarding() {
        navController.navigate(Routes.ONBOARDING) {
            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
            launchSingleTop = true
        }
    }
}

private data class SideTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

@Composable
fun NexaRaisedOrbBottomBar(
    navController: NavHostController,
    currentDestination: NavDestination?,
    assistantState: AssistantState,
    reducedMotion: Boolean,
    lowPerformance: Boolean,
    onVoiceOrbClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leftTabs = listOf(
        SideTabItem(Routes.DASHBOARD, "Home", Icons.Default.Home),
        SideTabItem(Routes.DIRECTORY, "Actions", Icons.Default.Bolt)
    )
    val rightTabs = listOf(
        SideTabItem(Routes.PRODUCTIVITY, "Notes", Icons.Default.EditNote),
        SideTabItem(Routes.HOW_TO_USE, "Guide", Icons.AutoMirrored.Filled.MenuBook)
    )
    val isVoiceSelected = currentDestination?.hierarchy?.any { it.route == Routes.VOICE_LIVE } == true

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            color = GlassSurface.copy(alpha = 0.96f),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                leftTabs.forEach { tab ->
                    SideTabButton(
                        item = tab,
                        selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                        onClick = { navigateToTab(navController, tab.route) }
                    )
                }
                Spacer(modifier = Modifier.size(64.dp))
                rightTabs.forEach { tab ->
                    SideTabButton(
                        item = tab,
                        selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                        onClick = { navigateToTab(navController, tab.route) }
                    )
                }
            }
        }

        Column(
            modifier = Modifier.offset(y = (-16).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .shadow(
                        elevation = if (lowPerformance) 4.dp else 18.dp,
                        shape = CircleShape,
                        ambientColor = NeonCyan,
                        spotColor = NeonViolet
                    )
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NeonCyan.copy(alpha = if (isVoiceSelected) 0.34f else 0.20f),
                                NeonViolet.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                NexaAnimatedOrb(
                    state = assistantState,
                    reducedMotion = reducedMotion,
                    size = 66.dp,
                    onClick = onVoiceOrbClick
                )
            }
            Text(
                text = "Voice",
                style = MaterialTheme.typography.labelSmall,
                color = if (isVoiceSelected) NeonCyan else NeonPurple
            )
        }
    }
}

@Composable
private fun SideTabButton(item: SideTabItem, selected: Boolean, onClick: () -> Unit) {
    val tint = if (selected) NeonCyan else TextSecondary
    Column(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(imageVector = item.icon, contentDescription = item.label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(2.dp))
        Text(text = item.label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

private fun navigateToTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun NexaCompleteApp(
    vm: NexaViewModel,
    navController: NavHostController = rememberNavController()
) {
    val navigator = remember(navController) { NexaNavigator(navController) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val activeRoute = currentDest?.route

    val settings by vm.settings.collectAsState()
    val state by vm.assistantState.collectAsState()
    val liveTranscript by vm.liveTranscript.collectAsState()
    val lastHeardExact by vm.lastHeardExact.collectAsState()
    val isDictating by vm.isContinuousDictationActive.collectAsState()
    val isLiveChat by vm.isLiveConversationActive.collectAsState()
    val messages by vm.messages.collectAsState()
    val notes by vm.notesAndReminders.collectAsState()
    val contacts by vm.contacts.collectAsState()
    val pending by vm.pendingAction.collectAsState()
    val hasKey by vm.hasApiKey.collectAsState()
    val hasVault by vm.hasVaultPass.collectAsState()
    val errorMsg by vm.lastError.collectAsState()

    LaunchedEffect(Unit) {
        vm.navigationEvent.collect { target ->
            if (target == "home") navigator.goHome()
            else if (target == "back") navigator.goBack()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { _ ->
        vm.toggleListening()
    }

    val allRuntimePermissions = remember {
        arrayOf(
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.READ_CALL_LOG,
            Manifest.permission.ANSWER_PHONE_CALLS
        )
    }

    val mainTabRoutes = remember {
        setOf(Routes.DASHBOARD, Routes.VOICE_LIVE, Routes.DIRECTORY, Routes.PRODUCTIVITY, Routes.HOW_TO_USE)
    }

    BackHandler(enabled = activeRoute != null && activeRoute != Routes.DASHBOARD && activeRoute != Routes.SPLASH) {
        if (!navigator.goBack()) navigator.goHome()
    }

    BackHandler(enabled = activeRoute == Routes.DASHBOARD && (state == AssistantState.SPEAKING || state == AssistantState.LISTENING)) {
        if (state == AssistantState.SPEAKING) vm.stopSpeaking()
        if (state == AssistantState.LISTENING) vm.toggleListening()
    }

    val startDestination = if (settings.onboardingCompleted) Routes.SPLASH else Routes.ONBOARDING

    FuturisticBackdrop(
        reducedMotion = settings.reducedMotion,
        lowPerformance = settings.lowPerformanceMode
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                if (activeRoute in mainTabRoutes) {
                    NexaRaisedOrbBottomBar(
                        navController = navController,
                        currentDestination = currentDest,
                        assistantState = state,
                        reducedMotion = settings.reducedMotion,
                        lowPerformance = settings.lowPerformanceMode,
                        onVoiceOrbClick = {
                            if (activeRoute != Routes.VOICE_LIVE) {
                                navigateToTab(navController, Routes.VOICE_LIVE)
                            }
                            permissionLauncher.launch(allRuntimePermissions)
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                NavHost(navController = navController, startDestination = startDestination) {
                    composable(Routes.SPLASH) {
                        SplashScreen(
                            settings = settings,
                            onFinished = {
                                navController.navigate(Routes.DASHBOARD) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable(Routes.ONBOARDING) {
                        OnboardingScreen(
                            settings = settings,
                            onComplete = { name, owner, city ->
                                vm.saveSettings(
                                    settings.copy(
                                        assistantName = name.ifBlank { "Nexa" },
                                        ownerName = owner.ifBlank { "RK" },
                                        defaultCity = city.ifBlank { "Hanamkonda" },
                                        onboardingCompleted = true
                                    ),
                                    newApiKey = null
                                )
                                navigator.goHome()
                            }
                        )
                    }

                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            settings = settings,
                            assistantState = state,
                            liveTranscript = liveTranscript,
                            lastHeardExact = lastHeardExact,
                            isDictating = isDictating,
                            messages = messages,
                            hasApiKey = hasKey,
                            errorMsg = errorMsg,
                            onMicClick = { permissionLauncher.launch(allRuntimePermissions) },
                            onStopSpeaking = vm::stopSpeaking,
                            onTriggerPopup = vm::triggerOverlayPopup,
                            onSendText = { vm.submitCommand(it, fromVoice = false) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) { launchSingleTop = true } },
                            onOpenPrivacy = { navController.navigate(Routes.PRIVACY) { launchSingleTop = true } }
                        )
                    }

                    composable(Routes.VOICE_LIVE) {
                        VoiceInteractionScreen(
                            settings = settings,
                            state = state,
                            isLiveChat = isLiveChat,
                            liveTranscript = liveTranscript,
                            lastHeardExact = lastHeardExact,
                            onBack = { navigator.goHome() },
                            onOrbPress = { permissionLauncher.launch(allRuntimePermissions) },
                            onToggleLiveChat = {
                                if (isLiveChat) vm.stopRealTimeConversation()
                                else vm.startRealTimeConversation()
                            },
                            onStopSpeaking = vm::stopSpeaking
                        )
                    }

                    composable(Routes.DIRECTORY) {
                        FeatureDirectoryScreen(
                            features = vm.getFeatureDirectory(),
                            onBack = { navigator.goHome() },
                            onTryCommand = { cmd ->
                                vm.submitCommand(cmd, fromVoice = false)
                                navigator.goHome()
                            }
                        )
                    }

                    composable(Routes.HOW_TO_USE) {
                        FeatureGuideScreen(
                            onBack = { navigator.goHome() },
                            onRunSampleCommand = { cmd ->
                                vm.submitCommand(cmd, fromVoice = false)
                                navigator.goHome()
                            }
                        )
                    }

                    composable(Routes.PRODUCTIVITY) {
                        NotesAndContactsScreen(
                            notes = notes,
                            contacts = contacts,
                            onBack = { navigator.goHome() },
                            onDeleteNote = vm::deleteNoteOrReminder,
                            onAddQuickNote = { vm.submitCommand("note $it", fromVoice = false) }
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            hasApiKey = hasKey,
                            hasVaultPass = hasVault,
                            onBack = { navigator.goBack() },
                            onHome = { navigator.goHome() },
                            onSave = { updated, apiKey, vaultPass -> vm.saveSettings(updated, apiKey, vaultPass) }
                        )
                    }

                    composable(Routes.PRIVACY) {
                        PrivacyAndBackupScreen(
                            settings = settings,
                            hasVaultPass = hasVault,
                            hasDevicePin = vm.hasDevicePin.collectAsState().value,
                            onBack = { navigator.goBack() },
                            onHome = { navigator.goHome() },
                            onSaveVaultPass = { pass -> vm.saveSettings(settings, null, pass) },
                            onSaveDevicePin = { pin -> vm.saveDevicePin(pin) },
                            onWipeAll = {
                                vm.wipeAllLocalData()
                                navigator.resetToOnboarding()
                            }
                        )
                    }
                }
            }
        }

        if (pending != null) {
            PendingActionDialog(
                proposal = pending!!,
                onConfirm = vm::confirmPendingAction,
                onCancel = vm::cancelPendingAction
            )
        }
    }
}

@Composable
private fun SplashScreen(settings: NexaSettings, onFinished: () -> Unit) {
    com.nexa.assistant.ui.components.NexaParrotFormationSplash(
        assistantName = settings.assistantName,
        reducedMotion = settings.reducedMotion,
        onFinished = onFinished
    )
}

@Composable
private fun OnboardingScreen(
    settings: NexaSettings,
    onComplete: (assistantName: String, ownerName: String, city: String) -> Unit
) {
    var name by remember { mutableStateOf(settings.assistantName) }
    var owner by remember { mutableStateOf(settings.ownerName) }
    var city by remember { mutableStateOf(settings.defaultCity) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Welcome to Nexa", style = MaterialTheme.typography.headlineMedium, color = NeonCyan)
            Text(
                "Say \"Nexa\", \"Hey Nexa\", or \"Ok Nexa\"—I respond without beep sounds and execute tasks across your apps.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            GlassCard {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Assistant Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = owner, onValueChange = { owner = it }, label = { Text("Your Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("Default City for Weather") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        }
        item {
            Button(
                onClick = { onComplete(name, owner, city) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Enter Nexa Dashboard")
            }
        }
    }
}

@Composable
private fun DashboardScreen(
    settings: NexaSettings,
    assistantState: AssistantState,
    liveTranscript: String,
    lastHeardExact: String,
    isDictating: Boolean,
    messages: List<ChatMessageEntity>,
    hasApiKey: Boolean,
    errorMsg: String?,
    onMicClick: () -> Unit,
    onStopSpeaking: () -> Unit,
    onTriggerPopup: () -> Unit,
    onSendText: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("${settings.assistantName.uppercase()} AI", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                Text(
                    "${settings.engineMode.label} • ${if (hasApiKey) "Key Vaulted" else "Offline Ready"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                IconButton(onClick = onTriggerPopup) { Icon(Icons.Default.OpenInNew, contentDescription = "Pop-Up Dock", tint = NeonCyan) }
                IconButton(onClick = onOpenPrivacy) { Icon(Icons.Default.Security, contentDescription = "Privacy", tint = NeonPurple) }
                IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings", tint = NeonCyan) }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = false, onClick = onTriggerPopup, label = { Text("Pop-Up Dock") }) }
            item { FilterChip(selected = false, onClick = { onSendText("weather") }, label = { Text("Weather") }) }
            item { FilterChip(selected = false, onClick = { onSendText("battery") }, label = { Text("Battery") }) }
            item { FilterChip(selected = isDictating, onClick = { onSendText("start typing") }, label = { Text(if (isDictating) "Dictating..." else "Voice Type") }) }
        }

        if (liveTranscript.isNotBlank()) {
            Text("Hearing: \"$liveTranscript\"", color = NeonCyan, style = MaterialTheme.typography.bodySmall)
        } else if (lastHeardExact.isNotBlank()) {
            Text("Heard: \"$lastHeardExact\"", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        }
        if (errorMsg != null) {
            Text(errorMsg, color = Color(0xFFFF7B7B), style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(6.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 4.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isUser = msg.sender == "user"
                Surface(
                    modifier = Modifier.fillMaxWidth(0.92f),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isUser) NeonViolet.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(2.dp))
                        Text(msg.engineUsed, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask ${settings.assistantName}...") },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            )
            if (assistantState == AssistantState.SPEAKING) {
                IconButton(onClick = onStopSpeaking) {
                    Icon(Icons.Default.VolumeOff, contentDescription = "Stop Speaking", tint = NeonPurple)
                }
            }
            Box(
                modifier = Modifier.size(64.dp),
                contentAlignment = Alignment.Center
            ) {
                RoamingParrotsAroundMic(
                    active = assistantState == AssistantState.LISTENING || assistantState == AssistantState.SPEAKING,
                    reducedMotion = settings.reducedMotion,
                    lowPerformance = settings.lowPerformanceMode,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(onClick = onMicClick, modifier = Modifier.size(46.dp)) {
                    Icon(
                        imageVector = if (assistantState == AssistantState.LISTENING) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = "Voice Input",
                        tint = if (assistantState == AssistantState.LISTENING) Color(0xFF00FFA3) else NeonCyan
                    )
                }
            }
            IconButton(
                onClick = {
                    if (input.isNotBlank()) {
                        onSendText(input)
                        input = ""
                    }
                }
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = NeonCyan)
            }
        }
    }
}

@Composable
private fun VoiceInteractionScreen(
    settings: NexaSettings,
    state: AssistantState,
    isLiveChat: Boolean,
    liveTranscript: String,
    lastHeardExact: String,
    onBack: () -> Unit,
    onOrbPress: () -> Unit,
    onToggleLiveChat: () -> Unit,
    onStopSpeaking: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Home", tint = NeonCyan) }
            Text("3D Voice Stage", style = MaterialTheme.typography.titleLarge)
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            NexaAnimatedOrb(state = state, reducedMotion = settings.reducedMotion, size = 210.dp, onClick = onOrbPress)
            Spacer(Modifier.height(20.dp))
            AudioVisualizerBars(active = state == AssistantState.LISTENING || state == AssistantState.SPEAKING, reducedMotion = settings.reducedMotion)
            Spacer(Modifier.height(12.dp))
            Text(
                text = when (state) {
                    AssistantState.IDLE -> "Tap orb or say \"Nexa\", \"Hey Nexa\", \"Ok Nexa\""
                    AssistantState.LISTENING -> if (liveTranscript.isNotBlank()) liveTranscript else "Listening silently..."
                    AssistantState.THINKING -> "Processing: \"$lastHeardExact\""
                    AssistantState.SPEAKING -> "Speaking response..."
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(width = 132.dp, height = 64.dp),
                contentAlignment = Alignment.Center
            ) {
                RoamingParrotsAroundMic(
                    active = state == AssistantState.LISTENING || state == AssistantState.SPEAKING || isLiveChat,
                    reducedMotion = settings.reducedMotion,
                    lowPerformance = settings.lowPerformanceMode,
                    modifier = Modifier.fillMaxSize()
                )
                Button(onClick = onOrbPress) {
                    Text(if (state == AssistantState.LISTENING) "Stop Mic" else "Start Mic")
                }
            }
            Button(
                onClick = onToggleLiveChat,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLiveChat) Color(0xFFFF6B6B) else NeonPurple,
                    contentColor = Color.White
                )
            ) {
                Text(if (isLiveChat) "End Live" else "Live Chat")
            }
            OutlinedButton(onClick = onStopSpeaking) { Text("Mute") }
        }
    }
}

@Composable
private fun FeatureDirectoryScreen(
    features: List<FeatureItem>,
    onBack: () -> Unit,
    onTryCommand: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<FeatureCategory?>(null) }

    val filtered = features.filter { item ->
        val catMatch = selectedCategory == null || item.category == selectedCategory
        val qMatch = query.isBlank() || item.title.contains(query, ignoreCase = true) || item.description.contains(query, ignoreCase = true)
        catMatch && qMatch
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Home", tint = NeonCyan) }
            Text("Actions & Status", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Search features...") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected = selectedCategory == null, onClick = { selectedCategory = null }, label = { Text("All") }) }
            items(FeatureCategory.entries) { cat ->
                FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = if (selectedCategory == cat) null else cat }, label = { Text(cat.label) })
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { item ->
                val badgeColor = when (item.status) {
                    FeatureStatus.READY -> Color(0xFF00FFA3)
                    FeatureStatus.NEEDS_SETUP -> NeonCyan
                    FeatureStatus.PERMISSION_REQUIRED -> Color(0xFFFFC857)
                    FeatureStatus.UNAVAILABLE -> Color(0xFFFF6B6B)
                }
                GlassCard(accentColor = badgeColor.copy(alpha = 0.45f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text(item.status.label, color = badgeColor, style = MaterialTheme.typography.labelMedium)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(item.description, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(4.dp))
                    Text(item.statusReason, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (item.voiceExamples.isNotEmpty() && item.status != FeatureStatus.UNAVAILABLE) {
                        Spacer(Modifier.height(6.dp))
                        TextButton(onClick = { onTryCommand(item.voiceExamples.first()) }) {
                            Text("Try: \"${item.voiceExamples.first()}\"", color = NeonCyan)
                        }
                    }
                }
            }
        }
    }
}

data class FeatureGuideCard(
    val id: String,
    val title: String,
    val howToUseSteps: String,
    val sayExamples: List<String>,
    val setupNote: String,
    val sampleTestCommand: String
)

@Composable
fun FeatureGuideScreen(
    onBack: () -> Unit,
    onRunSampleCommand: (String) -> Unit
) {
    val guides = remember {
        listOf(
            FeatureGuideCard(
                id = "wake_nexa",
                title = "1. Wake Word & Siri-Style Response (No Beep)",
                howToUseSteps = "Say \"Nexa\", \"Hey Nexa\", or \"Ok Nexa\" alone to hear \"Hmm, vintunna cheppu rama\", or speak your command directly after.",
                sayExamples = listOf("Nexa", "Hey Nexa, what movies released recently in Kadapa?", "Ok Nexa, weather in Hanamkonda"),
                setupNote = "Silent auto-listen reopens the mic after answers with zero beep tones.",
                sampleTestCommand = "Hey Nexa, flip a coin"
            ),
            FeatureGuideCard(
                id = "media_reels",
                title = "2. Next / Previous in Music, YouTube & Reels",
                howToUseSteps = "Say \"next song\" or \"previous song\" in any music app or YouTube. When watching Instagram Reels or YouTube Shorts, say \"next\" or \"previous\" to swipe.",
                sayExamples = listOf("Nexa, next song", "Hey Nexa, previous song", "Nexa, next"),
                setupNote = "Enable Nexa Accessibility service & Notification Access in Android Settings.",
                sampleTestCommand = "next song"
            ),
            FeatureGuideCard(
                id = "calls",
                title = "3. Smart Calling, Similar Contact Check & Incoming Calls",
                howToUseSteps = "Say \"Call <name>\". If similar contacts exist, Nexa announces each name and number so you can pick one. Incoming callers are announced by name or digits; say \"answer call\" or \"reject call\".",
                sayExamples = listOf("Call Ravi", "Answer call", "Reject call"),
                setupNote = "Grant Contacts, Phone, and Call Log permissions.",
                sampleTestCommand = "Save contact Mom number 9876543210"
            ),
            FeatureGuideCard(
                id = "open_type_send",
                title = "4. Open Any App + Continuous Dictation & Send",
                howToUseSteps = "Say \"Open <any app name>\" to open any installed app. Tap a text box, say \"start typing\", dictate sentences naturally, and say \"send\" to tap Send.",
                sayExamples = listOf("Open WhatsApp", "Start typing", "Send", "Stop typing"),
                setupNote = "Requires Nexa Accessibility service for typing and clicking Send.",
                sampleTestCommand = "Open Camera"
            ),
            FeatureGuideCard(
                id = "lock_upi",
                title = "5. Screen Lock, Vault Passphrase & UPI Payments",
                howToUseSteps = "Say \"Lock them\" to lock the screen, or \"Open lock\" to verify your Keystore passphrase and wake the screen. For UPI, say \"Pay 250 to Ravi on PhonePe\" and enter PIN manually.",
                sayExamples = listOf("Lock them", "Open lock", "Pay 250 to Ravi on PhonePe"),
                setupNote = "Save your passphrase in Privacy & Security.",
                sampleTestCommand = "Convert 10 km to miles"
            )
        )
    }

    var expandedId by remember { mutableStateOf<String?>(guides.first().id) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Home", tint = NeonCyan) }
                Text("How to Use Nexa", style = MaterialTheme.typography.titleLarge, color = NeonCyan)
            }
        }
        items(guides, key = { it.id }) { item ->
            val isExpanded = expandedId == item.id
            GlassCard(accentColor = if (isExpanded) NeonCyan else NeonPurple.copy(alpha = 0.35f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { expandedId = if (isExpanded) null else item.id }) {
                        Text(if (isExpanded) "Hide" else "Steps")
                    }
                }
                if (isExpanded) {
                    Spacer(Modifier.height(8.dp))
                    Text(item.howToUseSteps, style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                    item.sayExamples.forEach { ex ->
                        Text("• \"$ex\"", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(item.setupNote, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onRunSampleCommand(item.sampleTestCommand) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = Color(0xFF04060D))
                    ) {
                        Text("Test: \"${item.sampleTestCommand}\"")
                    }
                }
            }
        }
    }
}

@Composable
private fun NotesAndContactsScreen(
    notes: List<NoteReminderEntity>,
    contacts: List<SavedContactEntity>,
    onBack: () -> Unit,
    onDeleteNote: (Long) -> Unit,
    onAddQuickNote: (String) -> Unit
) {
    var quickNote by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Home", tint = NeonCyan) }
            Text("Notes & Contacts", style = MaterialTheme.typography.titleLarge)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = quickNote, onValueChange = { quickNote = it }, placeholder = { Text("New note...") }, singleLine = true, modifier = Modifier.weight(1f))
            Button(onClick = {
                if (quickNote.isNotBlank()) {
                    onAddQuickNote(quickNote)
                    quickNote = ""
                }
            }) { Text("Save") }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item { Text("Notes, Timers & Reminders (${notes.size})", style = MaterialTheme.typography.titleMedium, color = NeonCyan) }
            items(notes, key = { it.id }) { n ->
                GlassCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(n.type.uppercase(), style = MaterialTheme.typography.labelSmall, color = NeonPurple)
                            Text(n.content, style = MaterialTheme.typography.bodyMedium)
                        }
                        IconButton(onClick = { onDeleteNote(n.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color(0xFFFF7B7B))
                        }
                    }
                }
            }
            item {
                Spacer(Modifier.height(8.dp))
                Text("Saved Contacts (${contacts.size})", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            }
            items(contacts, key = { it.normalizedName }) { c ->
                GlassCard {
                    Text(c.displayName, style = MaterialTheme.typography.titleSmall)
                    Text(c.phoneNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    settings: NexaSettings,
    hasApiKey: Boolean,
    hasVaultPass: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSave: (NexaSettings, String?, String?) -> Unit
) {
    var draft by remember(settings) { mutableStateOf(settings) }
    var apiKeyInput by remember { mutableStateOf("") }
    var vaultPassInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan) }
                    Text("Settings", style = MaterialTheme.typography.titleLarge)
                }
                IconButton(onClick = onHome) { Icon(Icons.Default.Home, contentDescription = "Home", tint = NeonCyan) }
            }
        }
        item {
            GlassCard {
                Text("AI Engine Mode", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                Spacer(Modifier.height(8.dp))
                AiEngineMode.entries.forEach { mode ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(mode.label)
                        Switch(checked = draft.engineMode == mode, onCheckedChange = { if (it) draft = draft.copy(engineMode = mode) })
                    }
                }
                OutlinedTextField(value = draft.geminiModel, onValueChange = { draft = draft.copy(geminiModel = it) }, label = { Text("Gemini Model") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiKeyInput,
                    onValueChange = { apiKeyInput = it },
                    label = { Text(if (hasApiKey) "New Gemini API Key (blank = keep)" else "Gemini API Key") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item {
            GlassCard {
                Text("Voice, Lock Vault & Performance", style = MaterialTheme.typography.titleMedium, color = NeonPurple)
                Spacer(Modifier.height(8.dp))
                Text("Language", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val teSelected = draft.languageTag.lowercase().startsWith("te")
                    if (teSelected) Button(onClick = {}) { Text("తెలుగు (Telugu)") }
                    else OutlinedButton(onClick = { draft = draft.copy(languageTag = "te-IN") }) { Text("తెలుగు (Telugu)") }
                    if (!teSelected) Button(onClick = {}) { Text("English") }
                    else OutlinedButton(onClick = { draft = draft.copy(languageTag = "en-IN") }) { Text("English") }
                }
                Text("You can also say: \"Nexa, let's continue in English\" or \"Nexa, continue in Telugu\".", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = vaultPassInput,
                    onValueChange = { vaultPassInput = it },
                    label = { Text(if (hasVaultPass) "New Unlock Passphrase (blank = keep)" else "Save Unlock Passphrase") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text("Speech Rate: ${"%.2f".format(draft.speechRate)}")
                Slider(value = draft.speechRate, onValueChange = { draft = draft.copy(speechRate = it) }, valueRange = 0.6f..1.6f)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Silent Auto-Listen After Reply")
                    Switch(checked = draft.silentAutoListen, onCheckedChange = { draft = draft.copy(silentAutoListen = it) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Background Voice Service")
                    Switch(checked = draft.wakeWordEnabled, onCheckedChange = { draft = draft.copy(wakeWordEnabled = it) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Reduced Motion")
                    Switch(checked = draft.reducedMotion, onCheckedChange = { draft = draft.copy(reducedMotion = it) })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Low-Performance Device Mode")
                    Switch(checked = draft.lowPerformanceMode, onCheckedChange = { draft = draft.copy(lowPerformanceMode = it) })
                }
            }
        }
        item {
            Button(
                onClick = {
                    onSave(
                        draft,
                        apiKeyInput.takeIf { it.isNotBlank() },
                        vaultPassInput.takeIf { it.isNotBlank() }
                    )
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Settings")
            }
        }
    }
}

@Composable
private fun PrivacyAndBackupScreen(
    settings: NexaSettings,
    hasVaultPass: Boolean,
    hasDevicePin: Boolean,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onSaveVaultPass: (String) -> Unit,
    onSaveDevicePin: (String) -> Unit,
    onWipeAll: () -> Unit
) {
    var confirmWipe by remember { mutableStateOf(false) }
    var passField by remember { mutableStateOf("") }
    var pinField by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan) }
                Text("Security & Privacy", style = MaterialTheme.typography.titleLarge)
            }
            IconButton(onClick = onHome) { Icon(Icons.Default.Home, contentDescription = "Home", tint = NeonCyan) }
        }
        GlassCard {
            Text("Keystore Vault Passphrase", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
            Spacer(Modifier.height(6.dp))
            Text(
                if (hasVaultPass) "Passphrase is encrypted in Android Keystore. Say \"Nexa, open lock <passphrase>\"."
                else "Set a passphrase encrypted in Android Keystore for \"Nexa, open lock\".",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = passField,
                    onValueChange = { passField = it },
                    placeholder = { Text("Enter passphrase") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    if (passField.isNotBlank()) {
                        onSaveVaultPass(passField)
                        passField = ""
                    }
                }) { Text("Save") }
            }
        }
        GlassCard {
            Text("Phone PIN for Voice Unlock (experimental)", style = MaterialTheme.typography.titleMedium, color = NeonPurple)
            Spacer(Modifier.height(6.dp))
            Text(
                if (hasDevicePin) "PIN is saved (encrypted). Say \"Nexa, unlock phone\" and Nexa taps your PIN on the lock screen. Works only on phones that allow accessibility on the lock screen."
                else "Enter your phone's numeric PIN. Nexa will tap it on the lock screen when you say \"Nexa, unlock phone\". Needs Accessibility enabled.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = pinField,
                    onValueChange = { v -> pinField = v.filter { it.isDigit() }.take(12) },
                    placeholder = { Text("Phone PIN (digits)") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = {
                    if (pinField.length >= 4) {
                        onSaveDevicePin(pinField)
                        pinField = ""
                    }
                }) { Text("Save") }
            }
            if (hasDevicePin) {
                TextButton(onClick = { onSaveDevicePin("") }) { Text("Remove saved PIN", color = Color(0xFFFF7B7B)) }
            }
        }
        GlassCard(accentColor = Color(0xFFFF6B6B).copy(alpha = 0.5f)) {
            Text("Delete Local User Data", style = MaterialTheme.typography.titleMedium, color = Color(0xFFFF7B7B))
            Spacer(Modifier.height(6.dp))
            Text("Removes all local chats, notes, reminders, contacts, keys, and settings.", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { confirmWipe = true },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB3261E))
            ) {
                Text("Delete All Local Data")
            }
        }
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("Confirm Data Deletion") },
            text = { Text("Permanently delete all local Nexa data?") },
            confirmButton = {
                TextButton(onClick = { confirmWipe = false; onWipeAll() }) { Text("Delete", color = Color(0xFFFF7B7B)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmWipe = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PendingActionDialog(
    proposal: PendingActionProposal,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(proposal.title) },
        text = { Text(proposal.detail) },
        confirmButton = { Button(onClick = onConfirm) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = onCancel) { Text("Cancel") } }
    )
}
