package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.astro.AstroConstants
import com.example.astro.AstroTool
import com.example.astro.AshtakootaResult
import com.example.astro.ComputedKundali
import com.example.astro.CosmicEvent
import com.example.astro.GurujiIntelligenceEngine
import com.example.astro.GurujiMethodologyConfig
import com.example.astro.PanchangInfo
import com.example.astro.TarotCardInfo
import com.example.astro.TransitIngressEvent
import com.example.astro.TransitOverview
import com.example.astro.VedicEphemeris
import com.example.firebase.AiCompatibilityReport
import com.example.firebase.AiGemstoneReport
import com.example.firebase.AiHoroscopeReport
import com.example.firebase.AiLifePredictionReport
import com.example.firebase.AstroRepository
import com.example.firebase.ChatMessage
import com.example.firebase.GeminiAstroService
import com.example.firebase.GurujiLanguage
import com.example.firebase.GurujiMode
import com.example.firebase.KundaliChart
import com.example.firebase.SavedReading
import com.example.firebase.UserProfile
import com.example.notifications.CosmicEventNotifier
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "MainViewModel"

sealed interface AiLoadState<out T> {
    data object Idle : AiLoadState<Nothing>
    data object Loading : AiLoadState<Nothing>
    data class Streaming(val partialText: String) : AiLoadState<Nothing>
    data class Ready<T>(val data: T) : AiLoadState<T>
    data class Error(val message: String) : AiLoadState<Nothing>
}

sealed interface DataStreamState<out T> {
    data object Loading : DataStreamState<Nothing>
    data class Ready<T>(val data: T) : DataStreamState<T>
    data class Error(val message: String) : DataStreamState<Nothing>
}

