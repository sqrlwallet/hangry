package com.kevan.hangry.ui.components

import androidx.compose.ui.graphics.Shape
import androidx.compose.foundation.border
import com.kevan.hangry.data.prefs.AppStyle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kevan.hangry.ui.theme.HangryTokens
import com.kevan.hangry.ui.theme.LocalHangryTokens
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import androidx.compose.ui.res.stringResource
import com.kevan.hangry.R

internal val StickerSelectedYellow = Color(0xFFFFE066)
private val StickerSelectedOrange = Color(0xFFFF9142)

/** The thick ink outline Sticker puts round its date bar and week strip. */
@Composable
private fun Modifier.stickerOutline(shape: Shape): Modifier {
    val tokens = LocalHangryTokens.current
    return if (tokens.style == AppStyle.STICKER) border(tokens.cardBorderWidth, tokens.cardBorder, shape) else this
}

/**
 * Reusable obsidian-styled Date Navigator Bar.
 *
 * Allows users to step backwards and forwards through daily records, open a calendar
 * date picker dialog to inspect any past date, and quickly snap back to "Today".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateNavigatorBar(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    showWeekStrip: Boolean = true,
    /** Extra buttons at the end of the bar, e.g. a screen's menu on a tab without a top bar. */
    actions: @Composable RowScope.() -> Unit = {}
) {
    val tokens = LocalHangryTokens.current
    val haptic = rememberHangryHaptics()
    // Rolls over at midnight, so "Today" never ends up labelling yesterday.
    val today = rememberToday()
    val isToday = selectedDate == today
    val isYesterday = selectedDate == today.minusDays(1)
    val canGoForward = selectedDate < today

    var showDatePicker by remember { mutableStateOf(false) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val formattedDateText = when {
        isToday -> stringResource(R.string.metrics_components_date_today_with_date, selectedDate.format(DateTimeFormatter.ofPattern("MMM d")))
        isYesterday -> stringResource(R.string.metrics_components_date_yesterday_with_date, selectedDate.format(DateTimeFormatter.ofPattern("MMM d")))
        else -> selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d"))
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pointerInput(selectedDate, today, canGoForward) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        val threshold = 50f
                        if (dragAccumulator > threshold) {
                            haptic.tick()
                            onDateSelected(selectedDate.minusDays(1))
                        } else if (dragAccumulator < -threshold && canGoForward) {
                            haptic.tick()
                            onDateSelected(selectedDate.plusDays(1))
                        }
                        dragAccumulator = 0f
                    },
                    onDragCancel = { dragAccumulator = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccumulator += dragAmount
                    }
                )
            },
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val barRadius = if (tokens.style == AppStyle.CLASSIC) 16.dp else tokens.cardRadius ?: 16.dp
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .chromeHardShadow(barRadius)
                .clip(RoundedCornerShape(barRadius))
                .background(tokens.cardBackground)
                .stickerOutline(RoundedCornerShape(barRadius))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous day button
            IconButton(
                onClick = {
                    haptic.tick()
                    onDateSelected(selectedDate.minusDays(1))
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.metrics_components_previous_day),
                    tint = tokens.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            // Date picker trigger button
            Surface(
                onClick = {
                    haptic.tick()
                    showDatePicker = true
                },
                shape = chromeShape(RoundedCornerShape(12.dp)),
                color = if (isToday) Color.Transparent
                else if (tokens.style == AppStyle.STICKER) StickerSelectedYellow
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                border = if (!isToday) chromeBorder(BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))) else null,
                modifier = Modifier.height(36.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = stringResource(R.string.metrics_components_select_date),
                        tint = if (!isToday) MaterialTheme.colorScheme.primary else tokens.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    AnimatedContent(
                        targetState = Pair(selectedDate, formattedDateText),
                        transitionSpec = {
                            if (targetState.first > initialState.first) {
                                (slideInHorizontally(animationSpec = tween(220)) { width -> width / 2 } + fadeIn(tween(220)))
                                    .togetherWith(slideOutHorizontally(animationSpec = tween(180)) { width -> -width / 2 } + fadeOut(tween(180)))
                            } else {
                                (slideInHorizontally(animationSpec = tween(220)) { width -> -width / 2 } + fadeIn(tween(220)))
                                    .togetherWith(slideOutHorizontally(animationSpec = tween(180)) { width -> width / 2 } + fadeOut(tween(180)))
                            }
                        },
                        label = "dateNavigatorText"
                    ) { (_, text) ->
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (!isToday) FontWeight.SemiBold else FontWeight.Medium
                            ),
                            color = if (!isToday) MaterialTheme.colorScheme.primary else tokens.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Today snap button (when on past date)
                AnimatedVisibility(
                    visible = !isToday,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Surface(
                        onClick = {
                            haptic.tick()
                            onDateSelected(today)
                        },
                        shape = chromeShape(RoundedCornerShape(10.dp)),
                        color = if (tokens.style == AppStyle.CLASSIC) tokens.cardBorder.copy(alpha = 0.6f) else chromeTrackColor(),
                        modifier = Modifier
                            .height(28.dp)
                            .padding(end = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = stringResource(R.string.metrics_components_jump_to_today),
                                tint = tokens.textMuted,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = stringResource(R.string.metrics_components_today),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = tokens.textSecondary
                            )
                        }
                    }
                }

                // Next day button
                IconButton(
                    onClick = {
                        if (canGoForward) {
                            haptic.tick()
                            onDateSelected(selectedDate.plusDays(1))
                        }
                    },
                    enabled = canGoForward,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.metrics_components_next_day),
                        tint = if (canGoForward) tokens.textSecondary else tokens.textMuted.copy(alpha = 0.3f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                actions()
            }
        }

        // Informative Past Date pill banner
        AnimatedVisibility(
            visible = !isToday,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                // Sticker's page is bright blue, so its banner needs a solid fill.
                color = if (tokens.style == AppStyle.STICKER) tokens.scoreColors.balancedContainer
                else tokens.scoreColors.balanced.copy(alpha = 0.10f),
                border = chromeBorder(BorderStroke(1.dp, tokens.scoreColors.balanced.copy(alpha = 0.25f))),
                shape = chromeShape(RoundedCornerShape(8.dp)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.metrics_components_viewing_date, selectedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"))),
                        style = MaterialTheme.typography.labelMedium,
                        color = tokens.scoreColors.balanced
                    )
                    Text(
                        text = stringResource(R.string.metrics_components_reset),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = tokens.scoreColors.balanced,
                        modifier = Modifier.clickable {
                            haptic.tick()
                            onDateSelected(today)
                        }
                    )
                }
            }
        }

        if (showWeekStrip) {
            WeekStrip(
                selectedDate = selectedDate,
                onDateSelected = onDateSelected,
                today = today
            )
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(selectedDate) {
            selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    // Prevent picking future dates
                    val selectedLocalDate = Instant.ofEpochMilli(utcTimeMillis)
                        .atZone(ZoneId.of("UTC"))
                        .toLocalDate()
                    return !selectedLocalDate.isAfter(today)
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val chosenDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                            onDateSelected(chosenDate)
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.metrics_components_select), color = MaterialTheme.colorScheme.primary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel), color = tokens.textSecondary)
                }
            }
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    containerColor = tokens.cardBackground,
                    titleContentColor = tokens.textPrimary,
                    headlineContentColor = tokens.textPrimary,
                    weekdayContentColor = tokens.textSecondary,
                    selectedDayContainerColor = MaterialTheme.colorScheme.primary,
                    selectedDayContentColor = MaterialTheme.colorScheme.onPrimary,
                    todayDateBorderColor = MaterialTheme.colorScheme.primary
                )
            )
        }
    }
}

