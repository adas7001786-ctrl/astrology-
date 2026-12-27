package com.example.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.graphics.Color
import com.example.astro.ComputedKundali
import com.example.astro.GurujiMethodologyConfig
import com.example.astro.JyotishSkillLibrary
import com.example.ui.components.ShastraSkillsSheet
import com.example.firebase.ChatMessage
import com.example.firebase.GurujiLanguage
import com.example.firebase.GurujiMode
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.offset
import kotlinx.coroutines.delay
import com.example.ui.components.GurujiAvatar
import com.example.ui.components.MethodologyRulesSheet
import com.example.ui.components.QuestionMasterlistSheet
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun GurujiChatScreen(
    activeKundali: ComputedKundali,
    messages: List<ChatMessage>,
    streamingState: AiLoadState<String>,
    language: GurujiLanguage,
    mode: GurujiMode,
    methodologyConfig: GurujiMethodologyConfig,
    thinkingStatus: String?,
    onSelectLanguage: (GurujiLanguage) -> Unit,
    onSelectMode: (GurujiMode) -> Unit,
    onUpdateMethodology: (GurujiMethodologyConfig) -> Unit,
    onSendMessage: (String, String?, Bitmap?) -> Unit,
    onOpenFullPrediction: () -> Unit,
    onClearChat: () -> Unit,
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var inputText by remember { mutableStateOf("") }
    var attachedBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showMasterlist by remember { mutableStateOf(false) }
    var showMethodology by remember { mutableStateOf(false) }
    var showSkills by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) { decodeAndScaleBitmap(context, uri, 1024) }
                if (decoded != null) attachedBitmap = decoded
            }
        }
    }

    val quickPrompts = remember(activeKundali) {
        listOf(
            "12-Month Forecast" to "Give me a detailed 12-month Vedic prediction covering career, wealth, love, health, and my golden time window using D1, D9, D10, Drishti, and active ${activeKundali.currentMahadasha}-${activeKundali.currentAntardasha}-${activeKundali.currentPratyantardasha} timing.",
            "Marriage Timing" to "Inspect my 7th house, 7th lord, Venus/Jupiter, D9 Navamsa, and active Dasha to predict marriage timing and partner nature.",
            "Career & Rise" to "Analyze my 10th house and D10 Dashamsha for my best career direction and growth window.",
            "Money Breakthrough" to "Analyze my 2nd, 5th, 9th, and 11th houses plus D2 Hora for income growth and wealth stability.",
            "Foreign Travel" to "Check my 9th, 12th, and 4th houses plus Rahu for foreign travel or settlement chances.",
            "Health & Energy" to "Read my 1st and 6th houses for daily vitality, stress triggers, and grounding habits.",
            "Upayas & Luck" to "Suggest gentle, practical Vedic Upayas for the key area I should focus on right now."
        )
    }

    LaunchedEffect(messages.size, streamingState) {
        val totalItems = messages.size + (if (streamingState is AiLoadState.Streaming || streamingState is AiLoadState.Loading) 1 else 0)
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems)
        }
    }

    val isBusy = streamingState is AiLoadState.Loading || streamingState is AiLoadState.Streaming
    val canSend = !isBusy && (inputText.isNotBlank() || attachedBitmap != null)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = contentPadding.calculateTopPadding(), bottom = contentPadding.calculateBottomPadding())
            .imePadding()
    ) {
        // Sleek Native Top Bar with Guruji portrait & active chart badge
        Surface(
            color = MidnightNavy.copy(alpha = 0.98f),
            tonalElevation = 2.dp,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GurujiAvatar(size = 44.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Acharya Vedant",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${activeKundali.chart.name} · ${activeKundali.lagnaName} Lagna · ${activeKundali.currentMahadasha.take(3)}/${activeKundali.currentAntardasha.take(3)}/${activeKundali.currentPratyantardasha.take(3)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = CelestialTeal
                        )
                    }
                    IconButton(
                        onClick = { showSkills = true },
                        modifier = Modifier.testTag("open_skills_library_button")
                    ) {
                        Icon(
                            Icons.Outlined.MenuBook,
                            contentDescription = "Shastra Skills Library",
                            tint = CelestialTeal
                        )
                    }
                    IconButton(
                        onClick = { showMethodology = true },
                        modifier = Modifier.testTag("open_methodology_button")
                    ) {
                        Icon(
                            Icons.Outlined.Tune,
                            contentDescription = "Methodology and verified chart rules",
                            tint = AntiqueGold
                        )
                    }
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = onClearChat, modifier = Modifier.testTag("clear_chat_button")) {
                            Icon(
                                Icons.Outlined.DeleteSweep,
                                contentDescription = "Clear chat history",
                                tint = MistLavender
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Language + Mode Pills
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(GurujiLanguage.entries, key = { "lang_${it.name}" }) { lang ->
                        val active = lang == language
                        Surface(
                            color = if (active) AntiqueGold else TempleSlate,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(0.75.dp, if (active) AntiqueGold else AntiqueGold.copy(alpha = 0.22f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectLanguage(lang) }
                                .testTag("guruji_lang_${lang.name.lowercase()}")
                        ) {
                            Text(
                                text = lang.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) VoidIndigo else StarlightCream,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                            )
                        }
                    }
                    items(GurujiMode.entries, key = { "mode_${it.name}" }) { m ->
                        val active = m == mode
                        Surface(
                            color = if (active) CelestialTeal else RoyalPlum.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (active) CelestialTeal else CelestialTeal.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { onSelectMode(m) }
                                .testTag("guruji_mode_${m.name.lowercase()}")
                        ) {
                            Text(
                                text = m.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) VoidIndigo else StarlightCream,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    item {
                        Surface(
                            color = Color.White,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, SaffronFlame.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showMasterlist = true }
                                .testTag("open_masterlist_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.MenuBook, null, tint = SaffronFlame, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "434 Qs",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SaffronFlame,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    item {
                        Surface(
                            color = RoyalPlum,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { showSkills = true }
                                .testTag("open_skills_chip")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, null, tint = AntiqueGold, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${JyotishSkillLibrary.SKILL_PACKS.size} Skills · ${JyotishSkillLibrary.CLASSICAL_CANON_COUNT}+",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = BrightGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (messages.isEmpty()) {
                    VedicCard(borderColor = AntiqueGold.copy(alpha = 0.45f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, null, tint = AntiqueGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Namaste, Acharya Vedant is Ready", style = MaterialTheme.typography.titleMedium, color = BrightGold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "5-Engine Jyotish consultation active: D1, D2/D4/D7/D9/D10/D24/D30, separate Jaimini (AK/DK/UL), strict Jupiter 5/7/9 & Saturn 3/7/10 transits, question decomposition, and memory continuity. Marriage readings exclude Chandra Lagna by default. Ask anything in English, Hinglish, or हिंदी — tap 434 Qs to browse all 20 life domains!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoonSilver
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = SaffronFlame.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, SaffronFlame.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clickable { onOpenFullPrediction() }
                                .testTag("open_full_forecast_from_chat")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, null, tint = SaffronFlame, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Open 12-Month AI Bhavishyavani Card",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BrightGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            items(messages, key = { it.id.ifBlank { it.hashCode().toString() } }) { msg ->
                val isUser = msg.role == "user"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (!isUser) {
                        GurujiAvatar(size = 30.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Surface(
                        color = if (isUser) SaffronFlame else TempleSlate,
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        ),
                        border = if (isUser) null else BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.28f)),
                        modifier = Modifier.widthIn(max = 310.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (isUser) VoidIndigo else StarlightCream,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            if (streamingState is AiLoadState.Loading || streamingState is AiLoadState.Streaming) {
                item(key = "guruji_typing_row") {
                    GurujiTypingBubble(
                        streamingState = streamingState,
                        thinkingStatus = thinkingStatus
                    )
                }
            }

            if (streamingState is AiLoadState.Error) {
                item {
                    Surface(
                        color = DoshaCoral.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, DoshaCoral.copy(alpha = 0.5f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = streamingState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = StarlightCream,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }

        // Quick-ask prompt pills
        AnimatedVisibility(visible = !isBusy) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickPrompts) { (tag, prompt) ->
                    Surface(
                        color = TempleSlate,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSendMessage(prompt, tag, null) }
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Attached Photo Preview Bar
        val previewBmp = attachedBitmap
        AnimatedVisibility(visible = previewBmp != null) {
            if (previewBmp != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MidnightNavy)
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(54.dp)) {
                        Image(
                            bitmap = previewBmp.asImageBitmap(),
                            contentDescription = "Attached Kundali or palm image preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, AntiqueGold, RoundedCornerShape(10.dp))
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Kundali / palm image ready for Guruji Vision",
                        style = MaterialTheme.typography.bodySmall,
                        color = CelestialTeal,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { attachedBitmap = null },
                        modifier = Modifier.testTag("remove_attached_photo_button")
                    ) {
                        Icon(
                            Icons.Outlined.Close,
                            contentDescription = "Remove attached photo",
                            tint = DoshaCoral
                        )
                    }
                }
            }
        }

        // Sleek Native Pill Input Composer with zero-permission Photo Picker
        Surface(
            color = MidnightNavy.copy(alpha = 0.98f),
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !isBusy,
                    modifier = Modifier.testTag("attach_kundali_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Attach Kundali or palm photo",
                        tint = if (attachedBitmap != null) SaffronFlame else AntiqueGold
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            text = if (attachedBitmap != null) "Ask about this photo…" else "Ask Guruji anything…",
                            color = MistLavender
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiqueGold.copy(alpha = 0.85f),
                        unfocusedBorderColor = AntiqueGold.copy(alpha = 0.20f),
                        focusedContainerColor = VoidIndigo,
                        unfocusedContainerColor = VoidIndigo,
                        focusedTextColor = StarlightCream,
                        unfocusedTextColor = StarlightCream
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("guruji_question_input")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = CircleShape,
                    color = if (canSend) SaffronFlame else RoyalPlum,
                    shadowElevation = if (canSend) 2.dp else 0.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable(enabled = canSend) {
                            val q = inputText
                            val bmp = attachedBitmap
                            inputText = ""
                            attachedBitmap = null
                            onSendMessage(q, if (bmp != null) "Vision Reading" else "Consultation", bmp)
                        }
                        .testTag("guruji_send_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question to Guruji AI",
                            tint = if (canSend) Color.White else MistLavender,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }
    }

    if (showMasterlist) {
        QuestionMasterlistSheet(
            onSelectQuestion = { q, topic -> onSendMessage(q, topic, null) },
            onDismiss = { showMasterlist = false }
        )
    }

    if (showMethodology) {
        MethodologyRulesSheet(
            activeKundali = activeKundali,
            config = methodologyConfig,
            onUpdateConfig = onUpdateMethodology,
            onDismiss = { showMethodology = false }
        )
    }

    if (showSkills) {
        ShastraSkillsSheet(
            onDismiss = { showSkills = false },
            onAskGurujiWithSkill = { prompt, topic ->
                showSkills = false
                onSendMessage(prompt, topic, null)
            }
        )
    }
}

private fun decodeAndScaleBitmap(context: Context, uri: Uri, maxSidePx: Int): Bitmap? {
    return try {
        val raw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val src = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
                decoder.isMutableRequired = false
                val w = info.size.width
                val h = info.size.height
                val largest = max(w, h)
                if (largest > maxSidePx) {
                    val scale = maxSidePx.toFloat() / largest.toFloat()
                    decoder.setTargetSize(
                        (w * scale).roundToInt().coerceAtLeast(1),
                        (h * scale).roundToInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        } ?: return null

        val largest = max(raw.width, raw.height)
        if (largest <= maxSidePx) {
            raw
        } else {
            val scale = maxSidePx.toFloat() / largest.toFloat()
            Bitmap.createScaledBitmap(
                raw,
                (raw.width * scale).roundToInt().coerceAtLeast(1),
                (raw.height * scale).roundToInt().coerceAtLeast(1),
                true
            )
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
private fun GurujiTypingBubble(
    streamingState: AiLoadState<String>,
    thinkingStatus: String?
) {
    val infinite = rememberInfiniteTransition(label = "gurujiTyping")
    val haloScale by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(950, easing = LinearEasing), RepeatMode.Reverse),
        label = "avatarHalo"
    )
    val cursorAlpha by infinite.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "streamCursor"
    )

    val stageLabels = remember(thinkingStatus) {
        buildList {
            if (!thinkingStatus.isNullOrBlank()) add(thinkingStatus)
            add("Reading relevant houses & divisional chart…")
            add("Applying classical Jyotish skill packs…")
            add("Checking Dasha & live Gochar alignment…")
            add("Crafting personal guidance for you…")
        }
    }
    var stageIdx by remember(thinkingStatus) { mutableStateOf(0) }
    LaunchedEffect(streamingState is AiLoadState.Loading, stageLabels) {
        if (streamingState is AiLoadState.Loading) {
            while (true) {
                delay(1800)
                stageIdx = (stageIdx + 1) % stageLabels.size
            }
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("guruji_typing_indicator"),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(34.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .scale(haloScale)
                    .clip(CircleShape)
                    .background(AntiqueGold.copy(alpha = 0.22f))
            )
            GurujiAvatar(size = 28.dp)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            color = RoyalPlum,
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp),
            border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.55f)),
            shadowElevation = 2.dp,
            modifier = Modifier.widthIn(max = 315.dp)
        ) {
            when (streamingState) {
                is AiLoadState.Loading -> {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Guruji is typing",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrightGold,
                                fontWeight = FontWeight.Bold
                            )
                            BouncingTypingDots()
                        }
                        Text(
                            text = stageLabels[stageIdx],
                            style = MaterialTheme.typography.labelSmall,
                            color = MoonSilver
                        )
                    }
                }
                is AiLoadState.Streaming -> {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = streamingState.partialText + " ▍",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StarlightCream
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.alpha(cursorAlpha)
                        ) {
                            BouncingTypingDots(dotSize = 4.dp)
                            Text(
                                text = "Refining answer…",
                                style = MaterialTheme.typography.labelSmall,
                                color = AntiqueGold
                            )
                        }
                    }
                }
                else -> Unit
            }
        }
    }
}

@Composable
private fun BouncingTypingDots(dotSize: androidx.compose.ui.unit.Dp = 6.dp) {
    val infinite = rememberInfiniteTransition(label = "typingDots")
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { idx ->
            val offsetY by infinite.animateFloat(
                initialValue = 0f,
                targetValue = -5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 480, delayMillis = idx * 140),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dot_$idx"
            )
            val dotAlpha by infinite.animateFloat(
                initialValue = 0.45f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 480, delayMillis = idx * 140),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "dotAlpha_$idx"
            )
            Box(
                modifier = Modifier
                    .offset(y = offsetY.dp)
                    .size(dotSize)
                    .alpha(dotAlpha)
                    .clip(CircleShape)
                    .background(if (idx == 1) SaffronFlame else AntiqueGold)
            )
        }
    }
}
