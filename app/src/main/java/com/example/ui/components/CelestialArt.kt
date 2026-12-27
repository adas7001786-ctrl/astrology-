package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.astro.AstroConstants
import com.example.astro.PlanetPosition
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.LotusRose
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.SubtleGoldBorder
import com.example.ui.theme.TempleSlate
import com.example.ui.theme.VoidIndigo
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AuspiciousEmerald
import com.example.ui.theme.DoshaCoral
import com.example.ui.theme.MistLavender
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.SoftAura
import com.example.ui.theme.SubtleIndigoBorder
import com.example.ui.theme.SunriseAmber
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun StarfieldBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val stars = remember {
        val rng = Random(108)
        List(44) {
            Triple(
                rng.nextFloat(),
                rng.nextFloat(),
                rng.nextFloat() * 1.9f + 0.65f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFAF8FC))
            .drawWithCache {
                if (size.width <= 0f || size.height <= 0f) {
                    return@drawWithCache onDrawBehind {}
                }
                val bgBrush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFFAF8FD),
                        Color(0xFFFFFCF6),
                        Color(0xFFF5F3F9)
                    )
                )
                val goldCenter = Offset(size.width * 0.90f, size.height * 0.08f)
                val goldRadius = (size.width * 0.78f).coerceAtLeast(1f)
                val goldBrush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD88A).copy(alpha = 0.22f),
                        Color(0xFFFFEBC2).copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = goldCenter,
                    radius = goldRadius
                )
                val aquaCenter = Offset(size.width * 0.06f, size.height * 0.48f)
                val aquaRadius = (size.width * 0.70f).coerceAtLeast(1f)
                val aquaBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8BE2D6).copy(alpha = 0.14f), Color.Transparent),
                    center = aquaCenter,
                    radius = aquaRadius
                )
                val lotusCenter = Offset(size.width * 0.86f, size.height * 0.86f)
                val lotusRadius = (size.width * 0.64f).coerceAtLeast(1f)
                val lotusBrush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFBDD9).copy(alpha = 0.14f), Color.Transparent),
                    center = lotusCenter,
                    radius = lotusRadius
                )
                val starPoints = stars.mapIndexed { idx, (fx, fy, r) ->
                    val col = when (idx % 4) {
                        0 -> AntiqueGold
                        1 -> CelestialTeal
                        2 -> LotusRose
                        else -> SaffronFlame
                    }
                    val alpha = if (idx % 2 == 0) 0.18f else 0.11f
                    Triple(Offset(fx * size.width, fy * size.height), (r * 0.8f).dp.toPx(), col.copy(alpha = alpha))
                }
                onDrawBehind {
                    drawRect(bgBrush)
                    drawCircle(brush = goldBrush, center = goldCenter, radius = goldRadius)
                    drawCircle(brush = aquaBrush, center = aquaCenter, radius = aquaRadius)
                    drawCircle(brush = lotusBrush, center = lotusCenter, radius = lotusRadius)
                    starPoints.forEach { (pt, rad, col) ->
                        drawCircle(color = col, radius = rad, center = pt)
                    }
                }
            },
        content = content
    )
}

@Composable
fun ChakraMandalaWheel(
    modifier: Modifier = Modifier,
    tint: Color = AntiqueGold,
    durationMs: Int = 36000
) {
    val infinite = rememberInfiniteTransition(label = "chakra")
    val angle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )
    Canvas(modifier = modifier) {
        val radius = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        rotate(angle, pivot = center) {
            drawCircle(
                color = tint.copy(alpha = 0.45f),
                radius = radius * 0.96f,
                center = center,
                style = Stroke(width = 1.6.dp.toPx())
            )
            drawCircle(
                color = tint.copy(alpha = 0.25f),
                radius = radius * 0.78f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
            // 12 Rashi spokes
            for (i in 0 until 12) {
                val a = (i * 30.0) * PI / 180.0
                val p1 = Offset(center.x + (radius * 0.78f * cos(a)).toFloat(), center.y + (radius * 0.78f * sin(a)).toFloat())
                val p2 = Offset(center.x + (radius * 0.96f * cos(a)).toFloat(), center.y + (radius * 0.96f * sin(a)).toFloat())
                drawLine(color = tint.copy(alpha = 0.35f), start = p1, end = p2, strokeWidth = 1.2.dp.toPx())
                // Decorative dot on outer rim
                drawCircle(
                    color = if (i % 3 == 0) SaffronFlame.copy(alpha = 0.8f) else tint.copy(alpha = 0.6f),
                    radius = 2.6.dp.toPx(),
                    center = Offset(center.x + (radius * 0.87f * cos(a + 0.26)).toFloat(), center.y + (radius * 0.87f * sin(a + 0.26)).toFloat())
                )
            }
            // Sacred 8-petal lotus star
            for (i in 0 until 8) {
                val a = (i * 45.0) * PI / 180.0
                val tip = Offset(center.x + (radius * 0.72f * cos(a)).toFloat(), center.y + (radius * 0.72f * sin(a)).toFloat())
                val left = Offset(center.x + (radius * 0.44f * cos(a - 0.3)).toFloat(), center.y + (radius * 0.44f * sin(a - 0.3)).toFloat())
                val right = Offset(center.x + (radius * 0.44f * cos(a + 0.3)).toFloat(), center.y + (radius * 0.44f * sin(a + 0.3)).toFloat())
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    quadraticTo(left.x, left.y, tip.x, tip.y)
                    quadraticTo(right.x, right.y, center.x, center.y)
                    close()
                }
                drawPath(path, color = tint.copy(alpha = 0.14f))
                drawPath(path, color = tint.copy(alpha = 0.42f), style = Stroke(width = 1.dp.toPx()))
            }
        }
    }
}

