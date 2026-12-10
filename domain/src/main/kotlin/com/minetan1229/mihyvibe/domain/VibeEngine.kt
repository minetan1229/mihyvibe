package com.minetan1229.mihyvibe.domain

import kotlin.random.Random

interface VibratorOutput {
    fun play(chunk: VibeChunk)
    fun cancel()
}

interface ChunkScheduler {
    fun scheduleNext(delayMs: Long, action: () -> Unit)
    fun cancel()
}

class VibeEngine(
    private val vibratorOutput: VibratorOutput,
    private val scheduler: ChunkScheduler,
    initialCapability: AmplitudeCapability = AmplitudeCapability.SUPPORTED,
    private val random: Random = Random.Default,
    private val onStateChanged: (VibeState) -> Unit = {}
) {
    var state: VibeState = VibeState(capability = initialCapability)
        private set

    fun start() {
        if (state.isRunning) return
        updateState(state.copy(isRunning = true))
        dispatchCurrentChunk()
    }

    fun stop() {
        scheduler.cancel()
        vibratorOutput.cancel()
        if (!state.isRunning) return
        updateState(state.copy(isRunning = false))
    }

    fun toggle() {
        if (state.isRunning) stop() else start()
    }

    fun setIntensity(percent: Int) {
        val clamped = AmplitudeMapper.clampPercent(percent)
        if (clamped == state.intensityPercent) return
        updateState(state.copy(intensityPercent = clamped))
        if (state.isRunning) {
            dispatchCurrentChunk()
        }
    }

    fun setMode(mode: VibeMode) {
        if (mode == state.mode) return
        updateState(state.copy(mode = mode))
        if (state.isRunning) {
            dispatchCurrentChunk()
        }
    }

    private fun dispatchCurrentChunk() {
        scheduler.cancel()
        if (!state.isRunning) return
        if (state.intensityPercent == 0) {
            vibratorOutput.cancel()
            return
        }
        val chunk = PatternGenerator.generate(
            mode = state.mode,
            intensityPercent = state.intensityPercent,
            capability = state.capability,
            random = random
        )
        vibratorOutput.play(chunk)
        scheduler.scheduleNext(chunk.totalDurationMs) {
            dispatchCurrentChunk()
        }
    }

    private fun updateState(next: VibeState) {
        state = next
        onStateChanged(next)
    }
}
