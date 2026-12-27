package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astro.AstroConstants
import com.example.astro.ComputedKundali
import com.example.astro.PlanetPosition
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AuspiciousEmerald
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.CosmicSky
import com.example.ui.theme.LotusRose
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.MysticViolet
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.SunriseAmber
import com.example.ui.theme.TempleSlate
import com.example.ui.theme.VermilionGlow
import com.example.ui.theme.VoidIndigo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal data class OrbitVisualSpec(
    val radiusFraction: Float,
    val orbSizeDp: Float,
    val speedMultiplier: Float, // negative for retrograde Rahu/Ketu drift
    val primaryColor: Color,
    val secondaryColor: Color
)

internal val PLANET_ORBIT_SPECS = mapOf(
    "Sun" to OrbitVisualSpec(0.24f, 10.5f, 0.35f, Color(0xFFFFD54F), SaffronFlame),
    "Moon" to OrbitVisualSpec(0.305f, 8.5f, 1.35f, Color(0xFFFFF8E8), Color(0xFFB3C7F7)),
    "Mercury" to OrbitVisualSpec(0.37f, 7.2f, 1.0f, Color(0xFF4CE8A2), CelestialTeal),
    "Venus" to OrbitVisualSpec(0.435f, 8.8f, 0.80f, Color(0xFFFF9EC7), LotusRose),
    "Mars" to OrbitVisualSpec(0.50f, 8.2f, 0.62f, Color(0xFFFF6E52), VermilionGlow),
    "Jupiter" to OrbitVisualSpec(0.575f, 11.2f, 0.42f, Color(0xFFFFCB6B), Color(0xFFD9842B)),
    "Saturn" to OrbitVisualSpec(0.655f, 9.5f, 0.28f, Color(0xFFB3A2FF), Color(0xFF5D539C)),
    "Rahu" to OrbitVisualSpec(0.725f, 7.0f, -0.32f, Color(0xFF65E6D4), Color(0xFF1F7A8C)),
    "Ketu" to OrbitVisualSpec(0.725f, 7.0f, -0.32f, Color(0xFFCC9EFF), Color(0xFF5E3B96))
)

internal fun planetNameFromCode(rawCode: String): String {
    val clean = rawCode.replace("*", "").trim()
    return AstroConstants.GRAHAS.entries.firstOrNull {
        it.value.code.equals(clean, ignoreCase = true)
    }?.key ?: clean
}

