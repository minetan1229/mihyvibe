package com.minetan1229.mihyvibe.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

class AmplitudeMapperTest {
    @Test
    fun mapsBoundaryPercentagesForSupportedHardware() {
        assertEquals(0, AmplitudeMapper.toAndroidAmplitude(0, AmplitudeCapability.SUPPORTED))
        assertEquals(40, AmplitudeMapper.toAndroidAmplitude(1, AmplitudeCapability.SUPPORTED))
        assertEquals(193, AmplitudeMapper.toAndroidAmplitude(50, AmplitudeCapability.SUPPORTED))
        assertEquals(255, AmplitudeMapper.toAndroidAmplitude(100, AmplitudeCapability.SUPPORTED))
    }

    @Test
    fun appliesPerceptualGammaCurveMonotonicallyAcrossActiveRange() {
        var previous = 0
        for (percent in 1..99) {
            val mapped = AmplitudeMapper.toAndroidAmplitude(percent, AmplitudeCapability.SUPPORTED)
            val expected = ((percent / 100.0).pow(AmplitudeMapper.PERCEPTUAL_GAMMA) * 255)
                .roundToInt()
                .coerceIn(1, 255)
            assertEquals(expected, mapped)
            assertTrue(mapped in 1..255)
            assertTrue(mapped >= previous)
            previous = mapped
        }
        assertTrue(AmplitudeMapper.toAndroidAmplitude(50, AmplitudeCapability.SUPPORTED) > 128)
    }

    @Test
    fun scaleAmplitudeRoundsToNearestInt() {
        assertEquals(0, AmplitudeMapper.scaleAmplitude(0, 0.5, AmplitudeCapability.SUPPORTED))
        assertEquals(0, AmplitudeMapper.scaleAmplitude(200, 0.0, AmplitudeCapability.SUPPORTED))
        assertEquals(128, AmplitudeMapper.scaleAmplitude(255, 0.5, AmplitudeCapability.SUPPORTED))
        assertEquals(
            AmplitudeMapper.DEFAULT_AMPLITUDE,
            AmplitudeMapper.scaleAmplitude(AmplitudeMapper.DEFAULT_AMPLITUDE, 0.5, AmplitudeCapability.UNSUPPORTED)
        )
    }

    @Test
    fun clampsOutOfRangePercentages() {
        assertEquals(0, AmplitudeMapper.toAndroidAmplitude(-10, AmplitudeCapability.SUPPORTED))
        assertEquals(255, AmplitudeMapper.toAndroidAmplitude(150, AmplitudeCapability.SUPPORTED))
    }

    @Test
    fun fallsBackToDefaultAmplitudeWhenUnsupported() {
        assertEquals(0, AmplitudeMapper.toAndroidAmplitude(0, AmplitudeCapability.UNSUPPORTED))
        assertEquals(
            AmplitudeMapper.DEFAULT_AMPLITUDE,
            AmplitudeMapper.toAndroidAmplitude(60, AmplitudeCapability.UNSUPPORTED)
        )
    }
}

class TimerFormatterTest {
    @Test
    fun formatsMinutesAndZeroPaddedSeconds() {
        assertEquals("0:00", TimerFormatter.formatMinutesSeconds(0L))
        assertEquals("0:05", TimerFormatter.formatMinutesSeconds(5L))
        assertEquals("15:00", TimerFormatter.formatMinutesSeconds(900L))
        assertEquals("0:00", TimerFormatter.formatMinutesSeconds(-3L))
    }
}

class PatternGeneratorTest {
    @Test
    fun generatesAllFourModesWithValidChunks() {
        for (mode in VibeMode.entries) {
            val chunk = PatternGenerator.generate(
                mode = mode,
                intensityPercent = 80,
                capability = AmplitudeCapability.SUPPORTED,
                random = Random(42)
            )
            assertTrue(chunk.totalDurationMs > 0L)
            assertEquals(chunk.timingsMs.size, chunk.amplitudes.size)
            assertTrue(chunk.amplitudes.any { it > 0 })
            if (mode == VibeMode.RANDOM) {
                assertEquals(-1, chunk.repeatIndex)
            } else {
                assertEquals(0, chunk.repeatIndex)
            }
        }
    }

    @Test
    fun waveGeneratesSinSquaredBreathingCurveWithRest() {
        val chunk = PatternGenerator.generate(
            mode = VibeMode.WAVE,
            intensityPercent = 100,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.NORMAL
        )
        assertEquals(41, chunk.timingsMs.size)
        assertEquals(0, chunk.repeatIndex)
        for (i in 0 until 40) {
            assertEquals(50L, chunk.timingsMs[i])
        }
        assertEquals(120L, chunk.timingsMs[40])
        assertEquals(0, chunk.amplitudes[40])
        assertEquals(0, chunk.amplitudes[0])
        assertEquals(0, chunk.amplitudes[39])
        assertEquals(255, chunk.amplitudes[19])
        assertEquals(255, chunk.amplitudes[20])
        for (i in 0 until 20) {
            assertEquals(chunk.amplitudes[i], chunk.amplitudes[39 - i])
            assertTrue(chunk.amplitudes[i] <= chunk.amplitudes[i + 1])
        }
    }

