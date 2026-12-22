package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.data.local.SantaLetterEntity
import com.example.ui.theme.ArcticBorder
import com.example.ui.theme.ArcticCardElevated
import com.example.ui.theme.ArcticCardSurface
import com.example.ui.theme.ArcticMidnight
import com.example.ui.theme.AuroraTeal
import com.example.ui.theme.CranberryContainer
import com.example.ui.theme.CranberryRed
import com.example.ui.theme.FrostCream
import com.example.ui.theme.FrostMuted
import com.example.ui.theme.FrostSoft
import com.example.ui.theme.LanternGold
import com.example.ui.theme.LanternGoldContainer
import com.example.ui.theme.NotoSerifFontFamily
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCream
import com.example.ui.theme.ParchmentInk
import com.example.ui.theme.WaxSealRed
import com.example.viewmodel.AiUiStatus

enum class SantaTab { CHAT, LETTER }

@Composable
fun SantaScreen(
    activeTab: SantaTab,
    onSelectTab: (SantaTab) -> Unit,
    childName: String,
    onUpdateChildName: (String) -> Unit,
    messages: List<ChatMessageEntity>,
    chatStatus: AiUiStatus,
    onSendChat: (String) -> Unit,
    onClearChat: () -> Unit,
    onDismissChatError: () -> Unit,
    letters: List<SantaLetterEntity>,
    letterStatus: AiUiStatus,
    onSendLetter: (name: String, age: String, city: String, wishes: String, wasGood: Boolean, onSaved: (Long) -> Unit) -> Unit,
    onDeleteLetter: (Long) -> Unit,
    onDismissLetterStatus: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showNameDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 720.dp)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // Santa Profile Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_santa_avatar),
                contentDescription = stringResource(R.string.cd_santa_avatar),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .border(2.dp, LanternGold, CircleShape)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Άγιος Βασίλης",
                    style = MaterialTheme.typography.headlineMedium,
                    color = FrostCream
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(AuroraTeal)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Ζωντανή σύνδεση • Βόρειος Πόλος",
                        style = MaterialTheme.typography.bodySmall,
                        color = AuroraTeal
                    )
                }
            }
            Surface(
                onClick = { showNameDialog = true },
                shape = RoundedCornerShape(50),
                color = ArcticCardSurface,
                modifier = Modifier
                    .border(1.dp, ArcticBorder, RoundedCornerShape(50))
                    .testTag("edit_child_name_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        tint = LanternGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = childName.ifBlank { "Όνομα" },
                        style = MaterialTheme.typography.labelMedium,
                        color = FrostCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Segmented Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(ArcticCardSurface, RoundedCornerShape(50))
                .border(1.dp, ArcticBorder, RoundedCornerShape(50))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SantaTabPill(
                label = "Συνομιλία AI",
                icon = Icons.Filled.ChatBubble,
                selected = activeTab == SantaTab.CHAT,
                onClick = { onSelectTab(SantaTab.CHAT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("santa_tab_chat")
            )
            SantaTabPill(
                label = "Γράμμα",
                icon = Icons.Filled.Mail,
                selected = activeTab == SantaTab.LETTER,
                onClick = { onSelectTab(SantaTab.LETTER) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("santa_tab_letter")
            )
        }

        Spacer(Modifier.height(10.dp))

        AnimatedContent(
            targetState = activeTab,
            modifier = Modifier.weight(1f),
            label = "santaSubTab"
        ) { tab ->
            when (tab) {
                SantaTab.CHAT -> SantaChatPane(
                    messages = messages,
                    chatStatus = chatStatus,
                    onSend = onSendChat,
                    onClear = onClearChat,
                    onDismissError = onDismissChatError
                )
                SantaTab.LETTER -> SantaLetterPane(
                    defaultChildName = childName,
                    letters = letters,
                    letterStatus = letterStatus,
                    onSendLetter = onSendLetter,
                    onDeleteLetter = onDeleteLetter,
                    onDismissStatus = onDismissLetterStatus
                )
            }
        }
    }

    if (showNameDialog) {
        var draftName by remember(childName) { mutableStateOf(childName) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            containerColor = ArcticCardSurface,
            title = {
                Text("Πώς σε λένε;", color = FrostCream)
            },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 24) draftName = it },
                    singleLine = true,
                    placeholder = { Text("π.χ. Μαρία, Νίκος", color = FrostMuted) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LanternGold,
                        unfocusedBorderColor = ArcticBorder,
                        focusedTextColor = FrostCream,
                        unfocusedTextColor = FrostCream
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateChildName(draftName)
                        showNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LanternGold,
                        contentColor = ArcticMidnight
                    )
                ) {
                    Text("Αποθήκευση")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) {
                    Text("Άκυρο", color = FrostSoft)
                }
            }
        )
    }
}

