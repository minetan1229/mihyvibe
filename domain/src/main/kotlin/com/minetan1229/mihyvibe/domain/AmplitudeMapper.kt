package com.minetan1229.mihyvibe.domain

import kotlin.math.pow
import kotlin.math.roundToInt

object AmplitudeMapper {
    const val DEFAULT_AMPLITUDE: Int = -1
    const val MIN_ACTIVE_AMPLITUDE: Int = 1
    const val MAX_AMPLITUDE: Int = 255
    const val PERCEPTUAL_GAMMA: Double = 0.40

    fun clampPercent(percent: Int): Int = percent.coerceIn(0, 100)

    fun toAndroidAmplitude(intensityPercent: Int, capability: AmplitudeCapability): Int {
        val clamped = clampPercent(intensityPercent)
        if (clamped == 0) return 0
        if (capability == AmplitudeCapability.UNSUPPORTED) return DEFAULT_AMPLITUDE
        // WHY: Gamma < 1 boosts mid-to-high perceived haptic strength while preserving 0..255 bounds.
        return ((clamped / 100.0).pow(PERCEPTUAL_GAMMA) * MAX_AMPLITUDE)
            .roundToInt()
            .coerceIn(MIN_ACTIVE_AMPLITUDE, MAX_AMPLITUDE)
    }

    fun scaleAmplitude(baseAmplitude: Int, factor: Double, capability: AmplitudeCapability): Int {
        if (baseAmplitude == 0 || factor <= 0.0) return 0
        if (capability == AmplitudeCapability.UNSUPPORTED || baseAmplitude == DEFAULT_AMPLITUDE) {
            return DEFAULT_AMPLITUDE
        }
        return (baseAmplitude * factor).roundToInt().coerceIn(MIN_ACTIVE_AMPLITUDE, MAX_AMPLITUDE)
    }
}
