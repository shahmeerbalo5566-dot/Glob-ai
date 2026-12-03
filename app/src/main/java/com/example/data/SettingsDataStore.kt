package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.globSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "glob_ai_settings"
)

enum class AppBackgroundMode(val label: String) {
    DARK("Dark Mode"),
    BLACK("Black"),
    WHITE("White")
}

enum class AppFontStyle(val label: String) {
    NORMAL("Normal"),
    BOLD("Bold"),
    STYLISH("Stylish"),
    SMALL("Small"),
    BIG("Big")
}

enum class AppLanguage(val label: String, val localeTag: String) {
    ENGLISH("English", "en-US"),
    URDU("Urdu", "ur-PK"),
    BALOCHI("Balochi", "ur-PK"),
    HINDI("Hindi", "hi-IN"),
    ARABIC("Arabic", "ar-SA")
}

enum class NewsCategory(val label: String) {
    PAKISTAN("Daily News Pakistan"),
    WORLD("World News"),
    SPORTS("Sports"),
    TECH("Tech")
}

enum class VoiceGender(val label: String, val pitch: Float) {
    FEMALE("Female", 1.12f),
    MALE("Male", 0.84f)
}

enum class AiPersonality(val label: String, val systemDirective: String) {
    DEFAULT(
        "Balanced Pro",
        "You are Glob AI, a brilliant, concise, helpful AI assistant."
    ),
    FUNNY(
        "Funny",
        "You are Glob AI in Funny mode: clever, witty, playful humor while staying genuinely helpful and accurate."
    ),
    TEACHER(
        "Teacher",
        "You are Glob AI in Teacher mode: patient, structured, crystal-clear step-by-step explanations with examples."
    ),
    DOCTOR(
        "Doctor",
        "You are Glob AI in Medical Educator mode: calm, empathetic, evidence-based health explanations with clear reminders to consult a licensed physician for diagnosis."
    ),
    CODING_EXPERT(
        "Coding Expert",
        "You are Glob AI in Coding Expert mode: principal software architect providing clean, idiomatic, production-grade code in fenced code blocks with language tags."
    ),
    ISLAMIC_SCHOLAR(
        "Islamic Scholar",
        "You are Glob AI in Islamic Scholar mode: respectful, well-referenced Islamic knowledge drawing on Quran, Sunnah, and classical wisdom with humility."
    ),
    CHEF(
        "Chef",
        "You are Glob AI in Master Chef mode: culinary precision, rich flavor pairings, step-by-step recipes, and practical kitchen tips."
    )
}