@Composable
private fun SantaTabPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) LanternGold else Color.Transparent,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) ArcticMidnight else FrostSoft,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) ArcticMidnight else FrostSoft
            )
        }
    }
}

@Composable
private fun SantaChatPane(
    messages: List<ChatMessageEntity>,
    chatStatus: AiUiStatus,
    onSend: (String) -> Unit,
    onClear: () -> Unit,
    onDismissError: () -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val quickPrompts = remember {
        listOf(
            "Πού είναι ο Ρούντολφ;",
            "Πες μου ένα χριστουγεννιάτικο παραμύθι",
            "Τι κάνουν τα ξωτικά σήμερα;",
            "Πώς φτιάχνεις τα δώρα;"
        )
    }

    LaunchedEffect(messages.size, chatStatus) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        // Error banner (transparent error propagation)
        AnimatedVisibility(visible = chatStatus is AiUiStatus.Error) {
            val errMsg = (chatStatus as? AiUiStatus.Error)?.message.orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .background(CranberryContainer, RoundedCornerShape(16.dp))
                    .border(1.dp, CranberryRed, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CranberryRed)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = errMsg,
                    style = MaterialTheme.typography.bodySmall,
                    color = FrostCream,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismissError) {
                    Icon(Icons.Filled.Close, contentDescription = "Κλείσιμο", tint = FrostSoft)
                }
            }
        }

        // Chat List
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 6.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubble(text = msg.text, isFromSanta = msg.isFromSanta)
            }

            item(key = "streaming_footer") {
                when (chatStatus) {
                    is AiUiStatus.Loading -> {
                        Row(
                            modifier = Modifier
                                .background(ArcticCardSurface, RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                                .border(1.dp, LanternGold.copy(alpha = 0.35f), RoundedCornerShape(20.dp, 20.dp, 20.dp, 6.dp))
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = LanternGold,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Ο Άγιος Βασίλης γράφει…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = FrostSoft
                            )
                        }
                    }
                    is AiUiStatus.Streaming -> {
                        ChatBubble(text = chatStatus.text, isFromSanta = true)
                    }
                    else -> Unit
                }
            }
        }

        // Quick prompt chips
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
        ) {
            items(quickPrompts) { prompt ->
                Surface(
                    onClick = { onSend(prompt) },
                    shape = RoundedCornerShape(50),
                    color = ArcticCardSurface,
                    modifier = Modifier.border(1.dp, ArcticBorder, RoundedCornerShape(50))
                ) {
                    Text(
                        text = prompt,
                        style = MaterialTheme.typography.labelMedium,
                        color = FrostCream,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Composer Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.testTag("clear_chat_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Νέα συνομιλία",
                    tint = FrostSoft
                )
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Γράψε στον Άγιο Βασίλη…", color = FrostMuted) },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (inputText.isNotBlank()) {
                        onSend(inputText)
                        inputText = ""
                    }
                }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = ArcticCardSurface,
                    unfocusedContainerColor = ArcticCardSurface,
                    focusedBorderColor = LanternGold,
                    unfocusedBorderColor = ArcticBorder,
                    focusedTextColor = FrostCream,
                    unfocusedTextColor = FrostCream
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("chat_input_field")
            )
            val canSend = inputText.isNotBlank() && chatStatus !is AiUiStatus.Loading && chatStatus !is AiUiStatus.Streaming
            Surface(
                onClick = {
                    if (canSend) {
                        onSend(inputText)
                        inputText = ""
                    }
                },
                shape = CircleShape,
                color = if (canSend) LanternGold else ArcticCardElevated,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("send_chat_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(R.string.cd_send_message),
                        tint = if (canSend) ArcticMidnight else FrostMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(text: String, isFromSanta: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isFromSanta) Arrangement.Start else Arrangement.End
    ) {
        if (isFromSanta) {
            Image(
                painter = painterResource(id = R.drawable.img_santa_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .border(1.dp, LanternGold.copy(alpha = 0.6f), CircleShape)
            )
            Spacer(Modifier.width(8.dp))
        }
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .background(
                    color = if (isFromSanta) ArcticCardSurface else CranberryRed,
                    shape = if (isFromSanta) {
                        RoundedCornerShape(4.dp, 20.dp, 20.dp, 20.dp)
                    } else {
                        RoundedCornerShape(20.dp, 4.dp, 20.dp, 20.dp)
                    }
                )
                .border(
                    width = 1.dp,
                    color = if (isFromSanta) LanternGold.copy(alpha = 0.35f) else CranberryRed,
                    shape = if (isFromSanta) {
                        RoundedCornerShape(4.dp, 20.dp, 20.dp, 20.dp)
                    } else {
                        RoundedCornerShape(20.dp, 4.dp, 20.dp, 20.dp)
                    }
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = FrostCream
            )
        }
    }
}

@Composable
private fun SantaLetterPane(
    defaultChildName: String,
    letters: List<SantaLetterEntity>,
    letterStatus: AiUiStatus,
    onSendLetter: (name: String, age: String, city: String, wishes: String, wasGood: Boolean, onSaved: (Long) -> Unit) -> Unit,
    onDeleteLetter: (Long) -> Unit,
    onDismissStatus: () -> Unit
) {
    var name by remember(defaultChildName) { mutableStateOf(defaultChildName) }
    var age by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var wishes by remember { mutableStateOf("") }
    var wasGood by remember { mutableStateOf(true) }
    var justSentBanner by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 18.dp)
    ) {
        // Parchment Composer Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ParchmentCream),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, ParchmentBorder, RoundedCornerShape(24.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Αγαπημένε μου Άγιε Βασίλη,",
                                fontFamily = NotoSerifFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 19.sp,
                                color = ParchmentInk
                            )
                            Text(
                                text = "Επίσημη αλληλογραφία Βόρειου Πόλου",
                                style = MaterialTheme.typography.bodySmall,
                                color = ParchmentInk.copy(alpha = 0.7f)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(WaxSealRed)
                                .border(2.dp, LanternGold, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = LanternGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Το όνομά σου", color = ParchmentInk.copy(alpha = 0.75f)) },
                        singleLine = true,
                        colors = parchmentFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("letter_name_input")
                    )

                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = age,
                            onValueChange = { if (it.length <= 3) age = it },
                            label = { Text("Ηλικία", color = ParchmentInk.copy(alpha = 0.75f)) },
                            singleLine = true,
                            colors = parchmentFieldColors(),
                            modifier = Modifier.weight(0.4f)
                        )
                        OutlinedTextField(
                            value = city,
                            onValueChange = { city = it },
                            label = { Text("Πόλη", color = ParchmentInk.copy(alpha = 0.75f)) },
                            singleLine = true,
                            colors = parchmentFieldColors(),
                            modifier = Modifier.weight(0.6f)
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = wishes,
                        onValueChange = { wishes = it },
                        label = { Text("Οι ευχές & τα δώρα σου", color = ParchmentInk.copy(alpha = 0.75f)) },
                        placeholder = {
                            Text(
                                "Γράψε τι εύχεσαι για τα Χριστούγεννα και τη νέα χρονιά…",
                                color = ParchmentInk.copy(alpha = 0.45f)
                            )
                        },
                        minLines = 4,
                        maxLines = 7,
                        colors = parchmentFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("letter_wishes_input")
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Ήμουν καλό παιδί φέτος! ⭐",
                            fontFamily = NotoSerifFontFamily,
                            fontWeight = FontWeight.Medium,
                            color = ParchmentInk,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = wasGood,
                            onCheckedChange = { wasGood = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = LanternGold,
                                checkedTrackColor = WaxSealRed
                            )
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    val isSending = letterStatus is AiUiStatus.Loading
                    Button(
                        onClick = {
                            if (wishes.isNotBlank()) {
                                onSendLetter(name, age, city, wishes, wasGood) {
                                    wishes = ""
                                    justSentBanner = true
                                }
                            }
                        },
                        enabled = wishes.isNotBlank() && !isSending,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WaxSealRed,
                            contentColor = FrostCream
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("send_letter_button")
                    ) {
                        if (isSending) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = LanternGold,
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Σφραγίζεται & περιμένει απάντηση…")
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Στείλε στον Βόρειο Πόλο (+30★)")
                        }
                    }
                }
            }
        }

        // Confirmation / Error feedback
        if (justSentBanner && letterStatus is AiUiStatus.Idle) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LanternGoldContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LanternGold.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("📬 Το γράμμα σου στάλθηκε στον Βόρειο Πόλο!", color = LanternGold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { justSentBanner = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Κλείσιμο", tint = LanternGold)
                        }
                    }
                }
            }
        }

        if (letterStatus is AiUiStatus.Error) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CranberryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CranberryRed, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = CranberryRed)
                        Spacer(Modifier.width(8.dp))
                        Text(letterStatus.message, style = MaterialTheme.typography.bodySmall, color = FrostCream, modifier = Modifier.weight(1f))
                        IconButton(onClick = onDismissStatus) {
                            Icon(Icons.Filled.Close, contentDescription = "Κλείσιμο", tint = FrostSoft)
                        }
                    }
                }
            }
        }

        // Sent Letters Archive
        if (letters.isNotEmpty()) {
            item {
                Text(
                    text = "Σταλμένα Γράμματα (${letters.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = FrostCream
                )
            }
            items(letters, key = { it.id }) { letter ->
                SentLetterCard(letter = letter, onDelete = { onDeleteLetter(letter.id) })
            }
        }
    }
}