@Composable
fun MoonPhaseCanvas(
    illumination: Double,
    moonAgeDays: Double,
    modifier: Modifier = Modifier
) {
    val waxing = moonAgeDays <= 14.765
    val litFrac = illumination.toFloat().coerceIn(0.03f, 0.99f)
    Canvas(modifier = modifier) {
        val r = size.minDimension * 0.40f
        val c = Offset(size.width / 2f, size.height / 2f)
        // Soft lunar aura halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BrightGold.copy(alpha = 0.28f), Color.Transparent),
                center = c,
                radius = r * 1.45f
            ),
            radius = r * 1.45f,
            center = c
        )
        // Dark earthshine sphere
        drawCircle(
            color = Color(0xFF1E1A44),
            radius = r,
            center = c
        )
        // Lit moon face using overlapping half & elliptical terminator
        val moonBrush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF8DC), Color(0xFFE7DAAC), Color(0xFFCBB887)),
            center = Offset(c.x - r * 0.2f, c.y - r * 0.2f),
            radius = r * 1.25f
        )
        val rectTopLeft = Offset(c.x - r, c.y - r)
        val rectSize = Size(r * 2f, r * 2f)
        // Lit semicircle on waxing right / waning left
        drawArc(
            brush = moonBrush,
            startAngle = if (waxing) -90f else 90f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = rectTopLeft,
            size = rectSize
        )
        val terminatorScale = (1f - 2f * litFrac) // +1 thin crescent, 0 quarter, -1 full
        val rx = r * kotlin.math.abs(terminatorScale)
        if (terminatorScale > 0f) {
            // Crescent: cover inner half with dark ellipse
            drawOval(
                color = Color(0xFF1E1A44),
                topLeft = Offset(c.x - rx, c.y - r),
                size = Size(rx * 2f, r * 2f)
            )
        } else {
            // Gibbous: add illuminated inner ellipse
            drawOval(
                brush = moonBrush,
                topLeft = Offset(c.x - rx, c.y - r),
                size = Size(rx * 2f, r * 2f)
            )
        }
        // Subtle crater details on lit surface
        drawCircle(Color(0xFF9C8E6B).copy(alpha = 0.16f), r * 0.12f, Offset(c.x + (if (waxing) r * 0.25f else -r * 0.25f), c.y - r * 0.22f))
        drawCircle(Color(0xFF9C8E6B).copy(alpha = 0.12f), r * 0.08f, Offset(c.x + (if (waxing) r * 0.32f else -r * 0.32f), c.y + r * 0.24f))
        // Fine gold rim
        drawCircle(
            color = AntiqueGold.copy(alpha = 0.55f),
            radius = r,
            center = c,
            style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun VedicCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    borderColor: Color = SubtleIndigoBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.982f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "vedicCardScale"
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = androidx.compose.material3.ripple(color = AntiqueGold.copy(alpha = 0.25f)),
                        onClick = onClick
                    )
                } else Modifier
            ),
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        border = BorderStroke(0.75.dp, borderColor),
        shadowElevation = if (onClick != null && pressed) 1.dp else 1.5.dp,
        tonalElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun GurujiAvatar(
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_astrologer_avatar) else null
    AsyncImage(
        model = R.drawable.img_astrologer_avatar,
        contentDescription = "Guruji AI Astrologer portrait",
        placeholder = preview,
        error = preview,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, AntiqueGold, CircleShape)
    )
}

@Composable
fun TarotCardBackImage(
    modifier: Modifier = Modifier
) {
    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_tarot_card_back) else null
    AsyncImage(
        model = R.drawable.img_tarot_card_back,
        contentDescription = "Vedic tarot card back art",
        placeholder = preview,
        error = preview,
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}

private data class NorthHouseGeo(
    val polygon: List<Offset>, // normalized 0..1 vertices
    val signPos: Offset,       // inner-corner Rashi number coordinate
    val planetCenter: Offset,  // center of planet cluster inside the house
    val isDiamond: Boolean,
    val horizontalBias: Boolean // true for top/bottom triangles (wide horizontally)
)

