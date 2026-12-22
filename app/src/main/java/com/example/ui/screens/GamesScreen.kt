package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MiniGameId
import com.example.data.local.GameScoreEntity
import com.example.ui.components.StarPointsBadge
import com.example.ui.screens.games.CatchGiftsGame
import com.example.ui.screens.games.MemoryGame
import com.example.ui.screens.games.OrnamentTapGame
import com.example.ui.screens.games.TriviaGame
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticCardElevated
import com.example.ui.theme.ArcticCardSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostMuted
import com.example.ui.theme.FrostSoft
import com.example.ui.theme.LanternGold
import com.example.util.SoundEffectsManager

@Composable
fun GamesScreen(
    activeGame: MiniGameId?,
    onSelectGame: (MiniGameId?) -> Unit,
    gameScores: List<GameScoreEntity>,
    totalStars: Int,
    sound: SoundEffectsManager,
    onRecordResult: (gameId: String, score: Int, starsEarned: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val scoresMap = remember(gameScores) { gameScores.associateBy { it.gameId } }

    if (activeGame != null) {
        BackHandler {
            sound.playTap()
            onSelectGame(null)
        }
        Column(
            modifier = modifier
                .fillMaxSize()
                .widthIn(max = 720.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        sound.playTap()
                        onSelectGame(null)
                    },
                    modifier = Modifier.testTag("game_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = FrostCream
                    )
                }
                Text(
                    text = "${activeGame.emoji} ${activeGame.title}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = FrostCream,
                    modifier = Modifier.weight(1f)
                )
                StarPointsBadge(stars = totalStars)
                Spacer(Modifier.width(8.dp))
            }

            val best = scoresMap[activeGame.id]?.highScore ?: 0
            when (activeGame) {
                MiniGameId.CATCH_GIFTS -> CatchGiftsGame(
                    bestScore = best,
                    sound = sound,
                    onGameOver = { s, stars -> onRecordResult(activeGame.id, s, stars) }
                )
                MiniGameId.MEMORY -> MemoryGame(
                    bestScore = best,
                    sound = sound,
                    onGameOver = { s, stars -> onRecordResult(activeGame.id, s, stars) }
                )
                MiniGameId.TRIVIA -> TriviaGame(
                    bestScore = best,
                    sound = sound,
                    onGameOver = { s, stars -> onRecordResult(activeGame.id, s, stars) }
                )
                MiniGameId.ORNAMENT_TAP -> OrnamentTapGame(
                    bestScore = best,
                    sound = sound,
                    onGameOver = { s, stars -> onRecordResult(activeGame.id, s, stars) }
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Παιχνίδια Γιορτών 🎮",
                        style = MaterialTheme.typography.headlineLarge,
                        color = FrostCream
                    )
                    Text(
                        text = "Απλά & χαρούμενα για μικρούς και μεγάλους!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FrostSoft
                    )
                }
                StarPointsBadge(stars = totalStars)
            }
        }

        items(MiniGameId.entries) { game ->
            val record = scoresMap[game.id]
            Card(
                onClick = {
                    sound.playSleighBells()
                    onSelectGame(game)
                },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ArcticCardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ArcticBorder, RoundedCornerShape(24.dp))
                    .testTag("game_card_${game.id}")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(ArcticCardElevated)
                            .border(1.dp, LanternGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = game.emoji, fontSize = 32.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = game.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = FrostCream
                        )
                        Text(
                            text = game.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = FrostSoft
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = null,
                                tint = LanternGold,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (record != null) "Ρεκόρ: ${record.highScore} • ${record.timesPlayed} παιχνίδια" else "Δεν έχεις παίξει ακόμα!",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (record != null) AuroraTeal else FrostMuted
                            )
                        }
                    }
                    Surface(
                        color = LanternGold,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = "Έναρξη",
                                tint = ArcticMidnight
                            )
                        }
                    }
                }
            }
        }
    }
}