/**
 * Interactive 7-day week ribbon.
 * Allows 1-tap jumping to any day this week with clear active indicator and today markers.
 */
@Composable
fun WeekStrip(
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    today: LocalDate = rememberToday(),
    modifier: Modifier = Modifier
) {
    val tokens = LocalHangryTokens.current
    val haptic = rememberHangryHaptics()
    val startOfWeek = remember(selectedDate, today) {
        if (!selectedDate.isBefore(today.minusDays(6)) && !selectedDate.isAfter(today)) {
            today.minusDays(6)
        } else {
            selectedDate.minusDays(3)
        }
    }
    val days = remember(startOfWeek) { (0L..6L).map { startOfWeek.plusDays(it) } }

    val style = tokens.style
    val stripRadius = when (style) {
        AppStyle.CLASSIC -> 14.dp
        AppStyle.VOLT -> 8.dp
        // Room for the round chips.
        AppStyle.GRAPHITE -> 28.dp
        else -> tokens.cardRadius ?: 14.dp
    }
    val chipShape = when (style) {
        AppStyle.GRAPHITE -> RoundedCornerShape(50)
        AppStyle.VOLT -> RoundedCornerShape(6.dp)
        else -> RoundedCornerShape(10.dp)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .chromeHardShadow(stripRadius)
            .clip(RoundedCornerShape(stripRadius))
            .background(tokens.cardBackground)
            .stickerOutline(RoundedCornerShape(stripRadius))
            .padding(horizontal = 4.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        days.forEach { date ->
            val isSelected = date == selectedDate
            val isToday = date == today
            val isFuture = date.isAfter(today)
            val dayInitial = date.dayOfWeek.name.take(1)
            val dayNumber = date.dayOfMonth.toString()

            val chipBg = when {
                isSelected && style == AppStyle.STICKER -> StickerSelectedOrange
                isSelected && style == AppStyle.VOLT -> MaterialTheme.colorScheme.primary
                isToday && style != AppStyle.CLASSIC -> chromeTrackColor()
                isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                isToday -> tokens.cardBorder.copy(alpha = 0.45f)
                else -> Color.Transparent
            }
            val textColor = when {
                isFuture -> tokens.textMuted.copy(alpha = 0.35f)
                isSelected && style == AppStyle.STICKER -> tokens.textPrimary
                isSelected && style == AppStyle.VOLT -> MaterialTheme.colorScheme.onPrimary
                isSelected -> MaterialTheme.colorScheme.primary
                isToday -> tokens.textPrimary
                else -> tokens.textSecondary
            }

            val animatedChipBg by animateColorAsState(targetValue = chipBg, animationSpec = tween(220), label = "weekChipBg")
            val animatedTextColor by animateColorAsState(targetValue = textColor, animationSpec = tween(220), label = "weekTextColor")

            Surface(
                onClick = {
                    if (!isFuture && !isSelected) {
                        haptic.tick()
                        onDateSelected(date)
                    }
                },
                enabled = !isFuture,
                shape = chipShape,
                color = animatedChipBg,
                border = when {
                    style == AppStyle.STICKER -> BorderStroke(if (isSelected) 2.dp else 1.5.dp, tokens.cardBorder.copy(alpha = if (isFuture) 0.3f else 1f))
                    style == AppStyle.CLASSIC && isSelected -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
                    else -> null
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = dayInitial,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                        color = animatedTextColor
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dayNumber,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = if (isSelected) FontWeight.ExtraBold else if (isToday) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = animatedTextColor
                    )
                    if (isToday && !isSelected) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(3.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}
