package com.minetan1229.mihyvibe

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.minetan1229.mihyvibe.domain.VibeState
import com.minetan1229.mihyvibe.platform.AndroidVibratorAdapter
import com.minetan1229.mihyvibe.platform.VibeForegroundService
import com.minetan1229.mihyvibe.platform.VibePreferences
import com.minetan1229.mihyvibe.platform.VibeStateHolder
import com.minetan1229.mihyvibe.ui.MainScreen

class MainActivity : ComponentActivity() {
    private lateinit var preferences: VibePreferences

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            // WHY: Service remains operational even if user declines ongoing notification permission.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = VibePreferences(this)
        val capability = AndroidVibratorAdapter(this).detectCapability()
        val current = VibeStateHolder.state.value
        if (!current.isRunning) {
            val saved = preferences.load()
            VibeStateHolder.update(
                VibeState(
                    isRunning = false,
                    intensityPercent = saved.intensityPercent,
                    mode = saved.mode,
                    tempo = saved.tempo,
                    autoStop = saved.autoStop,
                    capability = capability
                )
            )
        } else {
            VibeStateHolder.syncCapability(capability)
        }
        requestNotificationPermissionIfNeeded()

        setContent {
            val state by VibeStateHolder.state.collectAsState()
            MainScreen(
                state = state,
                onToggle = {
                    if (state.isRunning) {
                        sendServiceAction(VibeForegroundService.ACTION_STOP)
                    } else {
                        startVibrationService(state)
                    }
                },
                onIntensityChange = { percent ->
                    if (percent == state.intensityPercent) return@MainScreen
                    VibeStateHolder.update(state.copy(intensityPercent = percent))
                    if (state.isRunning) {
                        val intent = Intent(this, VibeForegroundService::class.java).apply {
                            action = VibeForegroundService.ACTION_SET_INTENSITY
                            putExtra(VibeForegroundService.EXTRA_INTENSITY, percent)
                        }
                        startService(intent)
                    }
                },
                onIntensityCommit = { percent ->
                    preferences.saveIntensity(percent)
                },
                onModeSelect = { mode ->
                    if (mode == state.mode) return@MainScreen
                    preferences.saveMode(mode)
                    VibeStateHolder.update(state.copy(mode = mode))
                    if (state.isRunning) {
                        val intent = Intent(this, VibeForegroundService::class.java).apply {
                            action = VibeForegroundService.ACTION_SET_MODE
                            putExtra(VibeForegroundService.EXTRA_MODE, mode.name)
                        }
                        startService(intent)
                    }
                },
                onTempoSelect = { tempo ->
                    if (tempo == state.tempo) return@MainScreen
                    preferences.saveTempo(tempo)
                    VibeStateHolder.update(state.copy(tempo = tempo))
                    if (state.isRunning) {
                        val intent = Intent(this, VibeForegroundService::class.java).apply {
                            action = VibeForegroundService.ACTION_SET_TEMPO
                            putExtra(VibeForegroundService.EXTRA_TEMPO, tempo.name)
                        }
                        startService(intent)
                    }
                },
                onAutoStopSelect = { option ->
                    if (option == state.autoStop) return@MainScreen
                    preferences.saveAutoStop(option)
                    VibeStateHolder.update(state.copy(autoStop = option))
                    if (state.isRunning) {
                        val intent = Intent(this, VibeForegroundService::class.java).apply {
                            action = VibeForegroundService.ACTION_SET_AUTO_STOP
                            putExtra(VibeForegroundService.EXTRA_AUTO_STOP, option.name)
                        }
                        startService(intent)
                    }
                },
                onOpenBatterySettings = { openBatteryOptimizationSettings() }
            )
        }
    }

    private fun openBatteryOptimizationSettings() {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun startVibrationService(state: VibeState) {
        val intent = Intent(this, VibeForegroundService::class.java).apply {
            action = VibeForegroundService.ACTION_START
            putExtra(VibeForegroundService.EXTRA_INTENSITY, state.intensityPercent)
            putExtra(VibeForegroundService.EXTRA_MODE, state.mode.name)
            putExtra(VibeForegroundService.EXTRA_TEMPO, state.tempo.name)
            putExtra(VibeForegroundService.EXTRA_AUTO_STOP, state.autoStop.name)
        }
        ContextCompat.startForegroundService(this, intent)
    }

    private fun sendServiceAction(action: String) {
        val intent = Intent(this, VibeForegroundService::class.java).setAction(action)
        startService(intent)
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
