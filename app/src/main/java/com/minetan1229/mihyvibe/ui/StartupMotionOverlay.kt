package com.minetan1229.mihyvibe.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.minetan1229.mihyvibe.R
import com.minetan1229.mihyvibe.ui.theme.DesignTokens
import kotlinx.coroutines.delay

@Composable
fun StartupMotionOverlay(onFinished: () -> Unit) {
    val drawProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        drawProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1650, easing = FastOutSlowInEasing)
        )
        delay(550L)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val progress = drawProgress.value
    val titleAlpha = ((progress - 0.45f) / 0.35f).coerceIn(0f, 1f)
    val creditAlpha = ((progress - 0.62f) / 0.30f).coerceIn(0f, 1f)
    val pulseProgress = ((progress - 0.68f) / 0.32f).coerceIn(0f, 1f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overlayAlpha.value }
            .background(DesignTokens.Canvas)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h * 0.43f
            val s = size.minDimension * 0.19f

            // WHY: Symmetric Bezier threads enter from both edges and converge at the top cleft and bottom tip of a heart.
            val leftThread = Path().apply {
                moveTo(0f, cy + s * 0.12f)
                cubicTo(
                    cx * 0.30f, cy + s * 0.42f,
                    cx * 0.60f, cy - s * 0.66f,
                    cx, cy - s * 0.24f
                )
                cubicTo(
                    cx - s * 0.54f, cy - s * 0.92f,
                    cx - s * 1.18f, cy + s * 0.04f,
                    cx, cy + s * 0.78f
                )
            }

            val rightThread = Path().apply {
                moveTo(w, cy + s * 0.12f)
                cubicTo(
                    w - cx * 0.30f, cy + s * 0.42f,
                    w - cx * 0.60f, cy - s * 0.66f,
                    cx, cy - s * 0.24f
                )
                cubicTo(
                    cx + s * 0.54f, cy - s * 0.92f,
                    cx + s * 1.18f, cy + s * 0.04f,
                    cx, cy + s * 0.78f
                )
            }

            val primaryFraction = (progress / 0.78f).coerceIn(0f, 1f)
            val secondaryFraction = ((progress - 0.08f) / 0.78f).coerceIn(0f, 1f)
            val primaryStroke = Stroke(
                width = 2.6.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
            val secondaryStroke = Stroke(
                width = 1.2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )

            drawThreadSegment(leftThread, secondaryFraction, DesignTokens.AccentRoseSoft.copy(alpha = 0.65f), secondaryStroke)
            drawThreadSegment(rightThread, secondaryFraction, DesignTokens.AccentRoseSoft.copy(alpha = 0.65f), secondaryStroke)
            drawThreadSegment(leftThread, primaryFraction, DesignTokens.ThreadCrimson, primaryStroke)
            drawThreadSegment(rightThread, primaryFraction, DesignTokens.ThreadCrimson, primaryStroke)

            if (pulseProgress > 0f) {
                val ringRadius = s * (0.95f + 0.65f * pulseProgress)
                drawCircle(
                    color = DesignTokens.AccentRose.copy(alpha = (1f - pulseProgress) * 0.45f),
                    radius = ringRadius,
                    center = Offset(cx, cy + s * 0.10f),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(top = 210.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(id = R.string.app_name),
                color = DesignTokens.InkPrimary,
                style = DesignTokens.SplashTitleStyle,
                modifier = Modifier.graphicsLayer {
                    alpha = titleAlpha
                    translationY = (1f - titleAlpha) * 18f
                }
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(id = R.string.author_credit),
                color = DesignTokens.InkSecondary,
                style = DesignTokens.AuthorCreditStyle,
                modifier = Modifier.graphicsLayer {
                    alpha = creditAlpha * 0.8f
                    translationY = (1f - creditAlpha) * 10f
                }
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawThreadSegment(
    sourcePath: Path,
    fraction: Float,
    color: androidx.compose.ui.graphics.Color,
    stroke: Stroke
) {
    if (fraction <= 0f) return
    val measure = PathMeasure()
    measure.setPath(sourcePath, false)
    val partial = Path()
    measure.getSegment(0f, measure.length * fraction, partial, true)
    drawPath(path = partial, color = color, style = stroke)
}
