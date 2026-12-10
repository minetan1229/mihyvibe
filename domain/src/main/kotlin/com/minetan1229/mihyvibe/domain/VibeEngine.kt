package com.minetan1229.mihyvibe.domain

import kotlin.math.ceil
import kotlin.random.Random

interface VibratorOutput {
    fun play(chunk: VibeChunk)
    fun cancel()
}

interface ChunkScheduler {
    fun scheduleNext(delayMs: Long, action: () -> Unit)
    fun cancel()
}

interface MonotonicClock {
    fun nowMs(): Long
}

object SystemMonotonicClock : MonotonicClock {
    override fun nowMs(): Long = System.nanoTime() / 1_000_000L
}

class VibeEngine(
    private val vibratorOutput: VibratorOutput,
    private val scheduler: ChunkScheduler,
    initialCapability: AmplitudeCapability = AmplitudeCapability.SUPPORTED,
    private val random: Random = Random.Default,
    private val clock: MonotonicClock = SystemMonotonicClock,
    private val onStateChanged: (VibeState) -> Unit = {}
) {
    var state: VibeState = VibeState(capability = initialCapability)
        private set

    private var deadlineMs: Long? = null

    fun start() {
        if (state.isRunning) return
        val durationSec = state.autoStop.durationSeconds
        deadlineMs = durationSec?.let { clock.nowMs() + it * 1000L }
        updateState(state.copy(isRunning = true, remainingSeconds = durationSec))
        dispatchCurrentChunk()
    }

    fun stop() {
        scheduler.cancel()
        vibratorOutput.cancel()
        deadlineMs = null
        if (!state.isRunning && state.remainingSeconds == null) return
        updateState(state.copy(isRunning = false, remainingSeconds = null))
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

    fun setTempo(tempo: VibeTempo) {
        if (tempo == state.tempo) return
        updateState(state.copy(tempo = tempo))
        if (state.isRunning) {
            dispatchCurrentChunk()
        }
    }

    fun setAutoStop(option: AutoStopOption) {
        if (option == state.autoStop) return
        val nextRemaining = if (state.isRunning) {
            val sec = option.durationSeconds
            deadlineMs = sec?.let { clock.nowMs() + it * 1000L }
            sec
        } else {
            deadlineMs = null
            null
        }
        updateState(state.copy(autoStop = option, remainingSeconds = nextRemaining))
        if (state.isRunning) {
            dispatchCurrentChunk()
        }
    }

    private fun dispatchCurrentChunk() {
        scheduler.cancel()
        if (!state.isRunning) return

        val remainingMs = computeRemainingMs()
        if (remainingMs != null) {
            if (remainingMs <= 0L) {
                stop()
                return
            }
            val remainingSec = ceil(remainingMs / 1000.0).toLong()
            if (remainingSec != state.remainingSeconds) {
                updateState(state.copy(remainingSeconds = remainingSec))
            }
        }

        if (state.intensityPercent == 0) {
            vibratorOutput.cancel()
            if (remainingMs != null) {
                scheduler.scheduleNext(remainingMs.coerceAtMost(1000L)) {
                    dispatchCurrentChunk()
                }
            }
            return
        }

        val chunk = PatternGenerator.generate(
            mode = state.mode,
            intensityPercent = state.intensityPercent,
            capability = state.capability,
            random = random,
            tempo = state.tempo
        )
        vibratorOutput.play(chunk)
        val nextDelayMs = remainingMs?.let { minOf(chunk.totalDurationMs, it) } ?: chunk.totalDurationMs
        scheduler.scheduleNext(nextDelayMs) {
            dispatchCurrentChunk()
        }
    }

    private fun computeRemainingMs(): Long? {
        val target = deadlineMs ?: return null
        return target - clock.nowMs()
    }

    private fun updateState(next: VibeState) {
        state = next
        onStateChanged(next)
    }
}
