package com.minetan1229.mihyvibe.domain

enum class VibeMode {
    CONTINUOUS,
    PULSE,
    WAVE,
    RANDOM
}

enum class AmplitudeCapability {
    SUPPORTED,
    UNSUPPORTED
}

data class VibeState(
    val isRunning: Boolean = false,
    val intensityPercent: Int = 70,
    val mode: VibeMode = VibeMode.CONTINUOUS,
    val capability: AmplitudeCapability = AmplitudeCapability.SUPPORTED
) {
    init {
        require(intensityPercent in 0..100) {
            "intensityPercent must be within 0..100, got $intensityPercent"
        }
    }
}

data class VibeChunk(
    val timingsMs: LongArray,
    val amplitudes: IntArray
) {
    val totalDurationMs: Long
        get() = timingsMs.sum()

    init {
        require(timingsMs.isNotEmpty()) { "timingsMs must not be empty" }
        require(timingsMs.size == amplitudes.size) {
            "timingsMs (${timingsMs.size}) and amplitudes (${amplitudes.size}) must have equal size"
        }
        require(timingsMs.all { it > 0L }) { "all chunk timings must be positive" }
        require(amplitudes.all { it == AmplitudeMapper.DEFAULT_AMPLITUDE || it in 0..255 }) {
            "amplitudes must be DEFAULT_AMPLITUDE (-1) or within 0..255"
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VibeChunk) return false
        return timingsMs.contentEquals(other.timingsMs) && amplitudes.contentEquals(other.amplitudes)
    }

    override fun hashCode(): Int {
        return 31 * timingsMs.contentHashCode() + amplitudes.contentHashCode()
    }
}