private val NORTH_HOUSE_GEOMETRY: Map<Int, NorthHouseGeo> = mapOf(
    1 to NorthHouseGeo(
        polygon = listOf(Offset(0.5f, 0f), Offset(0.75f, 0.25f), Offset(0.5f, 0.5f), Offset(0.25f, 0.25f)),
        signPos = Offset(0.50f, 0.425f),
        planetCenter = Offset(0.50f, 0.235f),
        isDiamond = true,
        horizontalBias = true
    ),
    2 to NorthHouseGeo(
        polygon = listOf(Offset(0f, 0f), Offset(0.5f, 0f), Offset(0.25f, 0.25f)),
        signPos = Offset(0.25f, 0.195f),
        planetCenter = Offset(0.25f, 0.088f),
        isDiamond = false,
        horizontalBias = true
    ),
    3 to NorthHouseGeo(
        polygon = listOf(Offset(0f, 0f), Offset(0.25f, 0.25f), Offset(0f, 0.5f)),
        signPos = Offset(0.19f, 0.26f),
        planetCenter = Offset(0.086f, 0.25f),
        isDiamond = false,
        horizontalBias = false
    ),
    4 to NorthHouseGeo(
        polygon = listOf(Offset(0f, 0.5f), Offset(0.25f, 0.25f), Offset(0.5f, 0.5f), Offset(0.25f, 0.75f)),
        signPos = Offset(0.425f, 0.508f),
        planetCenter = Offset(0.235f, 0.50f),
        isDiamond = true,
        horizontalBias = true
    ),
    5 to NorthHouseGeo(
        polygon = listOf(Offset(0f, 1f), Offset(0f, 0.5f), Offset(0.25f, 0.75f)),
        signPos = Offset(0.19f, 0.76f),
        planetCenter = Offset(0.086f, 0.75f),
        isDiamond = false,
        horizontalBias = false
    ),
    6 to NorthHouseGeo(
        polygon = listOf(Offset(0f, 1f), Offset(0.25f, 0.75f), Offset(0.5f, 1f)),
        signPos = Offset(0.25f, 0.825f),
        planetCenter = Offset(0.25f, 0.915f),
        isDiamond = false,
        horizontalBias = true
    ),
    7 to NorthHouseGeo(
        polygon = listOf(Offset(0.5f, 1f), Offset(0.25f, 0.75f), Offset(0.5f, 0.5f), Offset(0.75f, 0.75f)),
        signPos = Offset(0.50f, 0.595f),
        planetCenter = Offset(0.50f, 0.765f),
        isDiamond = true,
        horizontalBias = true
    ),
    8 to NorthHouseGeo(
        polygon = listOf(Offset(1f, 1f), Offset(0.5f, 1f), Offset(0.75f, 0.75f)),
        signPos = Offset(0.75f, 0.825f),
        planetCenter = Offset(0.75f, 0.915f),
        isDiamond = false,
        horizontalBias = true
    ),
    9 to NorthHouseGeo(
        polygon = listOf(Offset(1f, 1f), Offset(0.75f, 0.75f), Offset(1f, 0.5f)),
        signPos = Offset(0.81f, 0.76f),
        planetCenter = Offset(0.914f, 0.75f),
        isDiamond = false,
        horizontalBias = false
    ),
    10 to NorthHouseGeo(
        polygon = listOf(Offset(1f, 0.5f), Offset(0.75f, 0.75f), Offset(0.5f, 0.5f), Offset(0.75f, 0.25f)),
        signPos = Offset(0.575f, 0.508f),
        planetCenter = Offset(0.765f, 0.50f),
        isDiamond = true,
        horizontalBias = true
    ),
    11 to NorthHouseGeo(
        polygon = listOf(Offset(1f, 0f), Offset(1f, 0.5f), Offset(0.75f, 0.25f)),
        signPos = Offset(0.81f, 0.26f),
        planetCenter = Offset(0.914f, 0.25f),
        isDiamond = false,
        horizontalBias = false
    ),
    12 to NorthHouseGeo(
        polygon = listOf(Offset(1f, 0f), Offset(0.75f, 0.25f), Offset(0.5f, 0f)),
        signPos = Offset(0.75f, 0.195f),
        planetCenter = Offset(0.75f, 0.088f),
        isDiamond = false,
        horizontalBias = true
    )
)

private fun isPointInPolygon(point: Offset, polygon: List<Offset>): Boolean {
    var inside = false
    var j = polygon.lastIndex
    for (i in polygon.indices) {
        val xi = polygon[i].x
        val yi = polygon[i].y
        val xj = polygon[j].x
        val yj = polygon[j].y
        val intersects = ((yi > point.y) != (yj > point.y)) &&
            (point.x < (xj - xi) * (point.y - yi) / ((yj - yi).takeIf { it != 0f } ?: 0.0001f) + xi)
        if (intersects) inside = !inside
        j = i
    }
    return inside
}

