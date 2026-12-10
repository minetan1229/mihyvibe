package com.minetan1229.mihyvibe.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.minetan1229.mihyvibe.domain.AmplitudeCapability
import com.minetan1229.mihyvibe.domain.AmplitudeMapper
import com.minetan1229.mihyvibe.domain.AutoStopOption
import com.minetan1229.mihyvibe.domain.TimerFormatter
import com.minetan1229.mihyvibe.domain.VibeMode
import com.minetan1229.mihyvibe.domain.VibeState
import com.minetan1229.mihyvibe.domain.VibeTempo
import com.minetan1229.mihyvibe.ui.theme.DesignTokens
import kotlin.math.roundToInt

private val INTENSITY_PRESETS = listOf(25, 50, 75, 100)

@Composable
fun MainScreen(
    state: VibeState,
    onToggle: () -> Unit,
    onIntensityChange: (Int) -> Unit,
    onIntensityCommit: (Int) -> Unit,
    onModeSelect: (VibeMode) -> Unit,
    onTempoSelect: (VibeTempo) -> Unit,
    onAutoStopSelect: (AutoStopOption) -> Unit
) {
    var isLocked by rememberSaveable { mutableStateOf(false) }
    val mappedAmplitude = AmplitudeMapper.toAndroidAmplitude(state.intensityPercent, state.capability)
    val hardwareReadout = when (state.capability) {
        AmplitudeCapability.SUPPORTED -> "$mappedAmplitude / 255"
        AmplitudeCapability.UNSUPPORTED -> "ON / OFF"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DesignTokens.Canvas)
            .safeDrawingPadding()
            .padding(DesignTokens.ScreenPadding),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        HeaderRow(
            isRunning = state.isRunning,
            hardwareReadout = hardwareReadout,
            remainingSeconds = state.remainingSeconds,
            isLocked = isLocked,
            onToggleLock = { isLocked = !isLocked }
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                PrimaryPowerControl(
                    isRunning = state.isRunning,
                    intensityPercent = state.intensityPercent,
                    enabled = !isLocked,
                    onToggle = onToggle
                )
                if (isLocked) {
                    Text(
                        text = "右上の「ロック中」をタップして解除",
                        color = DesignTokens.InkSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
        }
    }
}

@Composable
private fun HeaderRow(
    isRunning: Boolean,
    hardwareReadout: String,
    remainingSeconds: Long?,
    isLocked: Boolean,
    onToggleLock: () -> Unit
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
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )
            val statusText = when {
                !isRunning -> "停止中  $hardwareReadout"
                remainingSeconds != null -> "稼働中  残り ${TimerFormatter.formatMinutesSeconds(remainingSeconds)}"
                else -> "稼働中  $hardwareReadout"
            }
            Text(
                text = statusText,
                color = if (isRunning) DesignTokens.AccentRose else DesignTokens.InkSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isLocked) DesignTokens.AccentRose else DesignTokens.SurfaceMuted)
                .border(
                    width = DesignTokens.HairlineWidth,
                    color = if (isLocked) DesignTokens.AccentRose else DesignTokens.BorderHairline,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(role = Role.Switch) { onToggleLock() }
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = if (isLocked) "ロック中" else "誤操作ロック",
                color = if (isLocked) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun UnsupportedAmplitudeBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .clip(RoundedCornerShape(DesignTokens.ControlRadius))
            .background(DesignTokens.WarningSurface)
            .padding(horizontal = 16.dp, vertical = 10.dp)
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
private fun PrimaryPowerControl(
    isRunning: Boolean,
    intensityPercent: Int,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    val containerColor = if (isRunning) DesignTokens.AccentRose else DesignTokens.SurfaceMuted
    val contentColor = if (isRunning) DesignTokens.AccentOnRose else DesignTokens.InkPrimary
    val border = if (isRunning) null else BorderStroke(DesignTokens.HairlineWidth, DesignTokens.BorderHairline)
    val label = if (isRunning) "停止" else "開始"

    Surface(
        modifier = Modifier
            .size(DesignTokens.PrimaryButtonSize)
            .semantics { contentDescription = label },
        shape = CircleShape,
        color = containerColor,
        border = border,
        enabled = enabled,
        onClick = onToggle
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                color = contentColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "$intensityPercent%",
                color = contentColor.copy(alpha = 0.85f),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                fontWeight = FontWeight.SemiBold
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
                        fontWeight = FontWeight.Medium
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
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "パターン",
            color = DesignTokens.InkSecondary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.ControlRadius))
                .background(DesignTokens.SurfaceMuted)
                .border(
                    width = DesignTokens.HairlineWidth,
                    color = DesignTokens.BorderHairline,
                    shape = RoundedCornerShape(DesignTokens.ControlRadius)
                )
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            VibeMode.entries.forEach { mode ->
                val isSelected = mode == selected
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) DesignTokens.AccentRose else DesignTokens.SurfaceMuted)
                        .clickable(enabled = enabled, role = Role.Tab) { onSelect(mode) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = modeDisplayName(mode),
                        color = if (isSelected) DesignTokens.AccentOnRose else DesignTokens.InkPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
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
