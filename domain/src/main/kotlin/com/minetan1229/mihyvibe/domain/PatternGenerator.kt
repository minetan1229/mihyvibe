package com.minetan1229.mihyvibe.domain

import kotlin.random.Random

object PatternGenerator {
    private const val CONTINUOUS_CHUNK_MS = 2000L
    private const val PULSE_ON_MS = 350L
    private const val PULSE_OFF_MS = 200L
    private const val PULSE_CYCLES = 4
    private const val WAVE_STEP_MS = 250L
    private val WAVE_FACTORS = doubleArrayOf(0.25, 0.50, 0.75, 1.00, 0.85, 0.60, 0.35, 0.15)
    private const val RANDOM_SEGMENTS = 6
    private const val RANDOM_MIN_MS = 180L
    private const val RANDOM_MAX_MS = 450L

    fun generate(
        mode: VibeMode,
        intensityPercent: Int,
        capability: AmplitudeCapability,
        random: Random = Random.Default
    ): VibeChunk {
        val baseAmplitude = AmplitudeMapper.toAndroidAmplitude(intensityPercent, capability)
        return when (mode) {
            VibeMode.CONTINUOUS -> generateContinuous(baseAmplitude)
            VibeMode.PULSE -> generatePulse(baseAmplitude)
            VibeMode.WAVE -> generateWave(baseAmplitude, capability)
            VibeMode.RANDOM -> generateRandom(baseAmplitude, capability, random)
        }
    }

    private fun generateContinuous(baseAmplitude: Int): VibeChunk {
        return VibeChunk(
            timingsMs = longArrayOf(CONTINUOUS_CHUNK_MS),
            amplitudes = intArrayOf(baseAmplitude)
        )
    }

    private fun generatePulse(baseAmplitude: Int): VibeChunk {
        val timings = LongArray(PULSE_CYCLES * 2)
        val amplitudes = IntArray(PULSE_CYCLES * 2)
        for (i in 0 until PULSE_CYCLES) {
            timings[i * 2] = PULSE_ON_MS
            amplitudes[i * 2] = baseAmplitude
            timings[i * 2 + 1] = PULSE_OFF_MS
            amplitudes[i * 2 + 1] = 0
        }
        return VibeChunk(timings, amplitudes)
    }

    private fun generateWave(baseAmplitude: Int, capability: AmplitudeCapability): VibeChunk {
        val timings = LongArray(WAVE_FACTORS.size) { WAVE_STEP_MS }
        val amplitudes = IntArray(WAVE_FACTORS.size) { index ->
            if (capability == AmplitudeCapability.UNSUPPORTED) {
                if (baseAmplitude == 0 || index == WAVE_FACTORS.lastIndex) 0 else AmplitudeMapper.DEFAULT_AMPLITUDE
            } else {
                AmplitudeMapper.scaleAmplitude(baseAmplitude, WAVE_FACTORS[index], capability)
            }
        }
        return VibeChunk(timings, amplitudes)
    }

    private fun generateRandom(
        baseAmplitude: Int,
        capability: AmplitudeCapability,
        random: Random
    ): VibeChunk {
        val timings = LongArray(RANDOM_SEGMENTS) {
            random.nextLong(RANDOM_MIN_MS, RANDOM_MAX_MS + 1L)
        }
        val amplitudes = IntArray(RANDOM_SEGMENTS) { index ->
            if (baseAmplitude == 0 || index % 2 == 1) {
                0
            } else {
                val factor = 0.35 + random.nextDouble() * 0.65
                AmplitudeMapper.scaleAmplitude(baseAmplitude, factor, capability)
            }
        }
        return VibeChunk(timings, amplitudes)
    }
}
