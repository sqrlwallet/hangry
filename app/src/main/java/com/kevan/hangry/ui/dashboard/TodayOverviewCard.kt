package com.kevan.hangry.ui.dashboard

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kevan.hangry.R
import com.kevan.hangry.data.prefs.AppStyle
import com.kevan.hangry.domain.calculation.HangryStrainCalculator
import com.kevan.hangry.domain.model.RecoveryState
import com.kevan.hangry.ui.coach.DashExpression
import com.kevan.hangry.ui.coach.DashMood
import com.kevan.hangry.ui.coach.dashMood
import com.kevan.hangry.ui.components.AnimatedMetricText
import com.kevan.hangry.ui.components.EditActivityGoalsDialog
import com.kevan.hangry.ui.components.HangryCard
import com.kevan.hangry.ui.components.HangryRingGauge
import com.kevan.hangry.ui.components.HangryStatusBadge
import com.kevan.hangry.ui.theme.HangryTokens
import com.kevan.hangry.ui.theme.LocalHangryTokens
import java.util.Locale
import kotlin.math.roundToInt
import com.kevan.hangry.ui.components.rememberHangryHaptics

private val DashboardUiState.recoveryState: RecoveryState
    get() = recoveryScore?.state?.let { runCatching { RecoveryState.valueOf(it) }.getOrNull() }
        ?: RecoveryState.BUILDING_BASELINE

/**
 * The top of Today in one card: recovery score, last night's sleep and today's strain, with
 * activity (active calories, steps, active time) underneath.
 */
