package com.minetan1229.mihyvibe.domain

object AmplitudeMapper {
    const val DEFAULT_AMPLITUDE: Int = -1
    const val MIN_ACTIVE_AMPLITUDE: Int = 1
    const val MAX_AMPLITUDE: Int = 255

    fun clampPercent(percent: Int): Int = percent.coerceIn(0, 100)

    fun toAndroidAmplitude(intensityPercent: Int, capability: AmplitudeCapability): Int {
        val clamped = clampPercent(intensityPercent)
        if (clamped == 0) return 0
        if (capability == AmplitudeCapability.UNSUPPORTED) return DEFAULT_AMPLITUDE
        // WHY: Ensure 1% maps to at least 1 so the motor never silently stops at non-zero intensity.
        return ((clamped * MAX_AMPLITUDE) / 100).coerceIn(MIN_ACTIVE_AMPLITUDE, MAX_AMPLITUDE)
    }

    fun scaleAmplitude(baseAmplitude: Int, factor: Double, capability: AmplitudeCapability): Int {
        if (baseAmplitude == 0 || factor <= 0.0) return 0
        if (capability == AmplitudeCapability.UNSUPPORTED || baseAmplitude == DEFAULT_AMPLITUDE) {
            return DEFAULT_AMPLITUDE
        }
        return (baseAmplitude * factor).toInt().coerceIn(MIN_ACTIVE_AMPLITUDE, MAX_AMPLITUDE)
    }
}
