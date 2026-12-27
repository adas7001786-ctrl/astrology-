package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astro.AstroConstants
import com.example.astro.AshtakootaResult
import com.example.astro.ComputedKundali
import com.example.astro.TarotCardInfo
import com.example.astro.VedicEphemeris
import com.example.firebase.AiCompatibilityReport
import com.example.firebase.AiGemstoneReport
import com.example.firebase.SavedReading
import com.example.firebase.UserProfile
import com.example.notifications.CosmicEventNotifier
import com.example.ui.components.NativeSegmentedPillBar
import com.example.ui.components.TarotCardBackImage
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
import kotlin.random.Random

@Composable
fun OracleScreen(
    initialTab: Int,
    activeKundali: ComputedKundali,
    profile: UserProfile?,
    savedReadings: List<SavedReading>,
    gemstoneState: AiLoadState<AiGemstoneReport>,
    compatibilityState: AiLoadState<AiCompatibilityReport>,
    tarotAiState: AiLoadState<String>,
    onInterpretTarot: (List<Pair<TarotCardInfo, Boolean>>, String) -> Unit,
    onRequestGemstone: () -> Unit,
    onRequestCompatibility: (AshtakootaResult) -> Unit,
    onSaveReading: (String, String, String, String) -> Unit,
    onDeleteReading: (String) -> Unit,
    onUpdatePrefs: (Boolean?, Boolean?, Boolean?, Boolean?, Int?) -> Unit,
    onSendTestAlert: () -> Unit,
    onSignOut: () -> Unit,
    contentPadding: PaddingValues
) {
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf("Tarot", "Gems", "Match", "Alerts")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding() + 10.dp)
    ) {
        NativeSegmentedPillBar(
            options = tabs,
            selectedIndex = activeTab,
            onSelect = { activeTab = it },
            tagForOption = { _, label -> "oracle_tab_${label.lowercase()}" },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(tween(200), initialScale = 0.99f)) togetherWith
                    fadeOut(tween(120))
            },
            label = "oracleTab"
        ) { tab ->
            when (tab) {
                0 -> TarotTab(
                    tarotAiState = tarotAiState,
                    onInterpret = onInterpretTarot,
                    onSave = onSaveReading,
                    bottomPad = contentPadding.calculateBottomPadding()
                )
                1 -> GemstonesTab(
                    activeKundali = activeKundali,
                    gemstoneState = gemstoneState,
                    onRequest = onRequestGemstone,
                    onSave = onSaveReading,
                    bottomPad = contentPadding.calculateBottomPadding()
                )
                2 -> CompatibilityTab(
                    defaultSignA = activeKundali.moonSignIndex,
                    compatibilityState = compatibilityState,
                    onRequestAi = onRequestCompatibility,
                    onSave = onSaveReading,
                    bottomPad = contentPadding.calculateBottomPadding()
                )
                else -> AlertsAndJournalTab(
                    profile = profile,
                    savedReadings = savedReadings,
                    onUpdatePrefs = onUpdatePrefs,
                    onSendTestAlert = onSendTestAlert,
                    onDeleteReading = onDeleteReading,
                    onSignOut = onSignOut,
                    bottomPad = contentPadding.calculateBottomPadding()
                )
            }
        }
    }
}