    @Test
    fun waveUnsupportedCapabilityUsesThresholdedDefaultAmplitude() {
        val chunk = PatternGenerator.generate(
            mode = VibeMode.WAVE,
            intensityPercent = 100,
            capability = AmplitudeCapability.UNSUPPORTED,
            tempo = VibeTempo.NORMAL
        )
        assertEquals(41, chunk.amplitudes.size)
        assertEquals(0, chunk.amplitudes[40])
        for (i in 0 until 40) {
            val progress = (i + 0.5) / 40.0
            val s = sin(PI * progress)
            val factor = s * s
            val expected = if (factor >= 0.35) AmplitudeMapper.DEFAULT_AMPLITUDE else 0
            assertEquals(expected, chunk.amplitudes[i])
        }
    }

    @Test
    fun waveFastTempoRespectsMinSegmentMs() {
        val chunk = PatternGenerator.generate(
            mode = VibeMode.WAVE,
            intensityPercent = 100,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.FAST
        )
        assertEquals(33L, chunk.timingsMs[0])
        assertEquals(78L, chunk.timingsMs[40])
    }

    @Test
    fun pulseAndRandomUseBoostedDurationsAndFloor() {
        val pulse = PatternGenerator.generate(
            mode = VibeMode.PULSE,
            intensityPercent = 100,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.NORMAL
        )
        assertEquals(8, pulse.timingsMs.size)
        assertEquals(460L, pulse.timingsMs[0])
        assertEquals(120L, pulse.timingsMs[1])

        val randomChunk = PatternGenerator.generate(
            mode = VibeMode.RANDOM,
            intensityPercent = 100,
            capability = AmplitudeCapability.SUPPORTED,
            random = Random(99),
            tempo = VibeTempo.NORMAL
        )
        assertTrue(randomChunk.timingsMs.all { it in 200L..480L })
        val minExpectedAmplitude = (255 * 0.65).roundToInt()
        for (i in randomChunk.amplitudes.indices step 2) {
            assertTrue(randomChunk.amplitudes[i] >= minExpectedAmplitude)
        }
    }

    @Test
    fun randomPatternIsDeterministicWithSeed() {
        val first = PatternGenerator.generate(
            mode = VibeMode.RANDOM,
            intensityPercent = 90,
            capability = AmplitudeCapability.SUPPORTED,
            random = Random(1234)
        )
        val second = PatternGenerator.generate(
            mode = VibeMode.RANDOM,
            intensityPercent = 90,
            capability = AmplitudeCapability.SUPPORTED,
            random = Random(1234)
        )
        assertEquals(first, second)
    }

    @Test
    fun tempoScalesPulseDurationPredictably() {
        val slow = PatternGenerator.generate(
            mode = VibeMode.PULSE,
            intensityPercent = 70,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.SLOW
        )
        val normal = PatternGenerator.generate(
            mode = VibeMode.PULSE,
            intensityPercent = 70,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.NORMAL
        )
        val fast = PatternGenerator.generate(
            mode = VibeMode.PULSE,
            intensityPercent = 70,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.FAST
        )
        assertTrue(slow.totalDurationMs > normal.totalDurationMs)
        assertTrue(normal.totalDurationMs > fast.totalDurationMs)
    }

    @Test
    fun accentGeneratesMultiPeakOverdriveWithContrastValleysAndZeroDrops() {
        val chunk = PatternGenerator.generate(
            mode = VibeMode.ACCENT,
            intensityPercent = 60,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.NORMAL
        )
        assertEquals(15, chunk.timingsMs.size)
        assertEquals(0, chunk.repeatIndex)
        val maxPeaks = chunk.amplitudes.count { it == AmplitudeMapper.MAX_AMPLITUDE }
        val zeroDrops = chunk.amplitudes.count { it == 0 }
        val valleys = chunk.amplitudes.count { it in 1 until AmplitudeMapper.MAX_AMPLITUDE }
        assertEquals(7, maxPeaks)
        assertEquals(5, zeroDrops)
        assertEquals(3, valleys)

        val unsupported = PatternGenerator.generate(
            mode = VibeMode.ACCENT,
            intensityPercent = 80,
            capability = AmplitudeCapability.UNSUPPORTED,
            tempo = VibeTempo.NORMAL
        )
        assertEquals(7, unsupported.amplitudes.count { it == AmplitudeMapper.DEFAULT_AMPLITUDE })
        assertEquals(8, unsupported.amplitudes.count { it == 0 })

        val zeroed = PatternGenerator.generate(
            mode = VibeMode.ACCENT,
            intensityPercent = 0,
            capability = AmplitudeCapability.SUPPORTED,
            tempo = VibeTempo.NORMAL
        )
        assertTrue(zeroed.amplitudes.all { it == 0 })

        val slow = PatternGenerator.generate(VibeMode.ACCENT, 80, AmplitudeCapability.SUPPORTED, tempo = VibeTempo.SLOW)
        val fast = PatternGenerator.generate(VibeMode.ACCENT, 80, AmplitudeCapability.SUPPORTED, tempo = VibeTempo.FAST)
        assertTrue(slow.totalDurationMs > chunk.totalDurationMs)
        assertTrue(chunk.totalDurationMs > fast.totalDurationMs)
        assertTrue(fast.timingsMs.all { it >= 30L })
    }
}

