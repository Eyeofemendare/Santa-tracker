package com.example

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.MiniGameId
import com.example.ui.components.ArcticNightBackground
import com.example.ui.screens.AdventScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.PhotoBoothScreen
import com.example.ui.screens.SantaScreen
import com.example.ui.screens.SantaTab
import com.example.ui.screens.TrackerScreen
import com.example.ui.theme.ArcticDeepSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostMuted
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldContainer
import com.example.ui.theme.SantaTrackerTheme
import com.example.util.configureAppCheck
import com.example.viewmodel.SantaViewModel

private enum class AppDestination(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    TRACKER(R.string.nav_tracker, Icons.Filled.Explore, Icons.Outlined.Explore, "nav_tracker"),
    SANTA(R.string.nav_santa, Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_santa"),
    ADVENT(R.string.nav_advent, Icons.Filled.CardGiftcard, Icons.Outlined.CardGiftcard, "nav_advent"),
    GAMES(R.string.nav_games, Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_games"),
    PHOTO_BOOTH(R.string.nav_photo_booth, Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt, "nav_photo_booth")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )

        setContent {
            SantaTrackerTheme {
                SantaTrackerApp()
            }
        }
    }
}

@Composable
private fun SantaTrackerApp(
    viewModel: SantaViewModel = viewModel()
) {
    val clock by viewModel.clockState.collectAsStateWithLifecycle()
    val forceFlightPreview by viewModel.forceFlightPreview.collectAsStateWithLifecycle()
    val soundEnabled by viewModel.soundEnabled.collectAsStateWithLifecycle()
    val childName by viewModel.childName.collectAsStateWithLifecycle()
    val totalStars by viewModel.totalStars.collectAsStateWithLifecycle()
    val unlockAllAdvent by viewModel.unlockAllAdvent.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val chatStatus by viewModel.chatStatus.collectAsStateWithLifecycle()
    val letters by viewModel.letters.collectAsStateWithLifecycle()
    val letterStatus by viewModel.letterStatus.collectAsStateWithLifecycle()
    val adventDays by viewModel.adventDays.collectAsStateWithLifecycle()
    val gameScores by viewModel.gameScores.collectAsStateWithLifecycle()

    var currentDestination by remember { mutableStateOf(AppDestination.TRACKER) }
    var santaSubTab by remember { mutableStateOf(SantaTab.CHAT) }
    var activeMiniGame by remember { mutableStateOf<MiniGameId?>(null) }

    // Return to Tracker screen on system Back when on secondary tabs
    BackHandler(enabled = currentDestination != AppDestination.TRACKER && activeMiniGame == null) {
        currentDestination = AppDestination.TRACKER
    }

    ArcticNightBackground(showSnow = currentDestination != AppDestination.GAMES || activeMiniGame == null) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = ArcticDeepSurface.copy(alpha = 0.94f),
                        header = {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = LanternGold,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        AppDestination.entries.forEach { dest ->
                            val selected = dest == currentDestination
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    viewModel.sound.playTap()
                                    if (dest != AppDestination.GAMES) activeMiniGame = null
                                    currentDestination = dest
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = LanternGold,
                                    selectedTextColor = LanternGold,
                                    indicatorColor = LanternGoldContainer,
                                    unselectedIconColor = FrostMuted,
                                    unselectedTextColor = FrostMuted
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        DestinationContent(
                            destination = currentDestination,
                            viewModel = viewModel,
                            clock = clock,
                            forceFlightPreview = forceFlightPreview,
                            soundEnabled = soundEnabled,
                            childName = childName,
                            totalStars = totalStars,
                            unlockAllAdvent = unlockAllAdvent,
                            chatMessages = chatMessages,
                            chatStatus = chatStatus,
                            letters = letters,
                            letterStatus = letterStatus,
                            adventDays = adventDays,
                            gameScores = gameScores,
                            santaSubTab = santaSubTab,
                            onSelectSantaSubTab = { santaSubTab = it },
                            activeMiniGame = activeMiniGame,
                            onSelectMiniGame = { activeMiniGame = it },
                            onNavigateToSanta = { tab ->
                                santaSubTab = tab
                                currentDestination = AppDestination.SANTA
                            },
                            onLaunchGameFromAdvent = { game ->
                                activeMiniGame = game
                                currentDestination = AppDestination.GAMES
                            }
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    bottomBar = {
                        NavigationBar(
                            containerColor = ArcticDeepSurface.copy(alpha = 0.96f),
                            tonalElevation = 8.dp
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = dest == currentDestination
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        viewModel.sound.playTap()
                                        if (dest != AppDestination.GAMES) activeMiniGame = null
                                        currentDestination = dest
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = LanternGold,
                                        selectedTextColor = LanternGold,
                                        indicatorColor = LanternGoldContainer,
                                        unselectedIconColor = FrostMuted,
                                        unselectedTextColor = FrostMuted
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        DestinationContent(
                            destination = currentDestination,
                            viewModel = viewModel,
                            clock = clock,
                            forceFlightPreview = forceFlightPreview,
                            soundEnabled = soundEnabled,
                            childName = childName,
                            totalStars = totalStars,
                            unlockAllAdvent = unlockAllAdvent,
                            chatMessages = chatMessages,
                            chatStatus = chatStatus,
                            letters = letters,
                            letterStatus = letterStatus,
                            adventDays = adventDays,
                            gameScores = gameScores,
                            santaSubTab = santaSubTab,
                            onSelectSantaSubTab = { santaSubTab = it },
                            activeMiniGame = activeMiniGame,
                            onSelectMiniGame = { activeMiniGame = it },
                            onNavigateToSanta = { tab ->
                                santaSubTab = tab
                                currentDestination = AppDestination.SANTA
                            },
                            onLaunchGameFromAdvent = { game ->
                                activeMiniGame = game
                                currentDestination = AppDestination.GAMES
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationContent(
    destination: AppDestination,
    viewModel: SantaViewModel,
    clock: com.example.viewmodel.HolidayClockState,
    forceFlightPreview: Boolean,
    soundEnabled: Boolean,
    childName: String,
    totalStars: Int,
    unlockAllAdvent: Boolean,
    chatMessages: List<com.example.data.local.ChatMessageEntity>,
    chatStatus: com.example.viewmodel.AiUiStatus,
    letters: List<com.example.data.local.SantaLetterEntity>,
    letterStatus: com.example.viewmodel.AiUiStatus,
    adventDays: List<com.example.data.local.AdventDayEntity>,
    gameScores: List<com.example.data.local.GameScoreEntity>,
    santaSubTab: SantaTab,
    onSelectSantaSubTab: (SantaTab) -> Unit,
    activeMiniGame: MiniGameId?,
    onSelectMiniGame: (MiniGameId?) -> Unit,
    onNavigateToSanta: (SantaTab) -> Unit,
    onLaunchGameFromAdvent: (MiniGameId) -> Unit
) {
    when (destination) {
        AppDestination.TRACKER -> TrackerScreen(
            clock = clock,
            forceFlightPreview = forceFlightPreview,
            totalStars = totalStars,
            soundEnabled = soundEnabled,
            onToggleSound = viewModel::toggleSound,
            onToggleFlightPreview = viewModel::toggleFlightPreview,
            onOpenChat = { onNavigateToSanta(SantaTab.CHAT) },
            onOpenLetter = { onNavigateToSanta(SantaTab.LETTER) }
        )
        AppDestination.SANTA -> SantaScreen(
            activeTab = santaSubTab,
            onSelectTab = onSelectSantaSubTab,
            childName = childName,
            onUpdateChildName = viewModel::updateChildName,
            messages = chatMessages,
            chatStatus = chatStatus,
            onSendChat = viewModel::sendChatMessage,
            onClearChat = viewModel::clearChatHistory,
            onDismissChatError = viewModel::dismissChatError,
            letters = letters,
            letterStatus = letterStatus,
            onSendLetter = viewModel::sendLetterToSanta,
            onDeleteLetter = viewModel::deleteLetter,
            onDismissLetterStatus = viewModel::dismissLetterStatus
        )
        AppDestination.ADVENT -> AdventScreen(
            currentDecemberDay = clock.currentDecemberDay,
            openedEntities = adventDays,
            unlockAll = unlockAllAdvent,
            totalStars = totalStars,
            onToggleUnlockAll = viewModel::toggleUnlockAllAdvent,
            onOpenDay = viewModel::openAdventDay,
            onLaunchGame = onLaunchGameFromAdvent
        )
        AppDestination.GAMES -> GamesScreen(
            activeGame = activeMiniGame,
            onSelectGame = onSelectMiniGame,
            gameScores = gameScores,
            totalStars = totalStars,
            sound = viewModel.sound,
            onRecordResult = viewModel::recordGameResult
        )
        AppDestination.PHOTO_BOOTH -> PhotoBoothScreen(
            sound = viewModel.sound
        )
    }
}
