package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.astro.AstroConstants
import com.example.astro.AstroTool
import com.example.astro.AstroToolsCatalog
import com.example.astro.ComputedKundali
import com.example.astro.PanchangInfo
import com.example.astro.ToolCategory
import com.example.astro.ToolVisualKind
import com.example.astro.VedicEphemeris
import com.example.ui.components.AspectMatrixView
import com.example.ui.components.AshtakavargaChartCanvas
import com.example.ui.components.LoShuGridCard
import com.example.ui.components.LuckyWallpaperPreview
import com.example.ui.components.NorthIndianKundaliCanvas
import com.example.ui.components.ShadbalaPowerBars
import com.example.ui.components.SudarshanChakraCanvas
import com.example.ui.components.VedicCard
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.DoshaCoral
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.TempleSlate
import com.example.ui.theme.VoidIndigo
import com.example.viewmodel.AiLoadState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsScreen(
    activeKundali: ComputedKundali,
    panchang: PanchangInfo,
    selectedTool: AstroTool?,
    aiToolState: AiLoadState<String>,
    onOpenTool: (AstroTool) -> Unit,
    onCloseTool: () -> Unit,
    onRunAiReading: (String) -> Unit,
    onSaveReading: (String, String, String, String) -> Unit,
    gridState: LazyGridState = rememberLazyGridState(),
    contentPadding: PaddingValues
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ToolCategory?>(null) }
    var kpHoraryNumber by remember { mutableIntStateOf(108) }
    var kuaIsMale by remember { mutableStateOf(true) }
    val haptic = LocalHapticFeedback.current

    val categoryCounts = remember {
        AstroToolsCatalog.ALL_TOOLS.groupingBy { it.category }.eachCount()
    }

    val filteredTools = remember(query, selectedCategory) {
        AstroToolsCatalog.ALL_TOOLS.filter { tool ->
            val catOk = selectedCategory == null || tool.category == selectedCategory
            val qOk = query.isBlank() ||
                tool.title.contains(query, ignoreCase = true) ||
                tool.subtitle.contains(query, ignoreCase = true) ||
                tool.category.label.contains(query, ignoreCase = true)
            catOk && qOk
        }
    }

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Adaptive(minSize = 158.dp),
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 28.dp,
            start = 16.dp,
            end = 16.dp
        ),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Calculator Hub", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
                        Text(
                            "${AstroToolsCatalog.ALL_TOOLS.size} Vedic tools, charts & standalone analyses · live from your Kundali",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver
                        )
                    }
                    MiniBadge("${filteredTools.size} / ${AstroToolsCatalog.ALL_TOOLS.size}", AntiqueGold)
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search 189 tools: KP, Yogini, Lo Shu…", color = MistLavender) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null, tint = AntiqueGold) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { query = "" }) {
                                Icon(Icons.Outlined.Close, "Clear search", tint = MistLavender)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold,
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.25f),
                        focusedContainerColor = TempleSlate,
                        unfocusedContainerColor = TempleSlate,
                        focusedTextColor = StarlightCream,
                        unfocusedTextColor = StarlightCream
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("tools_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null },
                            label = { Text("All (${AstroToolsCatalog.ALL_TOOLS.size})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AntiqueGold,
                                selectedLabelColor = VoidIndigo
                            )
                        )
                    }
                    items(ToolCategory.entries) { cat ->
                        val count = categoryCounts[cat] ?: 0
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text("${cat.label} ($count)") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cat.accent,
                                selectedLabelColor = VoidIndigo
                            ),
                            modifier = Modifier.testTag("cat_chip_${cat.name.lowercase()}")
                        )
                    }
                }
            }
        }

        items(filteredTools, key = { it.id }, contentType = { "tool_card" }) { tool ->
            val interactionSource = remember { MutableInteractionSource() }
            val pressed by interactionSource.collectIsPressedAsState()
            val scale by animateFloatAsState(
                targetValue = if (pressed) 0.965f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "toolCardScale"
            )
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = TempleSlate,
                shadowElevation = if (pressed) 0.5.dp else 1.5.dp,
                tonalElevation = 1.dp,
                border = BorderStroke(0.75.dp, tool.category.accent.copy(alpha = 0.22f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = tool.category.accent.copy(alpha = 0.2f)),
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onOpenTool(tool)
                        }
                    )
                    .testTag("tool_card_${tool.id}")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(tool.category.accent.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tool.icon, null, tint = tool.category.accent, modifier = Modifier.size(20.dp))
                        }
                        Text(
                            text = tool.category.label.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            color = tool.category.accent.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = tool.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = StarlightCream,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tool.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MistLavender,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }

    if (selectedTool != null) {
        val output = remember(selectedTool, activeKundali, panchang, kpHoraryNumber, kuaIsMale) {
            AstroToolsCatalog.evaluate(
                tool = selectedTool,
                kundali = activeKundali,
                panchang = panchang,
                kpHoraryNumber = kpHoraryNumber,
                kuaIsMale = kuaIsMale
            )
        }
        val numerology = remember(activeKundali) {
            VedicEphemeris.computeNumerology(
                activeKundali.chart.name,
                activeKundali.chart.birthYear.toInt(),
                activeKundali.chart.birthMonth.toInt(),
                activeKundali.chart.birthDay.toInt()
            )
        }

        ModalBottomSheet(
            onDismissRequest = onCloseTool,
            containerColor = MidnightNavy
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(selectedTool.category.accent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(selectedTool.icon, null, tint = selectedTool.category.accent, modifier = Modifier.size(22.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(selectedTool.category.label.uppercase(), style = MaterialTheme.typography.labelSmall, color = selectedTool.category.accent)
                        Text(selectedTool.title, style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                    }
                }

                // Interactive Controls for KP Horary 1–249 and Kua Gender
                if (output.visualKind == ToolVisualKind.KP_HORARY) {
                    VedicCard(containerColor = TempleSlate) {
                        Text("Pick Horary Seed Number (1–249)", style = MaterialTheme.typography.titleSmall, color = AntiqueGold)
                        Slider(
                            value = kpHoraryNumber.toFloat(),
                            onValueChange = { kpHoraryNumber = it.toInt().coerceIn(1, 249) },
                            valueRange = 1f..249f,
                            colors = SliderDefaults.colors(
                                thumbColor = AntiqueGold,
                                activeTrackColor = SaffronFlame
                            )
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = kpHoraryNumber.toString(),
                                onValueChange = { v ->
                                    v.filter(Char::isDigit).toIntOrNull()?.let { kpHoraryNumber = it.coerceIn(1, 249) }
                                },
                                label = { Text("Seed #") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(110.dp)
                            )
                            Text("Slide or enter any number 1–249 that comes to mind.", style = MaterialTheme.typography.bodySmall, color = MoonSilver)
                        }
                    }
                }

                if (output.visualKind == ToolVisualKind.KUA_GENDER) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = kuaIsMale,
                            onClick = { kuaIsMale = true },
                            label = { Text("Male Formula") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AntiqueGold, selectedLabelColor = VoidIndigo),
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = !kuaIsMale,
                            onClick = { kuaIsMale = false },
                            label = { Text("Female Formula") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = AntiqueGold, selectedLabelColor = VoidIndigo),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Live Rich Visual Canvas Widgets
                when (output.visualKind) {
                    ToolVisualKind.DIVISIONAL_CHART -> {
                        val d = output.divisor ?: 1
                        val divMap = remember(activeKundali, d) { activeKundali.divisionalPlacements(d) }
                        val lagnaS = divMap["Lagna"] ?: activeKundali.ascendantSign
                        val north = remember(divMap, lagnaS) {
                            val m = mutableMapOf<Int, MutableList<String>>()
                            divMap.filterKeys { it != "Lagna" }.forEach { (name, sIdx) ->
                                val h = ((sIdx - lagnaS + 12) % 12) + 1
                                m.getOrPut(h) { mutableListOf() }.add(AstroConstants.GRAHAS[name]?.code ?: name.take(2))
                            }
                            m
                        }
                        NorthIndianKundaliCanvas(
                            lagnaSignIndex = lagnaS,
                            housePlanets = north,
                            selectedHouse = 1,
                            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
                        )
                    }
                    ToolVisualKind.SUDARSHAN -> SudarshanChakraCanvas(kundali = activeKundali)
                    ToolVisualKind.LO_SHU -> LoShuGridCard(gridCounts = numerology.loShuGrid)
                    ToolVisualKind.ASHTAKAVARGA -> AshtakavargaChartCanvas(bindus = activeKundali.ashtakavargaByHouse, selectedHouse = null)
                    ToolVisualKind.SHADBALA -> VedicCard { ShadbalaPowerBars(shadbala = activeKundali.shadbalaPercent) }
                    ToolVisualKind.ASPECT_MATRIX -> VedicCard { AspectMatrixView(kundali = activeKundali) }
                    ToolVisualKind.LUCKY_WALLPAPER -> LuckyWallpaperPreview(
                        lagnaName = activeKundali.lagnaName,
                        moonSignName = activeKundali.moonSignName,
                        accent = selectedTool.category.accent
                    )
                    else -> Unit
                }

                VedicCard(containerColor = RoyalPlum.copy(alpha = 0.65f)) {
                    Text(output.headline, style = MaterialTheme.typography.titleLarge, color = StarlightCream)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        output.keyMetrics.forEach { (k, v) ->
                            Surface(
                                color = MidnightNavy,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(0.5.dp, AntiqueGold.copy(alpha = 0.3f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(k.uppercase(), style = MaterialTheme.typography.labelSmall, color = MistLavender)
                                    Text(v, style = MaterialTheme.typography.labelLarge, color = AntiqueGold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    output.details.forEach { line ->
                        Text(
                            text = "• $line",
                            style = MaterialTheme.typography.bodySmall,
                            color = MoonSilver,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Classical Reference: ${output.sourceBook}", style = MaterialTheme.typography.labelSmall, color = CelestialTeal)
                }

                // Deep AI Interpretation section
                when (aiToolState) {
                    is AiLoadState.Idle -> {
                        Button(
                            onClick = { onRunAiReading(output.aiPrompt) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("tool_ai_interpret_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = AntiqueGold, contentColor = VoidIndigo),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ask Guruji AI to Interpret", fontWeight = FontWeight.Bold)
                        }
                    }
                    is AiLoadState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = AntiqueGold, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Guruji is preparing your personalized interpretation…", color = MoonSilver, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    is AiLoadState.Streaming -> {
                        VedicCard(borderColor = SaffronFlame.copy(alpha = 0.5f)) {
                            Text("Guruji's Insight", style = MaterialTheme.typography.labelLarge, color = SaffronFlame)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(aiToolState.partialText, style = MaterialTheme.typography.bodyMedium, color = StarlightCream)
                        }
                    }
                    is AiLoadState.Ready -> {
                        VedicCard(borderColor = CelestialTeal.copy(alpha = 0.55f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Guruji's Insight", style = MaterialTheme.typography.titleSmall, color = CelestialTeal)
                                IconButton(
                                    onClick = {
                                        onSaveReading("tool", selectedTool.title, aiToolState.data, output.sourceBook)
                                    }
                                ) {
                                    Icon(Icons.Outlined.BookmarkBorder, "Save tool reading", tint = AntiqueGold)
                                }
                            }
                            Text(aiToolState.data, style = MaterialTheme.typography.bodyMedium, color = StarlightCream)
                        }
                    }
                    is AiLoadState.Error -> {
                        Text(aiToolState.message, color = DoshaCoral, style = MaterialTheme.typography.bodySmall)
                    }
                }

                OutlinedButton(
                    onClick = onCloseTool,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp)
                        .height(48.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}
