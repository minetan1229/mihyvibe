package com.minetan1229.mihyvibe.domain

enum class VibeMode {
    CONTINUOUS,
    PULSE,
    WAVE,
    RANDOM,
    ACCENT
}

enum class VibeTempo(val durationScale: Double) {
    SLOW(1.4),
    NORMAL(1.0),
    FAST(0.65)
}

enum class AutoStopOption(val durationSeconds: Long?) {
    UNLIMITED(null),
    MINUTES_15(15L * 60L),
    MINUTES_30(30L * 60L),
    MINUTES_60(60L * 60L)
}

enum class AmplitudeCapability {
    SUPPORTED,
    UNSUPPORTED
}

data class VibeState(
    val isRunning: Boolean = false,
    val intensityPercent: Int = 70,
    val mode: VibeMode = VibeMode.CONTINUOUS,
    val tempo: VibeTempo = VibeTempo.NORMAL,
    val autoStop: AutoStopOption = AutoStopOption.UNLIMITED,
    val remainingSeconds: Long? = null,
    val capability: AmplitudeCapability = AmplitudeCapability.SUPPORTED
) {
    init {
        require(intensityPercent in 0..100) {
            "intensityPercent must be within 0..100, got $intensityPercent"
        }
        require(remainingSeconds == null || remainingSeconds >= 0L) {
            "remainingSeconds must be null or non-negative, got $remainingSeconds"
        }
    }
}

data class VibeChunk(
    val timingsMs: LongArray,
    val amplitudes: IntArray,
    val repeatIndex: Int = -1
) {
    val totalDurationMs: Long
        get() = timingsMs.sum()

    val isHardwareLooping: Boolean
        get() = repeatIndex >= 0

    init {
        require(timingsMs.isNotEmpty()) { "timingsMs must not be empty" }
        require(timingsMs.size == amplitudes.size) {
            "timingsMs (${timingsMs.size}) and amplitudes (${amplitudes.size}) must have equal size"
        }
        require(timingsMs.all { it > 0L }) { "all chunk timings must be positive" }
        require(amplitudes.all { it == AmplitudeMapper.DEFAULT_AMPLITUDE || it in 0..255 }) {
            "amplitudes must be DEFAULT_AMPLITUDE (-1) or within 0..255"
        }
        require(repeatIndex == -1 || repeatIndex in timingsMs.indices) {
            "repeatIndex must be -1 or a valid index into timingsMs"
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VibeChunk) return false
        return repeatIndex == other.repeatIndex &&
            timingsMs.contentEquals(other.timingsMs) &&
            amplitudes.contentEquals(other.amplitudes)
    }

    override fun hashCode(): Int {
        var result = timingsMs.contentHashCode()
        result = 31 * result + amplitudes.contentHashCode()
        result = 31 * result + repeatIndex
        return result
    }
}
