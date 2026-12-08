// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.network

import io.github.k4wai1.instantquiz.data.AppSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Credentials
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit

object Http {
    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(180, TimeUnit.SECONDS)
        .writeTimeout(180, TimeUnit.SECONDS)
        .build()
}

class GroqTranscriptionClient {

    private fun clientFor(settings: AppSettings): OkHttpClient {
        val host = settings.proxyHost.trim()
        if (host.isEmpty() || settings.proxyPort <= 0) return Http.client
        val builder = Http.client.newBuilder()
            .proxy(Proxy(Proxy.Type.HTTP, InetSocketAddress(host, settings.proxyPort)))
        if (settings.proxyUser.isNotBlank()) {
            builder.proxyAuthenticator { _, response ->
                response.request.newBuilder()
                    .header("Proxy-Authorization", Credentials.basic(settings.proxyUser, settings.proxyPassword))
                    .build()
            }
        }
        return builder.build()
    }

    suspend fun transcribe(settings: AppSettings, audio: File): String = withContext(Dispatchers.IO) {
        val body = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("model", settings.groqModel)
            .addFormDataPart("response_format", "json")
            .addFormDataPart("file", audio.name, audio.asRequestBody("audio/mp4".toMediaType()))
            .build()
        val baseUrl = settings.groqBaseUrl.ifBlank { "https://api.groq.com/openai/v1" }
        val request = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/audio/transcriptions")
            .header("Authorization", "Bearer ${settings.groqKey}")
            .post(body)
            .build()
        clientFor(settings).newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                throw IOException("Groq ${response.code}: ${raw.take(200)}")
            }
            JSONObject(raw).optString("text").trim()
        }
    }
}
