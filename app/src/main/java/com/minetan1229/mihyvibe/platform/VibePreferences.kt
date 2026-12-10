package com.minetan1229.mihyvibe.platform

import android.content.Context
import com.minetan1229.mihyvibe.domain.AmplitudeMapper
import com.minetan1229.mihyvibe.domain.AutoStopOption
import com.minetan1229.mihyvibe.domain.VibeMode
import com.minetan1229.mihyvibe.domain.VibeTempo

data class SavedVibeSettings(
    val intensityPercent: Int,
    val mode: VibeMode,
    val tempo: VibeTempo,
    val autoStop: AutoStopOption
)

class VibePreferences(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): SavedVibeSettings {
        val intensity = AmplitudeMapper.clampPercent(prefs.getInt(KEY_INTENSITY, DEFAULT_INTENSITY))
        val mode = VibeMode.entries.firstOrNull { it.name == prefs.getString(KEY_MODE, null) }
            ?: VibeMode.CONTINUOUS
        val tempo = VibeTempo.entries.firstOrNull { it.name == prefs.getString(KEY_TEMPO, null) }
            ?: VibeTempo.NORMAL
        val autoStop = AutoStopOption.entries.firstOrNull { it.name == prefs.getString(KEY_AUTO_STOP, null) }
            ?: AutoStopOption.UNLIMITED
        return SavedVibeSettings(intensity, mode, tempo, autoStop)
    }

    fun saveIntensity(percent: Int) {
        prefs.edit().putInt(KEY_INTENSITY, AmplitudeMapper.clampPercent(percent)).apply()
    }

    fun saveMode(mode: VibeMode) {
        prefs.edit().putString(KEY_MODE, mode.name).apply()
    }

    fun saveTempo(tempo: VibeTempo) {
        prefs.edit().putString(KEY_TEMPO, tempo.name).apply()
    }

    fun saveAutoStop(option: AutoStopOption) {
        prefs.edit().putString(KEY_AUTO_STOP, option.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "mihyvibe_settings"
        private const val KEY_INTENSITY = "intensity"
        private const val KEY_MODE = "mode"
        private const val KEY_TEMPO = "tempo"
        private const val KEY_AUTO_STOP = "auto_stop"
        private const val DEFAULT_INTENSITY = 70
    }
}
