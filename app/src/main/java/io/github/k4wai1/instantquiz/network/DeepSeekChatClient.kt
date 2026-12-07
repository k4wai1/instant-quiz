// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.network

import io.github.k4wai1.instantquiz.data.AppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

data class ChatTurn(
    val role: String,
    val text: String,
    val imageDataUrls: List<String> = emptyList()
)

data class LlmReply(
    val text: String,
    val classTitle: String?
)

class DeepSeekChatClient {

    suspend fun ask(settings: AppSettings, history: List<ChatTurn>): LlmReply = withContext(Dispatchers.IO) {
        val messages = JSONArray()
        messages.put(JSONObject().put("role", "system").put("content", settings.systemPrompt))
        for (turn in history) {
            if (turn.role == "user" && turn.imageDataUrls.isNotEmpty()) {
                val content = JSONArray()
                content.put(JSONObject().put("type", "text").put("text", turn.text))
                turn.imageDataUrls.forEach { url ->
                    content.put(
                        JSONObject()
                            .put("type", "image_url")
                            .put("image_url", JSONObject().put("url", url))
                    )
                }
                messages.put(JSONObject().put("role", turn.role).put("content", content))
            } else {
                messages.put(JSONObject().put("role", turn.role).put("content", turn.text))
            }
        }
        val payload = JSONObject()
            .put("model", settings.llmModel)
            .put("messages", messages)
            .put("stream", false)
        if (settings.reasoningEffort != "none") {
            payload.put("reasoning_effort", settings.reasoningEffort)
        }
        val request = Request.Builder()
            .url(settings.llmBaseUrl.trimEnd('/') + "/chat/completions")
            .header("Authorization", "Bearer ${settings.llmKey}")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .build()
        Http.client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("LLM ${response.code}: ${raw.take(300)}")
            }
            val message = JSONObject(raw)
                .getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
            val content = when (val value = message.opt("content")) {
                is JSONArray -> buildString {
                    for (index in 0 until value.length()) {
                        val part = value.optJSONObject(index) ?: continue
                        if (part.optString("type") == "text") append(part.optString("text"))
                    }
                }
                else -> value?.toString().orEmpty()
            }
            parse(content)
        }
    }

    private fun parse(content: String): LlmReply {
        val regex = Regex("\\[CLASS_TITLE:\\s*([^\\]]+)]", RegexOption.IGNORE_CASE)
        val match = regex.find(content)
        val title = match?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }
        val cleaned = content.replace(regex, "").trim()
        return LlmReply(cleaned, title)
    }
}