class VibeEngineTest {
    private class FakeVibratorOutput : VibratorOutput {
        val played = mutableListOf<VibeChunk>()
        var cancelCount = 0

        override fun play(chunk: VibeChunk) {
            played.add(chunk)
        }

        override fun cancel() {
            cancelCount++
        }
    }

    private class FakeChunkScheduler : ChunkScheduler {
        var pendingDelayMs: Long? = null
        var pendingAction: (() -> Unit)? = null
        var cancelCount = 0

        override fun scheduleNext(delayMs: Long, action: () -> Unit) {
            pendingDelayMs = delayMs
            pendingAction = action
        }

        override fun cancel() {
            cancelCount++
            pendingDelayMs = null
            pendingAction = null
        }

        fun fireNext() {
            val action = pendingAction
            pendingAction = null
            pendingDelayMs = null
            action?.invoke()
        }
    }

    private class FakeClock(var currentMs: Long = 10_000L) : MonotonicClock {
        override fun nowMs(): Long = currentMs
    }

    @Test
    fun nonDefaultInitialStateDoesNotTriggerPrematureStopCallback() {
        val output = FakeVibratorOutput()
        val scheduler = FakeChunkScheduler()
        var callbackCount = 0
        val engine = VibeEngine(
            vibratorOutput = output,
            scheduler = scheduler,
            initialState = VibeState(
                isRunning = true,
                intensityPercent = 92,
                mode = VibeMode.WAVE,
                tempo = VibeTempo.FAST,
                autoStop = AutoStopOption.MINUTES_30
            ),
            onStateChanged = { callbackCount++ }
        )

        assertFalse(engine.state.isRunning)
        assertEquals(92, engine.state.intensityPercent)
        assertEquals(VibeMode.WAVE, engine.state.mode)
        assertEquals(0, callbackCount)
    }

    @Test
    fun continuousModeRefreshesHardwareViaWatchdogInterval() {
        val output = FakeVibratorOutput()
        val scheduler = FakeChunkScheduler()
        val clock = FakeClock(1_000L)
        val engine = VibeEngine(output, scheduler, clock = clock)

        engine.start()
        assertTrue(engine.state.isRunning)
        assertEquals(1, output.played.size)
        assertEquals(0, output.played.first().repeatIndex)
        assertEquals(VibeEngine.WATCHDOG_REFRESH_MS, scheduler.pendingDelayMs)

        clock.currentMs += VibeEngine.WATCHDOG_REFRESH_MS
        scheduler.fireNext()
        assertEquals(2, output.played.size)

        engine.stop()
        assertFalse(engine.state.isRunning)
        assertTrue(output.cancelCount >= 1)
        assertNull(scheduler.pendingAction)
    }

    @Test
    fun liveIntensityModeAndTempoChangesApplyImmediatelyWhileRunning() {
        val output = FakeVibratorOutput()
        val scheduler = FakeChunkScheduler()
        val engine = VibeEngine(output, scheduler)

        engine.start()
        engine.setIntensity(100)
        assertEquals(255, output.played.last().amplitudes.first())

        engine.setMode(VibeMode.PULSE)
        val normalDuration = output.played.last().totalDurationMs
        engine.setTempo(VibeTempo.FAST)
        assertTrue(output.played.last().totalDurationMs < normalDuration)

        engine.setIntensity(0)
        assertTrue(engine.state.isRunning)
        assertTrue(output.cancelCount >= 1)
        assertNull(scheduler.pendingAction)

        engine.setIntensity(50)
        assertEquals(193, output.played.last().amplitudes.first())
    }

    @Test
    fun autoStopTimerStopsEngineAtDeadline() {
        val output = FakeVibratorOutput()
        val scheduler = FakeChunkScheduler()
        val clock = FakeClock(1_000L)
        val engine = VibeEngine(output, scheduler, clock = clock)

        engine.setAutoStop(AutoStopOption.MINUTES_15)
        engine.start()
        assertTrue(engine.state.isRunning)
        assertEquals(900L, engine.state.remainingSeconds)

        clock.currentMs += 899_500L
        scheduler.fireNext()
        assertTrue(engine.state.isRunning)
        assertEquals(1L, engine.state.remainingSeconds)
        assertEquals(500L, scheduler.pendingDelayMs)

        clock.currentMs += 500L
        scheduler.fireNext()
        assertFalse(engine.state.isRunning)
        assertNull(engine.state.remainingSeconds)
        assertTrue(output.cancelCount >= 1)
    }
}
