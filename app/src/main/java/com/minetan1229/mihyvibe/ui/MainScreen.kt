package com.minetan1229.mihyvibe.ui

import androidx.annotation.StringRes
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
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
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
private const val DIAL_TICK_COUNT = 48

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
    var showStartupMotion by rememberSaveable { mutableStateOf(true) }
    val mappedAmplitude = AmplitudeMapper.toAndroidAmplitude(state.intensityPercent, state.capability)
    val hardwareReadout = when (state.capability) {
        AmplitudeCapability.SUPPORTED -> "$mappedAmplitude / 255"
        AmplitudeCapability.UNSUPPORTED -> "ON / OFF"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DesignTokens.Canvas)
    ) {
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
                .padding(horizontal = DesignTokens.ScreenPadding, vertical = 12.dp),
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

            HorizontalDivider(
                modifier = Modifier.padding(top = 10.dp),
                thickness = DesignTokens.HairlineWidth,
                color = DesignTokens.BorderHairline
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    InteractiveVibeDial(
                        state = state,
                        enabled = !isLocked,
                        onToggle = onToggle
                    )
                    if (isLocked) {
                        Text(
                            text = stringResource(id = R.string.lock_unlock_hint),
                            color = DesignTokens.InkSecondary,
                            style = DesignTokens.LockHintStyle
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(DesignTokens.SectionSpacing)
            ) {
                HorizontalDivider(
                    thickness = DesignTokens.HairlineWidth,
                    color = DesignTokens.BorderHairline
                )
                IntensitySection(
                    intensityPercent = state.intensityPercent,
                    enabled = !isLocked && state.capability == AmplitudeCapability.SUPPORTED,
                    onIntensityChange = onIntensityChange,
                    onIntensityCommit = onIntensityCommit
                )
                HorizontalDivider(
                    thickness = DesignTokens.HairlineWidth,
                    color = DesignTokens.BorderHairline
                )
                ModeSelector(
                    selected = state.mode,
                    enabled = !isLocked,
                    onSelect = onModeSelect
                )
                HorizontalDivider(
                    thickness = DesignTokens.HairlineWidth,
                    color = DesignTokens.BorderHairline
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = stringResource(id = R.string.author_credit),
                        color = DesignTokens.InkSecondary.copy(alpha = 0.65f),
                        style = DesignTokens.AuthorFooterStyle
                    )
                }
            }
        }

        if (showStartupMotion) {
            StartupMotionOverlay(onFinished = { showStartupMotion = false })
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
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stringResource(id = R.string.app_name),
                color = DesignTokens.InkPrimary,
                style = DesignTokens.BrandTitleStyle
            )
            val statusText = when {
                !isRunning -> stringResource(id = R.string.status_idle, hardwareReadout)
                remainingSeconds != null -> stringResource(
                    id = R.string.status_running_timer,
                    TimerFormatter.formatMinutesSeconds(remainingSeconds)
                )
                else -> stringResource(id = R.string.status_running, hardwareReadout)
            }
            Text(
                text = statusText,
                color = if (isRunning) DesignTokens.AccentRose else DesignTokens.InkSecondary,
                style = DesignTokens.StatusStyle
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HeaderChip(
                label = stringResource(id = R.string.chip_battery_guard),
                active = false,
                onClick = onOpenBatterySettings
            )
            HeaderChip(
                label = stringResource(id = if (isLocked) R.string.chip_locked else R.string.chip_lock),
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
            .clip(RoundedCornerShape(DesignTokens.ChipRadius))
            .background(if (active) DesignTokens.AccentRose else DesignTokens.Surface)
            .border(
                width = DesignTokens.HairlineWidth,
                color = if (active) DesignTokens.AccentRose else DesignTokens.BorderHairline,
                shape = RoundedCornerShape(DesignTokens.ChipRadius)
            )
            .clickable(role = Role.Button) { onClick() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (active) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
            style = DesignTokens.ChipLabelStyle
        )
    }
}

@Composable
private fun UnsupportedAmplitudeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(DesignTokens.ChipRadius))
            .background(DesignTokens.WarningSurface)
            .border(
                width = DesignTokens.HairlineWidth,
                color = DesignTokens.BorderHairline,
                shape = RoundedCornerShape(DesignTokens.ChipRadius)
            )
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Text(
            text = stringResource(id = R.string.unsupported_amplitude_banner),
            color = DesignTokens.WarningInk,
            style = DesignTokens.BannerBodyStyle
        )
    }
}

