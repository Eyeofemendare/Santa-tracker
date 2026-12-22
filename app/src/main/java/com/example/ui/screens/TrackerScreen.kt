package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.HolidayCatalog
import com.example.data.SantaRouteStop
import com.example.data.WorkshopStation
import com.example.ui.components.StarPointsBadge
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticCardElevated
import com.example.ui.theme.ArcticCardSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraContainer
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryContainer
import com.example.ui.theme.CranberryRed
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostMuted
import com.example.ui.theme.FrostSoft
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldContainer
import com.example.viewmodel.CountdownParts
import com.example.viewmodel.HolidayClockState

@Composable
fun TrackerScreen(
    clock: HolidayClockState,
    forceFlightPreview: Boolean,
    totalStars: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    onToggleFlightPreview: (Boolean) -> Unit,
    onOpenChat: () -> Unit,
    onOpenLetter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showLiveFlight = clock.isSantaTravelingToday || forceFlightPreview
    var selectedStopIndex by remember { mutableIntStateOf(5) } // Default highlight: Αθήνα!

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (showLiveFlight) "Ζωντανή Πτήση 🛷" else "Βόρειος Πόλος 🎄",
                        style = MaterialTheme.typography.headlineLarge,
                        color = FrostCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (clock.isSantaTravelingToday) {
                            "Ο Άγιος Βασίλης μοιράζει δώρα τώρα!"
                        } else if (forceFlightPreview) {
                            "Δοκιμαστική πτήση του έλκηθρου στον χάρτη"
                        } else {
                            "Τα ξωτικά ετοιμάζουν τα δώρα στο εργαστήριο"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = FrostSoft
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StarPointsBadge(stars = totalStars)
                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                            contentDescription = stringResource(R.string.cd_sound_toggle),
                            tint = if (soundEnabled) LanternGold else FrostMuted
                        )
                    }
                }
            }
        }

        // Mode Toggle Pill (Workshop vs Live Flight Map)
        item {
            ModeToggleRow(
                showLiveFlight = showLiveFlight,
                isTravelingToday = clock.isSantaTravelingToday,
                onSelect = onToggleFlightPreview
            )
        }

        // Main Hero: Workshop OR Live Flight Map
        item {
            AnimatedContent(targetState = showLiveFlight, label = "trackerHero") { flightMode ->
                if (flightMode) {
                    LiveSantaMapCard(
                        stops = HolidayCatalog.santaRouteStops,
                        selectedStopIndex = selectedStopIndex,
                        onSelectStop = { selectedStopIndex = it }
                    )
                } else {
                    WorkshopHeroCard(
                        onPreviewFlight = { onToggleFlightPreview(true) }
                    )
                }
            }
        }

        // Selected Stop Detail when in Flight Mode OR Workshop Quick Actions
        if (showLiveFlight) {
            item {
                val stop = HolidayCatalog.santaRouteStops.getOrNull(selectedStopIndex)
                    ?: HolidayCatalog.santaRouteStops.first()
                StopDetailCard(stop = stop)
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(HolidayCatalog.santaRouteStops) { stop ->
                        val isSelected = stop.id == selectedStopIndex
                        Surface(
                            onClick = { selectedStopIndex = stop.id },
                            shape = RoundedCornerShape(50),
                            color = if (isSelected) LanternGold else ArcticCardSurface,
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (isSelected) LanternGold else ArcticBorder,
                                    RoundedCornerShape(50)
                                )
                                .testTag("stop_chip_${stop.id}")
                        ) {
                            Text(
                                text = stop.city,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) ArcticMidnight else FrostCream,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }
        }

        // Dual Countdowns: Christmas & New Year
        item {
            Text(
                text = "Αντίστροφη Μέτρηση",
                style = MaterialTheme.typography.titleLarge,
                color = FrostCream
            )
        }

        item {
            CountdownBannerCard(
                title = "Χριστούγεννα",
                subtitle = "25 Δεκεμβρίου",
                parts = clock.christmas,
                accentColor = CranberryRed,
                containerColor = CranberryContainer,
                todayMessage = "Καλά Χριστούγεννα! Ο Άγιος Βασίλης ταξιδεύει!",
                icon = Icons.Filled.CardGiftcard
            )
        }

        item {
            CountdownBannerCard(
                title = "Πρωτοχρονιά",
                subtitle = "1 Ιανουαρίου",
                parts = clock.newYear,
                accentColor = AuroraTeal,
                containerColor = AuroraContainer,
                todayMessage = "Καλή Χρονιά με υγεία, χαρά και μαγεία!",
                icon = Icons.Filled.Celebration
            )
        }

        // Workshop Live Preparations section (always visible on non-travel days)
        if (!showLiveFlight) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Τι συμβαίνει στο Εργαστήριο",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostCream
                    )
                    Surface(
                        color = AuroraContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "Ζωντανά",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            items(HolidayCatalog.workshopStations) { station ->
                WorkshopStationCard(station = station)
            }
        }

        // Quick Action CTA Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onOpenChat,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cta_chat_santa"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LanternGold,
                        contentColor = ArcticMidnight
                    )
                ) {
                    Text(
                        text = "Μίλα στον Άγιο",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Button(
                    onClick = onOpenLetter,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("cta_write_letter"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CranberryRed,
                        contentColor = FrostCream
                    )
                ) {
                    Text(
                        text = "Γράψε Γράμμα",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

@Composable
private fun ModeToggleRow(
    showLiveFlight: Boolean,
    isTravelingToday: Boolean,
    onSelect: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ArcticCardSurface, RoundedCornerShape(50))
            .border(1.dp, ArcticBorder, RoundedCornerShape(50))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val workshopSelected = !showLiveFlight
        Surface(
            onClick = { onSelect(false) },
            shape = RoundedCornerShape(50),
            color = if (workshopSelected) LanternGold else Color.Transparent,
            modifier = Modifier
                .weight(1f)
                .testTag("mode_workshop_tab")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = null,
                    tint = if (workshopSelected) ArcticMidnight else FrostSoft,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Εργαστήριο",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (workshopSelected) ArcticMidnight else FrostSoft
                )
            }
        }

        Surface(
            onClick = { onSelect(true) },
            shape = RoundedCornerShape(50),
            color = if (showLiveFlight) CranberryRed else Color.Transparent,
            modifier = Modifier
                .weight(1f)
                .testTag("mode_flight_tab")
        ) {
            Row(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FlightTakeoff,
                    contentDescription = null,
                    tint = if (showLiveFlight) FrostCream else FrostSoft,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isTravelingToday) "Ζωντανός Χάρτης" else "Δοκιμή Πτήσης",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (showLiveFlight) FrostCream else FrostSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun WorkshopHeroCard(
    onPreviewFlight: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.6f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = ArcticCardSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LanternGold.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_santa_workshop),
                contentDescription = stringResource(R.string.cd_workshop_banner),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ArcticMidnight.copy(alpha = 0.35f),
                                ArcticMidnight.copy(alpha = 0.92f)
                            )
                        )
                    )
            )

            // Status Pill top-left
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp)
                    .background(ArcticMidnight.copy(alpha = 0.80f), RoundedCornerShape(50))
                    .border(1.dp, AuroraTeal.copy(alpha = 0.6f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(AuroraTeal.copy(alpha = pulse))
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Προετοιμασία Δώρων",
                    style = MaterialTheme.typography.labelMedium,
                    color = FrostCream
                )
            }

            // Bottom overlay caption + button
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Το Εργαστήριο δουλεύει στο φουλ!",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostCream
                    )
                    Text(
                        text = "299 ξωτικά • Ρούντολφ σε ετοιμότητα",
                        style = MaterialTheme.typography.bodySmall,
                        color = LanternGold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    onClick = onPreviewFlight,
                    shape = RoundedCornerShape(50),
                    color = CranberryRed,
                    modifier = Modifier.testTag("hero_preview_map_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Explore,
                            contentDescription = null,
                            tint = FrostCream,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Χάρτης",
                            style = MaterialTheme.typography.labelMedium,
                            color = FrostCream
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveSantaMapCard(
    stops: List<SantaRouteStop>,
    selectedStopIndex: Int,
    onSelectStop: (Int) -> Unit
) {
    val transition = rememberInfiniteTransition(label = "sleigh")
    val flightProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sleighProgress"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = ArcticCardSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LanternGold.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_polar_map),
                contentDescription = stringResource(R.string.cd_world_map),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Draw dashed glowing arc path, stops, and animated sleigh marker
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pts = stops.map { Offset(it.mapX * w, it.mapY * h) }

                if (pts.size >= 2) {
                    val path = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        for (i in 0 until pts.size - 1) {
                            val a = pts[i]
                            val b = pts[i + 1]
                            val midX = (a.x + b.x) / 2f
                            val midY = minOf(a.y, b.y) - h * 0.08f
                            quadraticTo(midX, midY.coerceAtLeast(8f), b.x, b.y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = LanternGold.copy(alpha = 0.55f),
                        style = Stroke(
                            width = 2.5.dp.toPx(),
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    )

                    // Compute animated sleigh position along segments
                    val segFloat = flightProgress * (pts.size - 1)
                    val segIdx = segFloat.toInt().coerceIn(0, pts.size - 2)
                    val t = (segFloat - segIdx).coerceIn(0f, 1f)
                    val p0 = pts[segIdx]
                    val p2 = pts[segIdx + 1]
                    val p1 = Offset((p0.x + p2.x) / 2f, (minOf(p0.y, p2.y) - h * 0.08f).coerceAtLeast(8f))
                    val oneMinusT = 1f - t
                    val sx = oneMinusT * oneMinusT * p0.x + 2 * oneMinusT * t * p1.x + t * t * p2.x
                    val sy = oneMinusT * oneMinusT * p0.y + 2 * oneMinusT * t * p1.y + t * t * p2.y

                    // Trail glow
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(CranberryRed.copy(alpha = 0.75f), Color.Transparent),
                            center = Offset(sx, sy),
                            radius = 22.dp.toPx() * glowPulse
                        ),
                        radius = 22.dp.toPx() * glowPulse,
                        center = Offset(sx, sy)
                    )
                    drawCircle(
                        color = CranberryRed,
                        radius = 8.dp.toPx(),
                        center = Offset(sx, sy)
                    )
                    drawCircle(
                        color = LanternGold,
                        radius = 3.5.dp.toPx(),
                        center = Offset(sx, sy)
                    )
                }

                // Draw stop pins
                pts.forEachIndexed { idx, offset ->
                    val isSelected = idx == selectedStopIndex
                    drawCircle(
                        color = if (isSelected) LanternGold else AuroraTeal,
                        radius = if (isSelected) 7.dp.toPx() else 4.5.dp.toPx(),
                        center = offset
                    )
                    drawCircle(
                        color = ArcticMidnight,
                        radius = if (isSelected) 3.dp.toPx() else 2.dp.toPx(),
                        center = offset
                    )
                }
            }

            // Invisible 48dp accessible hit targets over major stops (click via chips too)
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .background(ArcticMidnight.copy(alpha = 0.85f), RoundedCornerShape(50))
                    .border(1.dp, LanternGold.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(CranberryRed)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Ταξίδι σε εξέλιξη • 7+ δισ. δώρα",
                    style = MaterialTheme.typography.labelSmall,
                    color = FrostCream
                )
            }
        }
    }
}

