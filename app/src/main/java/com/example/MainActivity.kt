package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Style
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.firebase.AstroRepository
import com.example.firebase.GeminiAstroService
import com.example.firebase.GurujiMode
import com.example.firebase.configureAppCheck
import com.example.firebase.performSignOut
import com.example.notifications.CosmicEventNotifier
import com.example.ui.components.StarfieldBackground
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.GurujiChatScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.KundaliScreen
import com.example.ui.screens.OracleScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.JyotishVedaTheme
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.VoidIndigo
import com.example.viewmodel.DataStreamState
import com.example.viewmodel.MainViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class AppTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    KUNDALI("Kundali", Icons.Filled.GridView, Icons.Outlined.GridView),
    GURUJI("Guruji", Icons.Filled.Psychology, Icons.Outlined.Psychology),
    TOOLS("Tools", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    ORACLE("Oracle", Icons.Filled.Style, Icons.Outlined.Style)
}

class MainActivity : ComponentActivity() {
    private val openTransitFromIntent = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        // Ensure local cosmic events & planetary transit notification channels exist
        CosmicEventNotifier.ensureChannel(this)
        if (intent?.getBooleanExtra(CosmicEventNotifier.EXTRA_OPEN_TRANSIT, false) == true) {
            openTransitFromIntent.intValue += 1
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            )
        )
        setContent {
            JyotishVedaTheme {
                JyotishVedaRoot(openTransitTrigger = openTransitFromIntent.intValue)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(CosmicEventNotifier.EXTRA_OPEN_TRANSIT, false)) {
            openTransitFromIntent.intValue += 1
        }
    }
}

