// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.audio

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.File

class AudioController(private val context: Context) {

    val isRecording: StateFlow<Boolean> = AudioRingBuffer.isRecording
    val bufferMs: StateFlow<Long> = AudioRingBuffer.bufferMs
    val level: StateFlow<Float> = AudioRingBuffer.level

    fun start() {
        val intent = Intent(context, AudioCaptureService::class.java).setAction(AudioCaptureService.ACTION_START)
        ContextCompat.startForegroundService(context, intent)
    }

    fun stop() {
        val intent = Intent(context, AudioCaptureService::class.java).setAction(AudioCaptureService.ACTION_STOP)
        context.startService(intent)
    }

    fun refresh() {
        AudioRingBuffer.refresh(context)
    }

    suspend fun export(minutes: Int): File? = withContext(Dispatchers.IO) {
        AudioWindowExporter.export(context, minutes)
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        if (isRecording.value) {
            stop()
            var waited = 0
            while (isRecording.value && waited < 1500) {
                delay(50)
                waited += 50
            }
        }
        AudioRingBuffer.clear(context)
    }
}