@Composable
private fun InteractiveVibeDial(
    state: VibeState,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val cycleDurationMs = when (state.tempo) {
        VibeTempo.SLOW -> 2800
        VibeTempo.NORMAL -> 2120
        VibeTempo.FAST -> 1380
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
        when (state.mode) {
            VibeMode.WAVE -> {
                val sine = sin(PI.toFloat() * phase)
                val breath = sine * sine
                1f + (0.012f + 0.036f * intensityFactor) * breath
            }
            VibeMode.ACCENT -> {
                val beat = (phase * 4f) % 1f
                val kick = if (beat < 0.35f) 1f - (beat / 0.35f) else 0f
                1f + (0.018f + 0.048f * intensityFactor) * kick
            }
            else -> {
                val wave = sin(phase * 2f * PI.toFloat())
                1f + (0.012f + 0.032f * intensityFactor) * wave
            }
        }
    } else {
        1f
    }

    Box(
        modifier = Modifier.size(DesignTokens.VisualizerSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = DesignTokens.PrimaryButtonSize.toPx() / 2f
            val outerTickRadius = size.minDimension / 2f - 2.dp.toPx()
            val majorTickLen = 10.dp.toPx()
            val minorTickLen = 5.5.dp.toPx()
            val dialInnerRadius = outerTickRadius - majorTickLen - 4.dp.toPx()

            val activeTicks = ((state.intensityPercent / 100f) * DIAL_TICK_COUNT).roundToInt()
            for (i in 0 until DIAL_TICK_COUNT) {
                val angle = -PI.toFloat() / 2f + (i.toFloat() / DIAL_TICK_COUNT) * 2f * PI.toFloat()
                val isMajor = i % 4 == 0
                val tickLen = if (isMajor) majorTickLen else minorTickLen
                val startR = outerTickRadius - tickLen
                val tickColor = when {
                    i < activeTicks && state.isRunning -> DesignTokens.AccentRose
                    i < activeTicks -> DesignTokens.AccentRoseSoft
                    else -> DesignTokens.BorderHairline
                }
                val strokeWidth = if (isMajor) 1.5.dp.toPx() else 1.dp.toPx()
                drawLine(
                    color = tickColor,
                    start = Offset(center.x + cos(angle) * startR, center.y + sin(angle) * startR),
                    end = Offset(center.x + cos(angle) * outerTickRadius, center.y + sin(angle) * outerTickRadius),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Butt
                )
            }

            if (!state.isRunning || state.intensityPercent == 0) {
                drawCircle(
                    color = DesignTokens.BorderHairline,
                    radius = baseRadius + 10.dp.toPx(),
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )
            } else {
                val ringSpan = (dialInnerRadius - baseRadius - 4.dp.toPx()).coerceAtLeast(10.dp.toPx())
                when (state.mode) {
                    VibeMode.CONTINUOUS -> {
                        for (ring in 0 until 3) {
                            val progress = (phase + ring / 3f) % 1f
                            val radius = baseRadius + ringSpan * progress
                            val alpha = (1f - progress) * (0.25f + 0.55f * intensityFactor)
                            drawCircle(
                                color = DesignTokens.AccentRose.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = (1.5f + 1.5f * intensityFactor).dp.toPx())
                            )
                        }
                    }
                    VibeMode.PULSE -> {
                        for (ring in 0 until 2) {
                            val raw = (phase * 2f + ring * 0.5f) % 1f
                            val eased = 1f - (1f - raw) * (1f - raw)
                            val radius = baseRadius + ringSpan * eased
                            val alpha = (1f - raw) * (0.35f + 0.55f * intensityFactor)
                            drawCircle(
                                color = DesignTokens.AccentRose.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = (2.5f * (1f - raw * 0.45f)).dp.toPx())
                            )
                        }
                    }
                    VibeMode.WAVE -> {
                        // WHY: Dual concentric rings synchronized to sin^2(PI * phase) match the 40-step breathing waveform.
                        val sine = sin(PI.toFloat() * phase)
                        val breath = sine * sine
                        val scale = 0.35f + 0.65f * intensityFactor
                        val outerRadius = baseRadius + ringSpan * (0.24f + 0.72f * breath * scale)
                        val innerRadius = baseRadius + ringSpan * (0.12f + 0.44f * breath * scale)
                        drawCircle(
                            color = DesignTokens.AccentRose.copy(alpha = 0.24f + 0.60f * breath * intensityFactor),
                            radius = outerRadius,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = DesignTokens.AccentRoseSoft.copy(alpha = 0.28f + 0.52f * breath),
                            radius = innerRadius,
                            center = center,
                            style = Stroke(width = 1.25.dp.toPx())
                        )
                    }
                    VibeMode.RANDOM -> {
                        val particleCount = 12
                        for (i in 0 until particleCount) {
                            val seedAngle = (i.toFloat() / particleCount) * 2f * PI.toFloat()
                            val p = (phase + (i * 0.17f)) % 1f
                            val angle = seedAngle + sin(phase * 2f * PI.toFloat() + i) * 0.25f
                            val r = baseRadius + ringSpan * p
                            val px = center.x + cos(angle) * r
                            val py = center.y + sin(angle) * r
                            val dotRadius = (2f + 3f * intensityFactor * (1f - p)).dp.toPx()
                            val dotColor = if (i % 2 == 0) DesignTokens.AccentRose else DesignTokens.AccentRoseSoft
                            drawCircle(
                                color = dotColor.copy(alpha = (1f - p) * 0.85f),
                                radius = dotRadius,
                                center = Offset(px, py)
                            )
                        }
                    }
                    VibeMode.ACCENT -> {
                        // WHY: Multi-burst shockwave rings + radial crimson emphasis spikes mirror the 7-accent overdrive pattern.
                        for (burst in 0 until 3) {
                            val raw = (phase * 3f + burst / 3f) % 1f
                            val punch = 1f - (1f - raw) * (1f - raw) * (1f - raw)
                            val radius = baseRadius + ringSpan * punch
                            val alpha = (1f - raw) * (0.45f + 0.50f * intensityFactor)
                            drawCircle(
                                color = DesignTokens.ThreadCrimson.copy(alpha = alpha),
                                radius = radius,
                                center = center,
                                style = Stroke(width = (3f * (1f - raw * 0.55f)).dp.toPx())
                            )
                        }
                        val spikeCount = 8
                        val beat = (phase * 4f) % 1f
                        val kick = (1f - beat).coerceIn(0f, 1f)
                        for (i in 0 until spikeCount) {
                            val angle = (i.toFloat() / spikeCount) * 2f * PI.toFloat() + phase * PI.toFloat() * 0.5f
                            val inner = baseRadius + 4.dp.toPx()
                            val outer = inner + ringSpan * (0.28f + 0.62f * kick * intensityFactor)
                            drawLine(
                                color = DesignTokens.AccentRose.copy(alpha = 0.28f + 0.62f * kick),
                                start = Offset(center.x + cos(angle) * inner, center.y + sin(angle) * inner),
                                end = Offset(center.x + cos(angle) * outer, center.y + sin(angle) * outer),
                                strokeWidth = 2.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }

        val label = stringResource(id = if (state.isRunning) R.string.action_stop else R.string.action_start)
        val modeLabel = stringResource(id = modeLabelRes(state.mode))
        Surface(
            modifier = Modifier
                .size(DesignTokens.PrimaryButtonSize)
                .graphicsLayer {
                    scaleX = pulseScale
                    scaleY = pulseScale
                }
                .semantics { contentDescription = label },
            shape = CircleShape,
            color = DesignTokens.Surface,
            border = BorderStroke(
                width = if (state.isRunning) 2.dp else DesignTokens.HairlineWidth,
                color = if (state.isRunning) DesignTokens.AccentRose else DesignTokens.BorderHairline
            ),
            shadowElevation = 0.dp,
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
                        style = DesignTokens.OrbActionStyle
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "$modeLabel  ${state.intensityPercent}%",
                        color = DesignTokens.AccentOnRose.copy(alpha = 0.92f),
                        style = DesignTokens.OrbMetaStyle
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
                text = stringResource(id = R.string.section_intensity),
                color = DesignTokens.InkSecondary,
                style = DesignTokens.SectionLabelStyle
            )
            Text(
                text = "$intensityPercent%",
                color = DesignTokens.InkPrimary,
                style = DesignTokens.NumericReadoutStyle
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
                        .clip(RoundedCornerShape(DesignTokens.ChipRadius))
                        .background(if (selected) DesignTokens.AccentRose else DesignTokens.Surface)
                        .border(
                            width = DesignTokens.HairlineWidth,
                            color = if (selected) DesignTokens.AccentRose else DesignTokens.BorderHairline,
                            shape = RoundedCornerShape(DesignTokens.ChipRadius)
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
                        style = DesignTokens.PresetLabelStyle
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
            text = stringResource(id = R.string.section_mode),
            color = DesignTokens.InkSecondary,
            style = DesignTokens.SectionLabelStyle
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VibeMode.entries.forEach { mode ->
                val isSelected = mode == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(DesignTokens.ControlRadius))
                        .background(if (isSelected) DesignTokens.AccentRose else DesignTokens.Surface)
                        .border(
                            width = DesignTokens.HairlineWidth,
                            color = if (isSelected) DesignTokens.AccentRose else DesignTokens.BorderHairline,
                            shape = RoundedCornerShape(DesignTokens.ControlRadius)
                        )
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(mode) }
                        .padding(vertical = 9.dp, horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = modeLabelRes(mode)),
                        color = if (isSelected) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
                        style = DesignTokens.CompactSegmentLabelStyle,
                        maxLines = 1,
                        softWrap = false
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
            text = stringResource(id = R.string.section_tempo),
            color = DesignTokens.InkSecondary,
            style = DesignTokens.SectionLabelStyle
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VibeTempo.entries.forEach { tempo ->
                val isSelected = tempo == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(DesignTokens.ChipRadius))
                        .background(if (isSelected && enabled) DesignTokens.AccentRose else DesignTokens.Surface)
                        .border(
                            width = DesignTokens.HairlineWidth,
                            color = if (isSelected && enabled) DesignTokens.AccentRose else DesignTokens.BorderHairline,
                            shape = RoundedCornerShape(DesignTokens.ChipRadius)
                        )
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(tempo) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = tempoLabelRes(tempo)),
                        color = when {
                            !enabled -> DesignTokens.InkSecondary.copy(alpha = 0.5f)
                            isSelected -> DesignTokens.AccentOnRose
                            else -> DesignTokens.InkPrimary
                        },
                        style = DesignTokens.CompactSegmentLabelStyle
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
            text = stringResource(id = R.string.section_auto_stop),
            color = DesignTokens.InkSecondary,
            style = DesignTokens.SectionLabelStyle
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            AutoStopOption.entries.forEach { option ->
                val isSelected = option == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(DesignTokens.ChipRadius))
                        .background(if (isSelected) DesignTokens.AccentRose else DesignTokens.Surface)
                        .border(
                            width = DesignTokens.HairlineWidth,
                            color = if (isSelected) DesignTokens.AccentRose else DesignTokens.BorderHairline,
                            shape = RoundedCornerShape(DesignTokens.ChipRadius)
                        )
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(option) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(id = autoStopLabelRes(option)),
                        color = if (isSelected) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
                        style = DesignTokens.CompactSegmentLabelStyle
                    )
                }
            }
        }
    }
}

@StringRes
private fun modeLabelRes(mode: VibeMode): Int = when (mode) {
    VibeMode.CONTINUOUS -> R.string.mode_continuous
    VibeMode.PULSE -> R.string.mode_pulse
    VibeMode.WAVE -> R.string.mode_wave
    VibeMode.RANDOM -> R.string.mode_random
    VibeMode.ACCENT -> R.string.mode_accent
}

@StringRes
private fun tempoLabelRes(tempo: VibeTempo): Int = when (tempo) {
    VibeTempo.SLOW -> R.string.tempo_slow
    VibeTempo.NORMAL -> R.string.tempo_normal
    VibeTempo.FAST -> R.string.tempo_fast
}

@StringRes
private fun autoStopLabelRes(option: AutoStopOption): Int = when (option) {
    AutoStopOption.UNLIMITED -> R.string.auto_stop_unlimited
    AutoStopOption.MINUTES_15 -> R.string.auto_stop_15m
    AutoStopOption.MINUTES_30 -> R.string.auto_stop_30m
    AutoStopOption.MINUTES_60 -> R.string.auto_stop_60m
}