@Composable
private fun StopDetailCard(stop: SantaRouteStop) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = ArcticCardElevated),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArcticBorder, RoundedCornerShape(22.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(LanternGoldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = LanternGold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${stop.city}, ${stop.country}",
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostCream
                    )
                    Text(
                        text = "«${stop.greeting}»",
                        style = MaterialTheme.typography.bodySmall,
                        color = LanternGold
                    )
                }
                if (stop.giftsDeliveredMillions > 0) {
                    Surface(
                        color = AuroraContainer,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${stop.giftsDeliveredMillions} εκ. δώρα",
                            style = MaterialTheme.typography.labelSmall,
                            color = AuroraTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = stop.fact,
                style = MaterialTheme.typography.bodyMedium,
                color = FrostSoft
            )
        }
    }
}

@Composable
private fun CountdownBannerCard(
    title: String,
    subtitle: String,
    parts: CountdownParts,
    accentColor: Color,
    containerColor: Color,
    todayMessage: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = FrostCream
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = FrostSoft
                    )
                }
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = accentColor.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(14.dp))

            if (parts.isToday) {
                Text(
                    text = todayMessage,
                    style = MaterialTheme.typography.titleMedium,
                    color = LanternGold
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TimeUnitPill(parts.days, "ΗΜΕΡΕΣ", accentColor, Modifier.weight(1f))
                    TimeUnitPill(parts.hours, "ΩΡΕΣ", accentColor, Modifier.weight(1f))
                    TimeUnitPill(parts.minutes, "ΛΕΠΤΑ", accentColor, Modifier.weight(1f))
                    TimeUnitPill(parts.seconds, "ΔΕΥΤ.", accentColor, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun TimeUnitPill(
    value: Long,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(ArcticMidnight.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value.toString().padStart(2, '0'),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            color = FrostCream
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
            color = FrostSoft
        )
    }
}

@Composable
private fun WorkshopStationCard(station: WorkshopStation) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ArcticCardSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArcticBorder.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ArcticCardElevated),
                contentAlignment = Alignment.Center
            ) {
                Text(text = station.emoji, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = station.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = FrostCream
                    )
                    Text(
                        text = "${(station.progress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = LanternGold
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = station.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = FrostSoft
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { station.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = AuroraTeal,
                    trackColor = ArcticMidnight
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${station.activeElves} ξωτικά εργάζονται",
                    style = MaterialTheme.typography.labelSmall,
                    color = FrostMuted
                )
            }
        }
    }
}
