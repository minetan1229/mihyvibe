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
    initialState: VibeState? = null,
    private val random: Random = Random.Default,
    private val clock: MonotonicClock = SystemMonotonicClock,
    private val onStateChanged: (VibeState) -> Unit = {}
) {
    var state: VibeState = (initialState ?: VibeState(capability = initialCapability))
        .copy(isRunning = false, remainingSeconds = null)
        private set

    private var deadlineMs: Long? = null
    private var nextWatchdogRefreshMs: Long = 0L

    fun start() {
        if (state.isRunning) return
        val now = clock.nowMs()
        val durationSec = state.autoStop.durationSeconds
        deadlineMs = durationSec?.let { now + it * 1000L }
        updateState(state.copy(isRunning = true, remainingSeconds = durationSec))
        dispatchCurrentChunk(forceHardwareWrite = true)
    }

    fun stop() {
        scheduler.cancel()
        vibratorOutput.cancel()
        deadlineMs = null
        nextWatchdogRefreshMs = 0L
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
            dispatchCurrentChunk(forceHardwareWrite = true)
        }
    }

    fun setMode(mode: VibeMode) {
        if (mode == state.mode) return
        updateState(state.copy(mode = mode))
        if (state.isRunning) {
            dispatchCurrentChunk(forceHardwareWrite = true)
        }
    }

    fun setTempo(tempo: VibeTempo) {
        if (tempo == state.tempo) return
        updateState(state.copy(tempo = tempo))
        if (state.isRunning) {
            dispatchCurrentChunk(forceHardwareWrite = true)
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
            dispatchCurrentChunk(forceHardwareWrite = false)
        }
    }

    private fun dispatchCurrentChunk(forceHardwareWrite: Boolean) {
        scheduler.cancel()
        if (!state.isRunning) return

        val now = clock.nowMs()
        val remainingMs = deadlineMs?.let { it - now }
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
                scheduler.scheduleNext(remainingMs.coerceAtMost(TIMER_TICK_MS)) {
                    dispatchCurrentChunk(forceHardwareWrite = false)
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

        val shouldWriteHardware = forceHardwareWrite || !chunk.isHardwareLooping || now >= nextWatchdogRefreshMs
        if (shouldWriteHardware) {
            vibratorOutput.play(chunk)
            // WHY: Periodically re-submit looping waveforms every 20s to reset OEM continuous-vibration cutoffs.
            nextWatchdogRefreshMs = now + WATCHDOG_REFRESH_MS
        }

        val hardwareDelayMs = if (chunk.isHardwareLooping) {
            (nextWatchdogRefreshMs - now).coerceAtLeast(100L)
        } else {
            chunk.totalDurationMs
        }
        val nextDelayMs = if (remainingMs != null) {
            minOf(hardwareDelayMs, remainingMs, TIMER_TICK_MS)
        } else {
            hardwareDelayMs
        }
        scheduler.scheduleNext(nextDelayMs) {
            dispatchCurrentChunk(forceHardwareWrite = false)
        }
    }

    private fun updateState(next: VibeState) {
        state = next
        onStateChanged(next)
    }

    companion object {
        const val WATCHDOG_REFRESH_MS: Long = 20_000L
        private const val TIMER_TICK_MS: Long = 1_000L
    }
}
