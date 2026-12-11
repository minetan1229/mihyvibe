package com.minetan1229.mihyvibe.domain

import kotlin.math.roundToLong
import kotlin.random.Random

object PatternGenerator {
    private const val CONTINUOUS_CHUNK_MS = 5000L
    private const val PULSE_ON_MS = 350L
    private const val PULSE_OFF_MS = 200L
    private const val PULSE_CYCLES = 4
    private const val WAVE_STEP_MS = 250L
    private val WAVE_FACTORS = doubleArrayOf(0.25, 0.50, 0.75, 1.00, 0.85, 0.60, 0.35, 0.15)
    private const val RANDOM_SEGMENTS = 6
    private const val RANDOM_MIN_MS = 180L
    private const val RANDOM_MAX_MS = 450L
    private const val MIN_SEGMENT_MS = 40L

    fun generate(
        mode: VibeMode,
        intensityPercent: Int,
        capability: AmplitudeCapability,
        random: Random = Random.Default,
        tempo: VibeTempo = VibeTempo.NORMAL
    ): VibeChunk {
        val baseAmplitude = AmplitudeMapper.toAndroidAmplitude(intensityPercent, capability)
        return when (mode) {
            VibeMode.CONTINUOUS -> generateContinuous(baseAmplitude)
            VibeMode.PULSE -> generatePulse(baseAmplitude, tempo)
            VibeMode.WAVE -> generateWave(baseAmplitude, capability, tempo)
            VibeMode.RANDOM -> generateRandom(baseAmplitude, capability, random, tempo)
        }
    }

    private fun scaleDuration(baseMs: Long, tempo: VibeTempo): Long {
        return (baseMs * tempo.durationScale).roundToLong().coerceAtLeast(MIN_SEGMENT_MS)
    }

    private fun generateContinuous(baseAmplitude: Int): VibeChunk {
        // WHY: Hardware repeatIndex = 0 eliminates scheduler-induced gaps during continuous operation.
        return VibeChunk(
            timingsMs = longArrayOf(CONTINUOUS_CHUNK_MS),
            amplitudes = intArrayOf(baseAmplitude),
            repeatIndex = 0
        )
    }

    private fun generatePulse(baseAmplitude: Int, tempo: VibeTempo): VibeChunk {
        val onMs = scaleDuration(PULSE_ON_MS, tempo)
        val offMs = scaleDuration(PULSE_OFF_MS, tempo)
        val timings = LongArray(PULSE_CYCLES * 2)
        val amplitudes = IntArray(PULSE_CYCLES * 2)
        for (i in 0 until PULSE_CYCLES) {
            timings[i * 2] = onMs
            amplitudes[i * 2] = baseAmplitude
            timings[i * 2 + 1] = offMs
            amplitudes[i * 2 + 1] = 0
        }
        return VibeChunk(timings, amplitudes, repeatIndex = 0)
    }

    private fun generateWave(
        baseAmplitude: Int,
        capability: AmplitudeCapability,
        tempo: VibeTempo
    ): VibeChunk {
        val stepMs = scaleDuration(WAVE_STEP_MS, tempo)
        val timings = LongArray(WAVE_FACTORS.size) { stepMs }
        val amplitudes = IntArray(WAVE_FACTORS.size) { index ->
            if (capability == AmplitudeCapability.UNSUPPORTED) {
                if (baseAmplitude == 0 || index == WAVE_FACTORS.lastIndex) 0 else AmplitudeMapper.DEFAULT_AMPLITUDE
            } else {
                AmplitudeMapper.scaleAmplitude(baseAmplitude, WAVE_FACTORS[index], capability)
            }
        }
        return VibeChunk(timings, amplitudes, repeatIndex = 0)
    }

    private fun generateRandom(
        baseAmplitude: Int,
        capability: AmplitudeCapability,
        random: Random,
        tempo: VibeTempo
    ): VibeChunk {
        val timings = LongArray(RANDOM_SEGMENTS) {
            scaleDuration(random.nextLong(RANDOM_MIN_MS, RANDOM_MAX_MS + 1L), tempo)
        }
        val amplitudes = IntArray(RANDOM_SEGMENTS) { index ->
            if (baseAmplitude == 0 || index % 2 == 1) {
                0
            } else {
                val factor = 0.35 + random.nextDouble() * 0.65
                AmplitudeMapper.scaleAmplitude(baseAmplitude, factor, capability)
            }
        }
        return VibeChunk(timings, amplitudes, repeatIndex = -1)
    }
}
