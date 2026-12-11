package com.minetan1229.mihyvibe.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minetan1229.mihyvibe.R
import com.minetan1229.mihyvibe.domain.AmplitudeCapability
import com.minetan1229.mihyvibe.domain.AmplitudeMapper
import com.minetan1229.mihyvibe.domain.AutoStopOption
import com.minetan1229.mihyvibe.domain.TimerFormatter
import com.minetan1229.mihyvibe.domain.VibeMode
import com.minetan1229.mihyvibe.domain.VibeState
import com.minetan1229.mihyvibe.domain.VibeTempo
import com.minetan1229.mihyvibe.ui.theme.DesignTokens
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val INTENSITY_PRESETS = listOf(25, 50, 75, 100)

@Composable
fun MainScreen(
    state: VibeState,
    onToggle: () -> Unit,
    onIntensityChange: (Int) -> Unit,
    onIntensityCommit: (Int) -> Unit,
    onModeSelect: (VibeMode) -> Unit,
    onTempoSelect: (VibeTempo) -> Unit,
    onAutoStopSelect: (AutoStopOption) -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    var isLocked by rememberSaveable { mutableStateOf(false) }
    val mappedAmplitude = AmplitudeMapper.toAndroidAmplitude(state.intensityPercent, state.capability)
    val hardwareReadout = when (state.capability) {
        AmplitudeCapability.SUPPORTED -> "$mappedAmplitude / 255"
        AmplitudeCapability.UNSUPPORTED -> "ON / OFF"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_blush_silk),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DesignTokens.ScrimSoft)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(DesignTokens.ScreenPadding),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            HeaderRow(
                isRunning = state.isRunning,
                hardwareReadout = hardwareReadout,
                remainingSeconds = state.remainingSeconds,
                isLocked = isLocked,
                onToggleLock = { isLocked = !isLocked },
                onOpenBatterySettings = onOpenBatterySettings
            )

            if (state.capability == AmplitudeCapability.UNSUPPORTED) {
                UnsupportedAmplitudeBanner()
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InteractiveVibeOrb(
                        state = state,
                        enabled = !isLocked,
                        onToggle = onToggle
                    )
                    if (isLocked) {
                        Text(
                            text = "右上の「ロック中」をタップして解除",
                            color = DesignTokens.InkSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(DesignTokens.ControlRadius))
                    .background(DesignTokens.SurfaceGlass)
                    .border(
                        width = DesignTokens.HairlineWidth,
                        color = DesignTokens.BorderGlass,
                        shape = RoundedCornerShape(DesignTokens.ControlRadius)
                    )
                    .padding(DesignTokens.PanelPadding),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                IntensitySection(
                    intensityPercent = state.intensityPercent,
                    enabled = !isLocked && state.capability == AmplitudeCapability.SUPPORTED,
                    onIntensityChange = onIntensityChange,
                    onIntensityCommit = onIntensityCommit
                )
                ModeSelector(
                    selected = state.mode,
                    enabled = !isLocked,
                    onSelect = onModeSelect
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        TempoSelector(
                            selected = state.tempo,
                            enabled = !isLocked && state.mode != VibeMode.CONTINUOUS,
                            onSelect = onTempoSelect
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        AutoStopSelector(
                            selected = state.autoStop,
                            enabled = !isLocked,
                            onSelect = onAutoStopSelect
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderRow(
    isRunning: Boolean,
    hardwareReadout: String,
    remainingSeconds: Long?,
    isLocked: Boolean,
    onToggleLock: () -> Unit,
    onOpenBatterySettings: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "mihyvibe",
                color = DesignTokens.InkPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold
            )
            val statusText = when {
                !isRunning -> "待機中  $hardwareReadout"
                remainingSeconds != null -> "稼働中  残り ${TimerFormatter.formatMinutesSeconds(remainingSeconds)}"
                else -> "稼働中  $hardwareReadout"
            }
            Text(
                text = statusText,
                color = if (isRunning) DesignTokens.AccentRose else DesignTokens.InkSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeaderChip(
                label = "停止防止",
                active = false,
                onClick = onOpenBatterySettings
            )
            HeaderChip(
                label = if (isLocked) "ロック中" else "ロック",
                active = isLocked,
                onClick = onToggleLock
            )
        }
    }
}

@Composable
private fun HeaderChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) DesignTokens.AccentRose else DesignTokens.SurfaceGlass)
            .border(
                width = DesignTokens.HairlineWidth,
                color = if (active) DesignTokens.AccentRose else DesignTokens.BorderGlass,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            color = if (active) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun UnsupportedAmplitudeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(DesignTokens.WarningSurface)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = "この端末は強度調整に非対応のため、ON / OFF 動作で稼働します。",
            color = DesignTokens.WarningInk,
            fontSize = 12.sp,
            lineHeight = 17.sp
        )
    }
}