@Composable
private fun JyotishVedaRoot(openTransitTrigger: Int) {
    var showSplash by remember { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    AnimatedContent(
        targetState = when {
            showSplash -> "splash"
            currentUser == null -> "auth"
            else -> "app_${currentUser!!.uid}"
        },
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "rootNav"
    ) { target ->
        when {
            target == "splash" -> SplashScreen(onFinished = { showSplash = false })
            target == "auth" -> AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
            else -> {
                val uid = currentUser!!.uid
                key(uid) {
                    AuthenticatedMainApp(
                        currentUserId = uid,
                        openTransitTrigger = openTransitTrigger
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedMainApp(
    currentUserId: String,
    openTransitTrigger: Int = 0
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    val vm: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                MainViewModel(
                    repository = AstroRepository(context.applicationContext),
                    geminiService = GeminiAstroService(),
                    appContext = context.applicationContext
                )
            }
        }
    )

    val panchang by vm.panchang.collectAsStateWithLifecycle()
    val upcomingEvents by vm.upcomingEvents.collectAsStateWithLifecycle()
    val profileState by vm.userProfileState.collectAsStateWithLifecycle()
    val chartsState by vm.chartsState.collectAsStateWithLifecycle()
    val chatsState by vm.chatMessagesState.collectAsStateWithLifecycle()
    val readingsState by vm.readingsState.collectAsStateWithLifecycle()
    val selectedSignIndex by vm.selectedSignIndex.collectAsStateWithLifecycle()
    val selectedTool by vm.selectedTool.collectAsStateWithLifecycle()
    val gurujiLanguage by vm.gurujiLanguage.collectAsStateWithLifecycle()
    val gurujiMode by vm.gurujiMode.collectAsStateWithLifecycle()
    val gurujiMethodology by vm.gurujiMethodology.collectAsStateWithLifecycle()
    val gurujiThinkingStatus by vm.gurujiThinkingStatus.collectAsStateWithLifecycle()
    val predictionState by vm.aiPredictionState.collectAsStateWithLifecycle()
    val horoscopeState by vm.aiHoroscopeState.collectAsStateWithLifecycle()
    val gemstoneState by vm.aiGemstoneState.collectAsStateWithLifecycle()
    val compatibilityState by vm.aiCompatibilityState.collectAsStateWithLifecycle()
    val tarotAiState by vm.aiTarotState.collectAsStateWithLifecycle()
    val aiToolState by vm.aiToolState.collectAsStateWithLifecycle()
    val chatStreamingState by vm.chatStreamingState.collectAsStateWithLifecycle()
    val toastMessage by vm.toastMessage.collectAsStateWithLifecycle()

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        vm.clearToast()
    }

    val profile = (profileState as? DataStreamState.Ready)?.data
    val charts = (chartsState as? DataStreamState.Ready)?.data.orEmpty()
    val chats = (chatsState as? DataStreamState.Ready)?.data.orEmpty()
    val readings = (readingsState as? DataStreamState.Ready)?.data.orEmpty()
    val activeChartId by vm.activeChartId.collectAsStateWithLifecycle()
    val activeKundali = remember(charts, activeChartId) {
        vm.activeKundali(charts)
    }
    val haptic = LocalHapticFeedback.current
    val homeListState = rememberLazyListState()
    val kundaliListState = rememberLazyListState()
    val toolsGridState = rememberLazyGridState()

    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var kundaliInitialSection by remember { mutableIntStateOf(0) }
    var oracleInitialTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeKundali.ascendantSign, activeKundali.moonSignIndex) {
        vm.syncAutoTransitAlertsSilently(activeKundali.ascendantSign, activeKundali.moonSignIndex)
    }

    LaunchedEffect(openTransitTrigger) {
        if (openTransitTrigger > 0) {
            kundaliInitialSection = 1
            currentTab = AppTab.KUNDALI
        }
    }

    BackHandler(enabled = currentTab != AppTab.HOME) {
        currentTab = AppTab.HOME
    }

    StarfieldBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                Column {
                    HorizontalDivider(
                        thickness = 0.5.dp,
                        color = SubtleGoldBorder.copy(alpha = 0.55f)
                    )
                    NavigationBar(
                        containerColor = MidnightNavy.copy(alpha = 0.98f),
                        tonalElevation = 2.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val iconScale by animateFloatAsState(
                                targetValue = if (selected) 1.08f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "navIcon_${tab.name}"
                            )
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (currentTab != tab) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        currentTab = tab
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = com.example.ui.theme.BrightGold,
                                    selectedTextColor = com.example.ui.theme.BrightGold,
                                    indicatorColor = AntiqueGold.copy(alpha = 0.16f),
                                    unselectedIconColor = MistLavender,
                                    unselectedTextColor = MistLavender
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Crossfade(
                targetState = currentTab,
                animationSpec = tween(170),
                label = "tabTransition"
            ) { tab ->
                when (tab) {
                    AppTab.HOME -> HomeScreen(
                        displayName = profile?.displayName ?: Firebase.auth.currentUser?.displayName ?: "Seeker",
                        activeKundali = activeKundali,
                        panchang = panchang,
                        selectedSignIndex = selectedSignIndex,
                        horoscopeState = horoscopeState,
                        upcomingEvents = upcomingEvents,
                        onSelectSign = { vm.selectSign(it) },
                        onRefreshHoroscope = {
                            vm.generateDailyHoroscope(
                                com.example.astro.AstroConstants.RASHIS[selectedSignIndex].english,
                                charts
                            )
                        },
                        onSaveHoroscope = { report ->
                            vm.saveReadingToJournal(
                                kind = "horoscope",
                                title = "${report.sign} Daily Horoscope",
                                summary = "${report.headline}\n${report.overview}\nUpaya: ${report.spiritualRemedy}",
                                metaTag = panchang.dateLabel
                            )
                        },
                        onScheduleEventAlert = { vm.scheduleSingleCosmicAlert(it) },
                        onNavigateToKundali = {
                            kundaliInitialSection = 0
                            currentTab = AppTab.KUNDALI
                        },
                        onNavigateToTransitChart = {
                            kundaliInitialSection = 1
                            currentTab = AppTab.KUNDALI
                        },
                        onNavigateToGuruji = { currentTab = AppTab.GURUJI },
                        onNavigateToTools = { currentTab = AppTab.TOOLS },
                        onNavigateToTarot = {
                            oracleInitialTab = 0
                            currentTab = AppTab.ORACLE
                        },
                        onAskGurujiWithSkill = { prompt, topic ->
                            currentTab = AppTab.GURUJI
                            vm.sendGurujiQuestion(prompt, charts, chats, topic = topic)
                        },
                        listState = homeListState,
                        contentPadding = innerPadding
                    )

                    AppTab.KUNDALI -> KundaliScreen(
                        charts = charts,
                        activeKundali = activeKundali,
                        gurujiLanguage = gurujiLanguage,
                        predictionState = predictionState,
                        onSelectChart = { vm.selectActiveChart(it) },
                        onSaveChart = { vm.saveKundaliChart(it) },
                        onDeleteChart = { vm.deleteKundaliChart(it) },
                        onAskGurujiAboutChart = { currentTab = AppTab.GURUJI },
                        onPredictHouseWithGuruji = { prompt ->
                            vm.setGurujiMode(GurujiMode.PREDICTION)
                            currentTab = AppTab.GURUJI
                            vm.sendGurujiQuestion(prompt, charts, chats, topic = "Transit / House Prediction")
                        },
                        onGeneratePrediction = { vm.generateFullLifePrediction(charts) },
                        onSavePrediction = { report ->
                            val summary = buildString {
                                appendLine(report.headline)
                                appendLine(report.overallSummary)
                                if (report.goldenWindow.isNotBlank()) appendLine("Golden Window: ${report.goldenWindow}")
                                if (report.careerForecast.isNotBlank()) appendLine("Career: ${report.careerForecast}")
                                if (report.wealthForecast.isNotBlank()) appendLine("Wealth: ${report.wealthForecast}")
                                if (report.loveForecast.isNotBlank()) appendLine("Love: ${report.loveForecast}")
                                if (report.keyUpayas.isNotEmpty()) appendLine("Upayas: ${report.keyUpayas.joinToString("; ")}")
                            }
                            vm.saveReadingToJournal(
                                kind = "prediction",
                                title = "${activeKundali.chart.name} · 12-Month Bhavishyavani",
                                summary = summary.trim(),
                                metaTag = "${activeKundali.currentMahadasha}/${activeKundali.currentAntardasha}"
                            )
                        },
                        initialSectionMode = kundaliInitialSection,
                        onToggleAutoTransitAlerts = { lagna, moon, enabled ->
                            vm.syncAutoTransitAlerts(lagna, moon, enabled)
                        },
                        onScheduleTransitIngressAlert = { vm.scheduleTransitIngressAlert(it) },
                        onSendTestTransitAlert = { vm.triggerSampleTransitAlert(it) },
                        listState = kundaliListState,
                        contentPadding = innerPadding
                    )

                    AppTab.GURUJI -> GurujiChatScreen(
                        activeKundali = activeKundali,
                        messages = chats,
                        streamingState = chatStreamingState,
                        language = gurujiLanguage,
                        mode = gurujiMode,
                        methodologyConfig = gurujiMethodology,
                        thinkingStatus = gurujiThinkingStatus,
                        onSelectLanguage = { vm.setGurujiLanguage(it) },
                        onSelectMode = { vm.setGurujiMode(it) },
                        onUpdateMethodology = { vm.updateGurujiMethodology(it) },
                        onSendMessage = { q, topic, bmp -> vm.sendGurujiQuestion(q, charts, chats, topic, bmp) },
                        onOpenFullPrediction = {
                            currentTab = AppTab.KUNDALI
                            vm.generateFullLifePrediction(charts)
                        },
                        onClearChat = { vm.clearGurujiChat(chats) },
                        contentPadding = innerPadding
                    )

                    AppTab.TOOLS -> ToolsScreen(
                        activeKundali = activeKundali,
                        panchang = panchang,
                        selectedTool = selectedTool,
                        aiToolState = aiToolState,
                        onOpenTool = { vm.openTool(it) },
                        onCloseTool = { vm.closeTool() },
                        onRunAiReading = { prompt -> vm.runToolAiReading(prompt, charts) },
                        onSaveReading = { k, t, s, m -> vm.saveReadingToJournal(k, t, s, m) },
                        gridState = toolsGridState,
                        contentPadding = innerPadding
                    )

                    AppTab.ORACLE -> OracleScreen(
                        initialTab = oracleInitialTab,
                        activeKundali = activeKundali,
                        profile = profile,
                        savedReadings = readings,
                        gemstoneState = gemstoneState,
                        compatibilityState = compatibilityState,
                        tarotAiState = tarotAiState,
                        onInterpretTarot = { cards, q -> vm.interpretTarotCards(cards, q) },
                        onRequestGemstone = { vm.generateGemstoneAdvice(charts) },
                        onRequestCompatibility = { match -> vm.generateCompatibilityReading(match) },
                        onSaveReading = { k, t, s, m -> vm.saveReadingToJournal(k, t, s, m) },
                        onDeleteReading = { vm.deleteSavedReading(it) },
                        onUpdatePrefs = { d, r, m, t, h -> vm.updateNotificationPrefs(profile, d, r, m, t, h) },
                        onSendTestAlert = { vm.triggerSampleCosmicAlert() },
                        onSignOut = {
                            performSignOut(credentialManager, scope)
                        },
                        contentPadding = innerPadding
                    )
                }
            }
        }
    }
}
