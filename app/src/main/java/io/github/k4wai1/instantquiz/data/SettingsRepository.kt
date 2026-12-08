// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "instant_quiz_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val GROQ_KEY = stringPreferencesKey("groq_key")
        val GROQ_MODEL = stringPreferencesKey("groq_model")
        val GROQ_BASE_URL = stringPreferencesKey("groq_base_url")
        val PROXY_HOST = stringPreferencesKey("proxy_host")
        val PROXY_PORT = stringPreferencesKey("proxy_port")
        val PROXY_USER = stringPreferencesKey("proxy_user")
        val PROXY_PASSWORD = stringPreferencesKey("proxy_password")
        val LLM_BASE_URL = stringPreferencesKey("llm_base_url")
        val LLM_KEY = stringPreferencesKey("llm_key")
        val LLM_MODEL = stringPreferencesKey("llm_model")
        val REASONING_EFFORT = stringPreferencesKey("reasoning_effort")
        val SYSTEM_PROMPT = stringPreferencesKey("system_prompt")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            groqKey = prefs[Keys.GROQ_KEY] ?: "",
            groqModel = prefs[Keys.GROQ_MODEL] ?: "whisper-large-v3-turbo",
            groqBaseUrl = prefs[Keys.GROQ_BASE_URL] ?: "https://api.groq.com/openai/v1",
            proxyHost = prefs[Keys.PROXY_HOST] ?: "",
            proxyPort = prefs[Keys.PROXY_PORT]?.toIntOrNull() ?: 0,
            proxyUser = prefs[Keys.PROXY_USER] ?: "",
            proxyPassword = prefs[Keys.PROXY_PASSWORD] ?: "",
            llmBaseUrl = prefs[Keys.LLM_BASE_URL] ?: "https://api.deepseek.com/v1",
            llmKey = prefs[Keys.LLM_KEY] ?: "",
            llmModel = prefs[Keys.LLM_MODEL] ?: "deepseek-chat",
            reasoningEffort = prefs[Keys.REASONING_EFFORT] ?: "low",
            systemPrompt = prefs[Keys.SYSTEM_PROMPT] ?: Defaults.SYSTEM_PROMPT,
            language = prefs[Keys.LANGUAGE] ?: "system",
            theme = prefs[Keys.THEME] ?: "dark"
        )
    }

    suspend fun save(settings: AppSettings) {
        context.dataStore.edit { prefs ->
            prefs[Keys.GROQ_KEY] = settings.groqKey
            prefs[Keys.GROQ_MODEL] = settings.groqModel
            prefs[Keys.GROQ_BASE_URL] = settings.groqBaseUrl
            prefs[Keys.PROXY_HOST] = settings.proxyHost
            prefs[Keys.PROXY_PORT] = settings.proxyPort.toString()
            prefs[Keys.PROXY_USER] = settings.proxyUser
            prefs[Keys.PROXY_PASSWORD] = settings.proxyPassword
            prefs[Keys.LLM_BASE_URL] = settings.llmBaseUrl
            prefs[Keys.LLM_KEY] = settings.llmKey
            prefs[Keys.LLM_MODEL] = settings.llmModel
            prefs[Keys.REASONING_EFFORT] = settings.reasoningEffort
            prefs[Keys.SYSTEM_PROMPT] = settings.systemPrompt
            prefs[Keys.LANGUAGE] = settings.language
            prefs[Keys.THEME] = settings.theme
        }
    }
}
