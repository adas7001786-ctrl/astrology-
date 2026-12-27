package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.astro.AdvancedJyotishEngine
import com.example.astro.AstroConstants
import com.example.astro.ComputedKundali
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.AuspiciousEmerald
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CelestialTeal
import com.example.ui.theme.DoshaCoral
import com.example.ui.theme.MidnightNavy
import com.example.ui.theme.MistLavender
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.StarlightCream
import com.example.ui.theme.TempleSlate
import com.example.ui.theme.VoidIndigo
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Authentic 3-ring concentric Sudarshan Chakra Wheel (Inner = Lagna, Middle = Moon, Outer = Sun).
 */
@Composable
fun SudarshanChakraCanvas(
    kundali: ComputedKundali,
    modifier: Modifier = Modifier
) {
    val goldArgb = BrightGold.toArgb()
    val creamArgb = StarlightCream.toArgb()
    val tealArgb = CelestialTeal.toArgb()

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.radialGradient(listOf(RoyalPlum, MidnightNavy, VoidIndigo)))
            .border(1.5.dp, AntiqueGold.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(8.dp)
    ) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val rOuter = size.minDimension * 0.47f
        val rMid = rOuter * 0.72f
        val rInner = rOuter * 0.47f
        val rCore = rOuter * 0.21f

        val ringStroke = Stroke(width = 1.4.dp.toPx())
        drawCircle(AntiqueGold.copy(alpha = 0.75f), rOuter, c, style = ringStroke)
        drawCircle(CelestialTeal.copy(alpha = 0.75f), rMid, c, style = ringStroke)
        drawCircle(SaffronFlame.copy(alpha = 0.75f), rInner, c, style = ringStroke)
        drawCircle(AntiqueGold.copy(alpha = 0.22f), rCore, c)
        drawCircle(AntiqueGold.copy(alpha = 0.65f), rCore, c, style = ringStroke)

        // 12 radial spokes
        for (i in 0 until 12) {
            val ang = (i * 30.0 - 105.0) * PI / 180.0
            val p1 = Offset(c.x + (rCore * cos(ang)).toFloat(), c.y + (rCore * sin(ang)).toFloat())
            val p2 = Offset(c.x + (rOuter * cos(ang)).toFloat(), c.y + (rOuter * sin(ang)).toFloat())
            drawLine(AntiqueGold.copy(alpha = 0.35f), p1, p2, strokeWidth = 1.dp.toPx())
        }

        val numPaint = android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            isFakeBoldText = true
            textSize = size.minDimension * 0.036f
        }
        val bodyPaint = android.graphics.Paint().apply {
            textAlign = android.graphics.Paint.Align.CENTER
            isAntiAlias = true
            textSize = size.minDimension * 0.025f
        }

        fun drawRing(baseSign: Int, radiusMid: Float, colorArgb: Int) {
            numPaint.color = colorArgb
            for (h in 0 until 12) {
                val signIdx = (baseSign + h) % 12
                val ang = (h * 30.0 - 90.0) * PI / 180.0
                val x = c.x + (radiusMid * cos(ang)).toFloat()
                val y = c.y + (radiusMid * sin(ang)).toFloat()
                val codes = kundali.planets.filter { it.signIndex == signIdx }.joinToString("") { it.code.take(1) }
                drawContext.canvas.nativeCanvas.drawText("${signIdx + 1}", x, y - 2.dp.toPx(), numPaint)
                if (codes.isNotEmpty()) {
                    bodyPaint.color = creamArgb
                    drawContext.canvas.nativeCanvas.drawText(codes, x, y + 9.dp.toPx(), bodyPaint)
                }
            }
        }

        drawRing(kundali.ascendantSign, (rCore + rInner) / 2f, SaffronFlame.toArgb())
        drawRing(kundali.moonSignIndex, (rInner + rMid) / 2f, tealArgb)
        drawRing(kundali.sunSignIndex, (rMid + rOuter) / 2f, goldArgb)

        numPaint.color = goldArgb
        numPaint.textSize = size.minDimension * 0.032f
        drawContext.canvas.nativeCanvas.drawText("ॐ", c.x, c.y + 4.dp.toPx(), numPaint)
    }
}

/**
 * Authentic Lo Shu 3×3 Magic Square Grid (4-9-2 / 3-5-7 / 8-1-6).
 */
@Composable
fun LoShuGridCard(
    gridCounts: Map<Int, Int>,
    modifier: Modifier = Modifier
) {
    val rows = listOf(
        listOf(4 to "Wealth", 9 to "Fame", 2 to "Bonds"),
        listOf(3 to "Growth", 5 to "Balance", 7 to "Children"),
        listOf(8 to "Wisdom", 1 to "Career", 6 to "Allies")
    )
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (digit, plane) ->
                    val count = gridCounts[digit] ?: 0
                    val present = count > 0
                    Surface(
                        color = if (present) RoyalPlum.copy(alpha = 0.85f) else MidnightNavy.copy(alpha = 0.65f),
                        border = BorderStroke(
                            1.dp,
                            if (present) AntiqueGold.copy(alpha = 0.65f) else DoshaCoral.copy(alpha = 0.35f)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(76.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(6.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = if (present) digit.toString().repeat(count.coerceAtMost(4)) else "–",
                                style = MaterialTheme.typography.titleLarge,
                                color = if (present) BrightGold else MistLavender.copy(alpha = 0.5f),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$digit · $plane",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (present) CelestialTeal else DoshaCoral.copy(alpha = 0.75f),
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact 12-house Parashari Graha Drishti Aspect Matrix table.
 */
@Composable
fun AspectMatrixView(
    kundali: ComputedKundali,
    modifier: Modifier = Modifier
) {
    val rows = remember(kundali) { AdvancedJyotishEngine.aspectedHouseMatrixRows(kundali) }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { (planet, houses) ->
            val col = AstroConstants.GRAHAS[planet]?.color ?: AntiqueGold
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(MidnightNavy.copy(alpha = 0.75f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = planet,
                    style = MaterialTheme.typography.labelLarge,
                    color = col,
                    modifier = Modifier.width(68.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    houses.forEach { h ->
                        Surface(
                            color = col.copy(alpha = 0.18f),
                            border = BorderStroke(0.5.dp, col.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "H$h",
                                style = MaterialTheme.typography.labelSmall,
                                color = StarlightCream,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Cosmic Lucky Wallpaper live swatch tailored to the seeker's Lagna & Moon sign.
 */
@Composable
fun LuckyWallpaperPreview(
    lagnaName: String,
    moonSignName: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(190.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(VoidIndigo, RoyalPlum, accent.copy(alpha = 0.55f), MidnightNavy)
                )
            )
            .border(1.5.dp, AntiqueGold.copy(alpha = 0.7f), RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center
    ) {
        ChakraMandalaWheel(
            modifier = Modifier.size(150.dp),
            tint = AntiqueGold.copy(alpha = 0.6f),
            durationMs = 24000
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("ॐ", fontSize = 36.sp, color = BrightGold, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "$lagnaName Lagna · $moonSignName Moon",
                style = MaterialTheme.typography.labelLarge,
                color = StarlightCream
            )
            Text(
                "Take a screenshot to set as your lucky cosmic wallpaper",
                style = MaterialTheme.typography.labelSmall,
                color = AuspiciousEmerald
            )
        }
    }
}
