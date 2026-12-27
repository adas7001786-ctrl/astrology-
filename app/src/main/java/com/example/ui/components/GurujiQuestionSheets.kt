package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.astro.AstroConstants
import com.example.astro.ComputedKundali
import com.example.astro.GurujiIntelligenceEngine
import com.example.astro.GurujiMethodologyConfig
import com.example.astro.GurujiQuestionBank
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.SoftAura
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.SubtleGoldBorder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestionMasterlistSheet(
    onSelectQuestion: (question: String, topic: String) -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var selectedSectionIdx by remember { mutableIntStateOf(0) } // 0 = All or section 1..20

    val filtered = remember(search, selectedSectionIdx) {
        val q = search.trim()
        val base = if (selectedSectionIdx == 0) {
            GurujiQuestionBank.sections
        } else {
            GurujiQuestionBank.sections.filter { it.number == selectedSectionIdx }
        }
        if (q.isEmpty()) base else base.mapNotNull { sec ->
            val hits = sec.questions.filter { it.contains(q, ignoreCase = true) }
            if (hits.isNotEmpty() || sec.title.contains(q, ignoreCase = true)) {
                sec.copy(questions = if (hits.isNotEmpty()) hits else sec.questions)
            } else {
                null
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MidnightNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.AutoAwesome, null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Guruji Question Masterlist",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold
                    )
                    Text(
                        text = "20 Domains · ${GurujiQuestionBank.TOTAL_MASTERLIST_COUNT}-Q Life Framework · Tap any question to consult",
                        style = MaterialTheme.typography.labelSmall,
                        color = MistLavender
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search marriage, career, wealth, abroad…", color = MistLavender) },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = AntiqueGold) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AntiqueGold,
                    unfocusedBorderColor = SubtleGoldBorder,
                    focusedContainerColor = SoftAura.copy(alpha = 0.45f),
                    unfocusedContainerColor = SoftAura.copy(alpha = 0.35f),
                    focusedTextColor = StarlightCream,
                    unfocusedTextColor = StarlightCream
                ),
                modifier = Modifier.fillMaxWidth().testTag("masterlist_search_input")
            )
            Spacer(modifier = Modifier.height(8.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    val active = selectedSectionIdx == 0
                    Surface(
                        color = if (active) AntiqueGold else SoftAura,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { selectedSectionIdx = 0 }
                    ) {
                        Text(
                            text = "All 20",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else StarlightCream,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
                items(GurujiQuestionBank.sections, key = { it.number }) { sec ->
                    val active = selectedSectionIdx == sec.number
                    Surface(
                        color = if (active) SaffronFlame else SoftAura,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { selectedSectionIdx = sec.number }
                    ) {
                        Text(
                            text = "${sec.number}. ${sec.title.substringBefore(",").substringBefore(" &")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else StarlightCream,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                items(filtered, key = { it.number }) { sec ->
                    VedicCard(
                        containerColor = RoyalPlum.copy(alpha = 0.7f),
                        borderColor = SubtleGoldBorder
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${sec.number}. ${sec.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${sec.totalInMasterlist} Qs",
                                style = MaterialTheme.typography.labelSmall,
                                color = CelestialTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "Engine Mapping: ${sec.chartFocus}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistLavender
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        sec.questions.forEachIndexed { idx, q ->
                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, SubtleGoldBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable {
                                        onSelectQuestion(q, sec.title.substringBefore(",").substringBefore(" "))
                                        onDismiss()
                                    }
                            ) {
                                Text(
                                    text = "${idx + 1}. $q",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = StarlightCream,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MethodologyRulesSheet(
    activeKundali: ComputedKundali,
    config: GurujiMethodologyConfig,
    onUpdateConfig: (GurujiMethodologyConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val d9 = remember(activeKundali) { activeKundali.divisionalPlacements(9) }
    val d9Lagna = d9["Lagna"]?.let { AstroConstants.RASHIS[it].english } ?: "—"
    val dk = remember(activeKundali) { GurujiIntelligenceEngine.computeDarakaraka(activeKundali) }
    val ul = remember(activeKundali) { GurujiIntelligenceEngine.computeUpapadaLagna(activeKundali) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MidnightNavy
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.VerifiedUser, null, tint = CelestialTeal, modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Verified Chart & Consultation Rules", style = MaterialTheme.typography.titleLarge, color = BrightGold)
                    Text("Engine 1 & Engine 5 Memory Consistency Snapshot", style = MaterialTheme.typography.labelSmall, color = MistLavender)
                }
            }

            VedicCard(containerColor = RoyalPlum, borderColor = SubtleGoldBorder) {
                Text("Active Verified Kundali Facts", style = MaterialTheme.typography.titleSmall, color = BrightGold, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("• ${activeKundali.chart.name} · ${activeKundali.chart.ayanamsha} (Whole-Sign Parashari)", style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                Text("• D1 Lagna: ${activeKundali.lagnaName} | D9 Lagna: $d9Lagna", style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                Text("• Active Timing: ${activeKundali.currentMahadasha} MD / ${activeKundali.currentAntardasha} AD / ${activeKundali.currentPratyantardasha} PD", style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                Text("• Jaimini (Separate): AK = ${activeKundali.atmakaraka} | DK = ${dk?.name ?: "—"} | UL = $ul", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
            }

            HorizontalDivider(color = SubtleGoldBorder)

            RuleToggleRow(
                title = "Exclude Chandra Lagna in Marriage",
                subtitle = "Rely on D1 + D9 + DK + UL without Chandra Kundali.",
                checked = config.excludeChandraLagnaInMarriage,
                onToggle = { onUpdateConfig(config.copy(excludeChandraLagnaInMarriage = it)) }
            )
            RuleToggleRow(
                title = "Strict Transit Aspects Only",
                subtitle = "Jupiter 5/7/9 & Saturn 3/7/10; NO Rahu-Ketu aspects.",
                checked = config.strictJupiterSaturnTransitsOnly,
                onToggle = { onUpdateConfig(config.copy(strictJupiterSaturnTransitsOnly = it)) }
            )
            RuleToggleRow(
                title = "Include Jaimini as Supporting System",
                subtitle = "Compare AK, DK & UL separately from Parashari.",
                checked = config.includeJaiminiAsSupporting,
                onToggle = { onUpdateConfig(config.copy(includeJaiminiAsSupporting = it)) }
            )
            RuleToggleRow(
                title = "Keep KP Separate",
                subtitle = "Do not mix KP sub-lords unless specifically requested.",
                checked = config.keepKpSeparate,
                onToggle = { onUpdateConfig(config.copy(keepKpSeparate = it)) }
            )
            RuleToggleRow(
                title = "Label Retrograde Convention",
                subtitle = "Explain dual-house reading as a chosen convention.",
                checked = config.useRetrogradeDualConvention,
                onToggle = { onUpdateConfig(config.copy(useRetrogradeDualConvention = it)) }
            )
            RuleToggleRow(
                title = "Keep Shadbala Optional",
                subtitle = "Do not use Shadbala as the central deciding factor.",
                checked = config.avoidShadbalaAsDecider,
                onToggle = { onUpdateConfig(config.copy(avoidShadbalaAsDecider = it)) }
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun RuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = StarlightCream, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MistLavender)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CelestialTeal
            )
        )
    }
}
