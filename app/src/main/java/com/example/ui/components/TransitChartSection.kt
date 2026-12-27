package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astro.AstroConstants
import com.example.astro.ComputedKundali
import com.example.astro.TransitFavorability
import com.example.astro.TransitGocharEngine
import com.example.astro.TransitHouseReport
import com.example.astro.TransitIngressEvent
import com.example.astro.TransitOverview
import com.example.astro.TransitPlanetAnalysis
import com.example.astro.TransitReference
import com.example.notifications.CosmicEventNotifier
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
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TempleSlate
import com.example.ui.theme.VoidIndigo

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.transitChartItems(
    overview: TransitOverview,
    activeKundali: ComputedKundali,
    reference: TransitReference,
    onChangeReference: (TransitReference) -> Unit,
    chartStyle: Int,
    onChangeChartStyle: (Int) -> Unit,
    selectedHouse: Int,
    onTapHouse: (Int) -> Unit,
    effectFilter: Int,
    onChangeEffectFilter: (Int) -> Unit,
    autoTransitAlerts: Boolean,
    hasNotifPermission: Boolean,
    onToggleAutoTransitAlerts: (Boolean) -> Unit,
    onRequestPermissionAndEnable: () -> Unit,
    onSendTestTransitAlert: () -> Unit,
    onScheduleIngressAlert: (TransitIngressEvent) -> Unit,
    onAskGuruji: (String) -> Unit
) {
    // 1. Lagna Sign / Moon Sign Reference Switcher + Chart Style Toggle
    item(key = "transit_ref_and_chart") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                color = RoyalPlum,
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
                    TransitReference.entries.forEach { ref ->
                        val active = ref == reference
                        val signName = if (ref == TransitReference.LAGNA) overview.lagnaSignName else overview.moonSignName
                        Surface(
                            color = if (active) AntiqueGold else Color.Transparent,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clickable { onChangeReference(ref) }
                                .testTag("transit_ref_${ref.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = ref.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color.White else BrightGold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = signName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) Color.White.copy(alpha = 0.9f) else MistLavender
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = chartStyle == 0,
                    onClick = { onChangeChartStyle(0) },
                    label = { Text("North Indian") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("transit_north_chip"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SaffronFlame,
                        selectedLabelColor = VoidIndigo
                    )
                )
                FilterChip(
                    selected = chartStyle == 1,
                    onClick = { onChangeChartStyle(1) },
                    label = { Text("South Indian") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("transit_south_chip"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CelestialTeal,
                        selectedLabelColor = Color.White
                    )
                )
            }

            val refSignIndex = if (reference == TransitReference.LAGNA) overview.lagnaSignIndex else overview.moonSignIndex
            val refSignName = if (reference == TransitReference.LAGNA) overview.lagnaSignName else overview.moonSignName
            val chartLabel = "Gochar · ${reference.shortLabel} ($refSignName)"
            val northMap = remember(overview, reference) { overview.houseMapFor(reference) }
            val southMap = remember(overview) { overview.southSignMap() }

            AnimatedContent(
                targetState = chartStyle,
                transitionSpec = { fadeIn(tween(260)) togetherWith fadeOut(tween(200)) },
                label = "transitChartStyle"
            ) { style ->
                when (style) {
                    0 -> LiveNorthIndianKundaliCard(
                        chartLabel = chartLabel,
                        lagnaSignIndex = refSignIndex,
                        housePlanets = northMap,
                        selectedHouse = selectedHouse,
                        onSelectHouse = onTapHouse
                    )
                    else -> SouthIndianKundaliCanvas(
                        lagnaSignIndex = refSignIndex,
                        planetsBySign = southMap,
                        selectedHouse = selectedHouse,
                        onSelectHouse = onTapHouse,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                    )
                }
            }

            Text(
                text = "Live Gochar calculated for ${overview.dateLabel} (Lahiri Sidereal) · Tap any house to read real-life effects from your ${reference.label}.",
                style = MaterialTheme.typography.labelSmall,
                color = MistLavender
            )
        }
    }

    // 2. Special Gochar Highlights (Sade Sati, Dhaiya, Guru Bala, Double Transit)
    item(key = "transit_highlights") {
        val doubleHouses = if (reference == TransitReference.LAGNA) {
            overview.doubleTransitHousesFromLagna
        } else {
            overview.doubleTransitHousesFromMoon
        }
        VedicCard(
            containerColor = RoyalPlum.copy(alpha = 0.72f),
            borderColor = AntiqueGold.copy(alpha = 0.5f)
        ) {
            Text(
                text = "Key Live Gochar Signals",
                style = MaterialTheme.typography.titleMedium,
                color = BrightGold,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TransitPill(
                    label = if (overview.sadeSatiPhase != null) "Sade Sati Active" else "No Sade Sati",
                    color = if (overview.sadeSatiPhase != null) DoshaCoral else AuspiciousEmerald
                )
                if (overview.dhaiyaStatus != null) {
                    TransitPill(label = "Dhaiya Active", color = DoshaCoral)
                }
                TransitPill(
                    label = if (overview.guruBalaActive) "Guru Bala Strong" else "Guru Bala Moderate",
                    color = if (overview.guruBalaActive) AuspiciousEmerald else AntiqueGold
                )
                if (doubleHouses.isNotEmpty()) {
                    TransitPill(
                        label = "Double Transit: ${doubleHouses.sorted().joinToString { "H$it" }}",
                        color = CelestialTeal
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            overview.sadeSatiPhase?.let {
                Text("• Saturn: $it", style = MaterialTheme.typography.bodySmall, color = DoshaCoral)
            }
            overview.dhaiyaStatus?.let {
                Text("• Saturn Dhaiya: $it", style = MaterialTheme.typography.bodySmall, color = DoshaCoral)
            }
            Text("• ${overview.guruBalaNote}", style = MaterialTheme.typography.bodySmall, color = StarlightCream)
            if (doubleHouses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "• Saturn & Jupiter both activate ${doubleHouses.sorted().joinToString(", ") { "H$it" }} (${reference.shortLabel}) — major real-life milestones often manifest in these houses.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CelestialTeal
                )
            }
        }
    }

    // 3. Push Notification Control Card for Planetary Transits
    item(key = "transit_push_alerts_card") {
        VedicCard(
            containerColor = MidnightNavy,
            borderColor = if (autoTransitAlerts && hasNotifPermission) CelestialTeal.copy(alpha = 0.65f) else AntiqueGold.copy(alpha = 0.4f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(CelestialTeal.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (autoTransitAlerts && hasNotifPermission) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                            contentDescription = "Planetary transit notifications",
                            tint = if (autoTransitAlerts && hasNotifPermission) CelestialTeal else MistLavender,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Planet Transit Push Alerts",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (!hasNotifPermission) {
                                "Tap toggle to allow Android notifications"
                            } else if (autoTransitAlerts) {
                                "Auto-alerts ON for all 9 planets (survives reboot)"
                            } else {
                                "Paused — turn ON to alert every sign shift"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonSilver
                        )
                    }
                }
                Switch(
                    checked = autoTransitAlerts && hasNotifPermission,
                    onCheckedChange = { checked ->
                        if (checked && !hasNotifPermission) {
                            onRequestPermissionAndEnable()
                        } else {
                            onToggleAutoTransitAlerts(checked)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = CelestialTeal
                    ),
                    modifier = Modifier.testTag("auto_transit_alerts_switch")
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (!hasNotifPermission) {
                            onRequestPermissionAndEnable()
                        } else {
                            onSendTestTransitAlert()
                        }
                    },
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("test_transit_notification_button")
                ) {
                    Icon(Icons.Outlined.NotificationsActive, null, tint = AntiqueGold, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasNotifPermission) "Send Test Alert" else "Allow & Test Alerts",
                        color = BrightGold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    // 4. Filterable All 9 Planets Real-Life Effects Section
    item(key = "transit_effects_header") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Real-Life Transit Effects (${reference.label})",
                style = MaterialTheme.typography.headlineSmall,
                color = BrightGold
            )
            Text(
                text = "Showing where each live planet sits from ${reference.label} (${if (reference == TransitReference.LAGNA) overview.lagnaSignName else overview.moonSignName}) and what real-world results it brings.",
                style = MaterialTheme.typography.bodySmall,
                color = MoonSilver
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "All (9)", 1 to "Favorable", 2 to "Watchful").forEach { (idx, label) ->
                    FilterChip(
                        selected = effectFilter == idx,
                        onClick = { onChangeEffectFilter(idx) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (idx) {
                                1 -> AuspiciousEmerald
                                2 -> DoshaCoral
                                else -> AntiqueGold
                            },
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("transit_filter_$idx")
                    )
                }
            }
        }
    }

    val filteredPlanets = overview.planets.filter { item ->
        val fav = item.favorabilityFor(reference)
        when (effectFilter) {
            1 -> fav == TransitFavorability.FAVORABLE
            2 -> fav == TransitFavorability.CAUTION
            else -> true
        }
    }

    items(filteredPlanets, key = { "transit_p_${it.planet.name}" }) { item ->
        TransitPlanetEffectCard(
            item = item,
            reference = reference,
            onInspectHouse = { onTapHouse(item.houseFor(reference)) },
            onAskGuruji = { onAskGuruji(item.gurujiPrompt) }
        )
    }

    // 5. Upcoming Planetary Sign Transits (with per-transit alert buttons)
    item(key = "upcoming_ingresses_header") {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            HorizontalDivider(color = SubtleGoldBorder.copy(alpha = 0.7f))
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Upcoming Planetary Transits (Gochar)",
                style = MaterialTheme.typography.headlineSmall,
                color = BrightGold
            )
            Text(
                text = "Next exact zodiac sign changes for your Lagna & Moon chart. Tap the bell to schedule an individual alert.",
                style = MaterialTheme.typography.bodySmall,
                color = MoonSilver
            )
        }
    }

    items(overview.upcomingIngresses, key = { "ingress_${it.id}_${it.planetName}" }) { ev ->
        UpcomingIngressCard(
            event = ev,
            onSchedule = { onScheduleIngressAlert(ev) },
            onAskGuruji = {
                onAskGuruji(
                    "My upcoming ${ev.planetName} transit enters ${ev.toSignName} on ${ev.dateLabel} (in ${ev.daysAway} days). It enters H${ev.houseFromLagna} from my ${overview.lagnaSignName} Lagna and H${ev.houseFromMoon} from my ${overview.moonSignName} Moon. What exact real-life changes will this bring and how should I prepare?"
                )
            }
        )
    }
}

