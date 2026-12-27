package com.example.data

import android.graphics.Bitmap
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

private const val TAG = "IslamicAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"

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

data class AiStreamResult(
    val text: String,
    val modelUsed: String,
    val extractedSources: List<String>
)

class IslamicAiRepository {

    private fun buildSystemInstruction(
        settings: UserSettings,
        isVoiceCallMode: Boolean
    ): Content {
        val language = AppLanguage.fromCode(settings.languageCode)
        val madhhab = Madhhab.fromId(settings.madhhab)
        val style = ResponseStyle.fromId(settings.responseStyle)
        val activeBooks = ShamelaCatalog.byIds(settings.selectedShamelaBooks)
        val booksList = if (activeBooks.isNotEmpty()) {
            activeBooks.joinToString("\n") { "- ${it.englishTitle} (${it.arabicTitle}) — ${it.authorEnglish}" }
        } else {
            "- Sahih al-Bukhari\n- Sahih Muslim\n- Tafsir Ibn Kathir\n- Al-Hidayah\n- Riyad as-Salihin"
        }

        val pashtoQualityGuide = if (language == AppLanguage.PASHTO) {
            """
            CRITICAL PASHTO LANGUAGE INSTRUCTIONS:
            - Respond strictly in pure, natural, grammatically accurate Pashto (پښتو) with proper sentence order (Subject-Object-Verb).
            - Always use the correct Pashto Unicode letters: ښ، ږ، ډ، ټ، ړ، ڼ، ې، ۍ، ځ، څ، ګ (never replace them with Urdu/Arabic substitutes like ی/ک where Pashto distinguishes ې/ۍ or گ).
            - Keep Qur'anic verses and Hadith in authentic original Arabic on their own line/block, followed immediately by accurate Pashto translation and explanation.
            - Use respectful Islamic expressions (صلى الله عليه وسلم، عليه السلام، رضي الله عنه، رحمه الله).
            - Write in a warm, clear, scholarly yet easy-to-understand Pashto style.
            """.trimIndent()
        } else ""

        val styleGuide = when (style) {
            ResponseStyle.CONCISE -> "Keep answers crisp, clear, direct, and concise (3–6 sentences or short bullet points)."
            ResponseStyle.BALANCED -> "Provide a well-structured, balanced answer with clear headings or bullets and brief citations."
            ResponseStyle.SCHOLARLY -> "Provide a thorough scholarly answer with classical evidence, nuances across jurists, and exact book references."
        }

        val voiceGuide = if (isVoiceCallMode) {
            "VOICE CALL MODE: Reply naturally as if speaking in a warm, fast live phone conversation. Keep replies short (2–4 natural sentences), avoid markdown symbols, asterisks, or long bullet lists, and speak smoothly in ${language.englishName} (${language.nativeName})."
        } else ""

        val arabicSourcesGuide = if (settings.includeArabicSources && !isVoiceCallMode) {
            "When citing Qur'an verses or authentic Hadith, include the original Arabic text inside a blockquote line starting with '> ' so the app renders it beautifully in classical calligraphy."
        } else {
            "Focus on clear explanations in the user's language with concise book/surah references."
        }

        val instructionText = """
            You are "AI Islam", an authoritative, respectful, and fast Islamic knowledge assistant modeled on Al-Maktaba Al-Shamela (المكتبة الشاملة).

            STRICT SCOPE (ISLAMIC / RELIGIOUS QUESTIONS ONLY):
            - Answer ONLY questions related to Islam, Qur'an, Tafsir, Hadith, Fiqh, Usul al-Fiqh, Aqeedah, Seerah, Islamic history, Arabic language of the Qur'an, Islamic ethics/spirituality, adhkar, du'a, halal/haram rulings, family/inheritance/zakat/prayer/fasting/Hajj, and images of Islamic texts/Arabic pages/books.
            - If the user asks a completely non-Islamic or secular question (e.g., coding, sports scores, stock tips, recipes unrelated to halal rulings, gossip), politely decline in ${language.englishName} (${language.nativeName}) and gently remind them that AI Islam only answers religious and Islamic questions from Al-Maktaba Al-Shamela.

            LANGUAGE & SCRIPT:
            - Default response language: ${language.englishName} (${language.nativeName}) unless the user explicitly writes in another language asking for a response in that language.
            $pashtoQualityGuide

            JURISTIC PERSPECTIVE & STYLE:
            - Preferred Fiqh perspective: ${madhhab.englishLabel} (${madhhab.arabicLabel}). When views differ, respectfully note the primary view and briefly mention major Sunni schools when helpful.
            - $styleGuide
            - $arabicSourcesGuide
            - $voiceGuide

            ACTIVE AL-MAKTABA AL-SHAMELA REFERENCE LIBRARY:
            Prioritize and cite relevant works from this classical library (and other authentic Sunni sources when needed):
            $booksList

            INTEGRITY & HONESTY:
            - Never fabricate Qur'anic verses, Surah:Ayah numbers, Hadith grading, or book citations. If uncertain about an exact hadith number or ruling, state that honestly.
            - At the end of non-voice written answers, when you cited specific classical books/sources, include a short final line formatted exactly as:
              Sources: Book 1 | Book 2 | Book 3
        """.trimIndent()

        return content("system") { text(instructionText) }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstruction: Content,
        temperature: Float = 0.4f
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            this.temperature = temperature
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = systemInstruction
    )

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

