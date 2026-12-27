package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.astro.JyotishSkillLibrary
import com.example.ui.components.ShastraSkillsSheet
import com.example.ui.theme.SubtleGoldBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.astro.AstroConstants
import com.example.astro.ComputedKundali
import com.example.astro.CosmicEvent
import com.example.astro.PanchangInfo
import com.example.firebase.AiHoroscopeReport
import com.example.ui.components.GurujiAvatar
import com.example.ui.components.MoonPhaseCanvas
import com.example.ui.components.VedicCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.DoshaCoral
import com.example.ui.theme.HeroScrimDark
import com.example.ui.theme.LotusRose
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.TempleSlate
import com.example.ui.theme.VoidIndigo
import com.example.viewmodel.AiLoadState
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    displayName: String,
    activeKundali: ComputedKundali,
    panchang: PanchangInfo,
    selectedSignIndex: Int,
    horoscopeState: AiLoadState<AiHoroscopeReport>,
    upcomingEvents: List<CosmicEvent>,
    onSelectSign: (Int) -> Unit,
    onRefreshHoroscope: () -> Unit,
    onSaveHoroscope: (AiHoroscopeReport) -> Unit,
    onScheduleEventAlert: (CosmicEvent) -> Unit,
    onNavigateToKundali: () -> Unit,
    onNavigateToGuruji: () -> Unit,
    onNavigateToTools: () -> Unit,
    onNavigateToTarot: () -> Unit,
    onNavigateToTransitChart: () -> Unit = onNavigateToKundali,
    onAskGurujiWithSkill: (String, String) -> Unit = { _, _ -> onNavigateToGuruji() },
    listState: LazyListState = rememberLazyListState(),
    contentPadding: PaddingValues
) {
    var showSkillsSheet by remember { mutableStateOf(false) }
    val selectedSign = AstroConstants.RASHIS[selectedSignIndex.coerceIn(0, 11)]
    val bannerPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_vedic_bright_banner) else null
    val navagrahaPreview = if (LocalInspectionMode.current) painterResource(R.drawable.img_navagraha_card_art) else null
    val haptic = LocalHapticFeedback.current
    val firstName = remember(displayName) { displayName.substringBefore(" ").ifBlank { "Seeker" } }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp,
            start = 16.dp,
            end = 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Native App Masthead Header (clean editorial rhythm, not a web banner page)
        item(key = "masthead", contentType = "masthead") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = panchang.dateLabel.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = AntiqueGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Namaste, $firstName",
                        style = MaterialTheme.typography.headlineLarge,
                        color = StarlightCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    color = RoyalPlum,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onNavigateToGuruji()
                        }
                ) {
                    GurujiAvatar(size = 44.dp)
                }
            }
        }

        // Bright Sunrise Vedic Hero Card
        item(key = "hero", contentType = "hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 8.2f)
                    .clip(RoundedCornerShape(26.dp))
                    .background(RoyalPlum)
                    .border(1.dp, AntiqueGold.copy(alpha = 0.42f), RoundedCornerShape(26.dp))
            ) {
                AsyncImage(
                    model = R.drawable.img_vedic_bright_banner,
                    contentDescription = "Bright Vedic sunrise observatory and lotus lake",
                    placeholder = bannerPreview,
                    error = bannerPreview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                0.0f to HeroScrimDark.copy(alpha = 0.84f),
                                0.60f to HeroScrimDark.copy(alpha = 0.44f),
                                1.0f to Color.Transparent
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .fillMaxWidth(0.72f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    MiniBadge("${panchang.nakshatraName} · ${panchang.tithiName}", Color(0xFFFFE598))
                    Text(
                        text = "${activeKundali.lagnaName} Lagna",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${activeKundali.moonSignName} Moon · ${activeKundali.currentMahadasha} Mahadasha",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFF2EEFF)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = SaffronFlame,
                        shape = RoundedCornerShape(14.dp),
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onNavigateToGuruji()
                            }
                            .testTag("hero_ask_guruji_btn")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Ask Guruji",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Quick Action Shortcuts
        item(key = "quick_actions", contentType = "quick_actions") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile("Kundali", "D1–D60", Icons.Outlined.GridView, AntiqueGold, Modifier.weight(1f)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onNavigateToKundali()
                }
                QuickActionTile("Guruji", "Live AI", Icons.Outlined.AutoAwesome, SaffronFlame, Modifier.weight(1f)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onNavigateToGuruji()
                }
                QuickActionTile("Tools", "189 Calc", Icons.Outlined.Explore, CelestialTeal, Modifier.weight(1f)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onNavigateToTools()
                }
                QuickActionTile("Tarot", "Daily", Icons.Outlined.Style, LotusRose, Modifier.weight(1f)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onNavigateToTarot()
                }
            }
        }

        // Scannable Live Panchang Pill Strip (flagship native status strip)
        item(key = "panchang_strip", contentType = "panchang_strip") {
            val pills = remember(panchang) {
                listOf(
                    Triple("TITHI", "${panchang.paksha} ${panchang.tithiName}", AntiqueGold),
                    Triple("NAKSHATRA", panchang.nakshatraName, CelestialTeal),
                    Triple("MOON", "${(panchang.moonIllumination * 100).roundToInt()}% · ${panchang.moonPhaseName}", LotusRose),
                    Triple("RAHU KAAL", panchang.rahuKaal, DoshaCoral)
                )
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pills, key = { it.first }, contentType = { "panchang_pill" }) { (label, value, accent) ->
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(14.dp),
                        tonalElevation = 1.dp,
                        shadowElevation = 1.dp,
                        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.24f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.labelLarge,
                                color = StarlightCream,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Shastra Skills Library Spotlight Card (Classical Jyotish Rule-Packs powering Guruji AI)
        item {
            VedicCard(
                onClick = { showSkillsSheet = true },
                containerColor = Color.White,
                borderColor = CelestialTeal.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(RoyalPlum, Color(0xFFEBF9F6))
                                )
                            )
                            .border(1.2.dp, SubtleGoldBorder, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.MenuBook,
                            contentDescription = "Shastra Skills Library",
                            tint = BrightGold,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            MiniBadge("${JyotishSkillLibrary.SKILL_PACKS.size} AI SKILLS", CelestialTeal)
                            MiniBadge("${JyotishSkillLibrary.CLASSICAL_CANON_COUNT}+ GRANTHAS", AntiqueGold)
                        }
                        Text(
                            text = "Shastra Skills & Grantha Library",
                            style = MaterialTheme.typography.titleMedium,
                            color = StarlightCream,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "BPHS · Jaimini · Bhrigu Nandi Nadi · Tajaka · Prashna · Lal Kitab · Ashtakavarga rules powering Guruji AI.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Animated Vedic Cartoon Navagraha Showcase Card -> Opens Live Orbiting Kundali
        item {
            VedicCard(
                onClick = onNavigateToKundali,
                containerColor = RoyalPlum.copy(alpha = 0.92f),
                borderColor = AntiqueGold.copy(alpha = 0.72f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = R.drawable.img_navagraha_card_art,
                        contentDescription = "Animated Navagraha Vedic cartoon artwork",
                        placeholder = navagrahaPreview,
                        error = navagrahaPreview,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .border(1.dp, AntiqueGold.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        MiniBadge("LIVE ORBITING PLANETS", SaffronFlame)
                        Text(
                            text = "Open Rotating Kundali",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Watch all 9 real Navagrahas rotate inside your ${activeKundali.lagnaName} North Indian diamond Kundali.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver
                        )
                    }
                }
            }
        }

        // Real-Time Moon Phase & Panchang Card
        item {
            VedicCard(
                onClick = onNavigateToKundali,
                borderColor = AntiqueGold.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MoonPhaseCanvas(
                        illumination = panchang.moonIllumination,
                        moonAgeDays = panchang.moonAgeDays,
                        modifier = Modifier.size(76.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "LIVE MOON & PANCHANG",
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueGold
                        )
                        Text(
                            text = panchang.moonPhaseName,
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightCream
                        )
                        Text(
                            text = "${(panchang.moonIllumination * 100).roundToInt()}% Illuminated · ${panchang.paksha} ${panchang.tithiName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MiniBadge("★ ${panchang.nakshatraName}", CelestialTeal)
                            MiniBadge("Rahu: ${panchang.rahuKaal.substringBefore(" –")}", DoshaCoral)
                        }
                    }
                }
            }
        }

        // 12 Rashi Selector + AI Daily Transit Horoscope
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HorizontalDivider(color = SubtleGoldBorder.copy(alpha = 0.7f), thickness = 1.dp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "CELESTIAL TRANSITS",
                            style = MaterialTheme.typography.labelSmall,
                            color = AntiqueGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Daily Transit Horoscope",
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrightGold
                        )
                    }
                    IconButton(
                        onClick = onRefreshHoroscope,
                        modifier = Modifier.testTag("refresh_horoscope_button")
                    ) {
                        Icon(
                            Icons.Outlined.Refresh,
                            contentDescription = "Generate daily horoscope",
                            tint = AntiqueGold
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AstroConstants.RASHIS, key = { it.index }, contentType = { "rashi_chip" }) { sign ->
                        val active = sign.index == selectedSignIndex
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (active) AntiqueGold else TempleSlate,
                            border = BorderStroke(0.75.dp, if (active) BrightGold else AntiqueGold.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onSelectSign(sign.index)
                                }
                                .testTag("rashi_chip_${sign.english.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(sign.glyph, fontSize = 15.sp, color = if (active) VoidIndigo else AntiqueGold)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = sign.english,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) VoidIndigo else StarlightCream
                                )
                            }
                        }
                    }
                }

                VedicCard {
                    AnimatedContent(targetState = horoscopeState, label = "horoscopeState") { state ->
                        when (state) {
                            is AiLoadState.Idle -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GurujiAvatar(size = 50.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "${selectedSign.english} (${selectedSign.sanskrit})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = BrightGold
                                        )
                                        Text(
                                            "Tap below to generate today's authentic transit reading tailored by Guruji AI.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MoonSilver
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onRefreshHoroscope,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("generate_horoscope_button"),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AntiqueGold,
                                        contentColor = VoidIndigo
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Reveal ${selectedSign.english} Horoscope", fontWeight = FontWeight.Bold)
                                }
                            }

                            is AiLoadState.Loading, is AiLoadState.Streaming -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 18.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = AntiqueGold,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        "Reading live Gochar transits for ${selectedSign.english}…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MoonSilver
                                    )
                                }
                            }

                            is AiLoadState.Error -> {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(state.message, color = DoshaCoral, style = MaterialTheme.typography.bodyMedium)
                                    Button(
                                        onClick = onRefreshHoroscope,
                                        colors = ButtonDefaults.buttonColors(containerColor = SaffronFlame, contentColor = VoidIndigo)
                                    ) {
                                        Text("Try Again")
                                    }
                                }
                            }

                            is AiLoadState.Ready -> {
                                val r = state.data
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                "${selectedSign.glyph} ${r.sign} · ${panchang.dateLabel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AntiqueGold
                                            )
                                            Text(
                                                r.headline,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = StarlightCream
                                            )
                                        }
                                        IconButton(onClick = { onSaveHoroscope(r) }) {
                                            Icon(
                                                Icons.Outlined.BookmarkBorder,
                                                contentDescription = "Save horoscope to journal",
                                                tint = AntiqueGold
                                            )
                                        }
                                    }
                                    Text(r.overview, style = MaterialTheme.typography.bodyMedium, color = MoonSilver)
                                    HoroscopeRow("Love & Bonds", r.loveAndBonds, LotusRose)
                                    HoroscopeRow("Career & Wealth", r.careerAndWealth, CelestialTeal)
                                    HoroscopeRow("Wellness & Mind", r.wellnessAndMind, AntiqueGold)
                                    HoroscopeRow("Vedic Upaya", r.spiritualRemedy, SaffronFlame)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MiniBadge("Color: ${r.luckyColor}", AntiqueGold)
                                        MiniBadge("Number: ${r.luckyNumber}", CelestialTeal)
                                        MiniBadge(r.auspiciousWindow, SaffronFlame)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Planetary Transits Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Sky Transits (Gochar)",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BrightGold,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = RoyalPlum,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onNavigateToTransitChart() }
                            .testTag("home_open_transit_chart")
                    ) {
                        Text(
                            text = "Transit Chart →",
                            style = MaterialTheme.typography.labelLarge,
                            color = AntiqueGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(panchang.transitPlanets, key = { it.name }, contentType = { "transit_card" }) { p ->
                        val meta = AstroConstants.GRAHAS[p.name]
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = TempleSlate,
                            shadowElevation = 1.dp,
                            border = BorderStroke(0.75.dp, (meta?.color ?: AntiqueGold).copy(alpha = 0.28f)),
                            modifier = Modifier.width(126.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        p.glyph,
                                        fontSize = 20.sp,
                                        color = meta?.color ?: AntiqueGold
                                    )
                                    if (p.retrograde) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = DoshaCoral.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                "℞",
                                                color = DoshaCoral,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(p.name, style = MaterialTheme.typography.titleSmall, color = StarlightCream)
                                Text(p.signName, style = MaterialTheme.typography.bodySmall, color = AntiqueGold)
                                Text(p.formattedDegree(), style = MaterialTheme.typography.labelSmall, color = MistLavender)
                            }
                        }
                    }
                }
            }
        }

        // Upcoming Cosmic Events & Retrogrades with Push Alert buttons
        item {
            Text(
                text = "Upcoming Cosmic Events",
                style = MaterialTheme.typography.headlineMedium,
                color = BrightGold
            )
        }
        items(upcomingEvents.take(6), key = { it.id }, contentType = { "cosmic_event" }) { ev ->
            val accent = when (ev.category) {
                "Retrograde" -> DoshaCoral
                "Moon Phase" -> BrightGold
                else -> CelestialTeal
            }
            VedicCard(borderColor = accent.copy(alpha = 0.35f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (ev.category == "Moon Phase") "☽" else if (ev.category == "Retrograde") "℞" else "✦",
                            color = accent,
                            fontSize = 18.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${ev.dateLabel} · in ${ev.daysAway}d · ${ev.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                        Text(ev.title, style = MaterialTheme.typography.titleMedium, color = StarlightCream)
                        Text(ev.description, style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                    }
                    IconButton(
                        onClick = { onScheduleEventAlert(ev) },
                        modifier = Modifier.testTag("alert_event_${ev.id}")
                    ) {
                        Icon(
                            Icons.Outlined.NotificationsActive,
                            contentDescription = "Schedule alert for ${ev.title}",
                            tint = AntiqueGold
                        )
                    }
                }
            }
        }
    }

    if (showSkillsSheet) {
        ShastraSkillsSheet(
            onDismiss = { showSkillsSheet = false },
            onAskGurujiWithSkill = { prompt, topic ->
                showSkillsSheet = false
                onAskGurujiWithSkill(prompt, topic)
            }
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "quickActionScale_$title"
    )
    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = accent.copy(alpha = 0.22f)),
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        color = TempleSlate,
        shadowElevation = if (pressed) 0.5.dp else 1.5.dp,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.labelLarge, color = StarlightCream, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MistLavender, maxLines = 1)
        }
    }
}

@Composable
private fun HoroscopeRow(label: String, text: String, accent: Color) {
    if (text.isBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = accent)
        Text(text, style = MaterialTheme.typography.bodySmall, color = StarlightCream.copy(alpha = 0.92f))
    }
}

@Composable
fun MiniBadge(text: String, accent: Color) {
    Surface(
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.5.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
