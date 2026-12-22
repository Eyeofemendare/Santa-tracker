package com.example.ui.screens.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticCardElevated
import com.example.ui.theme.ArcticCardSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraContainer
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryContainer
import com.example.ui.theme.CranberryRed
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostSoft
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldContainer
import com.example.util.SoundEffectsManager
import kotlinx.coroutines.delay

private data class MemoryCard(
    val id: Int,
    val emoji: String,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

private fun buildShuffledDeck(): List<MemoryCard> {
    val symbols = listOf("🎅", "🎄", "🎁", "🦌", "⭐", "⛄", "🔔", "🍪")
    return (symbols + symbols).shuffled().mapIndexed { index, emoji ->
        MemoryCard(id = index, emoji = emoji)
    }
}

@Composable
fun MemoryGame(
    bestScore: Int,
    sound: SoundEffectsManager,
    onGameOver: (score: Int, starsEarned: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var cards by remember { mutableStateOf(buildShuffledDeck()) }
    var firstIdx by remember { mutableStateOf<Int?>(null) }
    var secondIdx by remember { mutableStateOf<Int?>(null) }
    var moves by remember { mutableIntStateOf(0) }
    var pairsFound by remember { mutableIntStateOf(0) }
    var lockBoard by remember { mutableStateOf(false) }

    val isWon = pairsFound == 8

    LaunchedEffect(firstIdx, secondIdx) {
        val a = firstIdx ?: return@LaunchedEffect
        val b = secondIdx ?: return@LaunchedEffect
        lockBoard = true
        moves += 1
        delay(550L)
        if (cards[a].emoji == cards[b].emoji) {
            cards = cards.mapIndexed { idx, card ->
                if (idx == a || idx == b) card.copy(isMatched = true, isFaceUp = true) else card
            }
            pairsFound += 1
            sound.playSparkle()
            if (pairsFound == 8) {
                val score = (200 - moves * 6).coerceAtLeast(40)
                sound.playVictory()
                onGameOver(score, 25)
            }
        } else {
            cards = cards.mapIndexed { idx, card ->
                if (idx == a || idx == b) card.copy(isFaceUp = false) else card
            }
            sound.playSoftOops()
        }
        firstIdx = null
        secondIdx = null
        lockBoard = false
    }

    fun reset() {
        cards = buildShuffledDeck()
        firstIdx = null
        secondIdx = null
        moves = 0
        pairsFound = 0
        lockBoard = false
        sound.playTap()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                Text("Κινήσεις", style = MaterialTheme.typography.labelSmall, color = FrostSoft)
                Text("$moves", style = MaterialTheme.typography.headlineMedium, color = LanternGold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Ζευγάρια", style = MaterialTheme.typography.labelSmall, color = FrostSoft)
                Text("$pairsFound / 8", style = MaterialTheme.typography.headlineMedium, color = AuroraTeal)
            }
            Surface(
                onClick = { reset() },
                shape = RoundedCornerShape(14.dp),
                color = ArcticCardElevated,
                modifier = Modifier.testTag("memory_reset_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Replay, contentDescription = "Νέο παιχνίδι", tint = FrostCream)
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            itemsIndexed(cards, key = { _, card -> card.id }) { idx, card ->
                val rotation by animateFloatAsState(
                    targetValue = if (card.isFaceUp || card.isMatched) 180f else 0f,
                    animationSpec = tween(260),
                    label = "flip"
                )
                val showFront = rotation >= 90f

                Box(
                    modifier = Modifier
                        .aspectRatio(0.85f)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            when {
                                card.isMatched -> AuroraContainer
                                showFront -> LanternGoldContainer
                                else -> CranberryContainer
                            }
                        )
                        .border(
                            width = 1.5.dp,
                            color = when {
                                card.isMatched -> AuroraTeal
                                showFront -> LanternGold
                                else -> CranberryRed.copy(alpha = 0.7f)
                            },
                            shape = RoundedCornerShape(18.dp)
                        )
                        .clickable(enabled = !lockBoard && !card.isFaceUp && !card.isMatched) {
                            sound.playTap()
                            cards = cards.mapIndexed { i, c ->
                                if (i == idx) c.copy(isFaceUp = true) else c
                            }
                            if (firstIdx == null) {
                                firstIdx = idx
                            } else if (secondIdx == null && idx != firstIdx) {
                                secondIdx = idx
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (showFront) {
                        Text(
                            text = card.emoji,
                            fontSize = 34.sp,
                            modifier = Modifier.graphicsLayer { rotationY = 180f }
                        )
                    } else {
                        Text(
                            text = "❄️",
                            fontSize = 24.sp
                        )
                    }
                }
            }
        }

        if (isWon) {
            val score = (200 - moves * 6).coerceAtLeast(40)
            Surface(
                color = LanternGoldContainer,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, LanternGold, RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Μπράβο! Τα βρήκες όλα! 🎉",
                            style = MaterialTheme.typography.titleMedium,
                            color = LanternGold
                        )
                        Text(
                            text = "Σκορ: $score • Ρεκόρ: ${maxOf(bestScore, score)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = FrostCream
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { reset() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LanternGold,
                            contentColor = ArcticMidnight
                        )
                    ) {
                        Text("Ξανά", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
