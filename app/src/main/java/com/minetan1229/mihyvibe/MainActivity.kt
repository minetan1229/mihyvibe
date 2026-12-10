package com.minetan1229.mihyvibe

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.minetan1229.mihyvibe.domain.VibeMode
import com.minetan1229.mihyvibe.platform.AndroidVibratorAdapter
import com.minetan1229.mihyvibe.platform.VibeForegroundService
import com.minetan1229.mihyvibe.platform.VibeStateHolder
import com.minetan1229.mihyvibe.ui.MainScreen

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ ->
            // WHY: Service remains operational even if user declines ongoing notification permission.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val capability = AndroidVibratorAdapter(this).detectCapability()
        VibeStateHolder.syncCapability(capability)
        requestNotificationPermissionIfNeeded()

        setContent {
            val state by VibeStateHolder.state.collectAsState()
            MainScreen(
                state = state,
                onToggle = {
                    if (state.isRunning) {
                        sendServiceAction(VibeForegroundService.ACTION_STOP)
                    } else {
                        startVibrationService(state.intensityPercent, state.mode)
                    }
                },
                onIntensityChange = { percent ->
                    VibeStateHolder.update(state.copy(intensityPercent = percent))
                    if (state.isRunning) {
                        val intent = Intent(this, VibeForegroundService::class.java).apply {
                            action = VibeForegroundService.ACTION_SET_INTENSITY
                            putExtra(VibeForegroundService.EXTRA_INTENSITY, percent)
                        }
                        startService(intent)
                    }
                },
                onModeSelect = { mode ->
                    VibeStateHolder.update(state.copy(mode = mode))
                    if (state.isRunning) {
                        val intent = Intent(this, VibeForegroundService::class.java).apply {
                            action = VibeForegroundService.ACTION_SET_MODE
                            putExtra(VibeForegroundService.EXTRA_MODE, mode.name)
                        }
                        startService(intent)
                    }
                }
            )
        }
    }

    private fun startVibrationService(intensityPercent: Int, mode: VibeMode) {
        val intent = Intent(this, VibeForegroundService::class.java).apply {
            action = VibeForegroundService.ACTION_START
            putExtra(VibeForegroundService.EXTRA_INTENSITY, intensityPercent)
            putExtra(VibeForegroundService.EXTRA_MODE, mode.name)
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