/**
 * Full interactive North Indian Diamond Kundali card with LIVE rotating real planets,
 * play/pause toggle, direct house tap selection, and clickable Navagraha legend chips.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveNorthIndianKundaliCard(
    chartLabel: String,
    lagnaSignIndex: Int,
    housePlanets: Map<Int, List<String>>,
    selectedHouse: Int,
    onSelectHouse: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isLive by remember { mutableStateOf(true) }

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Slim luminous header with LIVE / FIXED toggle (never overlaps House 12!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$chartLabel · North Indian",
                    style = MaterialTheme.typography.titleSmall,
                    color = BrightGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Tap any house or planet chip for deep reading",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistLavender
                )
            }
            Surface(
                color = Color.White,
                border = BorderStroke(1.2.dp, if (isLive) SaffronFlame.copy(alpha = 0.85f) else AntiqueGold.copy(alpha = 0.65f)),
                shape = CircleShape,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable { isLive = !isLive }
                    .testTag("toggle_orbit_animation")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isLive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isLive) "Pause rotating planets" else "Play rotating planets",
                        tint = if (isLive) SaffronFlame else AntiqueGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isLive) "LIVE" else "FIXED",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isLive) SaffronFlame else AntiqueGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        NorthIndianKundaliCanvas(
            lagnaSignIndex = lagnaSignIndex,
            housePlanets = housePlanets,
            selectedHouse = selectedHouse,
            isAnimated = isLive,
            onSelectHouse = onSelectHouse,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
        )

        // Interactive Navagraha Orb Legend Chips synced with current division house positions
        val chipEntries = remember(housePlanets) {
            housePlanets.entries.flatMap { (house, codes) ->
                codes.map { code -> house to code }
            }.sortedBy { (_, code) ->
                val order = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn", "Rahu", "Ketu")
                order.indexOf(planetNameFromCode(code)).takeIf { it >= 0 } ?: 99
            }
        }
        if (chipEntries.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chipEntries.forEach { (house, code) ->
                    val name = planetNameFromCode(code)
                    val col = PLANET_ORBIT_SPECS[name]?.secondaryColor ?: AntiqueGold
                    val active = house == selectedHouse
                    Surface(
                        color = if (active) col.copy(alpha = 0.16f) else Color.White,
                        border = BorderStroke(1.dp, if (active) col else SubtleGoldBorder),
                        shape = RoundedCornerShape(10.dp),
                        shadowElevation = if (active) 1.dp else 0.dp,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectHouse(house) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(PLANET_ORBIT_SPECS[name]?.primaryColor ?: AntiqueGold)
                                    .border(0.6.dp, col.copy(alpha = 0.7f), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "$code H$house",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) BrightGold else StarlightCream,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Authentic North Indian Diamond Kundali Chart with real illustrated rotating planets
 * (Sun corona, Saturn rings, Jupiter bands, glowing Moon, Mars, Mercury, Venus, Rahu/Ketu nodal gems)
 * placed inside their real diamond and triangular houses.
 */
