package com.example.ui.screens.games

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.HolidayCatalog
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
import kotlin.random.Random

@Composable
fun TriviaGame(
    bestScore: Int,
    sound: SoundEffectsManager,
    onGameOver: (score: Int, starsEarned: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember { HolidayCatalog.triviaQuestions.shuffled() }
    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    val q = questions[currentIndex]

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (finished) {
            Card(
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(containerColor = ArcticCardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, LanternGold, RoundedCornerShape(26.dp))
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = if (score >= 70) "🏆" else "🎄", fontSize = 64.sp)
                    Text(
                        text = "Τέλος Κουίζ!",
                        style = MaterialTheme.typography.headlineLarge,
                        color = LanternGold
                    )
                    Text(
                        text = "Σκορ: $score / ${questions.size * 10}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = FrostCream
                    )
                    Text(
                        text = "Ρεκόρ: ${maxOf(bestScore, score)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AuroraTeal
                    )
                    Spacer(Modifier.height(6.dp))
                    Button(
                        onClick = {
                            currentIndex = 0
                            selectedOption = null
                            score = 0
                            finished = false
                            sound.playSleighBells()
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LanternGold,
                            contentColor = ArcticMidnight
                        ),
                        modifier = Modifier.height(52.dp)
                    ) {
                        Icon(Icons.Filled.Replay, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Παίξε Ξανά", fontWeight = FontWeight.Bold)
                    }
                }
            }
            return@Column
        }

        // Progress HUD
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ερώτηση ${currentIndex + 1} / ${questions.size}",
                style = MaterialTheme.typography.titleMedium,
                color = FrostCream
            )
            Text(
                text = "Σκορ: $score",
                style = MaterialTheme.typography.titleMedium,
                color = LanternGold
            )
        }
        LinearProgressIndicator(
            progress = { (currentIndex + 1f) / questions.size },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50)),
            color = LanternGold,
            trackColor = ArcticCardSurface
        )

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = ArcticCardElevated),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, LanternGold.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
        ) {
            Text(
                text = q.question,
                style = MaterialTheme.typography.headlineMedium,
                color = FrostCream,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            q.options.forEachIndexed { idx, option ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bgColor = when {
                    selectedOption == null -> ArcticCardSurface
                    isCorrect -> AuroraContainer
                    isSelected -> CranberryContainer
                    else -> ArcticCardSurface.copy(alpha = 0.6f)
                }
                val borderColor = when {
                    selectedOption == null -> ArcticBorder
                    isCorrect -> AuroraTeal
                    isSelected -> CranberryRed
                    else -> ArcticBorder.copy(alpha = 0.4f)
                }

                Surface(
                    onClick = {
                        if (selectedOption == null) {
                            selectedOption = idx
                            if (idx == q.correctIndex) {
                                score += 10
                                sound.playSparkle()
                            } else {
                                sound.playSoftOops()
                            }
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, borderColor, RoundedCornerShape(18.dp))
                        .testTag("trivia_option_$idx")
                ) {
                    Text(
                        text = option,
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostCream,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
                    )
                }
            }
        }

        if (selectedOption != null) {
            Surface(
                color = LanternGoldContainer,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LanternGold.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = "💡 ${q.funFact}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = FrostCream,
                    modifier = Modifier.padding(14.dp)
                )
            }
            Button(
                onClick = {
                    if (currentIndex + 1 < questions.size) {
                        currentIndex += 1
                        selectedOption = null
                    } else {
                        finished = true
                        sound.playVictory()
                        onGameOver(score, (score / 4).coerceAtLeast(10))
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LanternGold,
                    contentColor = ArcticMidnight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = if (currentIndex + 1 < questions.size) "Επόμενη Ερώτηση" else "Δες το Σκορ!",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun OrnamentTapGame(
    bestScore: Int,
    sound: SoundEffectsManager,
    onGameOver: (score: Int, starsEarned: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var running by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var activeSlot by remember { mutableIntStateOf(4) }
    var activeEmoji by remember { mutableStateOf("⭐") }
    var isBonus by remember { mutableStateOf(true) }

    val goodEmojis = remember { listOf("🎁", "⭐", "🔔", "🎄", "🍪") }

    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        val rng = Random(System.currentTimeMillis())
        while (running && timeLeft > 0) {
            activeSlot = rng.nextInt(9)
            isBonus = rng.nextFloat() > 0.2f
            activeEmoji = if (isBonus) goodEmojis.random(rng) else "🧊"
            delay(820L)
            timeLeft -= 1
        }
        if (timeLeft <= 0 && running) {
            running = false
            finished = true
            sound.playVictory()
            onGameOver(score, (score / 8).coerceAtLeast(5))
        }
    }

    fun start() {
        score = 0
        timeLeft = 30
        finished = false
        running = true
        sound.playSleighBells()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                Text("Χρόνος", style = MaterialTheme.typography.labelSmall, color = FrostSoft)
                Text("${timeLeft}''", style = MaterialTheme.typography.headlineMedium, color = CranberryRed)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Σκορ", style = MaterialTheme.typography.labelSmall, color = FrostSoft)
                Text("$score", style = MaterialTheme.typography.headlineMedium, color = LanternGold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Ρεκόρ", style = MaterialTheme.typography.labelSmall, color = FrostSoft)
                Text("${maxOf(bestScore, score)}", style = MaterialTheme.typography.headlineMedium, color = AuroraTeal)
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(9) { slot ->
                val lit = running && slot == activeSlot
                Box(
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            when {
                                lit && isBonus -> LanternGoldContainer
                                lit -> CranberryContainer
                                else -> ArcticCardSurface
                            }
                        )
                        .border(
                            width = if (lit) 2.5.dp else 1.dp,
                            color = when {
                                lit && isBonus -> LanternGold
                                lit -> CranberryRed
                                else -> ArcticBorder
                            },
                            shape = RoundedCornerShape(22.dp)
                        )
                        .clickable(enabled = lit) {
                            if (isBonus) {
                                score += 10
                                sound.playGiftCatch()
                            } else {
                                score = (score - 5).coerceAtLeast(0)
                                sound.playSoftOops()
                            }
                            activeSlot = -1
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (lit) activeEmoji else "❄️",
                        fontSize = if (lit) 44.sp else 24.sp
                    )
                }
            }
        }

        if (!running) {
            Button(
                onClick = { start() },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LanternGold,
                    contentColor = ArcticMidnight
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("ornament_tap_start_button")
            ) {
                Icon(Icons.Filled.Replay, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (finished) "Μπράβο ($score)! Παίξε Ξανά" else "Έναρξη (30 Δευτ.)",
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Text(
                text = "Πάτησε γρήγορα τα στολίδια (+10), απέφυγε τα παγάκια 🧊 (-5)!",
                style = MaterialTheme.typography.bodyMedium,
                color = FrostSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
