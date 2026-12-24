package com.kevan.hangry.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kevan.hangry.R
import com.kevan.hangry.data.prefs.AppStyle
import com.kevan.hangry.domain.model.RecoveryState
import com.kevan.hangry.ui.coach.DashExpression
import com.kevan.hangry.ui.coach.DashMood
import com.kevan.hangry.ui.coach.dashMood
import com.kevan.hangry.ui.components.AnimatedMetricText
import com.kevan.hangry.ui.components.HangryCard
import com.kevan.hangry.ui.components.HangryRingGauge
import com.kevan.hangry.ui.components.HangryStatusBadge
import com.kevan.hangry.ui.components.rememberHangryHaptics
import com.kevan.hangry.ui.theme.HangryTokens
import com.kevan.hangry.ui.theme.LocalHangryTokens
import java.util.Locale
import kotlin.math.roundToInt

/** One of the sleep or strain figures on the top card of Today. */
internal data class HeroStat(
    val label: String,
    val value: String,
    val detail: String?,
    /** 0..1, for the styles that draw a ring or bar. */
    val fraction: Float,
    /** The number alone, for tight spaces such as a ring. */
    val shortValue: String,
    val color: Color,
    val onClick: () -> Unit
)

internal data class HeroActivity(val label: String, val value: Int, val goal: Int, val color: Color) {
    val progress: Float get() = (value.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f)
    val percent: Int get() = (progress * 100).roundToInt()
}

/** Everything the top card shows, worked out once and drawn differently by each style. */
internal data class TodayHeroData(
    val isPending: Boolean,
    val state: RecoveryState,
    val score: Int?,
    val scoreColor: Color,
    val sleep: HeroStat,
    val strain: HeroStat,
    val activity: List<HeroActivity>,
    val onOpenRecovery: () -> Unit,
    val onEditGoals: () -> Unit
) {
    val shownScore: Int? get() = if (isPending) null else score
    val recoveryFraction: Float get() = (shownScore ?: 0) / 100f
}

/** The top card of Today for every style except Classic. */
@Composable
internal fun TodayHeroStyled(style: AppStyle, data: TodayHeroData, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(HangryTokens.Spacing.section)
    ) {
        when (style) {
            AppStyle.STICKER -> StickerHero(data)
            AppStyle.GRAPHITE -> GraphiteHero(data)
            AppStyle.HEALTH -> HealthHero(data)
            AppStyle.VOLT -> VoltHero(data)
            AppStyle.CLASSIC -> Unit // Drawn by TodayOverviewCard itself.
        }
    }
}

// region Sticker

private val StickerInk = Color(0xFF2A1A12)
private val StickerYellow = Color(0xFFFFE066)
private val StickerPink = Color(0xFFFFB3C8)
private val StickerLime = Color(0xFFB8EC5A)

/** A thick-outlined block with a hard offset shadow. */
private fun Modifier.stickerBlock(fill: Color, radius: Dp): Modifier = this
    .drawBehind {
        val offset = 4.dp.toPx()
        drawRoundRect(StickerInk, topLeft = Offset(offset, offset), size = size, cornerRadius = CornerRadius(radius.toPx()))
    }
    .clip(RoundedCornerShape(radius))
    .background(fill)
    .border(2.5.dp, StickerInk, RoundedCornerShape(radius))

@Composable
private fun StickerHero(data: TodayHeroData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .stickerBlock(StickerYellow, 22.dp)
            .recoveryClick(data)
            .padding(HangryTokens.Spacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            ScoreNumber(data) {
                AnimatedMetricText(
                    value = data.shownScore,
                    placeholder = "--",
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 80.sp, lineHeight = 84.sp),
                    fontWeight = FontWeight.Black,
                    color = StickerInk
                )
            }
            Text(
                text = stringResource(R.string.style_today_recovery_state, stateName(data)),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = StickerInk
            )
        }
        DashExpression(
            mood = if (data.isPending) DashMood.SLEEPY else data.state.dashMood(),
            size = 112.dp,
            contentDescription = null,
            interactive = false
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(HangryTokens.Spacing.section)
    ) {
        StickerChip(data.sleep, StickerPink, Modifier.weight(1f).fillMaxHeight())
        StickerChip(data.strain, StickerLime, Modifier.weight(1f).fillMaxHeight())
    }
    ActivityBarsCard(data, barHeight = 14.dp, outlined = true)
}

