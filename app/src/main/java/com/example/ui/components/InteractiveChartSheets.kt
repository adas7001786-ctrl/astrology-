package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astro.AstroConstants
import com.example.astro.HouseReadingReport
import com.example.astro.PlanetReadingReport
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HouseDetailBottomSheet(
    report: HouseReadingReport,
    onDismiss: () -> Unit,
    onNavigateHouse: (Int) -> Unit,
    onTapPlanet: (String) -> Unit,
    onAskGuruji: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showGroupExplanations by remember(report.house, report.divisor) { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFFFFFFF),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(AntiqueGold.copy(alpha = 0.4f))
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
            // Top bar: Chart Division pill + Prev/Next House + Close
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = RoyalPlum,
                    border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = report.chartLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { onNavigateHouse(if (report.house == 1) 12 else report.house - 1) },
                        modifier = Modifier.testTag("prev_house_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Previous house",
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "H${report.house}/12",
                        style = MaterialTheme.typography.labelLarge,
                        color = StarlightCream,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { onNavigateHouse(if (report.house == 12) 1 else report.house + 1) },
                        modifier = Modifier.testTag("next_house_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Next house",
                            tint = BrightGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close house sheet", tint = MoonSilver)
                    }
                }
            }

            // Hero Header Card
            Surface(
                color = RoyalPlum,
                border = BorderStroke(1.2.dp, AntiqueGold.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFF8EC), Color(0xFFFFFFFF), Color(0xFFF3FBF9))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "House ${report.house} · ${report.signName} (${report.signSanskrit})",
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightCream,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${report.sanskritName} — ${report.englishTitle}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrightGold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (report.savBindus != null) {
                            val binduCol = when {
                                report.savBindus >= 30 -> AuspiciousEmerald
                                report.savBindus >= 28 -> AntiqueGold
                                else -> DoshaCoral
                            }
                            Surface(
                                color = binduCol.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, binduCol.copy(alpha = 0.65f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text("SAV", style = MaterialTheme.typography.labelSmall, color = binduCol, fontWeight = FontWeight.Bold)
                                    Text("${report.savBindus}", style = MaterialTheme.typography.titleMedium, color = binduCol, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Text(
                        text = "Natural Karaka: ${report.karaka} · Sign vibe: ${report.signTrait}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MoonSilver
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        report.groups.forEach { g ->
                            val chipCol = groupAccentColor(g.name)
                            SheetPill(
                                text = g.name,
                                color = chipCol,
                                onClick = { showGroupExplanations = !showGroupExplanations }
                            )
                        }
                        SheetPill(
                            text = report.purusharthaName.substringBefore(" "),
                            color = CelestialTeal,
                            onClick = { showGroupExplanations = !showGroupExplanations }
                        )
                    }
                }
            }

            // Executive Real-Life Verdict Summary
            report.verdictSummary?.let { verdict ->
                val vColor = when {
                    verdict.strengthScore >= 82 -> AuspiciousEmerald
                    verdict.strengthScore >= 67 -> CelestialTeal
                    verdict.strengthScore >= 50 -> AntiqueGold
                    else -> DoshaCoral
                }
                Surface(
                    color = vColor.copy(alpha = 0.08f),
                    border = BorderStroke(1.2.dp, vColor.copy(alpha = 0.55f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("house_executive_verdict_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Real-Life Verdict · ${verdict.strengthLabel}",
                                style = MaterialTheme.typography.titleSmall,
                                color = vColor,
                                fontWeight = FontWeight.Bold
                            )
                            SheetPill("${verdict.strengthScore}/100", vColor)
                        }
                        LinearProgressIndicator(
                            progress = { verdict.strengthScore / 100f },
                            color = vColor,
                            trackColor = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = verdict.oneLineVerdict,
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightCream,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = verdict.realLifeSnapshot,
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver
                        )
                    }
                }
            }

            // What this house represents (D1 / D9 / D10 adapted)
            SheetSectionCard(
                title = "What This House Represents (${report.chartLabel})",
                icon = Icons.Outlined.AutoAwesome,
                accent = BrightGold
            ) {
                Text(
                    text = report.represents,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightCream
                )
                AnimatedVisibility(visible = showGroupExplanations) {
                    Column(
                        modifier = Modifier.padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "House Group Meanings",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                        report.groups.forEach { g ->
                            Text(
                                text = "• ${g.meaning}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonSilver
                            )
                        }
                        Text(
                            text = "• ${report.purusharthaName}: ${report.purusharthaMeaning}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CelestialTeal
                        )
                    }
                }
            }

            // House Lord Combined Reading (Bhavesha Phala)
            SheetSectionCard(
                title = "House-Lord Combined Reading (Bhavesha Phala)",
                icon = Icons.Outlined.Hub,
                accent = CelestialTeal
            ) {
                // Clickable lord header pill
                Surface(
                    color = CelestialTeal.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, CelestialTeal.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTapPlanet(report.lordName) }
                        .testTag("tap_house_lord_${report.lordName.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            PlanetOrbBadge(report.lordName, 34.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "${report.lordName} → H${report.lordPlacedHouse} (${report.lordPlacedSign})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StarlightCream,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Tap to open ${report.lordName}'s full timing & planet sheet",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CelestialTeal
                                )
                            }
                        }
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Open lord planet sheet",
                            tint = CelestialTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SheetPill("Dignity: ${report.lordDignity}", dignityColor(report.lordDignity))
                    SheetPill(report.lordFunctionalNature, functionalColor(report.lordFunctionalNature))
                    if (report.lordRetrograde) SheetPill("Retrograde ℞", DoshaCoral)
                    if (report.lordCombust) SheetPill("Combust", SaffronFlame)
                    if (report.lordVargottama) SheetPill("Vargottama", AuspiciousEmerald)
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = report.lordFunctionalNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistLavender
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = report.lordCombinedReading,
                    style = MaterialTheme.typography.bodyMedium,
                    color = StarlightCream
                )

                // Expanded Lord Placement Deep Chain (Dispositor, Parivartana, Co-tenants, D1/D9)
                report.lordDeepDetail?.let { deep ->
                    Spacer(modifier = Modifier.height(10.dp))
                    deep.parivartanaNote?.let { pari ->
                        Surface(
                            color = AuspiciousEmerald.copy(alpha = 0.12f),
                            border = BorderStroke(1.2.dp, AuspiciousEmerald.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("house_parivartana_banner")
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "★ Parivartana Yoga (Mutual Sign Exchange)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AuspiciousEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(text = pari, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Surface(
                        color = Color(0xFFF6FBF9),
                        border = BorderStroke(1.dp, CelestialTeal.copy(alpha = 0.35f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(11.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Dispositor Chain (Final Key-Holder)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CelestialTeal,
                                    fontWeight = FontWeight.Bold
                                )
                                SheetPill(
                                    text = "${deep.dispositorName} → H${deep.dispositorHouse}",
                                    color = CelestialTeal,
                                    onClick = { onTapPlanet(deep.dispositorName) }
                                )
                            }
                            Text(
                                text = deep.dispositorSummary,
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightCream
                            )
                            deep.secondaryHouseBridge?.let { bridge ->
                                LabeledReading("Dual-House Bridge", bridge, BrightGold)
                            }
                            deep.coTenantSummary?.let { co ->
                                LabeledReading("Company With Lord (${deep.coTenantsWithLord.joinToString(", ")})", co, LotusRose)
                            }
                            deep.aspectsOnLordSummary?.let { asp ->
                                LabeledReading("Aspects Watching Lord", asp, AntiqueGold)
                            }
                            deep.d9ComparisonNote?.let { d9 ->
                                LabeledReading("D1 vs D9 Maturity", d9, AuspiciousEmerald)
                            }
                            LabeledReading("How It Unfolds in Real Life", deep.realLifeUnfolding, CelestialTeal)
                        }
                    }
                }
            }

            // Planets Sitting Inside This House (or Empty House Note)
            SheetSectionCard(
                title = "Planets Placed in House ${report.house} (${report.occupants.size})",
                icon = Icons.Outlined.AutoAwesome,
                accent = SaffronFlame
            ) {
                if (report.occupants.isEmpty()) {
                    Surface(
                        color = Color(0xFFFFF8EC),
                        border = BorderStroke(1.dp, SubtleGoldBorder),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Empty House (Khali Bhava)",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = report.emptyHouseNote.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightCream
                            )
                        }
                    }
                } else {
                    report.occupants.forEach { occ ->
                        Surface(
                            color = Color(0xFFFAF9FD),
                            border = BorderStroke(1.dp, SubtleGoldBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onTapPlanet(occ.name) }
                                .testTag("tap_house_planet_${occ.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        PlanetOrbBadge(occ.name, 34.dp)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(
                                                text = "${occ.name}${if (occ.retrograde) " ℞" else ""} · ${occ.signName} ${occ.formattedDegree}",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = StarlightCream,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = occ.nakshatraSummary,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MoonSilver
                                            )
                                        }
                                    }
                                    Text(
                                        text = "Details →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SaffronFlame,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SheetPill(occ.dignity, dignityColor(occ.dignity))
                                    SheetPill(occ.functionalNature, functionalColor(occ.functionalNature))
                                    if (occ.combust) SheetPill("Combust", SaffronFlame)
                                    if (occ.vargottama) SheetPill("Vargottama", AuspiciousEmerald)
                                    occ.karakaBadge?.let { SheetPill(it, LotusRose) }
                                }

                                LabeledReading("Kya result dega", occ.result, BrightGold)
                                LabeledReading("Kaise dega", occ.how, CelestialTeal)
                                LabeledReading("Balance / Caution", occ.caution, DoshaCoral)
                            }
                        }
                    }
                }
            }

            // Conjunctions (Yuti Phala)
            if (report.conjunctions.isNotEmpty()) {
                SheetSectionCard(
                    title = "Conjunctions (Yuti Phala) Inside H${report.house}",
                    icon = Icons.Outlined.Groups,
                    accent = LotusRose
                ) {
                    report.stelliumNote?.let { note ->
                        Surface(
                            color = SaffronFlame.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, SaffronFlame.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = note,
                                style = MaterialTheme.typography.bodySmall,
                                color = StarlightCream,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                    report.conjunctions.forEach { y ->
                        Surface(
                            color = Color(0xFFFFF8FC),
                            border = BorderStroke(1.dp, LotusRose.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${y.planetA} + ${y.planetB} · ${y.yogaName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = StarlightCream,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    y.closenessLabel?.let {
                                        SheetPill(it, if (y.isCombustPair) DoshaCoral else AntiqueGold)
                                    }
                                    val relCol = when (y.relationship) {
                                        "Natural Friends" -> AuspiciousEmerald
                                        "Natural Tension" -> DoshaCoral
                                        else -> CelestialTeal
                                    }
                                    SheetPill(y.relationship, relCol)
                                    if (y.captainPlanet.isNotBlank()) {
                                        SheetPill("Lead: ${y.captainPlanet}", BrightGold)
                                    }
                                }
                                LabeledReading("Combined result", y.combinedResult, LotusRose)
                                if (y.houseContextNote.isNotBlank()) {
                                    LabeledReading("Inside H${report.house} real life", y.houseContextNote, CelestialTeal)
                                }
                                if (y.activationTiming.isNotBlank()) {
                                    LabeledReading("When it triggers", y.activationTiming, BrightGold)
                                }
                                LabeledReading("Watch out", y.watchOut, DoshaCoral)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SheetPill("Open ${y.planetA}", BrightGold, onClick = { onTapPlanet(y.planetA) })
                                    SheetPill("Open ${y.planetB}", CelestialTeal, onClick = { onTapPlanet(y.planetB) })
                                }
                            }
                        }
                    }
                }
            }

            // Mutual Aspects (Paraspara Drishti) — 2-way planetary exchanges!
            if (report.mutualAspects.isNotEmpty()) {
                SheetSectionCard(
                    title = "Mutual Aspects (Paraspara Drishti · ${report.mutualAspects.size})",
                    icon = Icons.Outlined.Hub,
                    accent = CelestialTeal
                ) {
                    Text(
                        text = "When two planets directly gaze back at each other, they form a living two-way bridge across their houses in real life.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonSilver
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    report.mutualAspects.forEach { m ->
                        val relCol = when (m.relationship) {
                            "Natural Friends" -> AuspiciousEmerald
                            "Natural Tension" -> DoshaCoral
                            else -> CelestialTeal
                        }
                        Surface(
                            color = Color(0xFFF3FBF9),
                            border = BorderStroke(1.dp, relCol.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .testTag("mutual_aspect_${m.planetA.lowercase()}_${m.planetB.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "${m.planetA} (H${m.houseA}) ↔ ${m.planetB} (H${m.houseB}) · ${m.aspectFromAToB}th/${m.aspectFromBToA}th",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StarlightCream,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = m.yogaTitle,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrightGold,
                                    fontWeight = FontWeight.SemiBold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    SheetPill(m.relationship, relCol)
                                    if (m.isOpposition) SheetPill("Direct Axis", SaffronFlame)
                                    if (m.involvesHouseLord) SheetPill("Links H${report.house} Lord", CelestialTeal)
                                }
                                LabeledReading("Real-life exchange", m.realLifeDynamic, CelestialTeal)
                                LabeledReading("How to master it", m.masteryTip, BrightGold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SheetPill("Open ${m.planetA}", BrightGold, onClick = { onTapPlanet(m.planetA) })
                                    SheetPill("Open ${m.planetB}", CelestialTeal, onClick = { onTapPlanet(m.planetB) })
                                }
                            }
                        }
                    }
                }
            }

            // Aspects (Graha Drishti) Falling on This House
            SheetSectionCard(
                title = "Incoming Aspects (Drishti) on H${report.house} (${report.aspects.size})",
                icon = Icons.Outlined.Visibility,
                accent = AntiqueGold
            ) {
                if (report.aspects.isEmpty()) {
                    Text(
                        text = "Is house par koi planetary aspect nahi pad raha — iska result zyada pure aur direct tarike se Lord (${report.lordName}) aur occupants se milega.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonSilver
                    )
                } else {
                    report.aspects.forEach { a ->
                        val toneCol = when {
                            a.toneLabel.contains("Supportive") || a.toneLabel.contains("Constructive") -> AuspiciousEmerald
                            a.toneLabel.contains("Disciplining") -> DoshaCoral
                            else -> AntiqueGold
                        }
                        Surface(
                            color = Color(0xFFFFFCF4),
                            border = BorderStroke(1.dp, SubtleGoldBorder),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { onTapPlanet(a.planet) }
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        PlanetOrbBadge(a.planet, 28.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = "${a.planet} (${a.aspectNumber}th Drishti from H${a.fromHouse})",
                                                style = MaterialTheme.typography.titleSmall,
                                                color = StarlightCream,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (a.aspectorRoleSummary.isNotBlank()) {
                                                Text(
                                                    text = a.aspectorRoleSummary,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MistLavender
                                                )
                                            }
                                        }
                                    }
                                    Text("Tap", style = MaterialTheme.typography.labelSmall, color = BrightGold)
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    SheetPill(a.toneLabel, toneCol)
                                    SheetPill("From H${a.fromHouse}", CelestialTeal, onClick = { onNavigateHouse(a.fromHouse) })
                                }
                                if (a.isDualTraditionNode) {
                                    Text(
                                        text = "Note: Rahu/Ketu 5th/9th Drishti modern/extended tradition hai (strict Parashari mein node aspect debate hai).",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistLavender
                                    )
                                }
                                Text(
                                    text = a.houseEffect,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StarlightCream
                                )
                                a.occupantEffects.forEach { eff ->
                                    Text(
                                        text = "• $eff",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoonSilver
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Outgoing Aspect Web (Where planets sitting in H# cast their gaze)
            if (report.outgoingAspects.isNotEmpty()) {
                SheetSectionCard(
                    title = "Outgoing Aspects From H${report.house} Planets",
                    icon = Icons.AutoMirrored.Outlined.ArrowForward,
                    accent = SaffronFlame
                ) {
                    Text(
                        text = "Tap any house chip below to follow where H${report.house}'s planets send their real-life influence.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonSilver
                    )
                    FlowRow(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        report.outgoingAspects.forEach { o ->
                            val occSuffix = if (o.targetOccupants.isNotEmpty()) " (${o.targetOccupants.joinToString(",")})" else ""
                            SheetPill(
                                text = "${o.fromPlanet} ${o.aspectNumber}th → H${o.targetHouse}$occSuffix",
                                color = SaffronFlame,
                                onClick = { onNavigateHouse(o.targetHouse) }
                            )
                        }
                    }
                }
            }

            // Ask Guruji Button
            Button(
                onClick = { onAskGuruji(report.gurujiPrompt) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sheet_ask_guruji_house_button")
            ) {
                Icon(Icons.Outlined.Psychology, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ask Guruji Deep Analysis · ${report.chartLabel} H${report.house}", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlanetDetailBottomSheet(
    report: PlanetReadingReport,
    backToHouseLabel: String?,
    onBackToHouse: (() -> Unit)?,
    onDismiss: () -> Unit,
    onTapHouse: (Int) -> Unit,
    onTapPlanet: (String) -> Unit,
    onAskGuruji: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFFFFFFF),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(AntiqueGold.copy(alpha = 0.4f))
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
                if (backToHouseLabel != null && onBackToHouse != null) {
                    Surface(
                        color = RoyalPlum,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onBackToHouse() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, null, tint = BrightGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(backToHouseLabel, style = MaterialTheme.typography.labelMedium, color = BrightGold, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Surface(
                        color = RoyalPlum,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "${report.chartLabel} · Planet Dossier",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close planet sheet", tint = MoonSilver)
                }
            }

            // Hero Header
            Surface(
                color = RoyalPlum,
                border = BorderStroke(1.2.dp, AntiqueGold.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFF8EC), Color(0xFFFFFFFF), Color(0xFFF3FBF9))
                            )
                        )
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PlanetOrbBadge(report.name, 48.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${report.name} (${report.sanskrit})${if (report.retrograde) " ℞" else ""}",
                                style = MaterialTheme.typography.titleLarge,
                                color = StarlightCream,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${report.signName} (${report.signSanskrit}) · H${report.placedHouse} · ${report.formattedDegree}",
                                style = MaterialTheme.typography.bodySmall,
                                color = BrightGold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = report.nakshatraSummary,
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonSilver
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        SheetPill(report.dignity, dignityColor(report.dignity))
                        SheetPill(report.functionalNature, functionalColor(report.functionalNature))
                        if (report.retrograde) SheetPill("Retrograde", DoshaCoral)
                        if (report.combust) SheetPill("Combust", SaffronFlame)
                        if (report.vargottama) SheetPill("Vargottama", AuspiciousEmerald)
                        report.karakaBadge?.let { SheetPill(it, LotusRose) }
                    }
                    Text(
                        text = "Core domain: ${report.coreTheme}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MoonSilver
                    )
                }
            }

            // Timing & Activation (Maturation Age + Vimshottari)
            SheetSectionCard(
                title = "Timing & Life Activation",
                icon = Icons.Outlined.Schedule,
                accent = SaffronFlame
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatTile("Maturation Age", "~${report.maturationAge} yrs", SaffronFlame, Modifier.weight(0.9f))
                    StatTile("Mahadasha", report.dashaPeriodLabel, CelestialTeal, Modifier.weight(1.3f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                SheetPill(
                    text = report.dashaTimingStatus,
                    color = if (report.dashaTimingStatus.contains("NOW")) AuspiciousEmerald else BrightGold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = report.timingExplanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = StarlightCream
                )
            }

            // Placement Delivery
            SheetSectionCard(
                title = "${report.name} in H${report.placedHouse} (${report.signName}) — Real-Life Reading",
                icon = Icons.Outlined.AutoAwesome,
                accent = BrightGold
            ) {
                Text(text = report.dignityExplanation, style = MaterialTheme.typography.bodySmall, color = MistLavender)
                Spacer(modifier = Modifier.height(4.dp))
                LabeledReading("Kya result dega", report.houseResult, BrightGold)
                LabeledReading("Kaise dega", report.houseHow, CelestialTeal)
                LabeledReading("Balance / Caution", report.houseCaution, DoshaCoral)
            }

            // House Rulership (Bhavesha Phala)
            if (report.ruledHouses.isNotEmpty()) {
                SheetSectionCard(
                    title = "Houses Ruled by ${report.name}",
                    icon = Icons.Outlined.Hub,
                    accent = CelestialTeal
                ) {
                    Text(
                        text = report.functionalNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistLavender
                    )
                    report.ruledHouses.forEach { rh ->
                        Surface(
                            color = Color(0xFFF3FBF9),
                            border = BorderStroke(1.dp, CelestialTeal.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { onTapHouse(rh.house) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "H${rh.house} (${rh.signName}) · ${rh.houseTitle}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CelestialTeal,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("Open →", style = MaterialTheme.typography.labelSmall, color = CelestialTeal)
                                }
                                Text(text = rh.bhaveshaReading, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                            }
                        }
                    }
                }
            }

            // Conjunctions
            if (report.conjunctions.isNotEmpty()) {
                SheetSectionCard(
                    title = "Conjunctions (Yuti) With ${report.name}",
                    icon = Icons.Outlined.Groups,
                    accent = LotusRose
                ) {
                    report.conjunctions.forEach { y ->
                        val partner = if (y.planetA == report.name) y.planetB else y.planetA
                        Surface(
                            color = Color(0xFFFFF8FC),
                            border = BorderStroke(1.dp, LotusRose.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable { onTapPlanet(partner) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${y.planetA} + ${y.planetB} · ${y.yogaName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = StarlightCream,
                                    fontWeight = FontWeight.Bold
                                )
                                y.closenessLabel?.let { SheetPill(it, if (y.isCombustPair) DoshaCoral else AntiqueGold) }
                                Text(y.combinedResult, style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                                Text("Caution: ${y.watchOut}", style = MaterialTheme.typography.labelSmall, color = DoshaCoral)
                            }
                        }
                    }
                }
            }

            // Aspects Cast & Received
            SheetSectionCard(
                title = "Graha Drishti (Aspects Cast & Received)",
                icon = Icons.Outlined.Visibility,
                accent = AntiqueGold
            ) {
                Text(
                    text = "${report.name} Aspects These Houses (tap to inspect):",
                    style = MaterialTheme.typography.labelMedium,
                    color = BrightGold,
                    fontWeight = FontWeight.Bold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    report.aspectsCast.forEach { ac ->
                        val occTag = if (ac.occupants.isNotEmpty()) " (${ac.occupants.joinToString("/")})" else ""
                        SheetPill(
                            text = "H${ac.targetHouse} · ${ac.aspectNumber}th$occTag",
                            color = if (ac.isDualTraditionNode) MistLavender else AntiqueGold,
                            onClick = { onTapHouse(ac.targetHouse) }
                        )
                    }
                }
                if (report.aspectsReceived.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Aspected By:",
                        style = MaterialTheme.typography.labelMedium,
                        color = CelestialTeal,
                        fontWeight = FontWeight.Bold
                    )
                    report.aspectsReceived.forEach { ar ->
                        Text(
                            text = "• ${ar.houseEffect} (from H${ar.fromHouse}, ${ar.aspectNumber}th Drishti)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTapPlanet(ar.planet) }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // Shadbala + Practical Upayas
            SheetSectionCard(
                title = "Strength & Traditional Remedies",
                icon = Icons.Outlined.Spa,
                accent = AuspiciousEmerald
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Shadbala Strength Estimate", style = MaterialTheme.typography.labelMedium, color = StarlightCream)
                    Text("${report.shadbalaPercent}%", style = MaterialTheme.typography.labelLarge, color = AuspiciousEmerald, fontWeight = FontWeight.Bold)
                }
                LinearProgressIndicator(
                    progress = { (report.shadbalaPercent / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = AuspiciousEmerald,
                    trackColor = MidnightNavy.copy(alpha = 0.08f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text("Gemstone: ${report.gemstoneSummary}", style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                Text("Mantra (${report.day}): ${report.mantra}", style = MaterialTheme.typography.bodySmall, color = BrightGold)
                Text("Remedy: ${report.remedySummary}", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
            }

            Button(
                onClick = { onAskGuruji(report.gurujiPrompt) },
                colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = Color.White),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sheet_ask_guruji_planet_button")
            ) {
                Icon(Icons.Outlined.Psychology, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ask Guruji About ${report.name} in ${report.chartLabel}", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
private fun SheetSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    Surface(
        color = Color.White,
        border = BorderStroke(1.dp, SubtleGoldBorder),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = StarlightCream,
                    fontWeight = FontWeight.Bold
                )
            }
            content()
        }
    }
}

@Composable
private fun LabeledReading(label: String, body: String, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = StarlightCream
        )
    }
}

@Composable
private fun PlanetOrbBadge(planetName: String, sizeDp: androidx.compose.ui.unit.Dp) {
    val meta = AstroConstants.GRAHAS[planetName]
    val primary = PLANET_ORBIT_SPECS[planetName]?.primaryColor ?: AntiqueGold
    val secondary = PLANET_ORBIT_SPECS[planetName]?.secondaryColor ?: SaffronFlame
    Box(
        modifier = Modifier
            .size(sizeDp)
            .clip(CircleShape)
            .background(Brush.radialGradient(listOf(primary, secondary)))
            .border(1.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = meta?.glyph ?: planetName.take(1),
            fontSize = (sizeDp.value * 0.48f).sp,
            color = Color(0xFF1A1538),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun SheetPill(
    text: String,
    color: Color,
    onClick: (() -> Unit)? = null
) {
    Surface(
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(10.dp),
        modifier = if (onClick != null) {
            Modifier
                .minimumInteractiveComponentSize()
                .clickable { onClick() }
        } else {
            Modifier
        }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MistLavender)
            Text(value, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}

private fun dignityColor(dignity: String): Color = when (dignity) {
    "Exalted", "Own Sign" -> AuspiciousEmerald
    "Friendly" -> CelestialTeal
    "Debilitated", "Enemy" -> DoshaCoral
    else -> AntiqueGold
}

private fun functionalColor(fn: String): Color = when {
    fn.contains("Yogakaraka") || fn.contains("Lagna Lord") -> AuspiciousEmerald
    fn.contains("Benefic") -> CelestialTeal
    fn.contains("Malefic") -> DoshaCoral
    else -> BrightGold
}

private fun groupAccentColor(group: String): Color = when (group) {
    "Kendra" -> AntiqueGold
    "Trikona" -> AuspiciousEmerald
    "Dusthana" -> DoshaCoral
    "Upachaya" -> CelestialTeal
    "Maraka" -> LotusRose
    else -> BrightGold
}
