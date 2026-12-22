package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AdventDayEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.GameScoreEntity
import com.example.data.local.PreferencesRepository
import com.example.data.local.SantaDatabase
import com.example.data.local.SantaLetterEntity
import com.example.data.remote.SantaAiRepository
import com.example.util.SoundEffectsManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

private const val TAG = "SantaViewModel"

data class CountdownParts(
    val days: Long = 0,
    val hours: Long = 0,
    val minutes: Long = 0,
    val seconds: Long = 0,
    val isToday: Boolean = false
)

data class HolidayClockState(
    val christmas: CountdownParts = CountdownParts(),
    val newYear: CountdownParts = CountdownParts(),
    val isSantaTravelingToday: Boolean = false,
    val currentDecemberDay: Int = 21
)

sealed interface AiUiStatus {
    data object Idle : AiUiStatus
    data object Loading : AiUiStatus
    data class Streaming(val text: String) : AiUiStatus
    data class Error(val message: String) : AiUiStatus
}

class SantaViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = SantaDatabase.getInstance(application).santaDao()
    private val prefs = PreferencesRepository(application)
    private val aiRepository = SantaAiRepository()
    val sound = SoundEffectsManager()

    val soundEnabled: StateFlow<Boolean> = prefs.soundEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val childName: StateFlow<String> = prefs.childName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val totalStars: StateFlow<Int> = prefs.totalStars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val unlockAllAdvent: StateFlow<Boolean> = prefs.unlockAllAdvent
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val chatMessages: StateFlow<List<ChatMessageEntity>> = dao.observeMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val letters: StateFlow<List<SantaLetterEntity>> = dao.observeLetters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adventDays: StateFlow<List<AdventDayEntity>> = dao.observeAdventDays()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gameScores: StateFlow<List<GameScoreEntity>> = dao.observeGameScores()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _clockState = MutableStateFlow(computeClockState())
    val clockState: StateFlow<HolidayClockState> = _clockState.asStateFlow()

    private val _chatStatus = MutableStateFlow<AiUiStatus>(AiUiStatus.Idle)
    val chatStatus: StateFlow<AiUiStatus> = _chatStatus.asStateFlow()

    private val _letterStatus = MutableStateFlow<AiUiStatus>(AiUiStatus.Idle)
    val letterStatus: StateFlow<AiUiStatus> = _letterStatus.asStateFlow()

    private val _forceFlightPreview = MutableStateFlow(false)
    val forceFlightPreview: StateFlow<Boolean> = _forceFlightPreview.asStateFlow()

    init {
        viewModelScope.launch {
            soundEnabled.collect { enabled -> sound.isEnabled = enabled }
        }
        viewModelScope.launch {
            while (true) {
                _clockState.value = computeClockState()
                delay(1000L)
            }
        }
        viewModelScope.launch {
            val existing = dao.observeMessages().first()
            if (existing.isEmpty()) {
                dao.insertMessage(
                    ChatMessageEntity(
                        isFromSanta = true,
                        text = "Χο χο χο! Καλώς ήρθες στο εργαστήριό μου στον Βόρειο Πόλο! Ο Ρούντολφ και τα ξωτικά σε χαιρετούν. Τι θα ήθελες να με ρωτήσεις σήμερα; ✨"
                    )
                )
            }
        }
    }

    fun toggleSound() {
        val next = !soundEnabled.value
        viewModelScope.launch {
            prefs.setSoundEnabled(next)
            sound.isEnabled = next
            if (next) sound.playJingleChime()
        }
    }

    fun toggleFlightPreview(showFlight: Boolean) {
        _forceFlightPreview.value = showFlight
        if (showFlight) sound.playSleighBells() else sound.playTap()
    }

    fun updateChildName(name: String) {
        viewModelScope.launch { prefs.setChildName(name) }
    }

    fun toggleUnlockAllAdvent(unlock: Boolean) {
        viewModelScope.launch {
            prefs.setUnlockAllAdvent(unlock)
            sound.playTap()
        }
    }

    fun openAdventDay(day: Int) {
        viewModelScope.launch {
            val alreadyOpen = adventDays.value.any { it.day == day && it.isOpened }
            if (!alreadyOpen) {
                dao.markAdventDayOpened(AdventDayEntity(day = day, isOpened = true))
                prefs.addStars(20)
                sound.playSparkle()
            } else {
                sound.playTap()
            }
        }
    }

    fun recordGameResult(gameId: String, score: Int, starsEarned: Int) {
        viewModelScope.launch {
            val existing = dao.getGameScore(gameId)
            val newBest = maxOf(existing?.highScore ?: 0, score)
            val plays = (existing?.timesPlayed ?: 0) + 1
            dao.upsertGameScore(GameScoreEntity(gameId = gameId, highScore = newBest, timesPlayed = plays))
            if (starsEarned > 0) {
                prefs.addStars(starsEarned)
            }
        }
    }

    fun dismissChatError() {
        if (_chatStatus.value is AiUiStatus.Error) {
            _chatStatus.value = AiUiStatus.Idle
        }
    }

    fun dismissLetterStatus() {
        _letterStatus.value = AiUiStatus.Idle
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _chatStatus.value is AiUiStatus.Loading || _chatStatus.value is AiUiStatus.Streaming) return

        sound.playTap()
        viewModelScope.launch {
            val historySnapshot = chatMessages.value.map { it.isFromSanta to it.text }
            dao.insertMessage(ChatMessageEntity(isFromSanta = false, text = text))
            _chatStatus.value = AiUiStatus.Loading

            try {
                val reply = aiRepository.sendChatMessage(
                    history = historySnapshot,
                    userMessage = text,
                    childName = childName.value,
                    daysUntilChristmas = _clockState.value.christmas.days,
                    onStreamChunk = { partial ->
                        _chatStatus.value = AiUiStatus.Streaming(partial)
                    }
                )
                if (reply.isNotBlank()) {
                    dao.insertMessage(ChatMessageEntity(isFromSanta = true, text = reply))
                    _chatStatus.value = AiUiStatus.Idle
                    sound.playJingleChime()
                } else {
                    _chatStatus.value = AiUiStatus.Error("Ο Άγιος Βασίλης δεν μπόρεσε να στείλει απάντηση. Δοκίμασε ξανά!")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Santa chat timed out", e)
                _chatStatus.value = AiUiStatus.Error("Η σύνδεση με τον Βόρειο Πόλο άργησε πολύ. Δοκίμασε ξανά!")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Santa chat failed", e)
                _chatStatus.value = AiUiStatus.Error(
                    e.localizedMessage ?: "Δεν ήταν δυνατή η επικοινωνία με τον Άγιο Βασίλη."
                )
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            dao.clearMessages()
            dao.insertMessage(
                ChatMessageEntity(
                    isFromSanta = true,
                    text = "Χο χο χο! Νέα κουβεντούλα από τον Βόρειο Πόλο! Τι κάνεις σήμερα; 🎄"
                )
            )
            _chatStatus.value = AiUiStatus.Idle
            sound.playTap()
        }
    }

    fun sendLetterToSanta(
        name: String,
        age: String,
        city: String,
        wishes: String,
        wasGood: Boolean,
        onSaved: (Long) -> Unit
    ) {
        val cleanWishes = wishes.trim()
        if (cleanWishes.isEmpty()) return

        sound.playSparkle()
        viewModelScope.launch {
            val cleanName = name.trim().ifBlank { "Αγαπημένο παιδί" }
            if (name.isNotBlank()) prefs.setChildName(name.trim())

            val letterId = dao.insertLetter(
                SantaLetterEntity(
                    childName = cleanName,
                    age = age.trim(),
                    city = city.trim(),
                    wishes = cleanWishes,
                    wasGood = wasGood,
                    santaReply = null
                )
            )
            prefs.addStars(30)
            onSaved(letterId)

            _letterStatus.value = AiUiStatus.Loading
            try {
                val reply = aiRepository.generateLetterReply(
                    childName = cleanName,
                    age = age.trim(),
                    city = city.trim(),
                    wishes = cleanWishes,
                    wasGood = wasGood
                )
                if (reply.isNotBlank()) {
                    dao.updateLetterReply(letterId, reply)
                    _letterStatus.value = AiUiStatus.Idle
                    sound.playVictory()
                } else {
                    _letterStatus.value = AiUiStatus.Error("Το γράμμα στάλθηκε, αλλά η απάντηση AI επέστρεψε κενή.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Santa letter reply timed out", e)
                _letterStatus.value = AiUiStatus.Error("Το γράμμα στάλθηκε! Η απάντηση του Άγιου Βασίλη άργησε λίγο.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Santa letter reply failed", e)
                _letterStatus.value = AiUiStatus.Error(
                    "Το γράμμα αποθηκεύτηκε! Σφάλμα απάντησης AI: ${e.localizedMessage ?: "Άγνωστο σφάλμα"}"
                )
            }
        }
    }

    fun deleteLetter(letterId: Long) {
        viewModelScope.launch {
            dao.deleteLetter(letterId)
            sound.playTap()
        }
    }

    private fun computeClockState(): HolidayClockState {
        val now = Calendar.getInstance()
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) // 0..11 (Dec = 11)
        val day = now.get(Calendar.DAY_OF_MONTH)

        val isChristmasDay = (month == Calendar.DECEMBER && day == 25)
        val isTraveling = (month == Calendar.DECEMBER && (day == 24 || day == 25))
        val effectiveAdventDay = when {
            month == Calendar.DECEMBER -> day.coerceIn(1, 24)
            else -> 24
        }

        val xmasTarget = Calendar.getInstance().apply {
            set(Calendar.MONTH, Calendar.DECEMBER)
            set(Calendar.DAY_OF_MONTH, 25)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (month == Calendar.DECEMBER && day > 25) {
                set(Calendar.YEAR, year + 1)
            }
        }

        val isNewYearDay = (month == Calendar.JANUARY && day == 1)
        val newYearTarget = Calendar.getInstance().apply {
            set(Calendar.YEAR, if (isNewYearDay) year else year + 1)
            set(Calendar.MONTH, Calendar.JANUARY)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        return HolidayClockState(
            christmas = toParts(xmasTarget.timeInMillis - now.timeInMillis, isChristmasDay),
            newYear = toParts(newYearTarget.timeInMillis - now.timeInMillis, isNewYearDay),
            isSantaTravelingToday = isTraveling,
            currentDecemberDay = effectiveAdventDay
        )
    }

    private fun toParts(diffMillis: Long, isToday: Boolean): CountdownParts {
        if (isToday || diffMillis <= 0L) {
            return CountdownParts(isToday = true)
        }
        val totalSeconds = diffMillis / 1000L
        val days = totalSeconds / 86400L
        val hours = (totalSeconds % 86400L) / 3600L
        val minutes = (totalSeconds % 3600L) / 60L
        val seconds = totalSeconds % 60L
        return CountdownParts(days = days, hours = hours, minutes = minutes, seconds = seconds, isToday = false)
    }
}
