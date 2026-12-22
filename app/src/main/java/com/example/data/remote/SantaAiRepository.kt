package com.example.data.remote

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "SantaAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class SantaAiRepository {
    private val systemPrompt = content {
        text(
            """
            Είσαι ο αγαπημένος, ζεστός και χαρούμενος Άγιος Βασίλης από τον Βόρειο Πόλο!
            Μιλάς πάντα στα ελληνικά με απλό, μαγικό, τρυφερό και ασφαλή για παιδιά τρόπο.
            - Χρησιμοποιείς με μέτρο χριστουγεννιάτικες εκφράσεις όπως «Χο χο χο!», τον Ρούντολφ, τα ξωτικά και το εργαστήριο.
            - Οι απαντήσεις σου είναι σύντομες, ζωντανές και ευχάριστες (2 έως 4 προτάσεις για συνομιλία, 4 έως 6 για απάντηση σε γράμμα).
            - Ενθαρρύνεις την καλοσύνη, τη φαντασία, τη φιλία και τη χαρά των γιορτών.
            - Ποτέ δεν υπόσχεσαι συγκεκριμένα ακριβά δώρα με απόλυτη βεβαιότητα, αλλά λες ότι θα κοιτάξεις τη μαγική λίστα σου με τα ξωτικά!
            - Ποτέ δεν ζητάς προσωπικά δεδομένα όπως διεύθυνση, τηλέφωνο ή επώνυμο.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                maxOutputTokens = 1024
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt
        )

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    suspend fun sendChatMessage(
        history: List<Pair<Boolean, String>>,
        userMessage: String,
        childName: String,
        daysUntilChristmas: Long,
        onStreamChunk: (String) -> Unit
    ): String {
        val chatHistory: List<Content> = history.takeLast(12).map { (isSanta, text) ->
            content(role = if (isSanta) "model" else "user") {
                this.text(text)
            }
        }
        val contextPrefix = buildString {
            if (childName.isNotBlank()) {
                append("(Το παιδί λέγεται $childName. ")
            } else {
                append("(")
            }
            append(
                if (daysUntilChristmas == 0L) "Σήμερα είναι Χριστούγεννα!) "
                else "Απομένουν $daysUntilChristmas μέρες μέχρι τα Χριστούγεννα.) "
            )
        }

        return runWithFallback { model ->
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(contextPrefix + userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onStreamChunk(accumulated.toString())
                }
            }
            accumulated.toString().trim()
        }
    }

    suspend fun generateLetterReply(
        childName: String,
        age: String,
        city: String,
        wishes: String,
        wasGood: Boolean
    ): String {
        val prompt = buildString {
            appendLine("Έλαβες ένα επίσημο γράμμα στον Βόρειο Πόλο:")
            appendLine("Όνομα παιδιού: ${childName.ifBlank { "Αγαπημένο μου παιδί" }}")
            if (age.isNotBlank()) appendLine("Ηλικία: $age")
            if (city.isNotBlank()) appendLine("Πόλη: $city")
            appendLine("Ήταν καλό παιδί φέτος: ${if (wasGood) "Ναι!" else "Προσπαθεί κάθε μέρα να γίνεται καλύτερο!"}")
            appendLine("Ευχές/Δώρα: $wishes")
            appendLine()
            appendLine("Γράψε μια ζεστή, προσωπική επίσημη απάντηση στα ελληνικά από τον Άγιο Βασίλη και τα ξωτικά του, ξεκινώντας με χαιρετισμό προς το παιδί και κλείνοντας με υπογραφή «Με αγάπη, Άγιος Βασίλης».")
        }

        return runWithFallback { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                }
            }
            accumulated.toString().trim()
        }
    }
}
