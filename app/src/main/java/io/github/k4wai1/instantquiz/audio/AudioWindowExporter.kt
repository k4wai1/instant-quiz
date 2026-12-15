// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.audio

import android.content.Context
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object AudioWindowExporter {

    private data class Segment(val file: File, val offset: Long, val length: Int)

    fun export(context: Context, minutes: Int): File? {
        AudioRingBuffer.prune(context)
        val files = AudioRingBuffer.liveChunks(context)
        if (files.isEmpty()) return null
        val wanted = minutes.toLong() * 60L * AudioRingBuffer.BYTES_PER_SECOND
        val segments = mutableListOf<Segment>()
        var remaining = wanted
        for (file in files.asReversed()) {
            if (remaining <= 0) break
            val length = file.length()
            if (length <= 0) continue
            val take = minOf(length, remaining)
            segments.add(0, Segment(file, length - take, take.toInt()))
            remaining -= take
        }
        if (segments.isEmpty()) return null
        val total = segments.sumOf { it.length.toLong() }
        if (total < AudioRingBuffer.BYTES_PER_SECOND / 2) return null
        val pcm = File(context.cacheDir, "window_${minutes}m.pcm")
        val m4a = File(context.cacheDir, "window_${minutes}m.m4a")
        try {
            FileOutputStream(pcm).use { output ->
                for (segment in segments) {
                    FileInputStream(segment.file).use { input ->
                        input.skip(segment.offset)
                        var left = segment.length
                        val buffer = ByteArray(16384)
                        while (left > 0) {
                            val read = input.read(buffer, 0, minOf(buffer.size, left))
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            left -= read
                        }
                    }
                }
            }
            encode(pcm, m4a)
            return if (m4a.exists() && m4a.length() > 0) m4a else null
        } finally {
            pcm.delete()
        }
    }

    private fun encode(inputFile: File, outputFile: File) {
        if (outputFile.exists()) outputFile.delete()
        val format = MediaFormat.createAudioFormat(
            MediaFormat.MIMETYPE_AUDIO_AAC,
            AudioRingBuffer.SAMPLE_RATE,
            AudioRingBuffer.CHANNEL_COUNT
        ).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 64000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
        }
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        val muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var trackIndex = -1
        var muxerStarted = false
        var inputDone = false
        var outputDone = false
        var presentationUs = 0L
        val info = MediaCodec.BufferInfo()
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()
            FileInputStream(inputFile).use { input ->
                val readBuffer = ByteArray(16384)
                while (!outputDone) {
                    if (!inputDone) {
                        val inputIndex = codec.dequeueInputBuffer(10000)
                        if (inputIndex >= 0) {
                            val inputBuffer = codec.getInputBuffer(inputIndex)
                            inputBuffer?.clear()
                            val read = input.read(readBuffer)
                            if (read < 0) {
                                codec.queueInputBuffer(
                                    inputIndex,
                                    0,
                                    0,
                                    presentationUs,
                                    MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                inputBuffer?.put(readBuffer, 0, read)
                                codec.queueInputBuffer(inputIndex, 0, read, presentationUs, 0)
                                presentationUs += (read / 2L) * 1_000_000L / AudioRingBuffer.SAMPLE_RATE
                            }
                        }
                    }
                    val outputIndex = codec.dequeueOutputBuffer(info, 10000)
                    when {
                        outputIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                        outputIndex >= 0 -> {
                            val outputBuffer = codec.getOutputBuffer(outputIndex)
                            val isCodecConfig = (info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0
                            if (!isCodecConfig && info.size > 0 && muxerStarted && outputBuffer != null) {
                                outputBuffer.position(info.offset)
                                outputBuffer.limit(info.offset + info.size)
                                muxer.writeSampleData(trackIndex, outputBuffer, info)
                            }
                            codec.releaseOutputBuffer(outputIndex, false)
                            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                                outputDone = true
                            }
                        }
                    }
                }
            }
        } finally {
            try {
                codec.stop()
            } catch (_: Exception) {
            }
            codec.release()
            if (muxerStarted) {
                try {
                    muxer.stop()
                } catch (_: Exception) {
                }
            }
            muxer.release()
        }
    }
}
