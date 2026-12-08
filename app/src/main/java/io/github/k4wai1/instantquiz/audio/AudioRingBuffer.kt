// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.audio

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.File

object AudioRingBuffer {
    const val SAMPLE_RATE = 16000
    const val CHANNEL_COUNT = 1
    const val BYTES_PER_SECOND = 32000
    const val MAX_WINDOW_MS = 20 * 60 * 1000L
    const val CHUNK_MS = 60 * 1000L
    const val CHUNK_BYTES = BYTES_PER_SECOND * 60L
    const val MAX_BYTES = BYTES_PER_SECOND * 20L * 60L

    val isRecording = MutableStateFlow(false)
    val bufferMs = MutableStateFlow(0L)
    val level = MutableStateFlow(0f)

    fun audioDir(context: Context): File =
        File(context.cacheDir, "audio_ring").apply { mkdirs() }

    fun chunks(context: Context): List<File> =
        audioDir(context).listFiles { file ->
            file.isFile && file.name.startsWith("chunk_") && file.name.endsWith(".pcm")
        }?.sortedBy { startMs(it) } ?: emptyList()

    fun liveChunks(context: Context, now: Long = System.currentTimeMillis()): List<File> =
        chunks(context).filter { now - startMs(it) <= MAX_WINDOW_MS + CHUNK_MS }

    fun startMs(file: File): Long =
        file.name.removePrefix("chunk_").removeSuffix(".pcm").toLongOrNull() ?: file.lastModified()

    fun availableBytes(context: Context): Long =
        liveChunks(context).sumOf { it.length() }.coerceAtMost(MAX_BYTES)

    fun refresh(context: Context) {
        prune(context)
        bufferMs.value = availableBytes(context) * 1000L / BYTES_PER_SECOND
    }

    fun prune(context: Context, now: Long = System.currentTimeMillis()) {
        chunks(context).forEach { file ->
            if (now - startMs(file) > MAX_WINDOW_MS + CHUNK_MS) {
                file.delete()
            }
        }
    }

    fun clear(context: Context) {
        chunks(context).forEach { it.delete() }
        level.value = 0f
        refresh(context)
    }
}
