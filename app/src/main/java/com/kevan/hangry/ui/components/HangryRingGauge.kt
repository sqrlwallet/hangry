package com.kevan.hangry.ui.components

import com.kevan.hangry.data.prefs.AppStyle
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.Brush
import com.kevan.hangry.ui.theme.HangryMotion
import com.kevan.hangry.ui.theme.LocalHangryTokens

/**
 * A circular progress gauge: track + progress arc swept over 270 degrees, with a centered
 * content slot for the score/value. Features theme-aware ambient radial glow and smooth
 * animations for both progress and color transitions.
 */
@Composable
fun HangryRingGauge(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = chromeTrackColor(),
    strokeWidth: Dp = 10.dp,
    showAmbientGlow: Boolean = true,
    /** When set, replaces the slot's individual text with one coherent screen-reader label. */
    contentDescription: String? = null,
    content: @Composable BoxScope.() -> Unit = {}
) {
    val tokens = LocalHangryTokens.current
    val isDark = tokens.isDark
    val isClassic = tokens.style == AppStyle.CLASSIC

    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = HangryMotion.reveal, easing = HangryMotion.decelerate),
        label = "ringGaugeProgress"
    )

    val animatedColor by animateColorAsState(
        targetValue = color,
        animationSpec = tween(durationMillis = HangryMotion.slow),
        label = "ringGaugeColor"
    )

    val semantics = if (contentDescription != null) {
        Modifier.clearAndSetSemantics { this.contentDescription = contentDescription }
    } else {
        Modifier
    }
    Box(modifier = modifier.then(semantics), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Graphite draws thin rings; Volt squares the ends off.
            val strokePx = strokeWidth.toPx() * if (tokens.style == AppStyle.GRAPHITE) 0.5f else 1f
            val cap = if (tokens.style == AppStyle.VOLT) StrokeCap.Butt else StrokeCap.Round
            val startAngle = 135f
            val sweepAngle = 270f
            val diameter = size.minDimension - strokePx
            val center = Offset(size.width / 2f, size.height / 2f)
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            // Ambient radial glow behind the gauge
            if (isClassic && showAmbientGlow && animatedProgress > 0f) {
                val glowRadius = diameter * 0.65f
                val centerAlpha = if (isDark) 0.22f else 0.12f
                val outerAlpha = if (isDark) 0.06f else 0.03f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            animatedColor.copy(alpha = centerAlpha),
                            animatedColor.copy(alpha = outerAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = center
                )
            }

            // Background track
            drawArc(
                color = if (isClassic) trackColor.copy(alpha = if (isDark) 0.40f else 0.60f) else trackColor,
                startAngle = startAngle,
                sweepAngle = sweepAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = cap)
            )

            // Progress arc
            if (animatedProgress > 0f) {
                drawArc(
                    color = animatedColor,
                    startAngle = startAngle,
                    sweepAngle = sweepAngle * animatedProgress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = cap)
                )
            }
        }
        content()
    }
}
