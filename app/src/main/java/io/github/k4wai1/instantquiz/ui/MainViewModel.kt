// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import io.github.k4wai1.instantquiz.InstantQuizApp
import io.github.k4wai1.instantquiz.R
import io.github.k4wai1.instantquiz.data.AppSettings
import io.github.k4wai1.instantquiz.data.ChatMessageEntity
import io.github.k4wai1.instantquiz.data.ChatSessionEntity
import io.github.k4wai1.instantquiz.data.Defaults
import io.github.k4wai1.instantquiz.di.AppContainer
import io.github.k4wai1.instantquiz.network.ChatTurn
import io.github.k4wai1.instantquiz.util.ImageStore
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

data class UiState(
    val sessions: List<ChatSessionEntity> = emptyList(),
    val currentSession: ChatSessionEntity? = null,
    val messages: List<ChatMessageEntity> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val isRecording: Boolean = false,
    val bufferMs: Long = 0L,
    val audioLevel: Float = 0f,
    val busy: Boolean = false,
    val status: String? = null,
    val pendingImages: List<File> = emptyList()
)

private data class AudioState(
    val recording: Boolean,
    val bufferMs: Long,
    val level: Float
)

private data class LiveState(
    val recording: Boolean,
    val bufferMs: Long,
    val level: Float,
    val busy: Boolean,
    val status: String?,
    val images: List<File>
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    application: Application,
    private val container: AppContainer
) : AndroidViewModel(application) {

    private val dao = container.chatDao
    private val currentId = MutableStateFlow<String?>(null)
    private val busy = MutableStateFlow(false)
    private val status = MutableStateFlow<String?>(null)
    private val pendingImages = MutableStateFlow<List<File>>(emptyList())

    private val messagesFlow = currentId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList()) else dao.observeMessages(id)
    }

    private val audioFlow = combine(
        container.audioController.isRecording,
        container.audioController.bufferMs,
        container.audioController.level
    ) { recording, buffer, level ->
        AudioState(recording, buffer, level)
    }

    private val liveFlow = combine(
        audioFlow,
        busy,
        status,
        pendingImages
    ) { audio, isBusy, stat, images ->
        LiveState(audio.recording, audio.bufferMs, audio.level, isBusy, stat, images)
    }

    val uiState: StateFlow<UiState> = combine(
        dao.observeSessions(),
        currentId,
        messagesFlow,
        container.settingsRepository.settings,
        liveFlow
    ) { sessions, id, messages, settings, live ->
        UiState(
            sessions = sessions,
            currentSession = sessions.firstOrNull { it.id == id },
            messages = messages,
            settings = settings,
            isRecording = live.recording,
            bufferMs = live.bufferMs,
            audioLevel = live.level,
            busy = live.busy,
            status = live.status,
            pendingImages = live.images
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UiState())

    init {
        container.audioController.refresh()
        viewModelScope.launch {
            val existing = dao.getSessions()
            if (existing.isEmpty()) {
                createChat()
            } else {
                currentId.value = existing.first().id
            }
        }
    }

    fun createChat() {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val session = ChatSessionEntity(
                id = UUID.randomUUID().toString(),
                title = getApplication<Application>().getString(R.string.empty_title),
                isTitleLocked = false,
                createdAt = now,
                updatedAt = now
            )
            dao.insertSession(session)
            currentId.value = session.id
        }
    }

    fun selectChat(id: String) {
        currentId.value = id
    }

    fun deleteChat(id: String) {
        viewModelScope.launch {
            dao.deleteSession(id)
            val remaining = dao.getSessions()
            if (remaining.isEmpty()) {
                createChat()
            } else {
                currentId.value = remaining.first().id
            }
        }
    }

    fun renameChat(id: String, title: String) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            dao.updateSession(id, clean.take(80), true, System.currentTimeMillis())
        }
    }

    fun toggleRecording() {
        if (container.audioController.isRecording.value) {
            container.audioController.stop()
        } else {
            container.audioController.start()
        }
    }

    fun refreshBuffer() {
        container.audioController.refresh()
    }

    fun clearRecording() {
        viewModelScope.launch {
            container.audioController.clear()
            status.value = getApplication<Application>().getString(R.string.recording_cleared)
        }
    }

    fun addImage(file: File?) {
        if (file != null) {
            pendingImages.value = pendingImages.value + file
        }
    }

    fun addImages(files: List<File>) {
        if (files.isNotEmpty()) {
            pendingImages.value = pendingImages.value + files
        }
    }

    fun removeImage(file: File) {
        pendingImages.value = pendingImages.value - file
    }

    fun clearImages() {
        pendingImages.value = emptyList()
    }

    fun clearStatus() {
        status.value = null
    }

    fun updateSettings(settings: AppSettings) {
        viewModelScope.launch {
            container.settingsRepository.save(settings)
        }
    }

    fun restorePrompt() {
        viewModelScope.launch {
            val settings = container.settingsRepository.settings.first()
            container.settingsRepository.save(settings.copy(systemPrompt = Defaults.SYSTEM_PROMPT))
        }
    }

    fun transcribe(minutes: Int) {
        if (busy.value) return
        viewModelScope.launch {
            busy.value = true
            status.value = null
            try {
                val settings = container.settingsRepository.settings.first()
                if (settings.groqKey.isBlank() || settings.llmKey.isBlank()) {
                    status.value = getApplication<Application>().getString(R.string.need_api_key)
                    return@launch
                }
                val audio = container.audioController.export(minutes)
                    ?: throw IllegalStateException("No audio available for $minutes min")
                val transcript = try {
                    container.groqClient.transcribe(settings, audio)
                } finally {
                    audio.delete()
                }
                if (transcript.isBlank()) {
                    throw IllegalStateException(getApplication<Application>().getString(R.string.transcription_failed))
                }
                val sessionId = ensureSession()
                val images = pendingImages.value
                pendingImages.value = emptyList()
                val now = System.currentTimeMillis()
                dao.insertMessage(
                    ChatMessageEntity(
                        id = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        role = "user",
                        content = transcript,
                        audioWindowMinutes = minutes,
                        imagePath = images.firstOrNull()?.absolutePath,
                        imagePaths = images.map { it.absolutePath },
                        timestamp = now
                    )
                )
                dao.touchSession(sessionId, now)
                generateReply(sessionId, settings)
            } catch (error: Exception) {
                status.value = error.message ?: getApplication<Application>().getString(R.string.error_prefix)
            } finally {
                busy.value = false
            }
        }
    }

    fun sendText(text: String) {
        val clean = text.trim()
        if ((clean.isEmpty() && pendingImages.value.isEmpty()) || busy.value) return
        viewModelScope.launch {
            busy.value = true
            status.value = null
            try {
                val settings = container.settingsRepository.settings.first()
                if (settings.llmKey.isBlank()) {
                    status.value = getApplication<Application>().getString(R.string.need_api_key)
                    return@launch
                }
                val sessionId = ensureSession()
                val images = pendingImages.value
                pendingImages.value = emptyList()
                val content = clean.ifBlank { getApplication<Application>().getString(R.string.image_only_prompt) }
                val now = System.currentTimeMillis()
                dao.insertMessage(
                    ChatMessageEntity(
                        id = UUID.randomUUID().toString(),
                        sessionId = sessionId,
                        role = "user",
                        content = content,
                        audioWindowMinutes = null,
                        imagePath = images.firstOrNull()?.absolutePath,
                        imagePaths = images.map { it.absolutePath },
                        timestamp = now
                    )
                )
                dao.touchSession(sessionId, now)
                generateReply(sessionId, settings)
            } catch (error: Exception) {
                status.value = error.message ?: getApplication<Application>().getString(R.string.error_prefix)
            } finally {
                busy.value = false
            }
        }
    }

    private suspend fun generateReply(sessionId: String, settings: AppSettings) {
        val history = dao.getMessages(sessionId).takeLast(20).map { message ->
            ChatTurn(
                role = message.role,
                text = message.content,
                imageDataUrls = message.imagePaths.ifEmpty { listOfNotNull(message.imagePath) }
                    .mapNotNull { path -> ImageStore.toDataUrl(File(path)) }
            )
        }
        val reply = container.llmClient.ask(settings, history)
        val now = System.currentTimeMillis()
        dao.insertMessage(
            ChatMessageEntity(
                id = UUID.randomUUID().toString(),
                sessionId = sessionId,
                role = "assistant",
                content = reply.text,
                audioWindowMinutes = null,
                imagePath = null,
                timestamp = now
            )
        )
        dao.touchSession(sessionId, now)
        val title = reply.classTitle
        if (!title.isNullOrBlank()) {
            val session = dao.getSession(sessionId)
            if (session != null && !session.isTitleLocked) {
                dao.updateSession(sessionId, title.take(60), false, now)
            }
        }
    }

    private suspend fun ensureSession(): String {
        currentId.value?.let { id ->
            if (dao.getSession(id) != null) return id
        }
        val existing = dao.getSessions()
        if (existing.isNotEmpty()) {
            currentId.value = existing.first().id
            return existing.first().id
        }
        val now = System.currentTimeMillis()
        val session = ChatSessionEntity(
            id = UUID.randomUUID().toString(),
            title = getApplication<Application>().getString(R.string.empty_title),
            isTitleLocked = false,
            createdAt = now,
            updatedAt = now
        )
        dao.insertSession(session)
        currentId.value = session.id
        return session.id
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(application, (application as InstantQuizApp).container) as T
        }
    }
}