class MainViewModel(
    private val repository: AstroRepository,
    private val geminiService: GeminiAstroService,
    private val appContext: Context
) : ViewModel() {

    private val fallbackDraftChart = KundaliChart(
        id = "",
        name = "Sample Birth Chart",
        birthYear = 1998L,
        birthMonth = 8L,
        birthDay = 15L,
        birthHour = 10L,
        birthMinute = 30L,
        birthPlace = "New Delhi, India",
        latitude = 28.6139,
        longitude = 77.2090,
        timezoneOffsetHours = 5.5,
        ayanamsha = "Lahiri"
    )

    val panchang: StateFlow<PanchangInfo> = MutableStateFlow(VedicEphemeris.computePanchangNow()).asStateFlow()
    val upcomingEvents: StateFlow<List<CosmicEvent>> = MutableStateFlow(VedicEphemeris.computeUpcomingCosmicEvents()).asStateFlow()

    val userProfileState: StateFlow<DataStreamState<UserProfile?>> = repository.observeUserProfile()
        .map<UserProfile?, DataStreamState<UserProfile?>> { DataStreamState.Ready(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataStreamState.Error((fsError ?: error).message ?: "Could not load profile."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataStreamState.Loading)

    val chartsState: StateFlow<DataStreamState<List<KundaliChart>>> = repository.observeCharts()
        .map<List<KundaliChart>, DataStreamState<List<KundaliChart>>> { DataStreamState.Ready(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataStreamState.Error((fsError ?: error).message ?: "Could not load saved charts."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataStreamState.Loading)

    val chatMessagesState: StateFlow<DataStreamState<List<ChatMessage>>> = repository.observeChatMessages()
        .map<List<ChatMessage>, DataStreamState<List<ChatMessage>>> { DataStreamState.Ready(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataStreamState.Error((fsError ?: error).message ?: "Could not load Guruji chat history."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataStreamState.Loading)

    val readingsState: StateFlow<DataStreamState<List<SavedReading>>> = repository.observeSavedReadings()
        .map<List<SavedReading>, DataStreamState<List<SavedReading>>> { DataStreamState.Ready(it) }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            emit(DataStreamState.Error((fsError ?: error).message ?: "Could not load saved readings."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataStreamState.Loading)

    private val _selectedSignIndex = MutableStateFlow(0)
    val selectedSignIndex: StateFlow<Int> = _selectedSignIndex.asStateFlow()

    private val _activeChartId = MutableStateFlow<String?>(null)
    val activeChartId: StateFlow<String?> = _activeChartId.asStateFlow()

    private val _selectedTool = MutableStateFlow<AstroTool?>(null)
    val selectedTool: StateFlow<AstroTool?> = _selectedTool.asStateFlow()

    private val _gurujiLanguage = MutableStateFlow(GurujiLanguage.HINGLISH)
    val gurujiLanguage: StateFlow<GurujiLanguage> = _gurujiLanguage.asStateFlow()

    private val _gurujiMode = MutableStateFlow(GurujiMode.PREDICTION)
    val gurujiMode: StateFlow<GurujiMode> = _gurujiMode.asStateFlow()

    private val _gurujiMethodology = MutableStateFlow(GurujiMethodologyConfig())
    val gurujiMethodology: StateFlow<GurujiMethodologyConfig> = _gurujiMethodology.asStateFlow()

    private val _gurujiThinkingStatus = MutableStateFlow<String?>(null)
    val gurujiThinkingStatus: StateFlow<String?> = _gurujiThinkingStatus.asStateFlow()

    private val _aiPredictionState = MutableStateFlow<AiLoadState<AiLifePredictionReport>>(AiLoadState.Idle)
    val aiPredictionState: StateFlow<AiLoadState<AiLifePredictionReport>> = _aiPredictionState.asStateFlow()

    private val _aiHoroscopeState = MutableStateFlow<AiLoadState<AiHoroscopeReport>>(AiLoadState.Idle)
    val aiHoroscopeState: StateFlow<AiLoadState<AiHoroscopeReport>> = _aiHoroscopeState.asStateFlow()

    private val _aiGemstoneState = MutableStateFlow<AiLoadState<AiGemstoneReport>>(AiLoadState.Idle)
    val aiGemstoneState: StateFlow<AiLoadState<AiGemstoneReport>> = _aiGemstoneState.asStateFlow()

    private val _aiCompatibilityState = MutableStateFlow<AiLoadState<AiCompatibilityReport>>(AiLoadState.Idle)
    val aiCompatibilityState: StateFlow<AiLoadState<AiCompatibilityReport>> = _aiCompatibilityState.asStateFlow()

    private val _aiTarotState = MutableStateFlow<AiLoadState<String>>(AiLoadState.Idle)
    val aiTarotState: StateFlow<AiLoadState<String>> = _aiTarotState.asStateFlow()

    private val _aiToolState = MutableStateFlow<AiLoadState<String>>(AiLoadState.Idle)
    val aiToolState: StateFlow<AiLoadState<String>> = _aiToolState.asStateFlow()

    private val _chatStreamingState = MutableStateFlow<AiLoadState<String>>(AiLoadState.Idle)
    val chatStreamingState: StateFlow<AiLoadState<String>> = _chatStreamingState.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun selectSign(index: Int) {
        val safe = index.coerceIn(0, 11)
        _selectedSignIndex.value = safe
        viewModelScope.launch {
            repository.updateProfilePreferences(zodiacSign = AstroConstants.RASHIS[safe].english)
        }
        generateDailyHoroscope(AstroConstants.RASHIS[safe].english)
    }

    fun selectActiveChart(chartId: String) {
        _activeChartId.value = chartId
        viewModelScope.launch {
            repository.updateProfilePreferences(activeChartId = chartId)
        }
    }

    fun activeKundali(charts: List<KundaliChart>): ComputedKundali {
        val picked = charts.firstOrNull { it.id == _activeChartId.value } ?: charts.firstOrNull() ?: fallbackDraftChart
        return VedicEphemeris.computeKundali(picked)
    }

    fun saveKundaliChart(chart: KundaliChart, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.saveChart(chart)
            result.onSuccess { newId ->
                _activeChartId.value = newId
                val computed = VedicEphemeris.computeKundali(chart.copy(id = newId))
                repository.updateProfilePreferences(
                    activeChartId = newId,
                    moonSign = computed.moonSignName,
                    zodiacSign = computed.sunSignName
                )
                _selectedSignIndex.value = computed.moonSignIndex
                _toastMessage.value = "Saved Kundali for ${chart.name}."
                onSaved()
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Failed to save birth chart."
            }
        }
    }

    fun deleteKundaliChart(chartId: String) {
        viewModelScope.launch {
            repository.deleteChart(chartId).onSuccess {
                if (_activeChartId.value == chartId) _activeChartId.value = null
                _toastMessage.value = "Birth chart removed."
            }.onFailure { err ->
                _toastMessage.value = err.localizedMessage ?: "Could not delete chart."
            }
        }
    }

    fun openTool(tool: AstroTool) {
        _selectedTool.value = tool
        _aiToolState.value = AiLoadState.Idle
    }

    fun closeTool() {
        _selectedTool.value = null
        _aiToolState.value = AiLoadState.Idle
    }

    fun setGurujiLanguage(language: GurujiLanguage) {
        _gurujiLanguage.value = language
    }

    fun setGurujiMode(mode: GurujiMode) {
        _gurujiMode.value = mode
    }

    fun updateGurujiMethodology(config: GurujiMethodologyConfig) {
        _gurujiMethodology.value = config
    }

    fun sendGurujiQuestion(
        question: String,
        charts: List<KundaliChart>,
        existingHistory: List<ChatMessage>,
        topic: String? = null,
        attachedImage: Bitmap? = null
    ) {
        val trimmed = question.trim().ifBlank {
            if (attachedImage != null) "Please inspect this attached Kundali / palm image and give me a detailed Vedic reading and prediction." else ""
        }
        if (trimmed.isEmpty() || _chatStreamingState.value is AiLoadState.Loading || _chatStreamingState.value is AiLoadState.Streaming) return

        val kundali = activeKundali(charts)
        val chartId = kundali.chart.id.ifBlank { "default" }
        val brief = GurujiIntelligenceEngine.analyzeAndBuildBrief(
            kundali = kundali,
            panchang = panchang.value,
            userQuestion = trimmed,
            history = existingHistory,
            config = _gurujiMethodology.value,
            mode = _gurujiMode.value
        )
        val primaryTopicKey = brief.primaryDomain.title.substringBefore(",").substringBefore("&").trim()
        val historyPairs = if (brief.topicRoute.isFollowUpInherited) {
            existingHistory.takeLast(6).map { it.role to it.text }
        } else {
            val matched = existingHistory.filter { msg ->
                msg.topic?.contains(primaryTopicKey.take(5), ignoreCase = true) == true
            }.takeLast(6)
            matched.map { it.role to it.text }
        }
        val effectiveTopic = topic ?: primaryTopicKey
        val userDisplayMessage = if (attachedImage != null) "[Photo attached] $trimmed" else trimmed

        viewModelScope.launch {
            _gurujiThinkingStatus.value = brief.liveThinkingStatus
            _chatStreamingState.value = AiLoadState.Loading
            repository.addChatMessage(chartId = chartId, role = "user", text = userDisplayMessage, topic = effectiveTopic)
            try {
                val reply = geminiService.streamGurujiChat(
                    chartContext = brief.synthesisContext,
                    historyPairs = historyPairs,
                    userQuestion = trimmed,
                    language = _gurujiLanguage.value,
                    mode = _gurujiMode.value,
                    attachedImage = attachedImage,
                    onPartial = { partial ->
                        _chatStreamingState.value = AiLoadState.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    repository.addChatMessage(chartId = chartId, role = "assistant", text = reply, topic = effectiveTopic)
                    _chatStreamingState.value = AiLoadState.Idle
                } else {
                    _chatStreamingState.value = AiLoadState.Error("Guruji returned an empty response. Please ask again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Guruji chat timed out", e)
                _chatStreamingState.value = AiLoadState.Error("Guruji took a little too long to respond. Please tap send again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Guruji chat failed", e)
                _chatStreamingState.value = AiLoadState.Error(e.localizedMessage ?: "Could not reach Guruji right now.")
            } finally {
                _gurujiThinkingStatus.value = null
            }
        }
    }

    fun generateFullLifePrediction(charts: List<KundaliChart>) {
        if (_aiPredictionState.value is AiLoadState.Loading) return
        viewModelScope.launch {
            _aiPredictionState.value = AiLoadState.Loading
            try {
                val report = geminiService.generateFullLifePrediction(
                    deepChartContext = activeKundali(charts).toDeepPredictionContext(),
                    transitContext = panchang.value.toPromptContext(),
                    language = _gurujiLanguage.value
                )
                _aiPredictionState.value = AiLoadState.Ready(report)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Full prediction timed out", e)
                _aiPredictionState.value = AiLoadState.Error("12-month forecast timed out. Please tap generate to retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Full prediction failed", e)
                _aiPredictionState.value = AiLoadState.Error(e.localizedMessage ?: "Could not generate 12-month prediction.")
            }
        }
    }

    fun clearGurujiChat(messages: List<ChatMessage>) {
        if (messages.isEmpty()) return
        viewModelScope.launch {
            repository.clearChatHistory(messages).onSuccess {
                _toastMessage.value = "Consultation history cleared."
            }
        }
    }

    fun generateDailyHoroscope(signName: String, charts: List<KundaliChart> = emptyList()) {
        viewModelScope.launch {
            _aiHoroscopeState.value = AiLoadState.Loading
            try {
                val chartCtx = if (charts.isNotEmpty()) activeKundali(charts).toPromptContext() else null
                val report = geminiService.generateDailyHoroscope(
                    sign = signName,
                    transitContext = panchang.value.toPromptContext(),
                    chartContext = chartCtx,
                    language = _gurujiLanguage.value
                )
                _aiHoroscopeState.value = AiLoadState.Ready(report)
            } catch (e: TimeoutCancellationException) {
                _aiHoroscopeState.value = AiLoadState.Error("Horoscope reading timed out. Tap refresh to retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Daily horoscope failed", e)
                _aiHoroscopeState.value = AiLoadState.Error(e.localizedMessage ?: "Could not generate today's horoscope.")
            }
        }
    }

    fun generateGemstoneAdvice(charts: List<KundaliChart>) {
        viewModelScope.launch {
            _aiGemstoneState.value = AiLoadState.Loading
            try {
                val ctx = activeKundali(charts).toPromptContext()
                val report = geminiService.generateGemstonePrescription(ctx)
                _aiGemstoneState.value = AiLoadState.Ready(report)
            } catch (e: TimeoutCancellationException) {
                _aiGemstoneState.value = AiLoadState.Error("Gemstone analysis timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemstone advice failed", e)
                _aiGemstoneState.value = AiLoadState.Error(e.localizedMessage ?: "Could not generate gemstone guidance.")
            }
        }
    }

    fun generateCompatibilityReading(match: AshtakootaResult) {
        viewModelScope.launch {
            _aiCompatibilityState.value = AiLoadState.Loading
            try {
                val breakdown = match.kootas.joinToString { "${it.name}: ${it.earned}/${it.max}" }
                val report = geminiService.generateCompatibilityReport(
                    signA = match.signA,
                    signB = match.signB,
                    gunaScore = match.totalScore,
                    breakdownSummary = breakdown
                )
                _aiCompatibilityState.value = AiLoadState.Ready(report)
            } catch (e: TimeoutCancellationException) {
                _aiCompatibilityState.value = AiLoadState.Error("Compatibility reading timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Compatibility failed", e)
                _aiCompatibilityState.value = AiLoadState.Error(e.localizedMessage ?: "Could not generate compatibility reading.")
            }
        }
    }

    fun interpretTarotCards(cards: List<Pair<TarotCardInfo, Boolean>>, question: String) {
        viewModelScope.launch {
            _aiTarotState.value = AiLoadState.Loading
            val cardListText = cards.joinToString("\n") { (card, rev) ->
                "- ${card.roman}. ${card.name} (${if (rev) "Reversed" else "Upright"}, Vedic link: ${card.planetOrSign}): ${if (rev) card.reversedMeaning else card.uprightMeaning}"
            }
            val prompt = buildString {
                appendLine("Give a warm, poetic, grounded tarot reading blended with subtle Vedic planetary wisdom.")
                appendLine("Drawn Cards:")
                appendLine(cardListText)
                if (question.isNotBlank()) appendLine("Seeker's intention: $question")
                appendLine("Offer clarity, calm encouragement, and one gentle practical action step today.")
            }
            try {
                val reply = geminiService.streamTextReading(prompt) { partial ->
                    _aiTarotState.value = AiLoadState.Streaming(partial)
                }
                if (reply.isNotBlank()) {
                    _aiTarotState.value = AiLoadState.Ready(reply)
                } else {
                    _aiTarotState.value = AiLoadState.Error("Tarot interpretation returned empty.")
                }
            } catch (e: TimeoutCancellationException) {
                _aiTarotState.value = AiLoadState.Error("Tarot reading timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tarot AI failed", e)
                _aiTarotState.value = AiLoadState.Error(e.localizedMessage ?: "Could not interpret tarot cards.")
            }
        }
    }

    fun runToolAiReading(prompt: String, charts: List<KundaliChart>) {
        viewModelScope.launch {
            _aiToolState.value = AiLoadState.Loading
            val fullPrompt = buildString {
                appendLine(activeKundali(charts).toPromptContext())
                appendLine()
                appendLine(panchang.value.toPromptContext())
                appendLine()
                appendLine(prompt)
            }
            try {
                val reply = geminiService.streamTextReading(fullPrompt) { partial ->
                    _aiToolState.value = AiLoadState.Streaming(partial)
                }
                if (reply.isNotBlank()) {
                    _aiToolState.value = AiLoadState.Ready(reply)
                } else {
                    _aiToolState.value = AiLoadState.Error("Reading returned empty.")
                }
            } catch (e: TimeoutCancellationException) {
                _aiToolState.value = AiLoadState.Error("Tool reading timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tool AI failed", e)
                _aiToolState.value = AiLoadState.Error(e.localizedMessage ?: "Could not generate tool reading.")
            }
        }
    }

    fun saveReadingToJournal(kind: String, title: String, summary: String, metaTag: String? = null) {
        viewModelScope.launch {
            repository.saveReading(kind, title, summary, metaTag)
                .onSuccess { _toastMessage.value = "Saved to your Cosmic Journal." }
                .onFailure { err -> _toastMessage.value = err.localizedMessage ?: "Could not save reading." }
        }
    }

    fun deleteSavedReading(readingId: String) {
        viewModelScope.launch {
            repository.deleteReading(readingId)
                .onSuccess { _toastMessage.value = "Removed from journal." }
        }
    }

    fun updateNotificationPrefs(
        profile: UserProfile?,
        daily: Boolean? = null,
        retrogrades: Boolean? = null,
        moonPhases: Boolean? = null,
        transits: Boolean? = null,
        hour: Int? = null
    ) {
        val nextDaily = daily ?: profile?.dailyHoroscopeEnabled ?: true
        val nextHour = hour ?: profile?.preferredHour?.toInt() ?: 7
        val sign = profile?.zodiacSign ?: AstroConstants.RASHIS[_selectedSignIndex.value].english
        CosmicEventNotifier.scheduleDailyTransitReminder(appContext, sign, nextHour, nextDaily)

        if (retrogrades == true || moonPhases == true || transits == true) {
            upcomingEvents.value.forEach { ev ->
                val matches = (ev.category == "Retrograde" && (retrogrades ?: profile?.retrogradeAlertsEnabled ?: true)) ||
                    (ev.category == "Moon Phase" && (moonPhases ?: profile?.moonPhaseAlertsEnabled ?: true)) ||
                    (ev.category == "Transit" && (transits ?: profile?.transitAlertsEnabled ?: true))
                if (matches) {
                    CosmicEventNotifier.scheduleEventAlert(appContext, ev.id, ev.timestampMs, ev.title, ev.description)
                }
            }
        }

        viewModelScope.launch {
            repository.updateProfilePreferences(
                dailyHoroscopeEnabled = daily,
                retrogradeAlertsEnabled = retrogrades,
                moonPhaseAlertsEnabled = moonPhases,
                transitAlertsEnabled = transits,
                preferredHour = hour
            )
        }
    }

    fun scheduleSingleCosmicAlert(event: CosmicEvent) {
        CosmicEventNotifier.scheduleEventAlert(
            appContext,
            event.id,
            event.timestampMs,
            event.title,
            "${event.affectedSigns} · ${event.description}"
        )
        _toastMessage.value = "Alert scheduled for ${event.title} (${event.dateLabel})."
    }

    fun triggerSampleCosmicAlert() {
        val first = upcomingEvents.value.firstOrNull()
        val title = first?.title ?: "Live Planetary Transit Active"
        val body = first?.let { "${it.dateLabel} · ${it.affectedSigns}. ${it.description}" }
            ?: "Check today's Moon Phase, Tithi, and Guruji AI insight inside JyotishVeda."
        val sent = CosmicEventNotifier.sendCosmicAlert(appContext, title, body, openTransitChart = true)
        _toastMessage.value = if (sent) "Cosmic event alert dispatched!" else "Please enable notifications to receive alerts."
    }

    fun syncAutoTransitAlerts(lagnaSignIndex: Int, moonSignIndex: Int, enabled: Boolean) {
        val count = CosmicEventNotifier.syncAllUpcomingTransitAlerts(
            appContext,
            lagnaSignIndex,
            moonSignIndex,
            enabled
        )
        _toastMessage.value = if (enabled) {
            "Auto-alerts ON: $count upcoming planetary transits scheduled."
        } else {
            "Planetary transit auto-alerts paused."
        }
    }

    fun syncAutoTransitAlertsSilently(lagnaSignIndex: Int, moonSignIndex: Int) {
        if (CosmicEventNotifier.isAutoTransitAlertsEnabled(appContext) &&
            CosmicEventNotifier.hasNotificationPermission(appContext)
        ) {
            CosmicEventNotifier.syncAllUpcomingTransitAlerts(
                appContext,
                lagnaSignIndex,
                moonSignIndex,
                enabled = true
            )
        }
    }

    fun scheduleTransitIngressAlert(event: TransitIngressEvent) {
        if (!CosmicEventNotifier.hasNotificationPermission(appContext)) {
            _toastMessage.value = "Please allow notification permission to receive transit alerts."
            return
        }
        CosmicEventNotifier.scheduleTransitIngressAlert(appContext, event)
        _toastMessage.value = "Alert scheduled: ${event.headline} (${event.dateLabel})."
    }

    fun triggerSampleTransitAlert(overview: TransitOverview) {
        val next = overview.upcomingIngresses.firstOrNull()
        val title = next?.headline ?: "Gochar Update · ${overview.lagnaSignName} Lagna"
        val body = next?.notificationBody
            ?: "Live planets updated for your ${overview.lagnaSignName} Lagna & ${overview.moonSignName} Moon. Tap to view your Transit Chart."
        val sent = CosmicEventNotifier.sendCosmicAlert(
            context = appContext,
            title = title,
            body = body,
            openTransitChart = true
        )
        _toastMessage.value = if (sent) {
            "Transit alert sent! Tap the notification to open Gochar Chart."
        } else {
            "Please allow notification permission first."
        }
    }
}
