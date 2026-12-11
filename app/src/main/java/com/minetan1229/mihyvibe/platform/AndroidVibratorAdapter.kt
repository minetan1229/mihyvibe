package com.minetan1229.mihyvibe.platform

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.minetan1229.mihyvibe.domain.AmplitudeCapability
import com.minetan1229.mihyvibe.domain.VibeChunk
import com.minetan1229.mihyvibe.domain.VibratorOutput

class AndroidVibratorAdapter(context: Context) : VibratorOutput {
    private val vibrator: Vibrator = resolveVibrator(context)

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
            // WHY: USAGE_MEDIA preserves intentional continuous haptics across standard notification rules.
            val attributes = VibrationAttributes.Builder()
                .setUsage(VibrationAttributes.USAGE_MEDIA)
                .build()
            vibrator.vibrate(effect, attributes)
        } else {
            vibrator.vibrate(effect)
        }
    }

    override fun cancel() {
        vibrator.cancel()
    }

    companion object {
        @Suppress("DEPRECATION")
        private fun resolveVibrator(context: Context): Vibrator {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                manager.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
        }
    }
}