@Composable
fun NorthIndianKundaliCanvas(
    lagnaSignIndex: Int,
    housePlanets: Map<Int, List<String>>, // key: house 1..12 -> planet codes
    selectedHouse: Int?,
    modifier: Modifier = Modifier,
    isAnimated: Boolean = true,
    onSelectHouse: ((Int) -> Unit)? = null
) {
    val infinite = rememberInfiniteTransition(label = "northKundaliLive")
    val orbitDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "northOrbitDeg"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "northGlowPulse"
    )

    val liveAngle = if (isAnimated) orbitDeg else 0f
    val livePulse = if (isAnimated) glowPulse else 0.90f
    val goldArgb = BrightGold.toArgb()
    val saffronArgb = SaffronFlame.toArgb()
    val creamArgb = StarlightCream.toArgb()
    val retroArgb = DoshaCoral.toArgb()
    val dashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f) }
    val signPaint = remember {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val planetLabelPaint = remember {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val diamondPath = remember { Path() }
    val selPath = remember { Path() }

    val currentOnSelectHouse by rememberUpdatedState(onSelectHouse)
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFFFFFF), ParchmentBg, ParchmentSurface)
                )
            )
            .border(1.8.dp, AntiqueGold.copy(alpha = 0.85f), RoundedCornerShape(22.dp))
            .then(
                if (onSelectHouse != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val pad = 10.dp.toPx()
                            val innerW = (size.width - pad * 2f).coerceAtLeast(1f)
                            val innerH = (size.height - pad * 2f).coerceAtLeast(1f)
                            val nx = ((offset.x - pad) / innerW).coerceIn(0f, 1f)
                            val ny = ((offset.y - pad) / innerH).coerceIn(0f, 1f)
                            val normPt = Offset(nx, ny)
                            NORTH_HOUSE_GEOMETRY.entries.firstOrNull { (_, geo) ->
                                isPointInPolygon(normPt, geo.polygon)
                            }?.let { (house, _) -> currentOnSelectHouse?.invoke(house) }
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        val w = size.width
        val h = size.height
        val pad = 10.dp.toPx()
        val l = pad
        val t = pad
        val r = w - pad
        val b = h - pad
        val iw = r - l
        val ih = b - t
        if (iw <= 1f || ih <= 1f) return@Canvas
        val cx = (l + r) / 2f
        val cy = (t + b) / 2f
        val lineCol = AntiqueGold.copy(alpha = 0.86f)

        // Subtle warm golden center glow aura
        val auraRadius = (iw * 0.48f).coerceAtLeast(1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SunriseAmber.copy(alpha = 0.14f * livePulse),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = auraRadius
            ),
            radius = auraRadius,
            center = Offset(cx, cy)
        )

        // Selected house exact geometric polygon fill (diamond or triangle!)
        if (selectedHouse != null) {
            NORTH_HOUSE_GEOMETRY[selectedHouse]?.let { geo ->
                selPath.reset()
                geo.polygon.forEachIndexed { idx, pt ->
                    val px = l + pt.x * iw
                    val py = t + pt.y * ih
                    if (idx == 0) selPath.moveTo(px, py) else selPath.lineTo(px, py)
                }
                selPath.close()
                drawPath(
                    selPath,
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SaffronFlame.copy(alpha = 0.30f * livePulse),
                            AntiqueGold.copy(alpha = 0.14f)
                        ),
                        center = Offset(l + geo.planetCenter.x * iw, t + geo.planetCenter.y * ih),
                        radius = iw * 0.28f
                    )
                )
            }
        }

        // Inner diamond subtle royal tint
        diamondPath.reset()
        diamondPath.moveTo(cx, t)
        diamondPath.lineTo(r, cy)
        diamondPath.lineTo(cx, b)
        diamondPath.lineTo(l, cy)
        diamondPath.close()
        drawPath(diamondPath, color = AntiqueGold.copy(alpha = 0.07f))

        // Crisp golden North Indian structure lines
        drawRect(
            color = lineCol,
            topLeft = Offset(l, t),
            size = Size(iw, ih),
            style = Stroke(width = 1.8.dp.toPx())
        )
        drawLine(lineCol, Offset(l, t), Offset(r, b), strokeWidth = 1.4.dp.toPx())
        drawLine(lineCol, Offset(r, t), Offset(l, b), strokeWidth = 1.4.dp.toPx())
        drawPath(diamondPath, color = lineCol, style = Stroke(width = 1.8.dp.toPx()))

        // Highlight border around selected house polygon
        if (selectedHouse != null) {
            drawPath(selPath, color = SaffronFlame.copy(alpha = 0.90f), style = Stroke(width = 2.4.dp.toPx()))
        }

        // Decorative sacred golden junction gems at corners & midpoints
        val jewels = listOf(
            Offset(l, t), Offset(r, t), Offset(r, b), Offset(l, b),
            Offset(cx, t), Offset(r, cy), Offset(cx, b), Offset(l, cy),
            Offset(cx, cy)
        )
        jewels.forEachIndexed { idx, pt ->
            drawCircle(
                color = if (idx == 8) SaffronFlame else BrightGold,
                radius = if (idx == 8) 3.6.dp.toPx() else 2.2.dp.toPx(),
                center = pt
            )
        }

        signPaint.textSize = (iw * 0.036f).coerceAtLeast(10f)
        planetLabelPaint.textSize = (iw * 0.0255f).coerceAtLeast(8.5f)

        for (house in 1..12) {
            val geo = NORTH_HOUSE_GEOMETRY.getValue(house)
            val signNum = ((lagnaSignIndex + house - 1) % 12) + 1
            val sx = l + geo.signPos.x * iw
            val sy = t + geo.signPos.y * ih

            // Small golden Rashi number near the inner house corner
            signPaint.color = if (selectedHouse == house) saffronArgb else goldArgb
            drawContext.canvas.nativeCanvas.drawText(signNum.toString(), sx, sy, signPaint)

            val list = housePlanets[house].orEmpty()
            if (list.isEmpty()) continue

            val pcx = l + geo.planetCenter.x * iw
            val pcy = t + geo.planetCenter.y * ih
            val count = list.size

            // Determine safe orb size & orbit path so planets never clip outside diamond/triangle lines!
            val orbRadius = when {
                geo.isDiamond && count == 1 -> iw * 0.032f
                geo.isDiamond && count == 2 -> iw * 0.027f
                geo.isDiamond && count == 3 -> iw * 0.024f
                geo.isDiamond -> iw * 0.0195f
                count == 1 -> iw * 0.024f
                count == 2 -> iw * 0.019f
                count == 3 -> iw * 0.016f
                else -> iw * 0.0135f
            }

            // Delicate dashed mini-orbit inside populated diamond houses (or single-planet houses)
            val miniOrbitRx = when {
                geo.isDiamond && count == 1 -> iw * 0.032f
                geo.isDiamond && count == 2 -> iw * 0.056f
                geo.isDiamond && count == 3 -> iw * 0.064f
                geo.isDiamond -> iw * 0.072f
                count == 1 -> iw * 0.016f
                geo.horizontalBias -> iw * 0.062f
                else -> iw * 0.022f
            }
            val miniOrbitRy = when {
                geo.isDiamond && count == 1 -> iw * 0.032f
                geo.isDiamond && count == 2 -> iw * 0.056f
                geo.isDiamond && count == 3 -> iw * 0.060f
                geo.isDiamond -> iw * 0.066f
                count == 1 -> iw * 0.014f
                geo.horizontalBias -> iw * 0.018f
                else -> iw * 0.066f
            }

            if (geo.isDiamond) {
                drawCircle(
                    color = AntiqueGold.copy(alpha = if (selectedHouse == house) 0.42f else 0.20f),
                    radius = miniOrbitRx,
                    center = Offset(pcx, pcy),
                    style = Stroke(width = 0.9.dp.toPx(), pathEffect = dashEffect)
                )
            }

            list.forEachIndexed { idx, rawCode ->
                val pName = planetNameFromCode(rawCode)
                val spec = PLANET_ORBIT_SPECS[pName]
                val primaryCol = spec?.primaryColor ?: AntiqueGold
                val secondaryCol = spec?.secondaryColor ?: SaffronFlame
                val spinDir = if (pName == "Rahu" || pName == "Ketu") -1f else 1f
                val isRetro = rawCode.contains("*")

                // Smooth live position inside the house (real mini-orbit in diamonds, graceful elliptical drift in triangles!)
                val px: Float
                val py: Float
                if (count == 1) {
                    val a = (liveAngle + house * 37f) * PI / 180.0
                    px = pcx + (miniOrbitRx * 0.55f * cos(a)).toFloat()
                    py = pcy + (miniOrbitRy * 0.55f * sin(a)).toFloat()
                } else if (geo.isDiamond) {
                    val baseDeg = idx * (360f / count) - 90f
                    val a = (baseDeg + liveAngle * 0.75f * spinDir) * PI / 180.0
                    px = pcx + (miniOrbitRx * cos(a)).toFloat()
                    py = pcy + (miniOrbitRy * sin(a)).toFloat()
                } else {
                    // Triangle house: spread cleanly along the wide base with gentle harmonic sway so nothing hits diagonal walls
                    val frac = if (count == 1) 0f else (idx.toFloat() / (count - 1)) * 2f - 1f
                    val phase = (liveAngle * 1.1f + idx * 95f) * PI / 180.0
                    val sway = sin(phase).toFloat() * iw * 0.009f
                    if (geo.horizontalBias) {
                        val spread = when (count) {
                            2 -> iw * 0.056f
                            3 -> iw * 0.072f
                            else -> iw * 0.092f
                        }
                        px = pcx + frac * spread
                        py = pcy + sway
                    } else {
                        val spread = when (count) {
                            2 -> ih * 0.058f
                            3 -> ih * 0.076f
                            else -> ih * 0.096f
                        }
                        px = pcx + sway
                        py = pcy + frac * spread
                    }
                }

                drawDetailedPlanet(
                    planetName = pName,
                    center = Offset(px, py),
                    radius = orbRadius,
                    primary = primaryCol,
                    secondary = secondaryCol,
                    glowAlpha = livePulse,
                    spinDeg = liveAngle * spinDir + idx * 45f
                )

                // Crisp planet label directly below each orb
                planetLabelPaint.color = if (isRetro) retroArgb else creamArgb
                planetLabelPaint.textSize = when {
                    geo.isDiamond && count <= 3 -> (iw * 0.025f).coerceAtLeast(8.5f)
                    geo.isDiamond -> (iw * 0.0215f).coerceAtLeast(8f)
                    count <= 2 -> (iw * 0.0225f).coerceAtLeast(8f)
                    else -> (iw * 0.0195f).coerceAtLeast(7.5f)
                }
                drawContext.canvas.nativeCanvas.drawText(
                    rawCode,
                    px,
                    py + orbRadius + planetLabelPaint.textSize * 0.96f,
                    planetLabelPaint
                )
            }
        }
    }
}