@Composable
fun TodayOverviewCard(
    uiState: DashboardUiState,
    onOpenRecovery: () -> Unit,
    onOpenSleep: () -> Unit,
    onOpenWorkouts: () -> Unit,
    onSaveActivityGoals: (steps: Long, calories: Int, activeMinutes: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalHangryTokens.current
    val haptic = rememberHangryHaptics()
    val isPending = uiState.isPendingSleepData
    val state = uiState.recoveryState
    val score = uiState.recoveryScore?.score
    val scoreColor = when {
        isPending -> tokens.scoreColors.buildingBaseline
        state == RecoveryState.PRIMED -> tokens.scoreColors.primed
        state == RecoveryState.BALANCED -> tokens.scoreColors.balanced
        state == RecoveryState.REBUILD -> tokens.scoreColors.rebuild
        else -> tokens.scoreColors.buildingBaseline
    }
    var showGoalDialog by remember { mutableStateOf(false) }

    val sleepMin = uiState.dailySummary?.sleepDurationMinutes?.takeIf { it > 0 }
    val sleepScore = uiState.sleepAnalysis?.sleepScore ?: uiState.dailySummary?.sleepScore
    val sleepValue = when {
        isPending -> stringResource(R.string.dashboard_pending)
        sleepScore != null && sleepMin != null -> stringResource(R.string.dashboard_score_out_of_100, sleepScore)
        sleepMin != null -> stringResource(R.string.dashboard_hours_minutes, sleepMin / 60, sleepMin % 60)
        else -> "—"
    }
    val scoredSleep = sleepScore?.takeIf { !isPending && sleepMin != null }
    val sleep = HeroStat(
        label = stringResource(R.string.dashboard_sleep_score),
        value = sleepValue,
        detail = when {
            isPending -> stringResource(R.string.dashboard_log_last_nights_sleep)
            sleepMin != null -> uiState.sleepAnalysis?.sleepPerformancePercentage
                ?.let { stringResource(R.string.dashboard_sleep_asleep_with_need, sleepMin / 60, sleepMin % 60, it) }
                ?: stringResource(R.string.dashboard_sleep_asleep, sleepMin / 60, sleepMin % 60)
            else -> null
        },
        fraction = (scoredSleep ?: 0) / 100f,
        shortValue = if (isPending) "--" else scoredSleep?.toString() ?: sleepValue,
        color = tokens.chartColors.sleep,
        onClick = onOpenSleep
    )

    val dayStrain = uiState.dailySummary?.dayStrain?.coerceIn(0.0, HangryStrainCalculator.MAX_STRAIN)
    val target = uiState.strainRecommendation
    val isToday = uiState.selectedDate == java.time.LocalDate.now()
    // Yesterday's finished number leads; today keeps building until midnight.
    val leadStrain = if (isToday) {
        uiState.previousDayStrain?.coerceIn(0.0, HangryStrainCalculator.MAX_STRAIN)
    } else {
        dayStrain
    }
    val strainValue = leadStrain?.let { String.format(Locale.US, "%.1f", it) } ?: "—"
    val strain = HeroStat(
        label = stringResource(if (isToday) R.string.dashboard_yesterdays_strain else R.string.dashboard_strain),
        value = strainValue,
        detail = if (isToday) {
            target?.let {
                stringResource(
                    R.string.dashboard_strain_today_so_far_with_target,
                    String.format(Locale.US, "%.1f", dayStrain ?: 0.0),
                    String.format(Locale.US, "%.1f", it.targetLow),
                    String.format(Locale.US, "%.1f", it.targetHigh)
                )
            } ?: stringResource(R.string.dashboard_strain_today_so_far, String.format(Locale.US, "%.1f", dayStrain ?: 0.0))
        } else if (dayStrain != null) {
            stringResource(R.string.dashboard_strain_final_for_day)
        } else {
            null
        },
        fraction = ((leadStrain ?: 0.0) / HangryStrainCalculator.MAX_STRAIN).toFloat(),
        shortValue = strainValue,
        color = tokens.chartColors.trainingLoad,
        onClick = onOpenWorkouts
    )

    val activity = listOf(
        HeroActivity(
            label = stringResource(R.string.dashboard_active_kcal),
            value = uiState.todayActiveCalories.roundToInt(),
            goal = uiState.dailyActiveCaloriesGoal,
            color = tokens.chartColors.activeCalories
        ),
        HeroActivity(
            label = stringResource(R.string.dashboard_steps),
            value = (uiState.dailySummary?.steps ?: 0L).toInt(),
            goal = uiState.dailyStepGoal.toInt(),
            color = tokens.chartColors.steps
        ),
        HeroActivity(
            label = stringResource(R.string.dashboard_active_min),
            value = uiState.todayActiveMinutes,
            goal = uiState.dailyActivityMinutesGoal,
            color = tokens.chartColors.hrv
        )
    )

    if (tokens.style != AppStyle.CLASSIC) {
        TodayHeroStyled(
            style = tokens.style,
            data = TodayHeroData(
                isPending = isPending,
                state = state,
                score = score,
                scoreColor = scoreColor,
                sleep = sleep,
                strain = strain,
                activity = activity,
                onOpenRecovery = onOpenRecovery,
                onEditGoals = { showGoalDialog = true }
            ),
            modifier = modifier
        )
    } else {
        HangryCard(
            modifier = modifier.fillMaxWidth(),
            cornerRadius = HangryTokens.CornerRadii.large,
            contentPadding = HangryTokens.Spacing.m
        ) {
            // Recovery, sleep and strain
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClickLabel = stringResource(R.string.dashboard_open_recovery_details)) {
                            haptic.tick()
                            onOpenRecovery()
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    HangryRingGauge(
                        progress = if (isPending) 0f else (score ?: 0) / 100f,
                        color = scoreColor,
                        modifier = Modifier.size(96.dp),
                        strokeWidth = 9.dp,
                        contentDescription = if (isPending) null else score?.let {
                            stringResource(R.string.metrics_components_a11y_recovery_score, it.toString())
                        }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AnimatedMetricText(
                                value = if (isPending) null else score,
                                placeholder = "--",
                                style = MaterialTheme.typography.headlineLarge,
                                color = scoreColor
                            )
                            Text(
                                text = stringResource(R.string.recovery_score_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.textMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (isPending) {
                        Text(stringResource(R.string.dashboard_pending_caps), style = MaterialTheme.typography.labelSmall, color = tokens.scoreColors.buildingBaseline)
                    } else {
                        HangryStatusBadge(state = state)
                    }
                }

                Spacer(modifier = Modifier.width(HangryTokens.Spacing.m))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OverviewStat(sleep)
                    OverviewStat(strain)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(top = HangryTokens.Spacing.s + 4.dp, bottom = 4.dp), color = tokens.cardBorder)

            // Activity
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.dashboard_activity),
                    style = MaterialTheme.typography.labelMedium,
                    color = tokens.textMuted,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        haptic.tick()
                        showGoalDialog = true
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.dashboard_edit_activity_goals), tint = tokens.textMuted, modifier = Modifier.size(16.dp))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                activity.forEach { ActivityMini(it, modifier = Modifier.weight(1f)) }
            }
        }
    }

    if (showGoalDialog) {
        EditActivityGoalsDialog(
            initialStepGoal = uiState.dailyStepGoal,
            initialCaloriesGoal = uiState.dailyActiveCaloriesGoal,
            initialActiveMinutesGoal = uiState.dailyActivityMinutesGoal,
            onDismiss = { showGoalDialog = false },
            onSave = { s, c, m ->
                onSaveActivityGoals(s, c, m)
                showGoalDialog = false
            }
        )
    }
}

