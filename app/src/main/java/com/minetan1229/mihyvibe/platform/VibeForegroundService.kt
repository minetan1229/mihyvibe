package com.minetan1229.mihyvibe.platform

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import com.minetan1229.mihyvibe.MainActivity
import com.minetan1229.mihyvibe.R
import com.minetan1229.mihyvibe.domain.AmplitudeCapability
import com.minetan1229.mihyvibe.domain.AutoStopOption
import com.minetan1229.mihyvibe.domain.ChunkScheduler
import com.minetan1229.mihyvibe.domain.TimerFormatter
import com.minetan1229.mihyvibe.domain.VibeEngine
import com.minetan1229.mihyvibe.domain.VibeMode
import com.minetan1229.mihyvibe.domain.VibeState
import com.minetan1229.mihyvibe.domain.VibeTempo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object VibeStateHolder {
    private val mutableState = MutableStateFlow(VibeState())
    val state: StateFlow<VibeState> = mutableState.asStateFlow()

    fun update(next: VibeState) {
        mutableState.value = next
    }

    fun syncCapability(capability: AmplitudeCapability) {
        mutableState.value = mutableState.value.copy(capability = capability)
    }
}

private class MainLooperChunkScheduler(
    private val handler: Handler = Handler(Looper.getMainLooper()),
    private val onBeforeDispatch: () -> Unit = {}
) : ChunkScheduler {
    private var pendingRunnable: Runnable? = null

    override fun scheduleNext(delayMs: Long, action: () -> Unit) {
        cancel()
        val runnable = Runnable {
            onBeforeDispatch()
            action()
        }
        pendingRunnable = runnable
        handler.postDelayed(runnable, delayMs)
    }

    override fun cancel() {
        pendingRunnable?.let { handler.removeCallbacks(it) }
        pendingRunnable = null
    }
}

class VibeForegroundService : Service() {
    private lateinit var vibratorAdapter: AndroidVibratorAdapter
    private lateinit var engine: VibeEngine
    private var wakeLock: PowerManager.WakeLock? = null
    private var isStoppingSelf = false
    private var wasRunning = false

