package com.iqbwl.scanlite.util

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

enum class AppLanguage(val code: String, val shortCode: String) {
    ENGLISH("en", "EN"),
    INDONESIAN("in", "ID");

    fun toLocale(): Locale = when (this) {
        ENGLISH -> Locale.ENGLISH
        INDONESIAN -> Locale("in", "ID")
    }

    companion object {
        fun fromCode(code: String?): AppLanguage? = when (code?.lowercase(Locale.US)) {
            "en" -> ENGLISH
            "id", "in" -> INDONESIAN
            else -> null
        }

        fun systemDefault(): AppLanguage {
            val lang = Locale.getDefault().language.lowercase(Locale.US)
            return if (lang == "id" || lang == "in") INDONESIAN else ENGLISH
        }
    }
}

object LanguageManager {

    private const val PREFS_NAME = "scanlite_preferences"
    private const val KEY_LANGUAGE = "app_language"

    fun getLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_LANGUAGE, null)
        return AppLanguage.fromCode(saved) ?: AppLanguage.systemDefault()
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun createLocalizedContext(
        baseContext: Context,
        language: AppLanguage = getLanguage(baseContext)
    ): Context {
        val locale = language.toLocale()
        val config = Configuration(baseContext.resources.configuration).apply {
            setLocale(locale)
        }
        return baseContext.createConfigurationContext(config)
    }
}
