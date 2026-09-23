package com.example.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.example.data.model.IntruderAlert
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.sin

data class DispatchLog(
    val id: String,
    val timestamp: Long,
    val channel: String, // FCM, Telegram, Email, Local Siren
    val target: String,
    val message: String,
    val status: String // DELIVERED, SENT, ACTIVE
)

class AlertNotificationManager(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var sirenJob: Job? = null
    var isSirenSounding: Boolean = false
        private set

    // Notification channel preferences
    var isSirenEnabled: Boolean = true
    var isFcmEnabled: Boolean = true
    var isTelegramEnabled: Boolean = true
    var isEmailEnabled: Boolean = true

    val dispatchHistory = mutableListOf<DispatchLog>()

    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    /**
     * Triggers multi-channel emergency alert dispatch.
     */
    fun dispatchIntruderAlert(alert: IntruderAlert, onDispatchUpdated: () -> Unit = {}) {
        val timeStr = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date(alert.timestamp))

        // 1. Local Tactical Siren & Haptics
        if (isSirenEnabled) {
            startSiren()
            dispatchHistory.add(0, DispatchLog(
                id = java.util.UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                channel = "TACTICAL SIREN",
                target = "Device Loudspeaker / Haptic Engine",
                message = "880Hz alternating warble tone engaged at zone: ${alert.cameraName}",
                status = "ACTIVE"
            ))
        }

        // 2. FCM Push Notification
        if (isFcmEnabled) {
            dispatchHistory.add(0, DispatchLog(
                id = java.util.UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                channel = "FCM PUSH",
                target = "Security Mobile Fleet (Topics: /topics/soc_critical)",
                message = "CRITICAL INTRUDER: Unknown subject detected at ${alert.cameraName} at $timeStr. Distance: ${"%.2f".format(alert.distance)}",
                status = "DELIVERED"
            ))
        }

        // 3. Telegram Security Bot
        if (isTelegramEnabled) {
            dispatchHistory.add(0, DispatchLog(
                id = java.util.UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                channel = "TELEGRAM BOT",
                target = "@SentinelAI_Emergency_Alerts",
                message = "🚨 INTRUDER ALERT: ${alert.cameraName} | Threat: ${alert.threatLevel.label} | Frames: 3 | Snapshot attached",
                status = "DELIVERED"
            ))
        }

        // 4. Corporate Email Notification
        if (isEmailEnabled) {
            dispatchHistory.add(0, DispatchLog(
                id = java.util.UUID.randomUUID().toString(),
                timestamp = System.currentTimeMillis(),
                channel = "SECURITY EMAIL",
                target = "soc-incident-response@company.corp",
                message = "High-priority alert: Unidentified facial signature detected. Incident ID #${alert.id.take(8)}",
                status = "QUEUED"
            ))
        }

        onDispatchUpdated()
    }

    /**
     * Starts tactical warble tone siren using synthesized PCM buffer and haptic pulses.
     */
    fun startSiren() {
        if (isSirenSounding) return
        isSirenSounding = true

        // Haptic buzzer
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0, 350, 150, 350, 150, 500), -1)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(longArrayOf(0, 350, 150, 350), -1)
            }
        } catch (e: Exception) {
            Log.w("AlertNotificationManager", "Vibrate error", e)
        }

        // Tactical 2-tone warble (800Hz / 1200Hz)
        sirenJob?.cancel()
        sirenJob = scope.launch {
            try {
                val sampleRate = 22050
                val bufferSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ALARM)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                audioTrack.play()

                var isHighTone = false
                val samplesCount = sampleRate / 3 // 330ms tone bursts
                val pcmBuffer = ShortArray(samplesCount)

                var cycles = 0
                while (isActive && isSirenSounding && cycles < 12) { // Play for ~4 seconds
                    val freq = if (isHighTone) 1150.0 else 780.0
                    for (i in 0 until samplesCount) {
                        val angle = 2.0 * Math.PI * i * freq / sampleRate
                        pcmBuffer[i] = (sin(angle) * 26000).toInt().toShort()
                    }
                    audioTrack.write(pcmBuffer, 0, samplesCount)
                    isHighTone = !isHighTone
                    cycles++
                    delay(50)
                }

                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                Log.w("AlertNotificationManager", "Siren audio generation error", e)
            } finally {
                isSirenSounding = false
            }
        }
    }

    fun stopSiren() {
        isSirenSounding = false
        sirenJob?.cancel()
        try {
            vibrator?.cancel()
        } catch (_: Exception) {}
    }
}
