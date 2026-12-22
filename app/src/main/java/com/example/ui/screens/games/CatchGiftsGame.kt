package com.example.ui.screens.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticCardSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryRed
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostSoft
import com.example.ui.theme.LanternGold
import com.example.util.SoundEffectsManager
import kotlin.math.abs
import kotlin.random.Random

private enum class ItemKind { GIFT, STAR, SNOWBALL }

private data class FallingItem(
    val id: Int,
    var x: Float, // 0..1
    var y: Float, // 0..1
    val speed: Float,
    val kind: ItemKind
)

@Composable
fun CatchGiftsGame(
    bestScore: Int,
    sound: SoundEffectsManager,
    onGameOver: (score: Int, starsEarned: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isRunning by remember { mutableStateOf(false) }
    var isFinished by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var sleighX by remember { mutableFloatStateOf(0.5f) } // 0..1
    val items = remember { mutableStateListOf<FallingItem>() }
    var nextId by remember { mutableIntStateOf(0) }
    var spawnTimer by remember { mutableFloatStateOf(0f) }

    fun restart() {
        score = 0
        lives = 3
        sleighX = 0.5f
        items.clear()
        spawnTimer = 0f
        isFinished = false
        isRunning = true
        sound.playSleighBells()
    }

    LaunchedEffect(isRunning) {
        if (!isRunning) return@LaunchedEffect
        var lastNanos = 0L
        val rng = Random(System.currentTimeMillis())

        while (isRunning && lives > 0) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) {
                    lastNanos = nanos
                    return@withFrameNanos
                }
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos

                spawnTimer += dt
                val difficulty = (1f + score / 250f).coerceAtMost(2.6f)
                val interval = (0.85f / difficulty).coerceAtLeast(0.32f)
                if (spawnTimer >= interval) {
                    spawnTimer = 0f
                    val roll = rng.nextFloat()
                    val kind = when {
                        roll < 0.22f -> ItemKind.SNOWBALL
                        roll < 0.38f -> ItemKind.STAR
                        else -> ItemKind.GIFT
                    }
                    items.add(
                        FallingItem(
                            id = nextId++,
                            x = 0.08f + rng.nextFloat() * 0.84f,
                            y = -0.05f,
                            speed = (0.34f + rng.nextFloat() * 0.16f) * difficulty,
                            kind = kind
                        )
                    )
                }

                val iter = items.listIterator()
                while (iter.hasNext()) {
                    val item = iter.next()
                    val updatedY = item.y + item.speed * dt
                    // Catch zone near bottom (y between 0.78 and 0.90)
                    if (updatedY in 0.78f..0.90f && abs(item.x - sleighX) < 0.12f) {
                        when (item.kind) {
                            ItemKind.GIFT -> {
                                score += 10
                                sound.playGiftCatch()
                            }
                            ItemKind.STAR -> {
                                score += 25
                                sound.playSparkle()
                            }
                            ItemKind.SNOWBALL -> {
                                lives -= 1
                                sound.playSoftOops()
                            }
                        }
                        iter.remove()
                    } else if (updatedY > 1.05f) {
                        iter.remove()
                    } else {
                        iter.set(item.copy(y = updatedY))
                    }
                }

                if (lives <= 0) {
                    isRunning = false
                    isFinished = true
                    sound.playVictory()
                    onGameOver(score, (score / 10).coerceAtLeast(5))
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // HUD Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArcticCardSurface, RoundedCornerShape(18.dp))
                .border(1.dp, ArcticBorder, RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Σκορ", style = MaterialTheme.typography.labelSmall, color = FrostSoft)
                Text(
                    text = "$score",
                    style = MaterialTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                    color = LanternGold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                repeat(3) { idx ->
                    Icon(
                        imageVector = if (idx < lives) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Ζωή",
                        tint = CranberryRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Ρεκόρ", style = MaterialTheme.typography.labelSmall, color = FrostSoft)
                Text(
                    text = "${maxOf(bestScore, score)}",
                    style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                    color = AuroraTeal
                )
            }
        }

        // Game Arena
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(ArcticMidnight, Color(0xFF102A4B), Color(0xFF193C66))
                    )
                )
                .border(1.5.dp, LanternGold.copy(alpha = 0.4f), RoundedCornerShape(26.dp))
                .pointerInput(Unit) {
                    detectHorizontalDragGestures { change, dragAmount ->
                        change.consume()
                        sleighX = (sleighX + dragAmount / size.width.toFloat()).coerceIn(0.10f, 0.90f)
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        sleighX = (offset.x / size.width.toFloat()).coerceIn(0.10f, 0.90f)
                    }
                }
        ) {
            // Render falling items and sleigh on Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Snowy ground band
                drawRect(
                    color = FrostCream.copy(alpha = 0.14f),
                    topLeft = Offset(0f, h * 0.89f),
                    size = Size(w, h * 0.11f)
                )

                // Falling items
                for (item in items) {
                    val cx = item.x * w
                    val cy = item.y * h
                    when (item.kind) {
                        ItemKind.GIFT -> {
                            val s = 34.dp.toPx()
                            drawRoundRect(
                                color = CranberryRed,
                                topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                size = Size(s, s),
                                cornerRadius = CornerRadius(6.dp.toPx())
                            )
                            drawRect(
                                color = LanternGold,
                                topLeft = Offset(cx - 3.dp.toPx(), cy - s / 2f),
                                size = Size(6.dp.toPx(), s)
                            )
                            drawRect(
                                color = LanternGold,
                                topLeft = Offset(cx - s / 2f, cy - 3.dp.toPx()),
                                size = Size(s, 6.dp.toPx())
                            )
                        }
                        ItemKind.STAR -> {
                            drawCircle(
                                color = LanternGold.copy(alpha = 0.35f),
                                radius = 22.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = LanternGold,
                                radius = 12.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5.dp.toPx(),
                                center = Offset(cx - 2.dp.toPx(), cy - 2.dp.toPx())
                            )
                        }
                        ItemKind.SNOWBALL -> {
                            drawCircle(
                                color = FrostCream,
                                radius = 15.dp.toPx(),
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color(0xFFAAD4F5),
                                radius = 15.dp.toPx(),
                                center = Offset(cx, cy),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                            )
                        }
                    }
                }

                // Sleigh at bottom
                val sx = sleighX * w
                val sy = h * 0.85f
                val sw = 74.dp.toPx()
                val sh = 24.dp.toPx()
                // Gold runner
                drawRoundRect(
                    color = LanternGold,
                    topLeft = Offset(sx - sw * 0.56f, sy + sh * 0.52f),
                    size = Size(sw * 1.12f, 5.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                // Red sleigh body
                drawRoundRect(
                    color = CranberryRed,
                    topLeft = Offset(sx - sw / 2f, sy - sh / 2f),
                    size = Size(sw, sh),
                    cornerRadius = CornerRadius(10.dp.toPx())
                )
                // Rim
                drawRoundRect(
                    color = FrostCream,
                    topLeft = Offset(sx - sw / 2f, sy - sh / 2f),
                    size = Size(sw, 6.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }

            if (!isRunning) {
                Surface(
                    color = ArcticMidnight.copy(alpha = 0.82f),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = if (isFinished) "🎉" else "🎁", fontSize = 56.sp)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (isFinished) "Μπράβο! Σκορ: $score" else "Πιάσε τα Δώρα!",
                            style = MaterialTheme.typography.headlineMedium,
                            color = LanternGold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Σύρε δεξιά-αριστερά το έλκηθρο. Πιάσε 🎁 (+10) & ⭐ (+25), απέφυγε ❄️!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = FrostSoft,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(Modifier.height(18.dp))
                        Button(
                            onClick = { restart() },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LanternGold,
                                contentColor = ArcticMidnight
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("catch_game_start_button")
                        ) {
                            Icon(Icons.Filled.Replay, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isFinished) "Παίξε Ξανά" else "Έναρξη!", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