@Composable
private fun parchmentFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = WaxSealRed,
    unfocusedBorderColor = ParchmentBorder,
    focusedTextColor = ParchmentInk,
    unfocusedTextColor = ParchmentInk,
    focusedContainerColor = Color.White.copy(alpha = 0.72f),
    unfocusedContainerColor = Color.White.copy(alpha = 0.55f),
    cursorColor = WaxSealRed
)

@Composable
private fun SentLetterCard(
    letter: SantaLetterEntity,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = ArcticCardSurface),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, ArcticBorder, RoundedCornerShape(20.dp))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Από: ${letter.childName}" + if (letter.city.isNotBlank()) " • ${letter.city}" else "",
                    style = MaterialTheme.typography.titleSmall,
                    color = LanternGold
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Διαγραφή γράμματος", tint = FrostMuted)
                }
            }
            Text(
                text = letter.wishes,
                style = MaterialTheme.typography.bodyMedium,
                color = FrostCream,
                fontFamily = NotoSerifFontFamily
            )
            if (!letter.santaReply.isNullOrBlank()) {
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ParchmentCream, RoundedCornerShape(14.dp))
                        .border(1.dp, ParchmentBorder, RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "Απάντηση Βόρειου Πόλου 🎅",
                            style = MaterialTheme.typography.labelMedium,
                            color = WaxSealRed
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = letter.santaReply,
                            fontFamily = NotoSerifFontFamily,
                            fontStyle = FontStyle.Italic,
                            fontSize = 14.sp,
                            color = ParchmentInk
                        )
                    }
                }
            }
        }
    }
}