@Composable
private fun StickerChip(stat: HeroStat, fill: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .stickerBlock(fill, 18.dp)
            .statClick(stat)
            .padding(12.dp)
    ) {
        Text(stat.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = StickerInk)
        Text(stat.value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, color = StickerInk)
        stat.detail?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = StickerInk) }
    }
}

// endregion

// region Graphite

@Composable
private fun GraphiteHero(data: TodayHeroData) {
    val tokens = LocalHangryTokens.current
    val recoveryLabel = stringResource(R.string.recovery_score_label)
    val openRecovery = stringResource(R.string.dashboard_open_recovery_details)
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(HangryTokens.Spacing.s)) {
        GraphiteRing(
            label = recoveryLabel,
            value = data.shownScore?.toString() ?: "--",
            fraction = data.recoveryFraction,
            color = data.scoreColor,
            clickLabel = openRecovery,
            onClick = data.onOpenRecovery,
            valueDescription = recoveryDescription(data),
            modifier = Modifier.weight(1f)
        )
        listOf(data.sleep, data.strain).forEach { stat ->
            GraphiteRing(
                label = stat.label,
                value = stat.shortValue,
                fraction = stat.fraction,
                color = stat.color,
                clickLabel = stringResource(R.string.dashboard_open_label, stat.label),
                onClick = stat.onClick,
                valueDescription = null,
                modifier = Modifier.weight(1f)
            )
        }
    }
    HangryCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .recoveryClick(data)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(recoveryLabel, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                RecoveryStateBadge(data)
            }
            Text(
                data.shownScore?.toString() ?: "--",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Light,
                color = data.scoreColor
            )
        }
        listOf(data.sleep, data.strain).forEach { stat ->
            HorizontalDivider(color = tokens.cardBorder)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .statClick(stat)
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = HangryTokens.Spacing.s)) {
                    Text(stat.label, style = MaterialTheme.typography.bodyMedium, color = tokens.textPrimary)
                    stat.detail?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary) }
                }
                Text(stat.value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Light, color = stat.color)
            }
        }
    }
    ActivityBarsCard(data, barHeight = 4.dp)
}

@Composable
private fun GraphiteRing(
    label: String,
    value: String,
    fraction: Float,
    color: Color,
    clickLabel: String,
    onClick: () -> Unit,
    valueDescription: String?,
    modifier: Modifier
) {
    val tokens = LocalHangryTokens.current
    val haptic = rememberHangryHaptics()
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClickLabel = clickLabel) {
                haptic.tick()
                onClick()
            }
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HangryRingGauge(
            progress = fraction,
            color = color,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
            trackColor = tokens.textMuted,
            strokeWidth = 4.dp,
            showAmbientGlow = false,
            contentDescription = valueDescription
        ) {
            Text(
                value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Light,
                color = tokens.textPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
        Text(label, style = MaterialTheme.typography.labelMedium, color = tokens.textMuted, textAlign = TextAlign.Center)
    }
}

// endregion

// region Health

