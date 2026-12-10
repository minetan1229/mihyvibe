package com.minetan1229.mihyvibe.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class AmplitudeMapperTest {
    @Test
    fun mapsBoundaryPercentagesForSupportedHardware() {
        assertEquals(0, AmplitudeMapper.toAndroidAmplitude(0, AmplitudeCapability.SUPPORTED))
        assertEquals(2, AmplitudeMapper.toAndroidAmplitude(1, AmplitudeCapability.SUPPORTED))
        assertEquals(127, AmplitudeMapper.toAndroidAmplitude(50, AmplitudeCapability.SUPPORTED))
        assertEquals(255, AmplitudeMapper.toAndroidAmplitude(100, AmplitudeCapability.SUPPORTED))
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
        }
    }

    @Test
    fun waveScalesMonotonicallyUpToPeak() {
        val chunk = PatternGenerator.generate(
            mode = VibeMode.WAVE,
            intensityPercent = 100,
            capability = AmplitudeCapability.SUPPORTED
        )
        assertEquals(255, chunk.amplitudes.max())
        assertTrue(chunk.amplitudes[0] < chunk.amplitudes[3])
        assertTrue(chunk.amplitudes[3] > chunk.amplitudes[7])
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

    @Test
    fun startsInIdleAndLoopsIndefinitelyUntilStopped() {
        val output = FakeVibratorOutput()
        val scheduler = FakeChunkScheduler()
        val engine = VibeEngine(output, scheduler)

        assertFalse(engine.state.isRunning)
        engine.start()
        assertTrue(engine.state.isRunning)
        assertEquals(1, output.played.size)
        assertEquals(output.played.first().totalDurationMs, scheduler.pendingDelayMs)

        scheduler.fireNext()
        assertEquals(2, output.played.size)

        engine.stop()
        assertFalse(engine.state.isRunning)
        assertTrue(output.cancelCount >= 1)
        assertEquals(null, scheduler.pendingAction)
    }

    @Test
    fun liveIntensityAndModeChangesApplyImmediatelyWhileRunning() {
        val output = FakeVibratorOutput()
        val scheduler = FakeChunkScheduler()
        val engine = VibeEngine(output, scheduler)

        engine.start()
        engine.setIntensity(100)
        assertEquals(255, output.played.last().amplitudes.first())

        engine.setMode(VibeMode.PULSE)
        assertEquals(8, output.played.last().timingsMs.size)

        engine.setIntensity(0)
        assertTrue(engine.state.isRunning)
        assertTrue(output.cancelCount >= 1)
        assertEquals(null, scheduler.pendingAction)

        engine.setIntensity(50)
        assertEquals(127, output.played.last().amplitudes.first())
    }
}
