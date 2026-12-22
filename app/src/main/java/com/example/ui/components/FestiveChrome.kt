package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticDeepSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.FrostCream
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldContainer
import kotlin.math.sin
import kotlin.random.Random

private data class SnowflakeSeed(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radius: Float,
    val alpha: Float,
    val swayAmplitude: Float,
    val swayFreq: Float
)

@Composable
fun ArcticNightBackground(
    modifier: Modifier = Modifier,
    showSnow: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        ArcticMidnight,
                        Color(0xFF0D213B),
                        ArcticDeepSurface
                    )
                )
            )
    ) {
        // Subtle aurora glow in top corner
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(AuroraTeal.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.06f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.06f),
                radius = size.width * 0.65f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(LanternGold.copy(alpha = 0.08f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.12f),
                    radius = size.width * 0.55f
                ),
                center = Offset(size.width * 0.15f, size.height * 0.12f),
                radius = size.width * 0.55f
            )
        }

        content()

        if (showSnow) {
            SnowfallOverlay(modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
fun SnowfallOverlay(
    modifier: Modifier = Modifier,
    flakeCount: Int = 28
) {
    val seeds = remember(flakeCount) {
        val rng = Random(2026)
        List(flakeCount) {
            SnowflakeSeed(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.65f + rng.nextFloat() * 0.9f,
                radius = 1.6f + rng.nextFloat() * 2.8f,
                alpha = 0.18f + rng.nextFloat() * 0.36f,
                swayAmplitude = 8f + rng.nextFloat() * 16f,
                swayFreq = 1.5f + rng.nextFloat() * 2.5f
            )
        }
    }
    val transition = rememberInfiniteTransition(label = "snow")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snowPhase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        for (flake in seeds) {
            val yFrac = (flake.yOffset + phase * flake.speed) % 1f
            val sway = sin((yFrac * flake.swayFreq * Math.PI * 2).toFloat()) * flake.swayAmplitude
            val x = (flake.xFraction * w + sway).coerceIn(0f, w)
            val y = yFrac * h
            drawCircle(
                color = FrostCream.copy(alpha = flake.alpha),
                radius = flake.radius * density,
                center = Offset(x, y)
            )
        }
    }
}

@Composable
fun StarPointsBadge(
    stars: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(LanternGoldContainer.copy(alpha = 0.92f), RoundedCornerShape(50))
            .border(1.dp, LanternGold.copy(alpha = 0.45f), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = "Χριστουγεννιάτικα αστέρια",
            tint = LanternGold,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = "$stars",
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = LanternGold
        )
    }
}

@Composable
fun FestiveCardBorderModifier(): Modifier =
    Modifier.border(1.dp, ArcticBorder.copy(alpha = 0.7f), RoundedCornerShape(24.dp))
