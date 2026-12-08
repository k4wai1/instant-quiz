// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.k4wai1.instantquiz.audio

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import io.github.k4wai1.instantquiz.MainActivity
import io.github.k4wai1.instantquiz.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sqrt

class AudioCaptureService : Service() {

    private val recording = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopRecording()
            else -> startRecording()
        }
        return START_NOT_STICKY
    }

    private fun startRecording() {
        if (recording.get()) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            stopSelf()
            return
        }
        recording.set(true)
        val power = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "InstantQuiz::AudioCapture").apply {
            setReferenceCounted(false)
            acquire()
        }
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            buildNotification(),
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            } else {
                0
            }
        )
        scope.launch { recordLoop() }
    }

    private fun stopRecording() {
        recording.set(false)
    }

    private fun recordLoop() {
        val minBuffer = AudioRecord.getMinBufferSize(
            AudioRingBuffer.SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val bufferSize = maxOf(minBuffer, 8192)
        val readSize = 2048
        val recorder = AudioRecord(
            MediaRecorder.AudioSource.MIC,
            AudioRingBuffer.SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
            bufferSize * 2
        )
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            finishRecording()
            return
        }
        val dir = AudioRingBuffer.audioDir(this)
        val buffer = ByteArray(readSize)
        var written = 0L
        var chunkStart = System.currentTimeMillis()
        var lastRefresh = 0L
        var smoothedLevel = 0f
        var output = FileOutputStream(File(dir, "chunk_$chunkStart.pcm"))
        try {
            recorder.startRecording()
            AudioRingBuffer.isRecording.value = true
            while (recording.get()) {
                val read = recorder.read(buffer, 0, buffer.size)
                if (read > 0) {
                    output.write(buffer, 0, read)
                    written += read
                    if (written >= AudioRingBuffer.CHUNK_BYTES) {
                        output.flush()
                        output.close()
                        AudioRingBuffer.prune(this)
                        chunkStart = System.currentTimeMillis()
                        output = FileOutputStream(File(dir, "chunk_$chunkStart.pcm"))
                        written = 0
                    }
                    val now = System.currentTimeMillis()
                    if (now - lastRefresh > 1000) {
                        lastRefresh = now
                        AudioRingBuffer.refresh(this)
                    }
                    smoothedLevel = computeLevel(buffer, read, smoothedLevel)
                    AudioRingBuffer.level.value = smoothedLevel
                }
            }
        } catch (_: Exception) {
        } finally {
            try {
                output.flush()
                output.close()
            } catch (_: Exception) {
            }
            try {
                recorder.stop()
            } catch (_: Exception) {
            }
            recorder.release()
            AudioRingBuffer.isRecording.value = false
            AudioRingBuffer.level.value = 0f
            AudioRingBuffer.refresh(this)
            finishRecording()
        }
    }

    private fun finishRecording() {
        AudioRingBuffer.isRecording.value = false
        AudioRingBuffer.level.value = 0f
        releaseWakeLock()
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseWakeLock() {
        wakeLock?.let { lock ->
            if (lock.isHeld) lock.release()
        }
        wakeLock = null
    }

    private fun buildNotification(): android.app.Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, AudioCaptureService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.app_name))
            .setContentText(getString(R.string.recording))
            .setSmallIcon(R.drawable.ic_stat_mic)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, getString(R.string.stop), stopIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.recording),
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        recording.set(false)
        scope.cancel()
        releaseWakeLock()
        AudioRingBuffer.isRecording.value = false
        AudioRingBuffer.level.value = 0f
        super.onDestroy()
    }

    private fun computeLevel(buffer: ByteArray, length: Int, previous: Float): Float {
        var sum = 0.0
        var count = 0
        var index = 0
        while (index + 1 < length) {
            val sample = ((buffer[index].toInt() and 0xFF) or (buffer[index + 1].toInt() shl 8)).toShort().toInt()
            sum += sample.toDouble() * sample
            count++
            index += 2
        }
        if (count == 0) return previous * 0.85f
        val rms = sqrt(sum / count) / 9000.0
        val target = sqrt(rms.coerceIn(0.0, 1.0)).toFloat()
        return if (target > previous) target else previous * 0.80f
    }

    companion object {
        const val ACTION_START = "io.github.k4wai1.instantquiz.action.START"
        const val ACTION_STOP = "io.github.k4wai1.instantquiz.action.STOP"
        private const val CHANNEL_ID = "instant_quiz_recording"
        private const val NOTIFICATION_ID = 1001
    }
}
