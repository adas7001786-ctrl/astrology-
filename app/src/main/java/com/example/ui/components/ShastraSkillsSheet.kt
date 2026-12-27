package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.example.astro.JyotishSkillLibrary
import com.example.astro.JyotishSkillPack
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AuspiciousEmerald
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.DoshaCoral
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.SubtleGoldBorder

/**
 * Interactive Classical Jyotish Skill & Grantha Library Explorer Sheet.
 * Lets users inspect every structured Skill Pack distilled from classical treatises
 * that powers Guruji AI's topic-routed reasoning, and launch a consultation with any skill.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ShastraSkillsSheet(
    onDismiss: () -> Unit,
    onAskGurujiWithSkill: (String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedTradition by remember { mutableStateOf("All") }
    var expandedId by remember { mutableStateOf<String?>("marriage_harmony") }

    val traditions = remember {
        listOf("All", "Parashari", "Jaimini", "BNN", "Tajaka", "Prashna", "Lal Kitab", "Ayurjyotisha")
    }
    val filteredPacks = remember(searchQuery, selectedTradition) {
        JyotishSkillLibrary.search(searchQuery, selectedTradition)
    }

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
                    .background(AntiqueGold.copy(alpha = 0.42f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Surface(
                        color = RoyalPlum,
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.MenuBook,
                            contentDescription = null,
                            tint = BrightGold,
                            modifier = Modifier.padding(8.dp).size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Shastra Skills Library",
                            style = MaterialTheme.typography.titleLarge,
                            color = StarlightCream,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${JyotishSkillLibrary.SKILL_PACKS.size} AI Skill Packs · ${JyotishSkillLibrary.CLASSICAL_CANON_COUNT}+ Classical Grantha Principles",
                            style = MaterialTheme.typography.labelSmall,
                            color = CelestialTeal
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close skills library", tint = MoonSilver)
                }
            }

            // Honest architecture note banner
            Surface(
                color = Color(0xFFFFF8EC),
                border = BorderStroke(1.dp, SubtleGoldBorder),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Guruji AI uses live Skill Conditioning: for each question, ONLY the matching classical rule-pack below is injected into its reasoning — keeping readings sharp, authentic, and clutter-free.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonSilver,
                    modifier = Modifier.padding(10.dp)
                )
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search grantha, rule, or topic (e.g. Jaimini, D10, Lal Kitab)") },
                leadingIcon = { Icon(Icons.Outlined.Search, null, tint = AntiqueGold) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("skills_search_input")
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(traditions) { t ->
                    val active = t == selectedTradition
                    FilterChip(
                        selected = active,
                        onClick = { selectedTradition = t },
                        label = { Text(t) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AntiqueGold,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFFF7F6FB),
                            labelColor = StarlightCream
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredPacks, key = { it.id }) { pack ->
                    SkillPackCard(
                        pack = pack,
                        expanded = expandedId == pack.id,
                        onToggle = { expandedId = if (expandedId == pack.id) null else pack.id },
                        onAsk = {
                            onAskGurujiWithSkill(pack.samplePrompt, pack.title.substringBefore(","))
                        }
                    )
                }
                item { Spacer(modifier = Modifier.height(22.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SkillPackCard(
    pack: JyotishSkillPack,
    expanded: Boolean,
    onToggle: () -> Unit,
    onAsk: () -> Unit
) {
    Surface(
        color = Color.White,
        border = BorderStroke(
            width = if (expanded) 1.4.dp else 1.dp,
            color = if (expanded) AntiqueGold else SubtleGoldBorder
        ),
        shape = RoundedCornerShape(16.dp),
        shadowElevation = if (expanded) 3.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .testTag("skill_pack_card_${pack.id}")
    ) {
        Column(
            modifier = Modifier
                .background(
                    if (expanded) {
                        Brush.verticalGradient(listOf(Color(0xFFFFFBF2), Color.White))
                    } else {
                        Brush.verticalGradient(listOf(Color.White, Color.White))
                    }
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
                        text = pack.tradition.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CelestialTeal,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = pack.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = StarlightCream,
                        fontWeight = FontWeight.Bold
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                    contentDescription = if (expanded) "Collapse skill pack" else "Expand skill pack",
                    tint = BrightGold
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                pack.sourceGranthas.take(3).forEach { g ->
                    Surface(
                        color = AntiqueGold.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = g.substringBefore(" ("),
                            style = MaterialTheme.typography.labelSmall,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "CORE PREDICTIVE SUTRAS",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold
                    )
                    pack.coreRules.forEach { rule ->
                        Text("• $rule", style = MaterialTheme.typography.bodySmall, color = StarlightCream)
                    }

                    Text(
                        text = "AI REASONING CHECKLIST",
                        style = MaterialTheme.typography.labelSmall,
                        color = CelestialTeal,
                        fontWeight = FontWeight.Bold
                    )
                    pack.decisionChecklist.forEach { step ->
                        Text("→ $step", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                    }

                    if (pack.exceptionsAndNuances.isNotEmpty()) {
                        Text(
                            text = "EXCEPTIONS & NUANCES",
                            style = MaterialTheme.typography.labelSmall,
                            color = DoshaCoral,
                            fontWeight = FontWeight.Bold
                        )
                        pack.exceptionsAndNuances.forEach { ex ->
                            Text("⚠ $ex", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        }
                    }

                    Button(
                        onClick = onAsk,
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronFlame, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("ask_with_skill_${pack.id}")
                    ) {
                        Icon(Icons.Outlined.Psychology, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ask Guruji With This Skill", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