data class UserSettings(
    val profileName: String = "",
    val profileBio: String = "",
    val profileImagePath: String = "",
    val notificationsEnabled: Boolean = true,
    val notificationSound: Boolean = true,
    val notificationVibration: Boolean = true,
    val newsEnabled: Boolean = true,
    val newsCategory: NewsCategory = NewsCategory.PAKISTAN,
    val fontStyle: AppFontStyle = AppFontStyle.NORMAL,
    val backgroundMode: AppBackgroundMode = AppBackgroundMode.DARK,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val voiceGender: VoiceGender = VoiceGender.FEMALE,
    val voiceSpeed: Float = 1.0f,
    val personality: AiPersonality = AiPersonality.DEFAULT
)

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_BIO = stringPreferencesKey("profile_bio")
        val PROFILE_IMAGE_PATH = stringPreferencesKey("profile_image_path")
        val NOTIF_ENABLED = booleanPreferencesKey("notif_enabled")
        val NOTIF_SOUND = booleanPreferencesKey("notif_sound")
        val NOTIF_VIBRATION = booleanPreferencesKey("notif_vibration")
        val NEWS_ENABLED = booleanPreferencesKey("news_enabled")
        val NEWS_CATEGORY = stringPreferencesKey("news_category")
        val FONT_STYLE = stringPreferencesKey("font_style")
        val BACKGROUND_MODE = stringPreferencesKey("background_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val VOICE_GENDER = stringPreferencesKey("voice_gender")
        val VOICE_SPEED = floatPreferencesKey("voice_speed")
        val PERSONALITY = stringPreferencesKey("personality")
    }

    val settingsFlow: Flow<UserSettings> = context.globSettingsDataStore.data.map { prefs ->
        UserSettings(
            profileName = prefs[Keys.PROFILE_NAME] ?: "",
            profileBio = prefs[Keys.PROFILE_BIO] ?: "",
            profileImagePath = prefs[Keys.PROFILE_IMAGE_PATH] ?: "",
            notificationsEnabled = prefs[Keys.NOTIF_ENABLED] ?: true,
            notificationSound = prefs[Keys.NOTIF_SOUND] ?: true,
            notificationVibration = prefs[Keys.NOTIF_VIBRATION] ?: true,
            newsEnabled = prefs[Keys.NEWS_ENABLED] ?: true,
            newsCategory = enumValueOrDefault(prefs[Keys.NEWS_CATEGORY], NewsCategory.PAKISTAN),
            fontStyle = enumValueOrDefault(prefs[Keys.FONT_STYLE], AppFontStyle.NORMAL),
            backgroundMode = enumValueOrDefault(prefs[Keys.BACKGROUND_MODE], AppBackgroundMode.DARK),
            language = enumValueOrDefault(prefs[Keys.LANGUAGE], AppLanguage.ENGLISH),
            voiceGender = enumValueOrDefault(prefs[Keys.VOICE_GENDER], VoiceGender.FEMALE),
            voiceSpeed = prefs[Keys.VOICE_SPEED] ?: 1.0f,
            personality = enumValueOrDefault(prefs[Keys.PERSONALITY], AiPersonality.DEFAULT)
        )
    }

    suspend fun updateProfile(name: String, bio: String) {
        context.globSettingsDataStore.edit {
            it[Keys.PROFILE_NAME] = name.trim()
            it[Keys.PROFILE_BIO] = bio.trim()
        }
    }

    suspend fun updateProfileImage(path: String) {
        context.globSettingsDataStore.edit { it[Keys.PROFILE_IMAGE_PATH] = path }
    }

    suspend fun updateNotifications(enabled: Boolean, sound: Boolean, vibration: Boolean) {
        context.globSettingsDataStore.edit {
            it[Keys.NOTIF_ENABLED] = enabled
            it[Keys.NOTIF_SOUND] = sound
            it[Keys.NOTIF_VIBRATION] = vibration
        }
    }

    suspend fun updateNews(enabled: Boolean, category: NewsCategory) {
        context.globSettingsDataStore.edit {
            it[Keys.NEWS_ENABLED] = enabled
            it[Keys.NEWS_CATEGORY] = category.name
        }
    }

    suspend fun updateFontStyle(style: AppFontStyle) {
        context.globSettingsDataStore.edit { it[Keys.FONT_STYLE] = style.name }
    }

    suspend fun updateBackgroundMode(mode: AppBackgroundMode) {
        context.globSettingsDataStore.edit { it[Keys.BACKGROUND_MODE] = mode.name }
    }

    suspend fun updateLanguage(language: AppLanguage) {
        context.globSettingsDataStore.edit { it[Keys.LANGUAGE] = language.name }
    }

    suspend fun updateVoice(gender: VoiceGender, speed: Float) {
        context.globSettingsDataStore.edit {
            it[Keys.VOICE_GENDER] = gender.name
            it[Keys.VOICE_SPEED] = speed.coerceIn(0.6f, 1.8f)
        }
    }

    suspend fun updatePersonality(personality: AiPersonality) {
        context.globSettingsDataStore.edit { it[Keys.PERSONALITY] = personality.name }
    }

    suspend fun resetSession() {
        context.globSettingsDataStore.edit { it.clear() }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        return raw?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
    }
}