@Composable
private fun OverviewStat(stat: HeroStat) {
    val tokens = LocalHangryTokens.current
    val haptic = rememberHangryHaptics()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClickLabel = stringResource(R.string.dashboard_open_label, stat.label)) {
                haptic.tick()
                stat.onClick()
            }
            .padding(vertical = 2.dp)
    ) {
        Text(stat.label, style = MaterialTheme.typography.labelMedium, color = tokens.textMuted)
        Text(stat.value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold, color = stat.color)
        stat.detail?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = tokens.textSecondary) }
    }
}

@Composable
private fun ActivityMini(item: HeroActivity, modifier: Modifier = Modifier) {
    val tokens = LocalHangryTokens.current
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        HangryRingGauge(progress = item.progress, color = item.color, modifier = Modifier.size(44.dp), strokeWidth = 5.dp) {
            AnimatedMetricText(
                value = item.percent,
                format = { "$it%" },
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = item.color
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = String.format(Locale.US, "%,d", item.value),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = tokens.textPrimary
        )
        Text(
            text = stringResource(R.string.dashboard_activity_label_goal, item.label, String.format(Locale.US, "%,d", item.goal)),
            style = MaterialTheme.typography.labelSmall,
            color = tokens.textMuted,
            maxLines = 1
        )
    }
}

/**
 * Today's advice, from the recovery score: Dash's read on the day, why the score is what it
 * is, and how hard to push.
 */
@Composable
fun DailyBriefingCard(uiState: DashboardUiState, modifier: Modifier = Modifier) {
    val tokens = LocalHangryTokens.current
    val isPending = uiState.isPendingSleepData
    val state = uiState.recoveryState
    val scoreEntity = uiState.recoveryScore

    val headline = when {
        isPending -> stringResource(R.string.dashboard_briefing_headline_pending)
        state == RecoveryState.PRIMED -> stringResource(R.string.dashboard_briefing_headline_primed)
        state == RecoveryState.BALANCED -> stringResource(R.string.dashboard_briefing_headline_balanced)
        state == RecoveryState.REBUILD -> stringResource(R.string.dashboard_briefing_headline_rebuild)
        else -> stringResource(R.string.dashboard_briefing_headline_baseline)
    }
    val advice = when {
        isPending -> stringResource(R.string.dashboard_briefing_advice_pending)
        else -> scoreEntity?.supportiveAdvice ?: stringResource(R.string.recovery_advice_building_baseline)
    }
    val positive = scoreEntity?.positiveContributors?.split("|")?.filter { it.isNotBlank() }.orEmpty()
    val negative = scoreEntity?.negativeContributors?.split("|")?.filter { it.isNotBlank() }.orEmpty()
    val drivers = if (isPending) emptyList() else positive.map { true to it } + negative.map { false to it }
    HangryCard(modifier = modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            DashExpression(
                mood = if (isPending) DashMood.SLEEPY else state.dashMood(),
                size = 44.dp,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(HangryTokens.Spacing.s + 4.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.dashboard_daily_briefing), style = MaterialTheme.typography.labelMedium, color = tokens.textMuted)
                Text(headline, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                Spacer(modifier = Modifier.height(2.dp))
                Text(advice, style = MaterialTheme.typography.bodySmall, color = tokens.textSecondary)
            }
        }
        if (drivers.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            val shown = drivers.take(MAX_BRIEFING_DRIVERS)
            shown.forEach { (good, text) ->
                Text(
                    text = stringResource(R.string.dashboard_bullet_item, text),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (good) tokens.scoreColors.primed else tokens.scoreColors.rebuild
                )
            }
            val hidden = drivers.size - shown.size
            if (hidden > 0) {
                Text(if (hidden > 1) stringResource(R.string.dashboard_briefing_more_factors, hidden) else stringResource(R.string.dashboard_briefing_more_factor, hidden), style = MaterialTheme.typography.labelSmall, color = tokens.textMuted)
            }
        }
    }
}

private const val MAX_BRIEFING_DRIVERS = 3
