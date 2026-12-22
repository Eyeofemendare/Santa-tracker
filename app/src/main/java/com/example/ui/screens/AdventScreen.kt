package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdventSurprise
import com.example.data.HolidayCatalog
import com.example.data.MiniGameId
import com.example.data.local.AdventDayEntity
import com.example.ui.components.StarPointsBadge
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticCardElevated
import com.example.ui.theme.ArcticCardSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraContainer
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryContainer
import com.example.ui.theme.CranberryDeep
import com.example.ui.theme.CranberryRed
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostMuted
import com.example.ui.theme.FrostSoft
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldContainer
import com.example.ui.theme.NotoSerifFontFamily

@Composable
fun AdventScreen(
    currentDecemberDay: Int,
    openedEntities: List<AdventDayEntity>,
    unlockAll: Boolean,
    totalStars: Int,
    onToggleUnlockAll: (Boolean) -> Unit,
    onOpenDay: (Int) -> Unit,
    onLaunchGame: (MiniGameId) -> Unit,
    modifier: Modifier = Modifier
) {
    val openedSet = remember(openedEntities) {
        openedEntities.filter { it.isOpened }.map { it.day }.toSet()
    }
    var selectedSurprise by remember { mutableStateOf<AdventSurprise?>(null) }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 82.dp),
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ημερολόγιο Advent 🎁",
                        style = MaterialTheme.typography.headlineLarge,
                        color = FrostCream
                    )
                    Text(
                        text = "Μία καθημερινή έκπληξη & μίνι-παιχνίδι",
                        style = MaterialTheme.typography.bodyMedium,
                        color = FrostSoft
                    )
                }
                StarPointsBadge(stars = totalStars)
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ArcticCardSurface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LanternGold.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${openedSet.size} / 24 πόρτες ανοιχτές",
                            style = MaterialTheme.typography.titleMedium,
                            color = FrostCream
                        )
                        Text(
                            text = "Σήμερα: $currentDecemberDay Δεκ",
                            style = MaterialTheme.typography.labelMedium,
                            color = LanternGold
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { openedSet.size / 24f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = LanternGold,
                        trackColor = ArcticMidnight
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Άνοιγμα όλων (προεπισκόπηση)",
                            style = MaterialTheme.typography.bodySmall,
                            color = FrostSoft
                        )
                        Switch(
                            checked = unlockAll,
                            onCheckedChange = onToggleUnlockAll,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ArcticMidnight,
                                checkedTrackColor = AuroraTeal
                            ),
                            modifier = Modifier.testTag("advent_unlock_all_switch")
                        )
                    }
                }
            }
        }

        items(HolidayCatalog.adventSurprises, key = { it.day }) { surprise ->
            val isOpened = surprise.day in openedSet
            val isUnlocked = unlockAll || surprise.day <= currentDecemberDay
            val isToday = surprise.day == currentDecemberDay && !isOpened

            AdventDoorTile(
                surprise = surprise,
                isOpened = isOpened,
                isUnlocked = isUnlocked,
                isToday = isToday,
                onClick = {
                    if (isUnlocked) {
                        onOpenDay(surprise.day)
                        selectedSurprise = surprise
                    }
                }
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Spacer(Modifier.height(8.dp))
        }
    }

    selectedSurprise?.let { surprise ->
        AlertDialog(
            onDismissRequest = { selectedSurprise = null },
            containerColor = ArcticCardElevated,
            shape = RoundedCornerShape(28.dp),
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(LanternGoldContainer)
                            .border(2.dp, LanternGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = surprise.emoji, fontSize = 32.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Ημέρα ${surprise.day}: ${surprise.title}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = LanternGold,
                        textAlign = TextAlign.Center
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = surprise.message,
                        fontFamily = NotoSerifFontFamily,
                        fontSize = 15.sp,
                        color = FrostCream,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        color = AuroraContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Αποστολή της ημέρας:",
                                style = MaterialTheme.typography.labelMedium,
                                color = AuroraTeal
                            )
                            Text(
                                text = surprise.activityTip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = FrostCream
                            )
                        }
                    }
                    Surface(
                        color = CranberryContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = surprise.gameId.emoji, fontSize = 24.sp)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Ξεκλειδώθηκε μίνι-παιχνίδι!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = LanternGold
                                )
                                Text(
                                    text = surprise.gameId.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = FrostCream
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val game = surprise.gameId
                        selectedSurprise = null
                        onLaunchGame(game)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LanternGold,
                        contentColor = ArcticMidnight
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.testTag("advent_play_game_button")
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Παίξε Τώρα!")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedSurprise = null }) {
                    Text("Κλείσιμο", color = FrostSoft)
                }
            }
        )
    }
}

@Composable
private fun AdventDoorTile(
    surprise: AdventSurprise,
    isOpened: Boolean,
    isUnlocked: Boolean,
    isToday: Boolean,
    onClick: () -> Unit
) {
    val bgBrush = when {
        isOpened -> Brush.linearGradient(listOf(LanternGoldContainer, ArcticCardElevated))
        !isUnlocked -> Brush.linearGradient(listOf(ArcticCardSurface.copy(alpha = 0.7f), ArcticMidnight))
        surprise.day % 3 == 0 -> Brush.linearGradient(listOf(AuroraContainer, ArcticCardElevated))
        surprise.day % 2 == 0 -> Brush.linearGradient(listOf(CranberryRed, CranberryDeep))
        else -> Brush.linearGradient(listOf(ArcticCardElevated, ArcticCardSurface))
    }

    val borderColor = when {
        isToday -> LanternGold
        isOpened -> LanternGold.copy(alpha = 0.65f)
        isUnlocked -> FrostCream.copy(alpha = 0.3f)
        else -> ArcticBorder.copy(alpha = 0.5f)
    }

    Box(
        modifier = Modifier
            .aspectRatio(0.95f)
            .clip(RoundedCornerShape(18.dp))
            .background(bgBrush)
            .border(
                width = if (isToday) 2.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(enabled = isUnlocked, onClick = onClick)
            .testTag("advent_door_${surprise.day}"),
        contentAlignment = Alignment.Center
    ) {
        if (isOpened) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = surprise.emoji, fontSize = 26.sp)
                Text(
                    text = "${surprise.day}",
                    style = MaterialTheme.typography.labelMedium,
                    color = LanternGold
                )
            }
        } else if (isUnlocked) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = null,
                    tint = if (isToday) LanternGold else FrostCream.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${surprise.day}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isToday) LanternGold else FrostCream
                )
                if (isToday) {
                    Text(
                        text = "ΣΗΜΕΡΑ",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = LanternGold
                    )
                }
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Κλειδωμένη μέρα",
                    tint = FrostMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${surprise.day}",
                    style = MaterialTheme.typography.titleMedium,
                    color = FrostMuted
                )
            }
        }
    }
}
