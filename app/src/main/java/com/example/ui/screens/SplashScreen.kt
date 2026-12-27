package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.ChakraMandalaWheel
import com.example.ui.theme.AntiqueGold
import com.example.ui.theme.HeroScrimDark
import com.example.ui.theme.SaffronFlame
import com.example.ui.theme.VoidIndigo
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onFinished: () -> Unit
) {
    val progress = remember { Animatable(0f) }
    val titleScale = remember { Animatable(0.84f) }
    val titleAlpha = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "splashPulse")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
    val wheelScale by infinite.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wheelScale"
    )

    LaunchedEffect(Unit) {
        titleAlpha.animateTo(1f, tween(700))
        titleScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        progress.animateTo(1f, tween(1700, easing = FastOutSlowInEasing))
        delay(250)
        onFinished()
    }

    val preview = if (LocalInspectionMode.current) painterResource(R.drawable.img_vedic_bright_banner) else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidIndigo)
    ) {
        AsyncImage(
            model = R.drawable.img_vedic_bright_banner,
            contentDescription = "Bright Vedic celestial temple observatory",
            placeholder = preview,
            error = preview,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.96f)
        )

        // Luminous warm-indigo bottom scrim preserving vibrant sunrise art above
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to HeroScrimDark.copy(alpha = 0.20f),
                        0.45f to Color.Transparent,
                        0.72f to HeroScrimDark.copy(alpha = 0.68f),
                        1.0f to HeroScrimDark.copy(alpha = 0.94f)
                    )
                )
        )

        // Floating golden chakra overlay halo centered over sky
        ChakraMandalaWheel(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 84.dp)
                .size(210.dp)
                .scale(wheelScale)
                .alpha(glowPulse * 0.70f),
            tint = Color(0xFFFFE598),
            durationMs = 14000
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 48.dp)
                .scale(titleScale.value)
                .alpha(titleAlpha.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "ॐ ज्योतिष वेद",
                color = Color(0xFFFFE8A6).copy(alpha = glowPulse),
                style = MaterialTheme.typography.titleMedium,
                letterSpacing = 3.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "JyotishVeda",
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "189 Vedic Tools · Live Planets · AI Guruji",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFF3EEFF),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(28.dp))
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier
                    .width(200.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(10.dp)),
                color = Color(0xFFFFCB47),
                trackColor = Color.White.copy(alpha = 0.25f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Aligning planetary ephemeris…",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFFFE598).copy(alpha = 0.90f)
            )
        }
    }
}