@Composable
private fun HealthHero(data: TodayHeroData) {
    val haptic = rememberHangryHaptics()
    val tokens = LocalHangryTokens.current
    HangryCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = {
            haptic.tick()
            data.onOpenRecovery()
        },
        onClickLabel = stringResource(R.string.dashboard_open_recovery_details)
    ) {
        HealthRow(Icons.Default.Favorite, stringResource(R.string.recovery_score_label), data.scoreColor, detail = {
            RecoveryStateBadge(data)
        }) {
            ScoreNumber(data) {
                AnimatedMetricText(
                    value = data.shownScore,
                    placeholder = "--",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = tokens.textPrimary
                )
            }
        }
    }
    listOf(Icons.Default.Bedtime to data.sleep, Icons.Default.Bolt to data.strain).forEach { (icon, stat) ->
        HangryCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                haptic.tick()
                stat.onClick()
            },
            onClickLabel = stringResource(R.string.dashboard_open_label, stat.label)
        ) {
            HealthRow(icon, stat.label, stat.color, detail = {
                stat.detail?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary) }
            }) {
                Text(stat.value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = tokens.textPrimary)
            }
        }
    }
    HangryCard(modifier = Modifier.fillMaxWidth()) {
        ActivityHeader(data)
        Row(verticalAlignment = Alignment.CenterVertically) {
            ActivityRings(data.activity, Modifier.size(128.dp))
            Spacer(modifier = Modifier.width(HangryTokens.Spacing.m))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(HangryTokens.Spacing.s)) {
                data.activity.forEach { item ->
                    Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
                        Text(item.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = item.color)
                        Text(valueOfGoal(item), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                        Text(stringResource(R.string.dashboard_widget_percent, item.percent), style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthRow(
    icon: ImageVector,
    title: String,
    color: Color,
    detail: @Composable () -> Unit,
    value: @Composable () -> Unit
) {
    val tokens = LocalHangryTokens.current
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = HangryTokens.Spacing.s)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = color)
            detail()
        }
        value()
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = tokens.textMuted)
    }
}

/** Three concentric rings, outermost first, in the order of [items]. */
@Composable
private fun ActivityRings(items: List<HeroActivity>, modifier: Modifier) {
    Canvas(modifier = modifier) {
        val stroke = 12.dp.toPx()
        val gap = 3.dp.toPx()
        items.forEachIndexed { index, item ->
            val inset = stroke / 2f + index * (stroke + gap)
            val diameter = size.minDimension - inset * 2f
            val topLeft = Offset(inset, inset)
            val arc = Size(diameter, diameter)
            drawArc(item.color.copy(alpha = 0.18f), 0f, 360f, false, topLeft, arc, style = Stroke(stroke))
            if (item.progress > 0f) {
                drawArc(item.color, -90f, 360f * item.progress, false, topLeft, arc, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
    }
}

// endregion

// region Volt

private val VoltLime = Color(0xFFD7FF3F)

@Composable
private fun VoltHero(data: TodayHeroData) {
    val tokens = LocalHangryTokens.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(VoltLime)
            .recoveryClick(data)
            .padding(HangryTokens.Spacing.m)
    ) {
        Text(stringResource(R.string.recovery_score_label), style = MaterialTheme.typography.titleMedium, color = Color.Black)
        ScoreNumber(data) {
            AnimatedMetricText(
                value = data.shownScore,
                placeholder = "--",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 128.sp, lineHeight = 132.sp),
                fontWeight = FontWeight.Black,
                color = Color.Black
            )
        }
        Text(stateName(data), style = MaterialTheme.typography.headlineSmall, color = Color.Black)
    }
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(HangryTokens.Spacing.section)
    ) {
        listOf(data.sleep, data.strain).forEach { stat ->
            HangryCard(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentPadding = 0.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statClick(stat)
                        .padding(HangryTokens.Spacing.card)
                ) {
                    Text(stat.label, style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary)
                    Text(stat.value, style = MaterialTheme.typography.displaySmall, color = stat.color)
                    ProgressBar(stat.fraction, stat.color, 4.dp)
                    stat.detail?.let {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(it, style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary)
                    }
                }
            }
        }
    }
    ActivityBarsCard(data, barHeight = 8.dp)
}

// endregion

// region Shared pieces

