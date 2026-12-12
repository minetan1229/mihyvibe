package com.minetan1229.mihyvibe.platform

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.CombinedVibration
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.minetan1229.mihyvibe.domain.AmplitudeCapability
import com.minetan1229.mihyvibe.domain.VibeChunk
import com.minetan1229.mihyvibe.domain.VibratorOutput

class AndroidVibratorAdapter(context: Context) : VibratorOutput {
    private val vibratorManager: VibratorManager? = resolveVibratorManager(context)
    private val vibrator: Vibrator = resolveVibrator(context, vibratorManager)

    fun detectCapability(): AmplitudeCapability {
        return if (vibrator.hasAmplitudeControl()) {
            AmplitudeCapability.SUPPORTED
        } else {
            AmplitudeCapability.UNSUPPORTED
        }
    }

    override fun play(chunk: VibeChunk) {
        if (!vibrator.hasVibrator()) return
        val effect = VibrationEffect.createWaveform(
            chunk.timingsMs,
            chunk.amplitudes,
            chunk.repeatIndex
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // WHY: Parallel CombinedVibration + USAGE_ALARM drives all available motors at full alarm gain without attenuation.
            val attributes = VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_ALARM)
                .build()
            val manager = vibratorManager
            if (manager != null) {
                manager.vibrate(CombinedVibration.createParallel(effect), attributes)
            } else {
                vibrator.vibrate(effect, attributes)
            }
        } else {
            vibrateWithAlarmAudioAttributes(effect)
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrateWithAlarmAudioAttributes(effect: VibrationEffect) {
        // WHY: AudioAttributes.USAGE_ALARM + SONIFICATION avoids media/touch haptic attenuation on API 26-32.
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        vibrator.vibrate(effect, audioAttributes)
    }

    override fun cancel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            vibratorManager?.cancel()
        }
        vibrator.cancel()
    }

    companion object {
        private fun resolveVibratorManager(context: Context): VibratorManager? {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            } else {
                null
            }
        }

        @Suppress("DEPRECATION")
        private fun resolveVibrator(context: Context, manager: VibratorManager?): Vibrator {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && manager != null) {
                manager.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
        }
    }
}