/**
 * Authentic South Indian 4x4 Square Kundali Chart with fixed Rashi positions and
 * live rotating real planet illustrations inside each Rashi box.
 */
@Composable
fun SouthIndianKundaliCanvas(
    lagnaSignIndex: Int,
    planetsBySign: Map<Int, List<String>>, // sign 0..11 -> planet codes
    modifier: Modifier = Modifier,
    isAnimated: Boolean = true,
    selectedHouse: Int? = null,
    onSelectHouse: ((Int) -> Unit)? = null
) {
    val infinite = rememberInfiniteTransition(label = "southKundaliLive")
    val orbitDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "southOrbitDeg"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "southGlowPulse"
    )
    val liveAngle = if (isAnimated) orbitDeg else 0f
    val livePulse = if (isAnimated) glowPulse else 0.90f
    val creamArgb = StarlightCream.toArgb()
    val retroArgb = DoshaCoral.toArgb()
    val goldArgb = BrightGold.toArgb()
    val labelPaint = remember {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.LEFT
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val bodyPaint = remember {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val centerPaint = remember {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val currentLagna by rememberUpdatedState(lagnaSignIndex)
    val currentOnSelect by rememberUpdatedState(onSelectHouse)
    val signGrid = remember {
        mapOf(
            11 to (0 to 0), 0 to (1 to 0), 1 to (2 to 0), 2 to (3 to 0),
            10 to (0 to 1),                               3 to (3 to 1),
            9 to (0 to 2),                                4 to (3 to 2),
            8 to (0 to 3), 7 to (1 to 3), 6 to (2 to 3), 5 to (3 to 3)
        )
    }

    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.radialGradient(listOf(Color(0xFFFFFFFF), ParchmentBg, ParchmentSurface))
            )
            .border(1.8.dp, AntiqueGold.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
            .then(
                if (onSelectHouse != null) {
                    Modifier.pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val col = (offset.x / (size.width / 4f)).toInt().coerceIn(0, 3)
                            val row = (offset.y / (size.height / 4f)).toInt().coerceIn(0, 3)
                            val signIdx = signGrid.entries.firstOrNull { it.value == (col to row) }?.key
                            if (signIdx != null) {
                                val house = ((signIdx - currentLagna + 12) % 12) + 1
                                currentOnSelect?.invoke(house)
                            }
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        val w = size.width
        val h = size.height
        val cellW = w / 4f
        val cellH = h / 4f
        val lineCol = AntiqueGold.copy(alpha = 0.78f)

        labelPaint.color = goldArgb
        labelPaint.textSize = cellW * 0.145f
        labelPaint.textAlign = android.graphics.Paint.Align.LEFT
        bodyPaint.textSize = cellW * 0.12f
        centerPaint.color = goldArgb
        centerPaint.textSize = cellW * 0.34f

        signGrid.forEach { (signIdx, rc) ->
            val x = rc.first * cellW
            val y = rc.second * cellH
            val houseForSign = ((signIdx - lagnaSignIndex + 12) % 12) + 1
            if (signIdx == lagnaSignIndex) {
                drawRect(
                    color = SaffronFlame.copy(alpha = 0.16f * livePulse),
                    topLeft = Offset(x, y),
                    size = Size(cellW, cellH)
                )
            }
            if (selectedHouse != null && houseForSign == selectedHouse) {
                drawRect(
                    color = CelestialTeal.copy(alpha = 0.20f),
                    topLeft = Offset(x, y),
                    size = Size(cellW, cellH)
                )
            }
            drawRect(
                color = if (selectedHouse != null && houseForSign == selectedHouse) CelestialTeal else lineCol,
                topLeft = Offset(x, y),
                size = Size(cellW, cellH),
                style = Stroke(width = (if (selectedHouse == houseForSign) 2.2.dp else 1.2.dp).toPx())
            )
            val sign = AstroConstants.RASHIS[signIdx]
            drawContext.canvas.nativeCanvas.drawText(
                "${sign.glyph} H$houseForSign${if (signIdx == lagnaSignIndex) " Lg" else ""}",
                x + cellW * 0.08f,
                y + cellH * 0.22f,
                labelPaint
            )
            val bodies = planetsBySign[signIdx].orEmpty()
            val count = bodies.size
            if (count > 0) {
                val orbR = when (count) {
                    1 -> cellW * 0.12f
                    2 -> cellW * 0.095f
                    else -> cellW * 0.075f
                }
                val rows = bodies.chunked(if (count <= 2) 2 else 3)
                rows.forEachIndexed { rIdx, row ->
                    val rowY = y + cellH * (if (rows.size == 1) 0.56f else 0.44f + rIdx * 0.30f)
                    row.forEachIndexed { cIdx, code ->
                        val stepX = cellW / (row.size + 1)
                        val bx = x + stepX * (cIdx + 1)
                        val pName = planetNameFromCode(code)
                        val spec = PLANET_ORBIT_SPECS[pName]
                        val spinDir = if (pName == "Rahu" || pName == "Ketu") -1f else 1f
                        val bob = (sin((liveAngle + cIdx * 90f) * PI / 180.0) * cellH * 0.025).toFloat()
                        drawDetailedPlanet(
                            planetName = pName,
                            center = Offset(bx, rowY + bob),
                            radius = orbR,
                            primary = spec?.primaryColor ?: AntiqueGold,
                            secondary = spec?.secondaryColor ?: SaffronFlame,
                            glowAlpha = livePulse,
                            spinDeg = liveAngle * spinDir
                        )
                        bodyPaint.color = if (code.contains("*")) retroArgb else creamArgb
                        drawContext.canvas.nativeCanvas.drawText(
                            code,
                            bx,
                            rowY + bob + orbR + bodyPaint.textSize * 0.96f,
                            bodyPaint
                        )
                    }
                }
            }
        }
        // Center radiant lotus emblem
        drawCircle(
            brush = Brush.radialGradient(
                listOf(SaffronFlame.copy(alpha = 0.24f * livePulse), Color.Transparent),
                center = Offset(w / 2f, h / 2f),
                radius = cellW * 0.72f
            ),
            radius = cellW * 0.72f,
            center = Offset(w / 2f, h / 2f)
        )
        drawContext.canvas.nativeCanvas.drawText(
            "ॐ",
            w / 2f,
            h / 2f - cellH * 0.02f,
            centerPaint
        )
        drawContext.canvas.nativeCanvas.drawText(
            "Rashi Chart",
            w / 2f,
            h / 2f + cellH * 0.28f,
            labelPaint.apply { textAlign = android.graphics.Paint.Align.CENTER }
        )
    }
}

fun buildNorthHouseMap(planets: List<PlanetPosition>): Map<Int, List<String>> {
    val map = mutableMapOf<Int, MutableList<String>>()
    for (p in planets) {
        val label = if (p.retrograde && p.name !in listOf("Rahu", "Ketu")) "${p.code}*" else p.code
        map.getOrPut(p.house) { mutableListOf() }.add(label)
    }
    return map
}

fun buildSouthSignMap(planets: List<PlanetPosition>): Map<Int, List<String>> {
    val map = mutableMapOf<Int, MutableList<String>>()
    for (p in planets) {
        val label = if (p.retrograde && p.name !in listOf("Rahu", "Ketu")) "${p.code}*" else p.code
        map.getOrPut(p.signIndex) { mutableListOf() }.add(label)
    }
    return map
}

/**
 * 12-house Sarvashtakavarga (SAV) bindu bar chart highlighting strong (28+), balanced (25-27), and delicate (<25) houses.
 */
@Composable
fun AshtakavargaChartCanvas(
    bindus: List<Int>,
    selectedHouse: Int?,
    modifier: Modifier = Modifier
) {
    val safeBindus = remember(bindus) {
        if (bindus.size >= 12) bindus.take(12) else List(12) { bindus.getOrNull(it) ?: 28 }
    }
    val maxVal = (safeBindus.maxOrNull() ?: 38).coerceAtLeast(38).toFloat()
    val labelArgb = StarlightCream.toArgb()
    val goldArgb = BrightGold.toArgb()
    val mutedArgb = MistLavender.toArgb()
    val valPaint = remember {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
        }
    }
    val housePaint = remember {
        android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
        }
    }

    Canvas(modifier = modifier.fillMaxWidth().height(172.dp)) {
        val topPad = 24.dp.toPx()
        val bottomPad = 24.dp.toPx()
        val chartH = size.height - topPad - bottomPad
        val slotW = size.width / 12f
        val barW = slotW * 0.58f

        // 28-bindu auspicious baseline
        val baselineY = topPad + chartH * (1f - (28f / maxVal))
        drawLine(
            color = AntiqueGold.copy(alpha = 0.45f),
            start = Offset(0f, baselineY),
            end = Offset(size.width, baselineY),
            strokeWidth = 1.dp.toPx()
        )

        valPaint.textSize = 9.5.sp.toPx()
        housePaint.textSize = 9.5.sp.toPx()

        safeBindus.forEachIndexed { idx, value ->
            val house = idx + 1
            val cx = idx * slotW + slotW / 2f
            val barH = ((value / maxVal) * chartH).coerceAtLeast(6.dp.toPx())
            val yTop = topPad + chartH - barH
            val isSelected = selectedHouse == house
            val barColor = when {
                isSelected -> SaffronFlame
                value >= 30 -> AuspiciousEmerald
                value >= 28 -> AntiqueGold
                value >= 25 -> CelestialTeal
                else -> DoshaCoral
            }

            drawRoundRect(
                color = SoftAura,
                topLeft = Offset(cx - barW / 2f, topPad),
                size = Size(barW, chartH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                color = barColor,
                topLeft = Offset(cx - barW / 2f, yTop),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )

            valPaint.color = if (isSelected) goldArgb else labelArgb
            drawContext.canvas.nativeCanvas.drawText(
                value.toString(),
                cx,
                yTop - 6.dp.toPx(),
                valPaint
            )

            housePaint.color = if (isSelected) goldArgb else mutedArgb
            housePaint.isFakeBoldText = isSelected
            drawContext.canvas.nativeCanvas.drawText(
                "H$house",
                cx,
                size.height - 6.dp.toPx(),
                housePaint
            )
        }
    }
}

/**
 * Animated horizontal Shadbala planetary strength gauges for the 7 classical grahas.
 */
@Composable
fun ShadbalaPowerBars(
    shadbala: Map<String, Int>,
    modifier: Modifier = Modifier
) {
    val order = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        order.forEach { planetName ->
            val pct = (shadbala[planetName] ?: 60).coerceIn(10, 160)
            val normalized = (pct / 130f).coerceIn(0.08f, 1f)
            val animatedFill by animateFloatAsState(
                targetValue = normalized,
                animationSpec = tween(durationMillis = 650),
                label = "shadbala_$planetName"
            )
            val graha = AstroConstants.GRAHAS[planetName]
            val barCol = graha?.color ?: AntiqueGold
            val tierLabel = when {
                pct >= 110 -> "Exalted Vibe"
                pct >= 90 -> "Strong"
                pct >= 70 -> "Balanced"
                else -> "Needs Care"
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = graha?.glyph ?: "✦",
                            color = barCol,
                            fontSize = 15.sp,
                            modifier = Modifier.width(22.dp)
                        )
                        Text(
                            text = planetName,
                            style = MaterialTheme.typography.titleSmall,
                            color = StarlightCream,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tierLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (pct >= 90) AuspiciousEmerald else MistLavender
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "$pct%",
                            style = MaterialTheme.typography.labelLarge,
                            color = BrightGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SoftAura)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedFill)
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(barCol.copy(alpha = 0.72f), barCol)
                                )
                            )
                    )
                }
            }
        }
    }
}