@Composable
private fun TransitPlanetEffectCard(
    item: TransitPlanetAnalysis,
    reference: TransitReference,
    onInspectHouse: () -> Unit,
    onAskGuruji: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val fav = item.favorabilityFor(reference)
    val badgeColor = when (fav) {
        TransitFavorability.FAVORABLE -> AuspiciousEmerald
        TransitFavorability.MIXED -> AntiqueGold
        TransitFavorability.CAUTION -> DoshaCoral
    }
    val meta = AstroConstants.GRAHAS[item.planet.name]
    val activeHouse = item.houseFor(reference)

    VedicCard(
        borderColor = badgeColor.copy(alpha = 0.4f),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("transit_card_${item.planet.name.lowercase()}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background((meta?.color ?: AntiqueGold).copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = item.planet.glyph,
                        fontSize = 20.sp,
                        color = meta?.color ?: AntiqueGold
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "${item.planet.name}${if (item.planet.retrograde && item.planet.name !in listOf("Rahu", "Ketu")) " ℞" else ""} in ${item.planet.signName}",
                        style = MaterialTheme.typography.titleMedium,
                        color = StarlightCream,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${item.planet.formattedDegree()} · ${item.planet.nakshatraName} · H${item.houseFromLagna} Lagna / H${item.houseFromMoon} Moon",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistLavender
                    )
                }
            }
            TransitPill(label = fav.label, color = badgeColor)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "H$activeHouse (${reference.shortLabel}): ${item.headlineFor(reference)}",
            style = MaterialTheme.typography.titleSmall,
            color = BrightGold,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.realLifeEffectFor(reference),
            style = MaterialTheme.typography.bodySmall,
            color = StarlightCream
        )

        if (item.vedhaBlockedBy != null && reference == TransitReference.MOON) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Shield, null, tint = AntiqueGold, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Vedha check: ${item.vedhaBlockedBy} softens full boost right now.",
                    style = MaterialTheme.typography.labelSmall,
                    color = AntiqueGold
                )
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HorizontalDivider(color = SubtleGoldBorder.copy(alpha = 0.65f))
                val otherRef = if (reference == TransitReference.LAGNA) TransitReference.MOON else TransitReference.LAGNA
                Text(
                    text = "From ${otherRef.label} (H${item.houseFor(otherRef)}): ${item.headlineFor(otherRef)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = CelestialTeal,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = item.realLifeEffectFor(otherRef),
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonSilver
                )
                Surface(
                    color = RoyalPlum,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Practical Tip: ${item.practicalAdvice}",
                        style = MaterialTheme.typography.bodySmall,
                        color = BrightGold,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onInspectHouse,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CelestialTeal.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Inspect H$activeHouse", color = CelestialTeal, fontWeight = FontWeight.SemiBold)
                    }
                    Button(
                        onClick = onAskGuruji,
                        colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Psychology, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ask Guruji", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        if (!expanded) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap for ${if (reference == TransitReference.LAGNA) "Moon" else "Lagna"} comparison, practical tip & Guruji",
                style = MaterialTheme.typography.labelSmall,
                color = CelestialTeal
            )
        }
    }
}

