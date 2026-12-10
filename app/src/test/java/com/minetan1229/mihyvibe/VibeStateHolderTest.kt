package com.minetan1229.mihyvibe

import com.minetan1229.mihyvibe.domain.AmplitudeCapability
import com.minetan1229.mihyvibe.domain.VibeMode
import com.minetan1229.mihyvibe.domain.VibeState
import com.minetan1229.mihyvibe.platform.VibeStateHolder
import org.junit.Assert.assertEquals
import org.junit.Test

class VibeStateHolderTest {
    @Test
    fun updatesStateAndSyncsCapability() {
        VibeStateHolder.update(VibeState(isRunning = true, intensityPercent = 85, mode = VibeMode.WAVE))
        VibeStateHolder.syncCapability(AmplitudeCapability.UNSUPPORTED)

        val current = VibeStateHolder.state.value
        assertEquals(true, current.isRunning)
        assertEquals(85, current.intensityPercent)
        assertEquals(VibeMode.WAVE, current.mode)
        assertEquals(AmplitudeCapability.UNSUPPORTED, current.capability)

        VibeStateHolder.update(VibeState())
    }
}