@Composable
private fun Modifier.recoveryClick(data: TodayHeroData): Modifier {
    val haptic = rememberHangryHaptics()
    return clickable(onClickLabel = stringResource(R.string.dashboard_open_recovery_details)) {
        haptic.tick()
        data.onOpenRecovery()
    }
}

@Composable
private fun Modifier.statClick(stat: HeroStat): Modifier {
    val haptic = rememberHangryHaptics()
    return clickable(onClickLabel = stringResource(R.string.dashboard_open_label, stat.label)) {
        haptic.tick()
        stat.onClick()
    }
}

@Composable
private fun recoveryDescription(data: TodayHeroData): String? = data.shownScore?.let {
    stringResource(R.string.metrics_components_a11y_recovery_score, it.toString())
}

/** Gives the big recovery number its full screen-reader label. */
@Composable
private fun ScoreNumber(data: TodayHeroData, content: @Composable () -> Unit) {
    val description = recoveryDescription(data)
    Box(
        modifier = if (description != null) {
            Modifier.clearAndSetSemantics { contentDescription = description }
        } else {
            Modifier
        }
    ) { content() }
}

@Composable
private fun stateName(data: TodayHeroData): String = stringResource(
    when {
        data.isPending -> R.string.dashboard_pending
        data.state == RecoveryState.PRIMED -> R.string.style_today_state_primed
        data.state == RecoveryState.BALANCED -> R.string.style_today_state_balanced
        data.state == RecoveryState.REBUILD -> R.string.style_today_state_rebuild
        else -> R.string.style_today_state_calibrating
    }
)

@Composable
private fun RecoveryStateBadge(data: TodayHeroData) {
    if (data.isPending) {
        Text(
            stringResource(R.string.dashboard_pending_caps),
            style = MaterialTheme.typography.labelSmall,
            color = LocalHangryTokens.current.scoreColors.buildingBaseline
        )
    } else {
        HangryStatusBadge(state = data.state)
    }
}

@Composable
private fun ActivityHeader(data: TodayHeroData) {
    val tokens = LocalHangryTokens.current
    val haptic = rememberHangryHaptics()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = stringResource(R.string.dashboard_activity),
            style = MaterialTheme.typography.titleSmall,
            color = tokens.textPrimary,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = {
                haptic.tick()
                data.onEditGoals()
            },
            modifier = Modifier.size(40.dp)
        ) {
            Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.dashboard_edit_activity_goals), tint = tokens.textMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun valueOfGoal(item: HeroActivity): String = stringResource(
    R.string.style_today_value_of_goal,
    String.format(Locale.US, "%,d", item.value),
    String.format(Locale.US, "%,d", item.goal)
)

@Composable
private fun ActivityBarsCard(data: TodayHeroData, barHeight: Dp, outlined: Boolean = false) {
    val tokens = LocalHangryTokens.current
    HangryCard(modifier = Modifier.fillMaxWidth()) {
        ActivityHeader(data)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            data.activity.forEach { item ->
                Column(modifier = Modifier.semantics(mergeDescendants = true) {}) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(item.label, style = MaterialTheme.typography.labelMedium, color = tokens.textSecondary, modifier = Modifier.weight(1f))
                        Text(valueOfGoal(item), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                        Spacer(modifier = Modifier.width(HangryTokens.Spacing.s))
                        Text(
                            stringResource(R.string.dashboard_widget_percent, item.percent),
                            style = MaterialTheme.typography.labelMedium,
                            color = item.color,
                            textAlign = TextAlign.End,
                            modifier = Modifier.widthIn(min = 40.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    ProgressBar(item.progress, item.color, barHeight, outlined)
                }
            }
        }
    }
}

@Composable
private fun ProgressBar(fraction: Float, color: Color, height: Dp, outlined: Boolean = false) {
    val shape = RoundedCornerShape(height / 2)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color, shape)
        )
        // Drawn last so the fill never covers the outline.
        if (outlined) Box(modifier = Modifier.matchParentSize().border(1.5.dp, StickerInk, shape))
    }
}

// endregion