@Composable
private fun InteractiveVibeOrb(
    state: VibeState,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val cycleDurationMs = when (state.tempo) {
        VibeTempo.SLOW -> 2600
        VibeTempo.NORMAL -> 1800
        VibeTempo.FAST -> 1100
    }
    val infiniteTransition = rememberInfiniteTransition(label = "vibe_visualizer")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = cycleDurationMs, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vibe_phase"
    )

    val intensityFactor = if (state.isRunning) (state.intensityPercent / 100f).coerceIn(0.05f, 1f) else 0f
    val pulseScale = if (state.isRunning && state.intensityPercent > 0) {
        val wave = sin(phase * 2f * PI.toFloat())
        1f + (0.018f + 0.045f * intensityFactor) * wave
    } else {
        1f
    }

    Box(
        modifier = Modifier.size(DesignTokens.VisualizerSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = (DesignTokens.PrimaryButtonSize.toPx() / 2f)
            val maxRadius = size.minDimension / 2f

            if (!state.isRunning || state.intensityPercent == 0) {
                val idleRadius = baseRadius + 14.dp.toPx() + 4.dp.toPx() * sin(phase * 2f * PI.toFloat())
                drawCircle(
                    color = DesignTokens.AccentRoseGlow.copy(alpha = 0.25f),
                    radius = idleRadius,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            } else {
                when (state.mode) {
                    VibeMode.CONTINUOUS -> {
                        for (ring in 0 until 3) {
                            val progress = (phase + ring / 3f) % 1f
                            val radius = baseRadius + (maxRadius - baseRadius) * progress
                            val alpha = (1f - progress) * (0.25f + 0.55f * intensityFactor)
                            drawCircle(
                                color = DesignTokens.AccentRose.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = (2f + 2.5f * intensityFactor).dp.toPx())
                            )
                        }
                    }
                    VibeMode.PULSE -> {
                        for (ring in 0 until 2) {
                            val raw = (phase * 2f + ring * 0.5f) % 1f
                            val eased = 1f - (1f - raw) * (1f - raw)
                            val radius = baseRadius + (maxRadius - baseRadius) * eased
                            val alpha = (1f - raw) * (0.35f + 0.55f * intensityFactor)
                            drawCircle(
                                color = DesignTokens.AccentRose.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = (3.5f * (1f - raw * 0.5f)).dp.toPx())
                            )
                        }
                    }
                    VibeMode.WAVE -> {
                        val path = Path()
                        val points = 72
                        val waveAmp = (6f + 16f * intensityFactor).dp.toPx()
                        val ringRadius = baseRadius + (maxRadius - baseRadius) * 0.48f
                        for (i in 0..points) {
                            val angle = (i.toFloat() / points) * 2f * PI.toFloat()
                            val ripple = sin(angle * 6f + phase * 2f * PI.toFloat()) * waveAmp
                            val r = ringRadius + ripple
                            val x = center.x + cos(angle) * r
                            val y = center.y + sin(angle) * r
                            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        }
                        path.close()
                        drawPath(
                            path = path,
                            color = DesignTokens.AccentRose.copy(alpha = 0.35f + 0.45f * intensityFactor),
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                    }
                    VibeMode.RANDOM -> {
                        val particleCount = 12
                        for (i in 0 until particleCount) {
                            val seedAngle = (i.toFloat() / particleCount) * 2f * PI.toFloat()
                            val p = (phase + (i * 0.17f)) % 1f
                            val angle = seedAngle + sin(phase * 2f * PI.toFloat() + i) * 0.35f
                            val r = baseRadius + (maxRadius - baseRadius) * p
                            val px = center.x + cos(angle) * r
                            val py = center.y + sin(angle) * r
                            val dotRadius = (2.5f + 4.5f * intensityFactor * (1f - p)).dp.toPx()
                            val dotColor = if (i % 2 == 0) DesignTokens.AccentRose else DesignTokens.AccentPearl
                            drawCircle(
                                color = dotColor.copy(alpha = (1f - p) * 0.85f),
                                radius = dotRadius,
                                center = Offset(px, py)
                            )
                        }
                    }
                }
            }
        }

        val label = if (state.isRunning) "停止" else "開始"
        Surface(
            modifier = Modifier
                .size(DesignTokens.PrimaryButtonSize)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
                .semantics { contentDescription = label },
            shape = CircleShape,
            color = DesignTokens.SurfaceGlass,
            border = BorderStroke(
                width = if (state.isRunning) 2.5.dp else 1.5.dp,
                color = if (state.isRunning) DesignTokens.AccentRose else DesignTokens.BorderGlass
            ),
            shadowElevation = if (state.isRunning) 10.dp else 4.dp,
            enabled = enabled,
            onClick = onToggle
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(id = R.drawable.orb_rose_quartz),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (state.isRunning) DesignTokens.OrbOverlayRunning
                            else DesignTokens.OrbOverlayIdle
                        )
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = label,
                        color = DesignTokens.AccentOnRose,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${modeDisplayName(state.mode)}・${state.intensityPercent}%",
                        color = DesignTokens.AccentOnRose.copy(alpha = 0.92f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun IntensitySection(
    intensityPercent: Int,
    enabled: Boolean,
    onIntensityChange: (Int) -> Unit,
    onIntensityCommit: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "強さ",
                color = DesignTokens.InkSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$intensityPercent%",
                color = DesignTokens.InkPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Slider(
            value = intensityPercent.toFloat(),
            onValueChange = { onIntensityChange(it.roundToInt()) },
            onValueChangeFinished = { onIntensityCommit(intensityPercent) },
            valueRange = 0f..100f,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = DesignTokens.AccentRose,
                activeTrackColor = DesignTokens.AccentRose,
                inactiveTrackColor = DesignTokens.SliderTrackInactive
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            INTENSITY_PRESETS.forEach { preset ->
                val selected = intensityPercent == preset
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) DesignTokens.AccentRose else DesignTokens.SurfaceMuted)
                        .border(
                            width = DesignTokens.HairlineWidth,
                            color = if (selected) DesignTokens.AccentRose else DesignTokens.BorderHairline,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(enabled = enabled, role = Role.Button) {
                            onIntensityChange(preset)
                            onIntensityCommit(preset)
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$preset%",
                        color = if (selected) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSelector(
    selected: VibeMode,
    enabled: Boolean,
    onSelect: (VibeMode) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "パターン",
            color = DesignTokens.InkSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(DesignTokens.SurfaceMuted)
                .border(
                    width = DesignTokens.HairlineWidth,
                    color = DesignTokens.BorderHairline,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VibeMode.entries.forEach { mode ->
                val isSelected = mode == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) DesignTokens.AccentRose else DesignTokens.SurfaceMuted)
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(mode) }
                        .padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = modeDisplayName(mode),
                        color = if (isSelected) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TempoSelector(
    selected: VibeTempo,
    enabled: Boolean,
    onSelect: (VibeTempo) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "リズム速度",
            color = DesignTokens.InkSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DesignTokens.SurfaceMuted)
                .border(
                    width = DesignTokens.HairlineWidth,
                    color = DesignTokens.BorderHairline,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            VibeTempo.entries.forEach { tempo ->
                val isSelected = tempo == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected && enabled) DesignTokens.AccentRose else DesignTokens.SurfaceMuted)
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(tempo) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tempoDisplayName(tempo),
                        color = when {
                            !enabled -> DesignTokens.InkSecondary.copy(alpha = 0.5f)
                            isSelected -> DesignTokens.AccentOnRose
                            else -> DesignTokens.InkPrimary
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun AutoStopSelector(
    selected: AutoStopOption,
    enabled: Boolean,
    onSelect: (AutoStopOption) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "自動停止",
            color = DesignTokens.InkSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(DesignTokens.SurfaceMuted)
                .border(
                    width = DesignTokens.HairlineWidth,
                    color = DesignTokens.BorderHairline,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            AutoStopOption.entries.forEach { option ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(9.dp))
                        .background(if (isSelected) DesignTokens.AccentRose else DesignTokens.SurfaceMuted)
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(option) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = autoStopDisplayName(option),
                        color = if (isSelected) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

private fun modeDisplayName(mode: VibeMode): String = when (mode) {
    VibeMode.CONTINUOUS -> "連続"
    VibeMode.PULSE -> "パルス"
    VibeMode.WAVE -> "波"
    VibeMode.RANDOM -> "ランダム"
}

private fun tempoDisplayName(tempo: VibeTempo): String = when (tempo) {
    VibeTempo.SLOW -> "遅"
    VibeTempo.NORMAL -> "標準"
    VibeTempo.FAST -> "速"
}

private fun autoStopDisplayName(option: AutoStopOption): String = when (option) {
    AutoStopOption.UNLIMITED -> "無制限"
    AutoStopOption.MINUTES_15 -> "15m"
    AutoStopOption.MINUTES_30 -> "30m"
    AutoStopOption.MINUTES_60 -> "60m"
}
