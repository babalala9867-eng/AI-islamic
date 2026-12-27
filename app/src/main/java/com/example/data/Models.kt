package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val bcp47: String,
    val isRtl: Boolean
) {
    ENGLISH("en", "English", "English", "en-US", false),
    PASHTO("ps", "پښتو", "Pashto", "ps-AF", true),
    ARABIC("ar", "العربية", "Arabic", "ar-SA", true),
    URDU("ur", "اردو", "Urdu", "ur-PK", true),
    DARI("fa", "دری / فارسی", "Dari / Persian", "fa-AF", true),
    TURKISH("tr", "Türkçe", "Turkish", "tr-TR", false),
    INDONESIAN("id", "Bahasa Indonesia", "Indonesian", "id-ID", false),
    MALAY("ms", "Bahasa Melayu", "Malay", "ms-MY", false),
    BENGALI("bn", "বাংলা", "Bengali", "bn-BD", false),
    HINDI("hi", "हिन्दी", "Hindi", "hi-IN", false),
    FRENCH("fr", "Français", "French", "fr-FR", false),
    SPANISH("es", "Español", "Spanish", "es-ES", false),
    GERMAN("de", "Deutsch", "German", "de-DE", false),
    RUSSIAN("ru", "Русский", "Russian", "ru-RU", false),
    SOMALI("so", "Soomaali", "Somali", "so-SO", false),
    UZBEK("uz", "Oʻzbekcha", "Uzbek", "uz-UZ", false),
    KURDISH("ku", "کوردی", "Kurdish (Sorani)", "ckb-IQ", true);

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: ENGLISH
    }
}

enum class Madhhab(val id: String, val englishLabel: String, val arabicLabel: String) {
    GENERAL("GENERAL", "Comparative / All", "مقارن / عام"),
    HANAFI("HANAFI", "Hanafi", "حنفي"),
    SHAFI("SHAFI", "Shafi'i", "شافعي"),
    MALIKI("MALIKI", "Maliki", "مالكي"),
    HANBALI("HANBALI", "Hanbali", "حنبلي");

    companion object {
        fun fromId(raw: String?): Madhhab =
            entries.firstOrNull { it.id == raw } ?: GENERAL
    }
}

enum class ResponseStyle(val id: String, val englishLabel: String) {
    CONCISE("CONCISE", "Concise"),
    BALANCED("BALANCED", "Balanced"),
    SCHOLARLY("SCHOLARLY", "Scholarly");

    companion object {
        fun fromId(raw: String?): ResponseStyle =
            entries.firstOrNull { it.id == raw } ?: BALANCED
    }
}

enum class MessageRole(val id: String) {
    USER("USER"),
    ASSISTANT("ASSISTANT");

    companion object {
        fun fromId(raw: String?): MessageRole =
            entries.firstOrNull { it.id == raw } ?: ASSISTANT
    }
}

enum class ShamelaCategory(val id: String, val englishLabel: String, val arabicLabel: String) {
    ALL("ALL", "All", "الكل"),
    TAFSIR("TAFSIR", "Qur'an & Tafsir", "التفسير وعلوم القرآن"),
    HADITH("HADITH", "Hadith", "الحديث الشريف"),
    FIQH("FIQH", "Fiqh", "الفقه"),
    AQEEDAH("AQEEDAH", "Aqeedah", "العقيدة"),
    SEERAH("SEERAH", "Seerah & History", "السيرة والتاريخ"),
    ADHKAR("ADHKAR", "Adhkar & Tazkiyah", "الأذكار والتزكية"),
    USUL("USUL", "Usul al-Fiqh", "أصول الفقه");
}

data class ShamelaBook(
    val id: String,
    val arabicTitle: String,
    val englishTitle: String,
    val authorArabic: String,
    val authorEnglish: String,
    val deathHijri: String,
    val category: ShamelaCategory,
    val summary: String,
    val samplePromptEn: String,
    val samplePromptPs: String,
    val samplePromptAr: String
)

@Keep
@IgnoreExtraProperties
data class UserSettings(
    @DocumentId val id: String = "settings",
    val userId: String = "",
    val languageCode: String = "en",
    val themeMode: String = "SYSTEM",
    val accentPalette: String = "EMERALD",
    val fontScale: Double = 1.0,
    val madhhab: String = "GENERAL",
    val responseStyle: String = "BALANCED",
    val includeArabicSources: Boolean = true,
    val streamingEnabled: Boolean = true,
    val autoSpeakReplies: Boolean = false,
    val speechRate: Double = 1.0,
    val selectedShamelaBooks: List<String> = DEFAULT_SHAMELA_BOOK_IDS,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Conversation(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "New Question",
    val category: String = "General",
    val messageCount: Long = 0L,
    val lastMessagePreview: String = "",
    val pinnedFlag: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val conversationId: String = "",
    val role: String = MessageRole.USER.id,
    val text: String = "",
    val attachedImageFlag: Boolean = false,
    val sources: List<String> = emptyList(),
    val bookmarkedFlag: Boolean = false,
    val modelUsed: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

val DEFAULT_SHAMELA_BOOK_IDS = listOf(
    "sahih_bukhari",
    "sahih_muslim",
    "tafsir_ibn_kathir",
    "al_hidayah",
    "riyad_as_salihin",
    "al_aqeedah_wasitiyyah"
)
