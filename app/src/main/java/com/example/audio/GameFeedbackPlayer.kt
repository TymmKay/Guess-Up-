package com.example.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

class GameFeedbackPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val toneGenerator: ToneGenerator? = try {
        ToneGenerator(AudioManager.STREAM_MUSIC, 80)
    } catch (_: Exception) {
        null
    }

    private val vibrator: Vibrator? = try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    } catch (_: Exception) {
        null
    }

    fun playCorrect(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 160)
            } catch (_: Exception) { }
        }
        if (hapticsEnabled) {
            vibratePattern(longArrayOf(0, 65, 45, 95))
        }
    }

    fun playPass(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 130)
            } catch (_: Exception) { }
        }
        if (hapticsEnabled) {
            vibrateOnce(70L)
        }
    }

    fun playTick(soundEnabled: Boolean) {
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 75)
            } catch (_: Exception) { }
        }
    }

    fun playRoundEnd(soundEnabled: Boolean, hapticsEnabled: Boolean) {
        if (soundEnabled) {
            try {
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 420)
            } catch (_: Exception) { }
        }
        if (hapticsEnabled) {
            vibratePattern(longArrayOf(0, 120, 80, 180))
        }
    }

    private fun vibrateOnce(millis: Long) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(millis)
            }
        } catch (_: Exception) { }
    }

    private fun vibratePattern(timings: LongArray) {
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createWaveform(timings, -1))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(timings, -1)
            }
        } catch (_: Exception) { }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Exception) { }
    }
}