/**
 * Interactive luminous Vedic Kundali Wheel with REAL sidereal-positioned planets smoothly rotating
 * on concentric golden orbital rings, complete with Saturn's rings, Jupiter's bands, Sun corona,
 * Moon crescent, and Rahu-Ketu nodal markers.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrbitingKundaliWheel(
    kundali: ComputedKundali,
    selectedHouse: Int,
    onSelectHouse: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isOrbiting by remember { mutableStateOf(true) }
    val infinite = rememberInfiniteTransition(label = "navagraha_orbit")
    val orbitAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
    val wheelRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 48000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wheelRot"
    )

    val effectiveAngle = if (isOrbiting) orbitAngle else 0f
    val goldArgb = BrightGold.toArgb()
    val creamArgb = StarlightCream.toArgb()
    val mutedArgb = MistLavender.toArgb()

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4F38A6),
                            RoyalPlum,
                            MidnightNavy,
                            VoidIndigo
                        )
                    )
                )
                .border(1.8.dp, AntiqueGold.copy(alpha = 0.85f), RoundedCornerShape(24.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                val c = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension * 0.47f
                val zodiacInnerR = maxR * 0.80f

                // Warm luminous core glow aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SunriseAmber.copy(alpha = 0.34f * glowPulse),
                            SaffronFlame.copy(alpha = 0.14f),
                            Color.Transparent
                        ),
                        center = c,
                        radius = maxR * 0.65f
                    ),
                    radius = maxR * 0.65f,
                    center = c
                )

                // Slowly rotating sacred filigree mandala rays behind orbits
                rotate(if (isOrbiting) wheelRotation else 0f, pivot = c) {
                    for (i in 0 until 24) {
                        val a = (i * 15.0) * PI / 180.0
                        val p1 = Offset(c.x + (maxR * 0.16f * cos(a)).toFloat(), c.y + (maxR * 0.16f * sin(a)).toFloat())
                        val p2 = Offset(c.x + (zodiacInnerR * cos(a)).toFloat(), c.y + (zodiacInnerR * sin(a)).toFloat())
                        drawLine(
                            color = AntiqueGold.copy(alpha = if (i % 2 == 0) 0.12f else 0.05f),
                            start = p1,
                            end = p2,
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                }

                // 12 Zodiac House sectors anchored to Lagna at Top (-105° to -75°)
                val houseArcPaint = android.graphics.Paint().apply {
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                    isFakeBoldText = true
                }
                for (h in 1..12) {
                    val startDeg = -105f + (h - 1) * 30f
                    val isSelected = h == selectedHouse
                    val signIdx = (kundali.ascendantSign + h - 1) % 12
                    val sign = AstroConstants.RASHIS[signIdx]
                    val sectorColor = when (sign.element) {
                        "Fire" -> SaffronFlame
                        "Earth" -> AuspiciousEmerald
                        "Air" -> CosmicSky
                        else -> MysticViolet
                    }

                    // Filled glowing wedge for zodiac ring
                    drawArc(
                        color = if (isSelected) AntiqueGold.copy(alpha = 0.36f) else sectorColor.copy(alpha = 0.14f),
                        startAngle = startDeg,
                        sweepAngle = 30f,
                        useCenter = true,
                        topLeft = Offset(c.x - maxR, c.y - maxR),
                        size = Size(maxR * 2f, maxR * 2f)
                    )
                    // Crisp house dividing spoke
                    val divRad = startDeg * PI / 180.0
                    drawLine(
                        color = AntiqueGold.copy(alpha = if (isSelected) 0.85f else 0.38f),
                        start = Offset(c.x + (zodiacInnerR * cos(divRad)).toFloat(), c.y + (zodiacInnerR * sin(divRad)).toFloat()),
                        end = Offset(c.x + (maxR * cos(divRad)).toFloat(), c.y + (maxR * sin(divRad)).toFloat()),
                        strokeWidth = (if (isSelected) 2.dp else 1.dp).toPx()
                    )
                    // Label glyph + H#
                    val midRad = (startDeg + 15f) * PI / 180.0
                    val labelR = (maxR + zodiacInnerR) / 2f
                    val lx = c.x + (labelR * cos(midRad)).toFloat()
                    val ly = c.y + (labelR * sin(midRad)).toFloat()
                    houseArcPaint.textSize = size.minDimension * 0.036f
                    houseArcPaint.color = if (isSelected) goldArgb else creamArgb
                    drawContext.canvas.nativeCanvas.drawText(sign.glyph, lx, ly - 1.dp.toPx(), houseArcPaint)
                    houseArcPaint.textSize = size.minDimension * 0.023f
                    houseArcPaint.color = if (isSelected) goldArgb else mutedArgb
                    drawContext.canvas.nativeCanvas.drawText("H$h", lx, ly + 10.dp.toPx(), houseArcPaint)
                }

                // Zodiac outer and inner gold rings
                drawCircle(AntiqueGold.copy(alpha = 0.85f), maxR, c, style = Stroke(width = 2.dp.toPx()))
                drawCircle(BrightGold.copy(alpha = 0.55f), zodiacInnerR, c, style = Stroke(width = 1.4.dp.toPx()))

                // Concentric planetary orbit paths (dashed golden glow)
                val dashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                val distinctRadii = listOf(0.24f, 0.305f, 0.37f, 0.435f, 0.50f, 0.575f, 0.655f, 0.725f)
                distinctRadii.forEach { frac ->
                    drawCircle(
                        color = AntiqueGold.copy(alpha = 0.22f),
                        radius = maxR * frac,
                        center = c,
                        style = Stroke(width = 1.dp.toPx(), pathEffect = dashEffect)
                    )
                }

                // Center radiant Lagna Lotus Core
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(BrightGold, SaffronFlame, Color(0xFF8B36FF)),
                        center = c,
                        radius = maxR * 0.145f
                    ),
                    radius = maxR * 0.145f * (0.94f + 0.06f * glowPulse),
                    center = c
                )
                drawCircle(
                    color = StarlightCream.copy(alpha = 0.85f),
                    radius = maxR * 0.145f,
                    center = c,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                val omPaint = android.graphics.Paint().apply {
                    color = VoidIndigo.toArgb()
                    textSize = size.minDimension * 0.044f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                    isFakeBoldText = true
                }
                drawContext.canvas.nativeCanvas.drawText("ॐ", c.x, c.y + 4.dp.toPx(), omPaint)

                // Draw ALL 9 REAL PLANETS orbiting from their real sidereal longitudes!
                val labelPaint = android.graphics.Paint().apply {
                    color = creamArgb
                    textSize = size.minDimension * 0.024f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                    isFakeBoldText = true
                }
                kundali.planets.forEach { planet ->
                    val spec = PLANET_ORBIT_SPECS[planet.name] ?: return@forEach
                    val baseAngleDeg = -90.0 + (planet.siderealLon - kundali.ascendantLon)
                    val animatedDeg = baseAngleDeg + (effectiveAngle * spec.speedMultiplier)
                    val rad = animatedDeg * PI / 180.0
                    val orbitR = maxR * spec.radiusFraction
                    val px = c.x + (orbitR * cos(rad)).toFloat()
                    val py = c.y + (orbitR * sin(rad)).toFloat()
                    val orbPx = spec.orbSizeDp.dp.toPx()

                    drawDetailedPlanet(
                        planetName = planet.name,
                        center = Offset(px, py),
                        radius = orbPx,
                        primary = spec.primaryColor,
                        secondary = spec.secondaryColor,
                        glowAlpha = glowPulse,
                        spinDeg = effectiveAngle
                    )

                    // Crisp floating label pill text
                    labelPaint.color = if (planet.retrograde) Color(0xFFFFB4B4).toArgb() else creamArgb
                    drawContext.canvas.nativeCanvas.drawText(
                        "${planet.code}${if (planet.retrograde && planet.name !in listOf("Rahu", "Ketu")) "*" else ""}",
                        px,
                        py - orbPx - 3.dp.toPx(),
                        labelPaint
                    )
                }
            }

            // Floating Play/Pause live rotation button in top-right corner
            Surface(
                color = VoidIndigo.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, AntiqueGold.copy(alpha = 0.75f)),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .minimumInteractiveComponentSize()
                    .clickable { isOrbiting = !isOrbiting }
                    .testTag("toggle_orbit_animation")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isOrbiting) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isOrbiting) "Pause rotating planets" else "Play rotating planets",
                        tint = BrightGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = if (isOrbiting) "LIVE" else "FIXED",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrightGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Interactive Navagraha Orb Legend Chips (tap any planet to inspect its house!)
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            kundali.planets.forEach { p ->
                val spec = PLANET_ORBIT_SPECS[p.name]
                val col = spec?.primaryColor ?: AntiqueGold
                val active = p.house == selectedHouse
                Surface(
                    color = if (active) col.copy(alpha = 0.28f) else TempleSlate,
                    border = BorderStroke(1.dp, if (active) col else col.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable { onSelectHouse(p.house) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(col)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${p.code} H${p.house}",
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

internal fun DrawScope.drawDetailedPlanet(
    planetName: String,
    center: Offset,
    radius: Float,
    primary: Color,
    secondary: Color,
    glowAlpha: Float,
    spinDeg: Float = 0f
) {
    // Outer soft planetary glow halo
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(primary.copy(alpha = 0.58f * glowAlpha), Color.Transparent),
            center = center,
            radius = radius * 2.15f
        ),
        radius = radius * 2.15f,
        center = center
    )

    when (planetName) {
        "Sun" -> {
            // Rotating solar corona flare rays (rich saffron-gold visible on ivory & dark)
            rotate(spinDeg, pivot = center) {
                for (i in 0 until 8) {
                    val a = (i * 45.0) * PI / 180.0
                    val innerR = radius * 0.90f
                    val outerR = radius * if (i % 2 == 0) 1.66f else 1.38f
                    val p1 = Offset(center.x + (innerR * cos(a)).toFloat(), center.y + (innerR * sin(a)).toFloat())
                    val p2 = Offset(center.x + (outerR * cos(a)).toFloat(), center.y + (outerR * sin(a)).toFloat())
                    drawLine(SaffronFlame.copy(alpha = 0.88f), p1, p2, strokeWidth = (radius * 0.19f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                }
            }
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFF7B2), Color(0xFFFFC107), SaffronFlame),
                    center = Offset(center.x - radius * 0.18f, center.y - radius * 0.18f),
                    radius = radius * 1.15f
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = Color(0xFFC25E00).copy(alpha = 0.45f),
                radius = radius,
                center = center,
                style = Stroke(width = 0.8.dp.toPx())
            )
        }
        "Saturn" -> {
            val tilt = -24f + (sin(spinDeg * PI / 180.0) * 6.0).toFloat()
            // Back tilted ring (rich antique gold visible on white parchment)
            rotate(tilt, pivot = center) {
                drawOval(
                    color = Color(0xFFC48A14).copy(alpha = 0.88f),
                    topLeft = Offset(center.x - radius * 1.88f, center.y - radius * 0.56f),
                    size = Size(radius * 3.76f, radius * 1.12f),
                    style = Stroke(width = (radius * 0.28f).coerceAtLeast(1.6f))
                )
            }
            // Planet sphere
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFBBA8FF), Color(0xFF7B68C9), Color(0xFF473B85)),
                    center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                    radius = radius * 1.25f
                ),
                radius = radius,
                center = center
            )
            // Front bright inner ring highlight
            rotate(tilt, pivot = center) {
                drawArc(
                    color = Color(0xFFE0B44A).copy(alpha = 0.96f),
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 1.66f, center.y - radius * 0.46f),
                    size = Size(radius * 3.32f, radius * 0.92f),
                    style = Stroke(width = (radius * 0.20f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
                )
            }
        }
        "Jupiter" -> {
            drawCircle(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFE8BC), primary, Color(0xFFD47B2A), Color(0xFFFFCF87), secondary),
                    startY = center.y - radius,
                    endY = center.y + radius
                ),
                radius = radius,
                center = center
            )
            val bandShift = (sin(spinDeg * PI / 180.0) * radius * 0.10f).toFloat()
            drawLine(
                color = Color(0xFF9C4D1E).copy(alpha = 0.58f),
                start = Offset(center.x - radius * 0.85f, center.y + radius * 0.10f + bandShift),
                end = Offset(center.x + radius * 0.85f, center.y + radius * 0.10f + bandShift),
                strokeWidth = (radius * 0.22f).coerceAtLeast(1.3f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFF2CF).copy(alpha = 0.55f),
                start = Offset(center.x - radius * 0.72f, center.y - radius * 0.30f + bandShift),
                end = Offset(center.x + radius * 0.72f, center.y - radius * 0.30f + bandShift),
                strokeWidth = (radius * 0.14f).coerceAtLeast(1.0f),
                cap = StrokeCap.Round
            )
        }
        "Moon" -> {
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color.White, Color(0xFFE4ECFF), Color(0xFF9EB4E6)),
                    center = Offset(center.x - radius * 0.2f, center.y - radius * 0.2f),
                    radius = radius * 1.25f
                ),
                radius = radius,
                center = center
            )
            // Soft crater shades + crisp lunar rim for white parchment contrast
            drawCircle(Color(0xFF6B7EB0).copy(alpha = 0.36f), radius * 0.24f, Offset(center.x + radius * 0.26f, center.y - radius * 0.16f))
            drawCircle(Color(0xFF6B7EB0).copy(alpha = 0.24f), radius * 0.16f, Offset(center.x - radius * 0.18f, center.y + radius * 0.28f))
            drawCircle(
                color = Color(0xFF5D72A8).copy(alpha = 0.65f),
                radius = radius,
                center = center,
                style = Stroke(width = 0.9.dp.toPx())
            )
        }
        "Mars" -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFC1A6), primary, Color(0xFFC2392B)),
                    center = Offset(center.x - radius * 0.28f, center.y - radius * 0.28f),
                    radius = radius * 1.3f
                ),
                radius = radius,
                center = center
            )
            // Subtle polar sheen
            drawCircle(
                color = Color(0xFFFFEFE6).copy(alpha = 0.42f),
                radius = radius * 0.22f,
                center = Offset(center.x + radius * 0.12f, center.y - radius * 0.48f)
            )
        }
        "Rahu", "Ketu" -> {
            // Mystical nodal rotating diamond-halo gem
            rotate(if (planetName == "Rahu") spinDeg else -spinDeg, pivot = center) {
                val d = radius * 1.28f
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(center.x, center.y - d)
                    lineTo(center.x + d, center.y)
                    lineTo(center.x, center.y + d)
                    lineTo(center.x - d, center.y)
                    close()
                }
                drawPath(path, color = secondary.copy(alpha = 0.20f))
                drawPath(path, color = secondary.copy(alpha = 0.85f), style = Stroke(width = 1.dp.toPx()))
            }
            drawCircle(
                brush = Brush.radialGradient(listOf(primary.copy(alpha = 0.96f), secondary), center = center, radius = radius),
                radius = radius * 0.88f,
                center = center
            )
            drawCircle(
                color = secondary.copy(alpha = 0.90f),
                radius = radius * 0.98f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }
        else -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.92f), primary, secondary),
                    center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                    radius = radius * 1.32f
                ),
                radius = radius,
                center = center
            )
            // Specular shimmer dot
            drawCircle(
                color = Color.White.copy(alpha = 0.55f * glowAlpha),
                radius = radius * 0.20f,
                center = Offset(center.x - radius * 0.32f, center.y - radius * 0.32f)
            )
        }
    }
}