@Composable
private fun UpcomingIngressCard(
    event: TransitIngressEvent,
    onSchedule: () -> Unit,
    onAskGuruji: () -> Unit
) {
    val accent = when {
        event.isMajorSlowPlanet -> SaffronFlame
        event.favorabilityFromMoon == TransitFavorability.FAVORABLE -> AuspiciousEmerald
        else -> CelestialTeal
    }
    VedicCard(borderColor = accent.copy(alpha = 0.4f)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = AstroConstants.GRAHAS[event.planetName]?.glyph ?: "✦",
                    color = accent,
                    fontSize = 19.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${event.dateLabel} · in ${event.daysAway}d",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        fontWeight = FontWeight.Bold
                    )
                    if (event.isMajorSlowPlanet) {
                        TransitPill("MAJOR SHIFT", SaffronFlame)
                    }
                }
                Text(
                    text = event.headline,
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightCream,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "H${event.houseFromLagna} (Lagna) · H${event.houseFromMoon} (Moon) · ${event.fromSignName} → ${event.toSignName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonSilver
                )
            }
            IconButton(
                onClick = onSchedule,
                modifier = Modifier.testTag("schedule_ingress_${event.planetName.lowercase()}_${event.id}")
            ) {
                Icon(
                    imageVector = Icons.Outlined.NotificationsActive,
                    contentDescription = "Schedule alert for ${event.headline}",
                    tint = AntiqueGold
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TransitPill(
                label = if (event.favorabilityFromMoon == TransitFavorability.FAVORABLE) "Supportive from Moon" else "Mindful from Moon",
                color = if (event.favorabilityFromMoon == TransitFavorability.FAVORABLE) AuspiciousEmerald else DoshaCoral
            )
            Text(
                text = "Ask Guruji →",
                style = MaterialTheme.typography.labelLarge,
                color = AntiqueGold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { onAskGuruji() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransitHouseDetailBottomSheet(
    report: TransitHouseReport,
    onDismiss: () -> Unit,
    onNavigateHouse: (Int) -> Unit,
    onAskGuruji: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(AntiqueGold.copy(alpha = 0.45f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TransitPill("Gochar · ${report.reference.label}", CelestialTeal)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Prev",
                        style = MaterialTheme.typography.labelLarge,
                        color = AntiqueGold,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onNavigateHouse(if (report.house == 1) 12 else report.house - 1) }
                            .padding(horizontal = 8.dp)
                    )
                    Text(
                        text = "Next",
                        style = MaterialTheme.typography.labelLarge,
                        color = AntiqueGold,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onNavigateHouse(if (report.house == 12) 1 else report.house + 1) }
                            .padding(horizontal = 8.dp)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close transit house sheet", tint = StarlightCream)
                    }
                }
            }

            Column {
                Text(
                    text = "House ${report.house} · ${report.signName} (${report.signSanskrit})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = BrightGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${report.houseSanskrit} · ${report.houseTheme}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MoonSilver
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                report.savBindus?.let { b ->
                    TransitPill(
                        label = "Natal SAV: $b bindus",
                        color = if (b >= 28) AuspiciousEmerald else DoshaCoral
                    )
                }
                if (report.isDoubleTransitActive) {
                    TransitPill("★ Double Transit Active", SaffronFlame)
                }
                if (report.aspectedBy.isNotEmpty()) {
                    TransitPill("Drishti: ${report.aspectedBy.joinToString(", ")}", CelestialTeal)
                }
            }

            Surface(
                color = RoyalPlum,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, SubtleGoldBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Combined Real-Life Reading",
                        style = MaterialTheme.typography.titleSmall,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = report.combinedSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = StarlightCream
                    )
                }
            }

            report.occupants.forEach { occ ->
                val fav = occ.favorabilityFor(report.reference)
                val color = when (fav) {
                    TransitFavorability.FAVORABLE -> AuspiciousEmerald
                    TransitFavorability.MIXED -> AntiqueGold
                    TransitFavorability.CAUTION -> DoshaCoral
                }
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${occ.planet.glyph} ${occ.planet.name} · ${occ.planet.formattedDegree()}",
                                style = MaterialTheme.typography.titleMedium,
                                color = StarlightCream,
                                fontWeight = FontWeight.Bold
                            )
                            TransitPill(fav.label, color)
                        }
                        Text(
                            text = "Lagna View (H${occ.houseFromLagna}): ${occ.lagnaRealLifeEffect}",
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightCream
                        )
                        Text(
                            text = "Moon View (H${occ.houseFromMoon}): ${occ.moonRealLifeEffect}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver
                        )
                        Text(
                            text = "How it works: ${occ.howItManifests}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CelestialTeal
                        )
                        Text(
                            text = "Action Tip: ${occ.practicalAdvice}",
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Button(
                onClick = { onAskGuruji(report.gurujiPrompt) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("transit_sheet_ask_guruji")
            ) {
                Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ask Guruji About Transit H${report.house}", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun TransitPill(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