    override fun onCreate() {
        super.onCreate()
        vibratorAdapter = AndroidVibratorAdapter(this)
        val capability = vibratorAdapter.detectCapability()
        VibeStateHolder.syncCapability(capability)
        val initial = VibeStateHolder.state.value.copy(
            isRunning = false,
            remainingSeconds = null,
            capability = capability
        )
        // WHY: Inject initialState directly so onCreate never triggers premature stopSelf before startForeground.
        engine = VibeEngine(
            vibratorOutput = vibratorAdapter,
            scheduler = MainLooperChunkScheduler(onBeforeDispatch = { renewWakeLockLease() }),
            initialCapability = capability,
            initialState = initial,
            onStateChanged = { next ->
                val transitionedToStopped = wasRunning && !next.isRunning
                wasRunning = next.isRunning
                VibeStateHolder.update(next)
                if (next.isRunning) {
                    updateNotification(next)
                } else if (transitionedToStopped && !isStoppingSelf) {
                    // WHY: Release wake lock and foreground notification only when auto-stop ends an active session.
                    finishForegroundSession()
                }
            }
        )
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                isStoppingSelf = false
                val targetIntensity = intent.getIntExtra(EXTRA_INTENSITY, engine.state.intensityPercent)
                val targetMode = intent.getStringExtra(EXTRA_MODE)?.let { name ->
                    VibeMode.entries.firstOrNull { it.name == name }
                } ?: engine.state.mode
                val targetTempo = intent.getStringExtra(EXTRA_TEMPO)?.let { name ->
                    VibeTempo.entries.firstOrNull { it.name == name }
                } ?: engine.state.tempo
                val targetAutoStop = intent.getStringExtra(EXTRA_AUTO_STOP)?.let { name ->
                    AutoStopOption.entries.firstOrNull { it.name == name }
                } ?: engine.state.autoStop

                // WHY: Call startForeground immediately to satisfy Android 12+ foreground service start SLA.
                promoteToForeground(
                    engine.state.copy(
                        isRunning = true,
                        intensityPercent = targetIntensity.coerceIn(0, 100),
                        mode = targetMode,
                        tempo = targetTempo,
                        autoStop = targetAutoStop
                    )
                )
                renewWakeLockLease()
                engine.setIntensity(targetIntensity)
                engine.setMode(targetMode)
                engine.setTempo(targetTempo)
                engine.setAutoStop(targetAutoStop)
                engine.start()
            }
            ACTION_SET_INTENSITY -> {
                val intensity = intent.getIntExtra(EXTRA_INTENSITY, engine.state.intensityPercent)
                engine.setIntensity(intensity)
            }
            ACTION_SET_MODE -> {
                val modeName = intent.getStringExtra(EXTRA_MODE)
                VibeMode.entries.firstOrNull { it.name == modeName }?.let { engine.setMode(it) }
            }
            ACTION_SET_TEMPO -> {
                val tempoName = intent.getStringExtra(EXTRA_TEMPO)
                VibeTempo.entries.firstOrNull { it.name == tempoName }?.let { engine.setTempo(it) }
            }
            ACTION_SET_AUTO_STOP -> {
                val autoStopName = intent.getStringExtra(EXTRA_AUTO_STOP)
                AutoStopOption.entries.firstOrNull { it.name == autoStopName }?.let { engine.setAutoStop(it) }
            }
            ACTION_STOP -> {
                stopVibrationAndSelf()
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        isStoppingSelf = true
        wasRunning = false
        engine.stop()
        releaseWakeLock()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun stopVibrationAndSelf() {
        isStoppingSelf = true
        wasRunning = false
        engine.stop()
        finishForegroundSession()
    }

    private fun finishForegroundSession() {
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun promoteToForeground(state: VibeState) {
        val notification = buildNotification(state)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(state: VibeState) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(state))
    }

    private fun buildNotification(state: VibeState): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, VibeForegroundService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val modeText = modeLabel(state.mode)
        val contentText = state.remainingSeconds?.let { remaining ->
            getString(
                R.string.notification_content_with_timer,
                modeText,
                state.intensityPercent,
                TimerFormatter.formatMinutesSeconds(remaining)
            )
        } ?: getString(R.string.notification_content, modeText, state.intensityPercent)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_vibe_notification)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(contentText)
            .setSubText(getString(R.string.author_credit))
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(openAppIntent)
            .addAction(0, getString(R.string.notification_stop_action), stopIntent)
            .build()
    }

    private fun ensureNotificationChannel() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
    }

    private fun renewWakeLockLease() {
        val lock = wakeLock ?: run {
            val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
            powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "mihyvibe:ContinuousVibrationWakeLock"
            ).apply {
                setReferenceCounted(false)
                wakeLock = this
            }
        }
        // WHY: Bounded lease renewed on every watchdog tick avoids Lint WakelockTimeout and prevents drain on crash.
        lock.acquire(WAKE_LOCK_LEASE_MS)
    }

    private fun releaseWakeLock() {
        wakeLock?.let { lock ->
            if (lock.isHeld) {
                lock.release()
            }
        }
        wakeLock = null
    }

    private fun modeLabel(mode: VibeMode): String = when (mode) {
        VibeMode.CONTINUOUS -> getString(R.string.mode_continuous)
        VibeMode.PULSE -> getString(R.string.mode_pulse)
        VibeMode.WAVE -> getString(R.string.mode_wave)
        VibeMode.RANDOM -> getString(R.string.mode_random)
        VibeMode.ACCENT -> getString(R.string.mode_accent)
    }

    companion object {
        const val ACTION_START = "com.minetan1229.mihyvibe.action.START"
        const val ACTION_STOP = "com.minetan1229.mihyvibe.action.STOP"
        const val ACTION_SET_INTENSITY = "com.minetan1229.mihyvibe.action.SET_INTENSITY"
        const val ACTION_SET_MODE = "com.minetan1229.mihyvibe.action.SET_MODE"
        const val ACTION_SET_TEMPO = "com.minetan1229.mihyvibe.action.SET_TEMPO"
        const val ACTION_SET_AUTO_STOP = "com.minetan1229.mihyvibe.action.SET_AUTO_STOP"
        const val EXTRA_INTENSITY = "extra_intensity"
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_TEMPO = "extra_tempo"
        const val EXTRA_AUTO_STOP = "extra_auto_stop"

        private const val CHANNEL_ID = "mihyvibe_active"
        private const val NOTIFICATION_ID = 1001
        private const val WAKE_LOCK_LEASE_MS = 10L * 60L * 1000L
    }
}