@Composable
private fun TarotTab(
    tarotAiState: AiLoadState<String>,
    onInterpret: (List<Pair<TarotCardInfo, Boolean>>, String) -> Unit,
    onSave: (String, String, String, String) -> Unit,
    bottomPad: androidx.compose.ui.unit.Dp
) {
    var revealed by remember { mutableStateOf(false) }
    var threeCardMode by remember { mutableStateOf(false) }
    var drawnCards by remember {
        mutableStateOf(listOf(AstroConstants.MAJOR_ARCANA[19] to false))
    }
    var intention by remember { mutableStateOf("") }

    val flipRotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = tween(650),
        label = "tarotFlip"
    )

    fun drawNewCards(three: Boolean) {
        val shuffled = AstroConstants.MAJOR_ARCANA.shuffled(Random(System.currentTimeMillis()))
        val count = if (three) 3 else 1
        drawnCards = shuffled.take(count).map { it to (Random.nextInt(4) == 0) }
        revealed = true
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPad + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Daily Vedic Tarot", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
                Text("Tap the card to unveil today's archetypal guidance", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(
                    selected = !threeCardMode,
                    onClick = { threeCardMode = false; revealed = false },
                    label = { Text("Single Card") }
                )
                FilterChip(
                    selected = threeCardMode,
                    onClick = { threeCardMode = true; revealed = false },
                    label = { Text("3-Card Spread") }
                )
            }
        }
        item {
            OutlinedTextField(
                value = intention,
                onValueChange = { intention = it },
                placeholder = { Text("Optional: hold a quiet question or focus…") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            if (!threeCardMode || !revealed) {
                val (card, isRev) = drawnCards.first()
                Box(
                    modifier = Modifier
                        .width(210.dp)
                        .aspectRatio(3f / 4f)
                        .graphicsLayer {
                            rotationY = flipRotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            if (!revealed) drawNewCards(threeCardMode) else revealed = false
                        }
                        .testTag("tarot_flip_card")
                ) {
                    if (flipRotation <= 90f) {
                        TarotCardBackImage(modifier = Modifier.fillMaxSize())
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                                .background(Brush.verticalGradient(listOf(RoyalPlum, MidnightNavy)))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(card.roman, style = MaterialTheme.typography.displaySmall, color = AntiqueGold)
                                Text(
                                    card.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = BrightGold,
                                    textAlign = TextAlign.Center
                                )
                                MiniBadge(if (isRev) "Reversed" else "Upright", if (isRev) DoshaCoral else CelestialTeal)
                                Text(card.planetOrSign, style = MaterialTheme.typography.labelSmall, color = LotusRose)
                                Text(
                                    if (isRev) card.reversedMeaning else card.uprightMeaning,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonSilver,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val slotNames = listOf("Past Echo", "Present Mirror", "Coming Horizon")
                    drawnCards.forEachIndexed { idx, (card, isRev) ->
                        VedicCard(borderColor = AntiqueGold.copy(alpha = 0.45f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(slotNames.getOrElse(idx) { "Card" }.uppercase(), style = MaterialTheme.typography.labelSmall, color = SaffronFlame)
                                MiniBadge(if (isRev) "Reversed" else "Upright", if (isRev) DoshaCoral else CelestialTeal)
                            }
                            Text("${card.roman}. ${card.name} · ${card.vedicTheme}", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                            Text(if (isRev) card.reversedMeaning else card.uprightMeaning, style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        }
                    }
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { drawNewCards(threeCardMode) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.Shuffle, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Shuffle & Draw")
                }
                Button(
                    onClick = {
                        if (!revealed) drawNewCards(threeCardMode)
                        onInterpret(drawnCards, intention)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("tarot_ai_interpret_button")
                ) {
                    Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Reading", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            when (tarotAiState) {
                is AiLoadState.Loading -> CircularProgressIndicator(color = AntiqueGold)
                is AiLoadState.Streaming -> VedicCard {
                    Text(tarotAiState.partialText, style = MaterialTheme.typography.bodyMedium, color = StarlightCream)
                }
                is AiLoadState.Ready -> VedicCard(borderColor = LotusRose.copy(alpha = 0.55f)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Tarot & Jyotish Synthesis", style = MaterialTheme.typography.titleSmall, color = LotusRose)
                        IconButton(onClick = {
                            onSave("tarot", drawnCards.joinToString(" · ") { it.first.name }, tarotAiState.data, "Tarot Draw")
                        }) {
                            Icon(Icons.Outlined.BookmarkBorder, "Save tarot reading", tint = AntiqueGold)
                        }
                    }
                    Text(tarotAiState.data, style = MaterialTheme.typography.bodyMedium, color = StarlightCream)
                }
                is AiLoadState.Error -> Text(tarotAiState.message, color = DoshaCoral)
                else -> Unit
            }
        }
    }
}

@Composable
private fun GemstonesTab(
    activeKundali: ComputedKundali,
    gemstoneState: AiLoadState<AiGemstoneReport>,
    onRequest: () -> Unit,
    onSave: (String, String, String, String) -> Unit,
    bottomPad: androidx.compose.ui.unit.Dp
) {
    val lagnaLord = AstroConstants.RASHIS[activeKundali.ascendantSign].lord
    val meta = AstroConstants.GRAHAS.getValue(lagnaLord)
    val ninthLord = AstroConstants.RASHIS[(activeKundali.ascendantSign + 8) % 12].lord
    val ninthMeta = AstroConstants.GRAHAS.getValue(ninthLord)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPad + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Personalized Ratna Guide", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
            Text(
                "Computed from your ${activeKundali.lagnaName} Lagna lord ($lagnaLord) & 9th house lord ($ninthLord).",
                style = MaterialTheme.typography.bodySmall,
                color = MoonSilver
            )
        }
        item {
            VedicCard(borderColor = meta.color.copy(alpha = 0.55f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Diamond, null, tint = meta.color, modifier = Modifier.size(30.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("PRIMARY LIFE STONE (LAGNA)", style = MaterialTheme.typography.labelSmall, color = meta.color)
                        Text("${meta.gemstone} (${meta.sanskritGem})", style = MaterialTheme.typography.titleLarge, color = StarlightCream)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Ruled by $lagnaLord (${meta.sanskrit}) · Alternative: ${meta.uparatna}", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                Text("Metal: ${meta.metal} · Wear on ${meta.finger} · ${meta.day}", style = MaterialTheme.typography.bodySmall, color = AntiqueGold)
                Text("Mantra: ${meta.mantra}", style = MaterialTheme.typography.labelSmall, color = CelestialTeal)
            }
        }
        item {
            VedicCard(borderColor = ninthMeta.color.copy(alpha = 0.4f)) {
                Text("FORTUNE STONE (9TH HOUSE BHAGYA)", style = MaterialTheme.typography.labelSmall, color = ninthMeta.color)
                Text("${ninthMeta.gemstone} (${ninthMeta.sanskritGem})", style = MaterialTheme.typography.titleMedium, color = StarlightCream)
                Text("Alternative: ${ninthMeta.uparatna} · ${ninthMeta.day}", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
            }
        }
        item {
            Button(
                onClick = onRequest,
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("request_gemstone_ai_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Deep AI Ratna Prescription", fontWeight = FontWeight.Bold)
            }
        }
        item {
            when (gemstoneState) {
                is AiLoadState.Loading -> CircularProgressIndicator(color = AntiqueGold)
                is AiLoadState.Ready -> {
                    val g = gemstoneState.data
                    VedicCard(borderColor = CelestialTeal.copy(alpha = 0.55f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${g.primaryGem} (${g.sanskritName})", style = MaterialTheme.typography.titleLarge, color = BrightGold)
                            IconButton(onClick = { onSave("gemstone", "${g.primaryGem} Prescription", g.reasoning, g.rulingPlanet) }) {
                                Icon(Icons.Outlined.BookmarkBorder, "Save gemstone advice", tint = AntiqueGold)
                            }
                        }
                        Text(g.reasoning, style = MaterialTheme.typography.bodyMedium, color = StarlightCream)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Weight: ${g.weightCarats} · ${g.metal} · ${g.wearingDay}", style = MaterialTheme.typography.bodySmall, color = AntiqueGold)
                        Text("Mantra: ${g.mantra}", style = MaterialTheme.typography.labelSmall, color = CelestialTeal)
                        Text("Uparatna: ${g.secondaryGem}", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        Text("Caution: ${g.cautionNote}", style = MaterialTheme.typography.labelSmall, color = SaffronFlame)
                    }
                }
                is AiLoadState.Error -> Text(gemstoneState.message, color = DoshaCoral)
                else -> Unit
            }
        }
    }
}

@Composable
private fun CompatibilityTab(
    defaultSignA: Int,
    compatibilityState: AiLoadState<AiCompatibilityReport>,
    onRequestAi: (AshtakootaResult) -> Unit,
    onSave: (String, String, String, String) -> Unit,
    bottomPad: androidx.compose.ui.unit.Dp
) {
    var signA by remember { mutableIntStateOf(defaultSignA) }
    var signB by remember { mutableIntStateOf((defaultSignA + 4) % 12) }
    val match = remember(signA, signB) { VedicEphemeris.computeAshtakoota(signA, signB) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPad + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Ashtakoota Compatibility", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
            Text("Choose any two Rashis to inspect 36-Guna Vedic harmony.", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
        }
        item {
            Text("Person A: ${AstroConstants.RASHIS[signA].english}", style = MaterialTheme.typography.labelLarge, color = AntiqueGold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(AstroConstants.RASHIS) { r ->
                    FilterChip(
                        selected = signA == r.index,
                        onClick = { signA = r.index },
                        label = { Text("${r.glyph} ${r.english}") }
                    )
                }
            }
        }
        item {
            Text("Person B: ${AstroConstants.RASHIS[signB].english}", style = MaterialTheme.typography.labelLarge, color = LotusRose)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(AstroConstants.RASHIS) { r ->
                    FilterChip(
                        selected = signB == r.index,
                        onClick = { signB = r.index },
                        label = { Text("${r.glyph} ${r.english}") }
                    )
                }
            }
        }
        item {
            VedicCard(borderColor = LotusRose.copy(alpha = 0.5f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${match.signA} ♥ ${match.signB}", style = MaterialTheme.typography.titleLarge, color = StarlightCream)
                        Text(match.verdict, style = MaterialTheme.typography.bodySmall, color = AuspiciousEmerald)
                    }
                    Surface(color = RoyalPlum, shape = RoundedCornerShape(14.dp), border = BorderStroke(1.dp, AntiqueGold)) {
                        Text(
                            "${match.totalScore}/36",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                match.kootas.forEach { k ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(k.name.substringBefore(" "), style = MaterialTheme.typography.labelLarge, color = StarlightCream, modifier = Modifier.width(86.dp))
                        LinearProgressIndicator(
                            progress = { (k.earned / k.max).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier.weight(1f).height(7.dp).clip(RoundedCornerShape(6.dp)),
                            color = if (k.earned >= k.max * 0.7) CelestialTeal else SaffronFlame,
                            trackColor = MidnightNavy
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("${k.earned}/${k.max.toInt()}", style = MaterialTheme.typography.labelSmall, color = MoonSilver)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onRequestAi(match) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = LotusRose, contentColor = VoidIndigo),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.Favorite, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate AI Synastry Report", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            when (compatibilityState) {
                is AiLoadState.Loading -> CircularProgressIndicator(color = LotusRose)
                is AiLoadState.Ready -> {
                    val c = compatibilityState.data
                    VedicCard(borderColor = CelestialTeal.copy(alpha = 0.5f)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.headline, style = MaterialTheme.typography.titleLarge, color = BrightGold)
                            IconButton(onClick = { onSave("compatibility", "${match.signA} & ${match.signB} (${match.totalScore}/36)", c.summary, c.headline) }) {
                                Icon(Icons.Outlined.BookmarkBorder, "Save compatibility report", tint = AntiqueGold)
                            }
                        }
                        Text(c.summary, style = MaterialTheme.typography.bodyMedium, color = StarlightCream)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Emotional Bond: ${c.emotionalBond}", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        Text("Communication: ${c.communicationStyle}", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        Text("Shared Growth: ${c.growthPotential}", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        Text("Mindful Tip: ${c.mindfulAdvice}", style = MaterialTheme.typography.bodySmall, color = SaffronFlame)
                    }
                }
                is AiLoadState.Error -> Text(compatibilityState.message, color = DoshaCoral)
                else -> Unit
            }
        }
    }
}

@Composable
private fun AlertsAndJournalTab(
    profile: UserProfile?,
    savedReadings: List<SavedReading>,
    onUpdatePrefs: (Boolean?, Boolean?, Boolean?, Boolean?, Int?) -> Unit,
    onSendTestAlert: () -> Unit,
    onDeleteReading: (String) -> Unit,
    onSignOut: () -> Unit,
    bottomPad: androidx.compose.ui.unit.Dp
) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(CosmicEventNotifier.hasNotificationPermission(context)) }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        if (granted) onSendTestAlert()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomPad + 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Cosmic Event Alerts", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
            Text("Real-time Android alerts for retrogrades, full moons, and planetary ingresses.", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
        }
        item {
            VedicCard {
                PrefToggle("Daily Horoscope Alert", profile?.dailyHoroscopeEnabled ?: true) {
                    onUpdatePrefs(it, null, null, null, null)
                }
                PrefToggle("Retrograde (Vakri/Margi) Alerts", profile?.retrogradeAlertsEnabled ?: true) {
                    onUpdatePrefs(null, it, null, null, null)
                }
                PrefToggle("Moon Phase (Purnima/Amavasya)", profile?.moonPhaseAlertsEnabled ?: true) {
                    onUpdatePrefs(null, null, it, null, null)
                }
                PrefToggle("Planetary Transit Ingresses", profile?.transitAlertsEnabled ?: true) {
                    onUpdatePrefs(null, null, null, it, null)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasPermission) {
                            permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            onSendTestAlert()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_cosmic_alert_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.NotificationsActive, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (hasPermission) "Send Live Cosmic Alert Now" else "Enable & Test Notifications", fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Text("Saved Cosmic Journal (${savedReadings.size})", style = MaterialTheme.typography.headlineMedium, color = BrightGold)
        }
        if (savedReadings.isEmpty()) {
            item {
                VedicCard {
                    Text(
                        "Your journal is calm and clear. Save daily horoscopes, tarot pulls, gemstone guidance, or AI tool reports to keep them synced across devices.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonSilver
                    )
                }
            }
        } else {
            items(savedReadings, key = { it.id }) { item ->
                VedicCard {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            MiniBadge(item.kind.uppercase(), CelestialTeal)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.title, style = MaterialTheme.typography.titleMedium, color = StarlightCream)
                        }
                        IconButton(onClick = { onDeleteReading(item.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, "Delete reading", tint = DoshaCoral)
                        }
                    }
                    Text(item.summary, style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                }
            }
        }
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button"),
                border = BorderStroke(1.dp, DoshaCoral.copy(alpha = 0.6f))
            ) {
                Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = DoshaCoral, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", color = DoshaCoral)
            }
        }
    }
}

@Composable
private fun PrefToggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = StarlightCream, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
