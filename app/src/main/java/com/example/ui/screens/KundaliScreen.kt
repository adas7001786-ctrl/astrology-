package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.LiveNorthIndianKundaliCard
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astro.AstroConstants
import com.example.astro.ComputedKundali
import com.example.astro.HouseDeepReadingEngine
import com.example.astro.TransitGocharEngine
import com.example.astro.TransitIngressEvent
import com.example.astro.TransitOverview
import com.example.astro.TransitReference
import com.example.astro.VedicEphemeris
import com.example.notifications.CosmicEventNotifier
import com.example.ui.components.HouseDetailBottomSheet
import com.example.ui.components.PlanetDetailBottomSheet
import com.example.ui.components.TransitHouseDetailBottomSheet
import com.example.ui.components.transitChartItems
import com.example.firebase.AiLifePredictionReport
import com.example.firebase.GurujiLanguage
import com.example.firebase.KundaliChart
import com.example.ui.components.AshtakavargaChartCanvas
import com.example.ui.components.NorthIndianKundaliCanvas
import com.example.ui.components.ShadbalaPowerBars
import com.example.ui.components.SouthIndianKundaliCanvas
import com.example.ui.components.VedicCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AuspiciousEmerald
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.DoshaCoral
import com.example.ui.theme.LotusRose
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.TempleSlate
import com.example.ui.theme.VoidIndigo
import com.example.viewmodel.AiLoadState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KundaliScreen(
    charts: List<KundaliChart>,
    activeKundali: ComputedKundali,
    gurujiLanguage: GurujiLanguage,
    predictionState: AiLoadState<AiLifePredictionReport>,
    onSelectChart: (String) -> Unit,
    onSaveChart: (KundaliChart) -> Unit,
    onDeleteChart: (String) -> Unit,
    onAskGurujiAboutChart: () -> Unit,
    onPredictHouseWithGuruji: (String) -> Unit,
    onGeneratePrediction: () -> Unit,
    onSavePrediction: (AiLifePredictionReport) -> Unit,
    initialSectionMode: Int = 0, // 0 = Birth Chart, 1 = Transit (Gochar)
    onToggleAutoTransitAlerts: (Int, Int, Boolean) -> Unit = { _, _, _ -> },
    onScheduleTransitIngressAlert: (TransitIngressEvent) -> Unit = {},
    onSendTestTransitAlert: (TransitOverview) -> Unit = {},
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    var sectionMode by remember(initialSectionMode) { mutableIntStateOf(initialSectionMode) }
    var chartMode by remember { mutableIntStateOf(0) } // 0 = Live North Indian Diamond, 1 = Live South Indian Square
    var selectedDivisor by remember { mutableIntStateOf(1) }
    var selectedHouse by remember { mutableIntStateOf(1) }
    var showHouseSheet by remember { mutableStateOf(false) }
    var activePlanetSheet by remember { mutableStateOf<String?>(null) }
    var planetOpenedFromHouse by remember { mutableStateOf<Int?>(null) }
    var showChartEditor by remember { mutableStateOf(false) }
    var editingChart by remember { mutableStateOf<KundaliChart?>(null) }

    // Transit (Gochar) state
    var transitRef by remember { mutableStateOf(TransitReference.LAGNA) }
    var transitChartStyle by remember { mutableIntStateOf(0) }
    var transitSelectedHouse by remember { mutableIntStateOf(1) }
    var showTransitHouseSheet by remember { mutableStateOf(false) }
    var transitEffectFilter by remember { mutableIntStateOf(0) }
    var autoTransitAlerts by remember { mutableStateOf(CosmicEventNotifier.isAutoTransitAlertsEnabled(context)) }
    var hasNotifPermission by remember { mutableStateOf(CosmicEventNotifier.hasNotificationPermission(context)) }
    val transitOverview = remember(activeKundali.ascendantSign, activeKundali.moonSignIndex) {
        TransitGocharEngine.computeTransitOverview(activeKundali)
    }
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPermission = granted
        if (granted) {
            autoTransitAlerts = true
            onToggleAutoTransitAlerts(activeKundali.ascendantSign, activeKundali.moonSignIndex, true)
            onSendTestTransitAlert(transitOverview)
        }
    }
    LaunchedEffect(sectionMode) {
        hasNotifPermission = CosmicEventNotifier.hasNotificationPermission(context)
        autoTransitAlerts = CosmicEventNotifier.isAutoTransitAlertsEnabled(context)
    }

    val navagrahaPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_navagraha_card_art) else null

    val divisions = listOf(
        1 to "D1 Lagna", 9 to "D9 Navamsa", 10 to "D10 Career",
        7 to "D7 Children", 2 to "D2 Wealth", 3 to "D3 Courage",
        12 to "D12 Roots", 24 to "D24 Study", 30 to "D30 Evils", 60 to "D60 Karma"
    )
    val selectedDivLabel = divisions.firstOrNull { it.first == selectedDivisor }?.second ?: "D1 Lagna"

    // Compute house / sign map for selected divisional chart (preserve retrograde * marks)
    val retroSet = remember(activeKundali) {
        activeKundali.planets
            .filter { it.retrograde && it.name !in listOf("Rahu", "Ketu") }
            .map { it.name }
            .toSet()
    }
    val divPlacements = remember(activeKundali, selectedDivisor) {
        activeKundali.divisionalPlacements(selectedDivisor)
    }
    val divLagnaSign = divPlacements["Lagna"] ?: activeKundali.ascendantSign
    val northDivMap = remember(divPlacements, divLagnaSign, retroSet) {
        val m = mutableMapOf<Int, MutableList<String>>()
        divPlacements.filterKeys { it != "Lagna" }.forEach { (name, sIdx) ->
            val house = ((sIdx - divLagnaSign + 12) % 12) + 1
            val baseCode = AstroConstants.GRAHAS[name]?.code ?: name.take(2)
            val code = if (name in retroSet) "$baseCode*" else baseCode
            m.getOrPut(house) { mutableListOf() }.add(code)
        }
        m
    }
    val southDivMap = remember(divPlacements, retroSet) {
        val m = mutableMapOf<Int, MutableList<String>>()
        divPlacements.filterKeys { it != "Lagna" }.forEach { (name, sIdx) ->
            val baseCode = AstroConstants.GRAHAS[name]?.code ?: name.take(2)
            val code = if (name in retroSet) "$baseCode*" else baseCode
            m.getOrPut(sIdx) { mutableListOf() }.add(code)
        }
        m
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(
                    model = R.drawable.img_navagraha_card_art,
                    contentDescription = "Navagraha Vedic cartoon emblem",
                    placeholder = navagrahaPreview,
                    error = navagrahaPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.5.dp, AntiqueGold, RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Birth Chart Generator", style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                    Text(
                        "${activeKundali.chart.name} · ${activeKundali.chart.birthPlace}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonSilver
                    )
                }
                Button(
                    onClick = {
                        editingChart = null
                        showChartEditor = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("new_chart_button")
                ) {
                    Icon(Icons.Outlined.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Saved Charts Switcher
        if (charts.isNotEmpty()) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(charts, key = { it.id }) { chart ->
                        val active = chart.id == activeKundali.chart.id
                        FilterChip(
                            selected = active,
                            onClick = { onSelectChart(chart.id) },
                            label = { Text(chart.name) },
                            trailingIcon = {
                                if (active) {
                                    Icon(
                                        Icons.Outlined.Edit,
                                        contentDescription = "Edit ${chart.name}",
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable {
                                                editingChart = chart
                                                showChartEditor = true
                                            }
                                    )
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SaffronFlame,
                                selectedLabelColor = VoidIndigo,
                                containerColor = TempleSlate,
                                labelColor = StarlightCream
                            )
                        )
                    }
                }
            }
        }

        // Primary mode toggle: Birth Chart vs Transit (Gochar)
        item {
            Surface(
                color = MidnightNavy,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0 to "Birth Chart", 1 to "Transit (Gochar)").forEach { (idx, label) ->
                        val active = sectionMode == idx
                        Surface(
                            color = if (active) SaffronFlame else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { sectionMode = idx }
                                .testTag("kundali_mode_$idx")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else BrightGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (sectionMode == 1) {
            transitChartItems(
                overview = transitOverview,
                activeKundali = activeKundali,
                reference = transitRef,
                onChangeReference = { transitRef = it },
                chartStyle = transitChartStyle,
                onChangeChartStyle = { transitChartStyle = it },
                selectedHouse = transitSelectedHouse,
                onTapHouse = { h ->
                    transitSelectedHouse = h
                    showTransitHouseSheet = true
                },
                effectFilter = transitEffectFilter,
                onChangeEffectFilter = { transitEffectFilter = it },
                autoTransitAlerts = autoTransitAlerts,
                hasNotifPermission = hasNotifPermission,
                onToggleAutoTransitAlerts = { enabled ->
                    autoTransitAlerts = enabled
                    onToggleAutoTransitAlerts(activeKundali.ascendantSign, activeKundali.moonSignIndex, enabled)
                },
                onRequestPermissionAndEnable = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        hasNotifPermission = true
                        autoTransitAlerts = true
                        onToggleAutoTransitAlerts(activeKundali.ascendantSign, activeKundali.moonSignIndex, true)
                        onSendTestTransitAlert(transitOverview)
                    }
                },
                onSendTestTransitAlert = { onSendTestTransitAlert(transitOverview) },
                onScheduleIngressAlert = onScheduleTransitIngressAlert,
                onAskGuruji = onPredictHouseWithGuruji
            )
        } else {
        // Chart Style + Divisional Chart Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = chartMode == 0,
                        onClick = { chartMode = 0 },
                        label = { Text("North Indian (Live)") },
                        modifier = Modifier.weight(1f).testTag("north_style_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = SaffronFlame,
                            selectedLabelColor = VoidIndigo
                        )
                    )
                    FilterChip(
                        selected = chartMode == 1,
                        onClick = { chartMode = 1 },
                        label = { Text("South Indian") },
                        modifier = Modifier.weight(1f).testTag("south_style_chip"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AntiqueGold,
                            selectedLabelColor = VoidIndigo
                        )
                    )
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(divisions) { (div, label) ->
                        val active = div == selectedDivisor
                        Surface(
                            color = if (active) CelestialTeal else TempleSlate,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (active) CelestialTeal else AntiqueGold.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { selectedDivisor = div }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) VoidIndigo else StarlightCream,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                // Animated Chart Canvas Switcher
                AnimatedContent(
                    targetState = chartMode,
                    transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(220)) },
                    label = "kundaliChartMode"
                ) { mode ->
                    when (mode) {
                        0 -> LiveNorthIndianKundaliCard(
                            chartLabel = selectedDivLabel,
                            lagnaSignIndex = divLagnaSign,
                            housePlanets = northDivMap,
                            selectedHouse = selectedHouse,
                            onSelectHouse = { h ->
                                selectedHouse = h
                                showHouseSheet = true
                            }
                        )
                        else -> SouthIndianKundaliCanvas(
                            lagnaSignIndex = divLagnaSign,
                            planetsBySign = southDivMap,
                            selectedHouse = selectedHouse,
                            onSelectHouse = { h ->
                                selectedHouse = h
                                showHouseSheet = true
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }

        // Interactive House Inspector (Synced with D1, D9, D10 & all divisional charts)
        item {
            val activeHouseReport = remember(activeKundali, selectedHouse, selectedDivisor) {
                HouseDeepReadingEngine.buildHouseReport(activeKundali, selectedHouse, selectedDivisor)
            }
            VedicCard(borderColor = CelestialTeal.copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Interactive House Inspector",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold
                        )
                        Text(
                            "Synced with $selectedDivLabel · Tap any H# for deep reading",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistLavender
                        )
                    }
                    if (activeHouseReport.savBindus != null) {
                        val b = activeHouseReport.savBindus
                        MiniBadge(
                            "SAV $b",
                            when {
                                b >= 30 -> AuspiciousEmerald
                                b >= 28 -> AntiqueGold
                                else -> DoshaCoral
                            }
                        )
                    } else {
                        MiniBadge(selectedDivLabel.substringBefore(" "), CelestialTeal)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items((1..12).toList()) { h ->
                        val active = h == selectedHouse
                        Surface(
                            color = if (active) SaffronFlame else MidnightNavy,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (active) SaffronFlame else AntiqueGold.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    selectedHouse = h
                                    showHouseSheet = true
                                }
                                .testTag("inspect_house_$h")
                        ) {
                            Text(
                                text = "H$h",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) VoidIndigo else StarlightCream,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "House ${activeHouseReport.house} · ${activeHouseReport.signName} (${activeHouseReport.signSanskrit}) · ${activeHouseReport.sanskritName}",
                    style = MaterialTheme.typography.titleSmall,
                    color = AntiqueGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = activeHouseReport.englishTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonSilver
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BlueprintStat(
                        "Lord (tap)",
                        "${activeHouseReport.lordName} → H${activeHouseReport.lordPlacedHouse}",
                        CelestialTeal,
                        Modifier
                            .weight(1f)
                            .clickable {
                                planetOpenedFromHouse = selectedHouse
                                activePlanetSheet = activeHouseReport.lordName
                            }
                    )
                    BlueprintStat(
                        "Occupants",
                        activeHouseReport.occupants.map { it.name }.ifEmpty { listOf("Empty") }.joinToString(", "),
                        BrightGold,
                        Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Graha Drishti (Aspects received): ${
                        activeHouseReport.aspects.map { "${it.planet}(${it.aspectNumber}th)" }.ifEmpty { listOf("None") }.joinToString(", ")
                    }",
                    style = MaterialTheme.typography.labelMedium,
                    color = MistLavender
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showHouseSheet = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CelestialTeal, contentColor = androidx.compose.ui.graphics.Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_house_deep_reading_button")
                    ) {
                        Text("Deep Reading H${activeHouseReport.house}", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onPredictHouseWithGuruji(activeHouseReport.gurujiPrompt) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("predict_house_button"),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.Outlined.Psychology, null, tint = AntiqueGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ask Guruji", color = BrightGold, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        // Core Blueprint Badges
        item {
            VedicCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BlueprintStat("Lagna", activeKundali.lagnaName, AntiqueGold, Modifier.weight(1f))
                    BlueprintStat("Moon Sign", activeKundali.moonSignName, CelestialTeal, Modifier.weight(1f))
                    BlueprintStat("Nakshatra", activeKundali.moonNakshatraName, LotusRose, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BlueprintStat("Sun Sign", activeKundali.sunSignName, SaffronFlame, Modifier.weight(1f))
                    BlueprintStat("Atmakaraka", activeKundali.atmakaraka, BrightGold, Modifier.weight(1f))
                    BlueprintStat(
                        "MD / AD / PD",
                        "${activeKundali.currentMahadasha.take(3)}/${activeKundali.currentAntardasha.take(3)}/${activeKundali.currentPratyantardasha.take(3)}",
                        MoonSilver,
                        Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAskGurujiAboutChart,
                        modifier = Modifier.weight(1f).height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Ask Guruji About Chart", fontWeight = FontWeight.Bold)
                    }
                    if (activeKundali.chart.id.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onDeleteChart(activeKundali.chart.id) },
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, "Delete chart", tint = DoshaCoral)
                        }
                    }
                }
            }
        }

        // 12-Month AI Bhavishyavani (Full Life Prediction)
        item {
            VedicCard(
                containerColor = RoyalPlum.copy(alpha = 0.85f),
                borderColor = AntiqueGold.copy(alpha = 0.6f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Outlined.AutoAwesome, null, tint = BrightGold, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                "AI Bhavishyavani · 12-Month Forecast",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrightGold
                            )
                            Text(
                                "D1 + D9 + D10 + Drishti + MD/AD/PD · ${gurujiLanguage.label}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonSilver
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                when (predictionState) {
                    is AiLoadState.Idle -> {
                        Text(
                            "Generate a complete 12-month Vedic prediction covering career, wealth, love, health, foreign travel, your golden window, 4 quarterly forecasts, and tailored Upayas.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onGeneratePrediction,
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronFlame, contentColor = VoidIndigo),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("generate_prediction_button")
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Generate 12-Month Prediction", fontWeight = FontWeight.Bold)
                        }
                    }

                    is AiLoadState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 12.dp)
                        ) {
                            CircularProgressIndicator(
                                color = AntiqueGold,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "Guruji is analyzing D1, D9, D10, Drishti & transits…",
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightCream
                            )
                        }
                    }

                    is AiLoadState.Error -> {
                        Text(predictionState.message, style = MaterialTheme.typography.bodySmall, color = DoshaCoral)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onGeneratePrediction,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Retry Forecast", color = BrightGold)
                        }
                    }

                    is AiLoadState.Ready -> {
                        val r = predictionState.data
                        Text(r.headline, style = MaterialTheme.typography.titleMedium, color = AntiqueGold, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(r.overallSummary, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            color = AuspiciousEmerald.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, AuspiciousEmerald.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("GOLDEN WINDOW", style = MaterialTheme.typography.labelSmall, color = AuspiciousEmerald, fontWeight = FontWeight.Bold)
                                Text(r.goldenWindow, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        ForecastRow("Active Dasha Insight", r.dashaInsight, BrightGold)
                        ForecastRow("Career & Status (H10/D10)", r.careerForecast, CelestialTeal)
                        ForecastRow("Wealth & Gains (H2/H11)", r.wealthForecast, AuspiciousEmerald)
                        ForecastRow("Love & Marriage (H7/D9)", r.loveForecast, LotusRose)
                        ForecastRow("Health & Vitality (H1/H6)", r.healthForecast, MoonSilver)
                        ForecastRow("Foreign & Travel (H9/H12)", r.foreignAndTravel, SaffronFlame)

                        if (r.quarterlyTimeline.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Quarterly Destiny Timeline", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            Spacer(modifier = Modifier.height(6.dp))
                            r.quarterlyTimeline.forEach { q ->
                                Surface(
                                    color = MidnightNavy.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("${q.period} · ${q.theme}", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
                                            MiniBadge(
                                                q.energy,
                                                when {
                                                    q.energy.contains("Strong", true) -> AuspiciousEmerald
                                                    q.energy.contains("Rising", true) -> CelestialTeal
                                                    else -> SaffronFlame
                                                }
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(q.prediction, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                                    }
                                }
                            }
                        }

                        if (r.keyUpayas.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Personalized Upayas", style = MaterialTheme.typography.titleSmall, color = BrightGold)
                            r.keyUpayas.forEach { u ->
                                Text("• $u", style = MaterialTheme.typography.bodySmall, color = MoonSilver, modifier = Modifier.padding(vertical = 2.dp))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onSavePrediction(r) },
                                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp).testTag("save_prediction_button")
                            ) {
                                Icon(Icons.Outlined.BookmarkAdd, null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Forecast", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onGeneratePrediction,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Refresh", color = BrightGold)
                            }
                        }
                    }

                    is AiLoadState.Streaming -> Unit
                }
            }
        }

        // Planetary Positions Table
        item {
            VedicCard {
                Text("Sidereal Planetary Positions (${activeKundali.chart.ayanamsha})", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                Text("Tap any planet row for deep timing, rulership & conjunction analysis", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                Spacer(modifier = Modifier.height(10.dp))
                activeKundali.planets.forEach { p ->
                    val meta = AstroConstants.GRAHAS[p.name]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                planetOpenedFromHouse = null
                                activePlanetSheet = p.name
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp)
                            .testTag("planet_row_${p.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p.glyph, fontSize = 18.sp, color = meta?.color ?: AntiqueGold, modifier = Modifier.width(26.dp))
                        Column(modifier = Modifier.weight(1.2f)) {
                            Text(
                                "${p.name}${if (p.retrograde) " ℞" else ""}",
                                style = MaterialTheme.typography.titleSmall,
                                color = StarlightCream
                            )
                            Text("H${p.house} · ${p.dignity}", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                        }
                        Column(modifier = Modifier.weight(1.1f)) {
                            Text(p.signName, style = MaterialTheme.typography.bodySmall, color = AntiqueGold)
                            Text(p.formattedDegree(), style = MaterialTheme.typography.labelSmall, color = MoonSilver)
                        }
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1.2f)) {
                            Text(p.nakshatraName, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                            Text("Pada ${p.pada} · ${p.nakshatraLord}", style = MaterialTheme.typography.labelSmall, color = CelestialTeal)
                        }
                    }
                }
            }
        }

        // Vimshottari Mahadasha Timeline
        item {
            VedicCard {
                Text("Vimshottari Mahadasha Timeline", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                Spacer(modifier = Modifier.height(10.dp))
                activeKundali.mahadashas.forEach { d ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            d.lord,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (d.isCurrent) AntiqueGold else StarlightCream,
                            modifier = Modifier.width(72.dp)
                        )
                        LinearProgressIndicator(
                            progress = { (d.years / 20.0).toFloat().coerceIn(0.1f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            color = if (d.isCurrent) SaffronFlame else CelestialTeal.copy(alpha = 0.65f),
                            trackColor = MidnightNavy
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "${d.startYear.toInt()}–${d.endYear.toInt()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (d.isCurrent) BrightGold else MistLavender
                        )
                    }
                }
            }
        }

        // Sarvashtakavarga & Shadbala Analytics
        item {
            VedicCard {
                Text("Sarvashtakavarga (House Bindu Strength)", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                Text(
                    "28+ bindus mark strong auspicious houses · Highlighted bar follows your inspected house (H$selectedHouse).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonSilver
                )
                Spacer(modifier = Modifier.height(8.dp))
                AshtakavargaChartCanvas(
                    bindus = activeKundali.ashtakavargaByHouse,
                    selectedHouse = selectedHouse
                )
            }
        }

        item {
            VedicCard {
                Text("Shadbala Planetary Power", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                Spacer(modifier = Modifier.height(10.dp))
                ShadbalaPowerBars(shadbala = activeKundali.shadbalaPercent)
            }
        }

        // Yogas & Doshas Summary
        item {
            VedicCard {
                Text("Classical Yogas", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                Spacer(modifier = Modifier.height(8.dp))
                activeKundali.yogas.filter { it.isPresent }.ifEmpty { activeKundali.yogas.take(2) }.forEach { y ->
                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiniBadge(if (y.isPresent) "ACTIVE" else "SUBTLE", if (y.isPresent) AuspiciousEmerald else MistLavender)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(y.name, style = MaterialTheme.typography.titleSmall, color = StarlightCream)
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(y.summary, style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text("Dosha Scan & Upayas", style = MaterialTheme.typography.titleMedium, color = DoshaCoral)
                Spacer(modifier = Modifier.height(8.dp))
                activeKundali.doshas.forEach { d ->
                    Column(modifier = Modifier.padding(vertical = 5.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            MiniBadge(d.severity, if (d.isActive) DoshaCoral else AuspiciousEmerald)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(d.name, style = MaterialTheme.typography.titleSmall, color = StarlightCream)
                        }
                        Text(d.summary, style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        if (d.isActive) {
                            Text("Upaya: ${d.remedy}", style = MaterialTheme.typography.labelSmall, color = AntiqueGold)
                        }
                    }
                }
            }
        }
        }
    }

    if (showTransitHouseSheet) {
        val tReport = remember(transitOverview, activeKundali, transitRef, transitSelectedHouse) {
            TransitGocharEngine.buildTransitHouseReport(
                overview = transitOverview,
                kundali = activeKundali,
                ref = transitRef,
                house = transitSelectedHouse
            )
        }
        TransitHouseDetailBottomSheet(
            report = tReport,
            onDismiss = { showTransitHouseSheet = false },
            onNavigateHouse = { nextH -> transitSelectedHouse = nextH },
            onAskGuruji = { prompt ->
                showTransitHouseSheet = false
                onPredictHouseWithGuruji(prompt)
            }
        )
    }

    if (showHouseSheet && activePlanetSheet == null) {
        val houseReport = remember(activeKundali, selectedHouse, selectedDivisor) {
            HouseDeepReadingEngine.buildHouseReport(activeKundali, selectedHouse, selectedDivisor)
        }
        HouseDetailBottomSheet(
            report = houseReport,
            onDismiss = { showHouseSheet = false },
            onNavigateHouse = { nextH -> selectedHouse = nextH },
            onTapPlanet = { pName ->
                planetOpenedFromHouse = selectedHouse
                activePlanetSheet = pName
            },
            onAskGuruji = { prompt ->
                showHouseSheet = false
                onPredictHouseWithGuruji(prompt)
            }
        )
    }

    activePlanetSheet?.let { planetName ->
        val planetReport = remember(activeKundali, planetName, selectedDivisor) {
            HouseDeepReadingEngine.buildPlanetReport(activeKundali, planetName, selectedDivisor)
        }
        val fromHouse = planetOpenedFromHouse
        PlanetDetailBottomSheet(
            report = planetReport,
            backToHouseLabel = fromHouse?.let { "Back to H$it" },
            onBackToHouse = if (fromHouse != null) {
                {
                    selectedHouse = fromHouse
                    activePlanetSheet = null
                    showHouseSheet = true
                }
            } else null,
            onDismiss = {
                activePlanetSheet = null
                planetOpenedFromHouse = null
            },
            onTapHouse = { targetH ->
                selectedHouse = targetH
                activePlanetSheet = null
                showHouseSheet = true
            },
            onTapPlanet = { nextPlanet ->
                activePlanetSheet = nextPlanet
            },
            onAskGuruji = { prompt ->
                activePlanetSheet = null
                showHouseSheet = false
                onPredictHouseWithGuruji(prompt)
            }
        )
    }

    if (showChartEditor) {
        ModalBottomSheet(
            onDismissRequest = { showChartEditor = false },
            containerColor = MidnightNavy
        ) {
            BirthChartEditorContent(
                initial = editingChart ?: activeKundali.chart.copy(id = ""),
                onSave = { updated ->
                    onSaveChart(updated)
                    showChartEditor = false
                },
                onDismiss = { showChartEditor = false }
            )
        }
    }
}

@Composable
private fun BlueprintStat(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MistLavender)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ForecastRow(label: String, body: String, accent: androidx.compose.ui.graphics.Color) {
    if (body.isBlank()) return
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.SemiBold)
        Text(body, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
    }
}

@Composable
private fun BirthChartEditorContent(
    initial: KundaliChart,
    onSave: (KundaliChart) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf(initial.name) }
    var year by remember { mutableStateOf(initial.birthYear.toString()) }
    var month by remember { mutableStateOf(initial.birthMonth.toString()) }
    var day by remember { mutableStateOf(initial.birthDay.toString()) }
    var hour by remember { mutableStateOf(initial.birthHour.toString()) }
    var minute by remember { mutableStateOf(initial.birthMinute.toString()) }
    var place by remember { mutableStateOf(initial.birthPlace) }
    var lat by remember { mutableStateOf(initial.latitude) }
    var lon by remember { mutableStateOf(initial.longitude) }
    var tz by remember { mutableStateOf(initial.timezoneOffsetHours) }
    var ayan by remember { mutableStateOf(initial.ayanamsha) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (initial.id.isBlank()) "Create New Kundali" else "Edit Birth Chart",
            style = MaterialTheme.typography.headlineMedium,
            color = BrightGold
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("chart_name_input")
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = year,
                onValueChange = { year = it.filter(Char::isDigit).take(4) },
                label = { Text("Year") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1.3f)
            )
            OutlinedTextField(
                value = month,
                onValueChange = { month = it.filter(Char::isDigit).take(2) },
                label = { Text("Month") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = day,
                onValueChange = { day = it.filter(Char::isDigit).take(2) },
                label = { Text("Day") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = hour,
                onValueChange = { hour = it.filter(Char::isDigit).take(2) },
                label = { Text("Hour (0–23)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = minute,
                onValueChange = { minute = it.filter(Char::isDigit).take(2) },
                label = { Text("Minute (0–59)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
        }
        Text("Birth City Quick Picker", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AstroConstants.POPULAR_CITIES) { city ->
                FilterChip(
                    selected = place == city.name,
                    onClick = {
                        place = city.name
                        lat = city.latitude
                        lon = city.longitude
                        tz = city.timezoneHours
                    },
                    label = { Text(city.name.substringBefore(",")) },
                    leadingIcon = { Icon(Icons.Outlined.Place, null, modifier = Modifier.size(14.dp)) }
                )
            }
        }
        Text(
            String.format(Locale.US, "Selected: %s (%.2f°, %.2f°, UTC%+.2f)", place, lat, lon, tz),
            style = MaterialTheme.typography.labelSmall,
            color = CelestialTeal
        )
        Text("Ayanamsha", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Lahiri", "Raman", "KP").forEach { a ->
                FilterChip(
                    selected = ayan == a,
                    onClick = { ayan = a },
                    label = { Text(a) }
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(50.dp)) {
                Text("Cancel")
            }
            Button(
                onClick = {
                    val chart = initial.copy(
                        name = name.trim().ifBlank { "My Kundali" },
                        birthYear = (year.toLongOrNull() ?: 1998L).coerceIn(1900L, 2100L),
                        birthMonth = (month.toLongOrNull() ?: 8L).coerceIn(1L, 12L),
                        birthDay = (day.toLongOrNull() ?: 15L).coerceIn(1L, 31L),
                        birthHour = (hour.toLongOrNull() ?: 10L).coerceIn(0L, 23L),
                        birthMinute = (minute.toLongOrNull() ?: 30L).coerceIn(0L, 59L),
                        birthPlace = place,
                        latitude = lat,
                        longitude = lon,
                        timezoneOffsetHours = tz,
                        ayanamsha = ayan
                    )
                    onSave(chart)
                },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                modifier = Modifier.weight(1f).height(50.dp).testTag("save_chart_confirm_button")
            ) {
                Text("Compute & Save", fontWeight = FontWeight.Bold)
            }
        }
    }
}