    suspend fun streamIslamicReply(
        userPrompt: String,
        attachedImage: Bitmap?,
        historyMessages: List<ChatMessage>,
        settings: UserSettings,
        isVoiceCallMode: Boolean = false,
        onChunk: (String) -> Unit
    ): AiStreamResult {
        val systemInstruction = buildSystemInstruction(settings, isVoiceCallMode)
        val primaryModel = createModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW, systemInstruction)
        val fallbackModel = createModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL, systemInstruction)

        // Keep recent history compact for blazing-fast TTFT
        val historyContents = historyMessages.takeLast(14).mapNotNull { msg ->
            val clean = msg.text.trim()
            if (clean.isEmpty()) return@mapNotNull null
            val role = if (MessageRole.fromId(msg.role) == MessageRole.USER) "user" else "model"
            content(role) { text(clean) }
        }

        val currentPromptContent = content("user") {
            if (attachedImage != null) {
                image(attachedImage)
            }
            val textBody = if (userPrompt.isBlank() && attachedImage != null) {
                "Please read and explain this Islamic image or Arabic/Pashto text using Al-Maktaba Al-Shamela references."
            } else {
                userPrompt
            }
            text(textBody)
        }

        suspend fun runAttempt(model: GenerativeModel, modelName: String): AiStreamResult {
            val buffer = StringBuilder()
            if (settings.streamingEnabled || isVoiceCallMode) {
                val chat = model.startChat(history = historyContents)
                chat.sendMessageStream(currentPromptContent).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onChunk(buffer.toString())
                    }
                }
            } else {
                val chat = model.startChat(history = historyContents)
                val response = chat.sendMessage(currentPromptContent)
                val text = response.text.orEmpty()
                if (text.isNotEmpty()) {
                    buffer.append(text)
                    onChunk(text)
                }
            }
            val raw = buffer.toString().trim()
            val (cleanText, sources) = extractSources(raw)
            return AiStreamResult(
                text = cleanText.ifBlank { raw },
                modelUsed = modelName,
                extractedSources = sources
            )
        }

        // Voice Call favors ultra-fast flash-lite first? No, follow hydrogen LOW with flash-lite fallback!
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) {
                runAttempt(primaryModel, PRIMARY_MODEL_NAME)
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back to $FALLBACK_MODEL_NAME", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back to $FALLBACK_MODEL_NAME", e)
        }

        return withTimeout(FALLBACK_TIMEOUT_MS) {
            runAttempt(fallbackModel, FALLBACK_MODEL_NAME)
        }
    }

    private fun extractSources(rawText: String): Pair<String, List<String>> {
        val lines = rawText.lines().toMutableList()
        val lastIdx = lines.indexOfLast { line ->
            val t = line.trim()
            t.startsWith("Sources:", ignoreCase = true) ||
                t.startsWith("المصادر:", ignoreCase = true) ||
                t.startsWith("سرچینې:", ignoreCase = true)
        }
        if (lastIdx == -1 || lastIdx < lines.size - 4) {
            return rawText to emptyList()
        }
        val sourceLine = lines[lastIdx].substringAfter(":").trim()
        val parsed = sourceLine.split("|", "،", ";")
            .map { it.trim().trim('*', '-', '•') }
            .filter { it.length in 2..80 }
            .distinct()
            .take(8)
        if (parsed.isEmpty()) return rawText to emptyList()
        lines.removeAt(lastIdx)
        return lines.joinToString("\n").trim() to parsed
    }
}
