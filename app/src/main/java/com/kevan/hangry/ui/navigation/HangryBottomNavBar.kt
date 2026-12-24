package com.kevan.hangry.ui.navigation

import com.kevan.hangry.ui.components.StickerSelectedYellow
import com.kevan.hangry.ui.components.chromeHardShadow
import com.kevan.hangry.data.prefs.AppStyle
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.kevan.hangry.R
import com.kevan.hangry.ui.theme.HangryMotion
import com.kevan.hangry.ui.theme.LocalHangryTokens
import com.kevan.hangry.ui.components.rememberHangryHaptics

sealed class BottomNavDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    data object Today : BottomNavDestination(
        route = Screen.Dashboard.route,
        labelRes = R.string.body_nav_today,
        selectedIcon = Icons.Filled.Dashboard,
        unselectedIcon = Icons.Outlined.Dashboard
    )

    data object Nutrition : BottomNavDestination(
        route = Screen.Nutrition.route,
        labelRes = R.string.body_nav_nutrition,
        selectedIcon = Icons.Filled.Restaurant,
        unselectedIcon = Icons.Outlined.Restaurant
    )

    data object AiCoach : BottomNavDestination(
        route = Screen.AiCoach.route,
        labelRes = R.string.body_nav_ask_dash,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome
    )

    data object Workouts : BottomNavDestination(
        route = Screen.Training.route,
        labelRes = R.string.body_nav_workouts,
        selectedIcon = Icons.Filled.FitnessCenter,
        unselectedIcon = Icons.Outlined.FitnessCenter
    )

    /** Trends, posture, body fat and everything else that isn't its own tab. */
    data object More : BottomNavDestination(
        route = Screen.More.route,
        labelRes = R.string.body_nav_more,
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView
    )

    companion object {
        val entries = listOf(Today, Nutrition, AiCoach, Workouts, More)
        val routeSet = entries.map { it.route }.toSet()
    }
}

/** Height of the floating dock itself, plus its top and bottom margins. */
private val DOCK_HEIGHT = 60.dp
private val DOCK_MARGINS = 10.dp

/**
 * How much room the floating dock covers at the bottom of the screen right now: the dock plus
 * the system navigation bar on tab screens, zero where the dock is hidden (other screens, or
 * while the keyboard is up). Tab screens pad their scrolling content by this much so the last
 * item can scroll clear of the dock, while everything else shows through behind it.
 */
val LocalDockInset = compositionLocalOf { 0.dp }

class TabReselectionBus {
    val events = kotlinx.coroutines.flow.MutableSharedFlow<String>(extraBufferCapacity = 1)
    fun notifyReselect(route: String) {
        events.tryEmit(route)
    }
}

val LocalTabReselectionBus = androidx.compose.runtime.staticCompositionLocalOf { TabReselectionBus() }

@Composable
fun rememberDockInset(currentRoute: String?): Dp {
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val navBar = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    return if (currentRoute in BottomNavDestination.routeSet && !imeVisible) DOCK_HEIGHT + DOCK_MARGINS + navBar else 0.dp
}

/**
 * Luxury Floating Dock Bottom Navigation Bar.
 *
 * Designed with a floating capsule geometry, frosted obsidian glass aesthetic,
 * luminous hairline chamfer gradient border, and tactile spring interactions.
 * Automatically clears system navigation bar insets and smoothly hides on keyboard entry.
 */
@Composable
fun HangryBottomNavBar(
    currentRoute: String?,
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val haptic = rememberHangryHaptics()
    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val isVisible = currentRoute in BottomNavDestination.routeSet && !isImeVisible

    AnimatedVisibility(
        visible = isVisible,
        modifier = modifier,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = HangryMotion.standardSpring()
        ) + fadeIn(tween(HangryMotion.medium)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(HangryMotion.fast)
        ) + fadeOut(tween(HangryMotion.fast))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 8.dp, top = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            val tokens = LocalHangryTokens.current
            val isClassic = tokens.style == AppStyle.CLASSIC
            val dockRadius = when (tokens.style) {
                AppStyle.VOLT -> 8.dp
                AppStyle.HEALTH -> 20.dp
                else -> 32.dp
            }
            Surface(
                shape = RoundedCornerShape(dockRadius),
                color = if (isClassic) tokens.glassSurface else tokens.cardBackground,
                tonalElevation = if (isClassic) 8.dp else 0.dp,
                shadowElevation = if (isClassic) 18.dp else 0.dp,
                border = when {
                    isClassic -> BorderStroke(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                tokens.edgeHighlight.copy(alpha = tokens.edgeHighlight.alpha * 1.6f),
                                tokens.edgeHighlight.copy(alpha = tokens.edgeHighlight.alpha * 0.4f)
                            )
                        )
                    )
                    tokens.style == AppStyle.STICKER -> BorderStroke(tokens.cardBorderWidth, tokens.cardBorder)
                    else -> BorderStroke(1.dp, tokens.cardBorder)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(DOCK_HEIGHT)
                    .chromeHardShadow(dockRadius)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                ) {
                    val tabs = BottomNavDestination.entries
                    SlidingTabIndicator(
                        selectedIndex = tabs.indexOfFirst { it.route == currentRoute },
                        itemWidth = maxWidth / tabs.size,
                        itemHeight = maxHeight
                    )
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val reselectionBus = LocalTabReselectionBus.current
                        tabs.forEach { destination ->
                            val selected = currentRoute == destination.route

                            FloatingNavItem(
                                destination = destination,
                                selected = selected,
                                onClick = {
                                    haptic.tick()
                                    if (!selected) {
                                        navController.navigateToTab(destination.route)
                                    } else {
                                        reselectionBus.notifyReselect(destination.route)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * The soft brand-blue capsule behind the selected tab. One capsule that slides between tabs,
 * rather than one per tab fading in and out, so a switch reads as movement rather than a blink.
 */
@Composable
private fun BoxScope.SlidingTabIndicator(selectedIndex: Int, itemWidth: Dp, itemHeight: Dp) {
    val classicDock = LocalHangryTokens.current.style == AppStyle.CLASSIC
    // Stay on the last tab while the dock slides away for a non-tab screen.
    var shownIndex by remember { mutableIntStateOf(selectedIndex.coerceAtLeast(0)) }
    if (selectedIndex >= 0) shownIndex = selectedIndex
    val offset by animateDpAsState(
        targetValue = itemWidth * shownIndex,
        animationSpec = HangryMotion.snappy(),
        label = "nav_indicator_offset"
    )
    val primary = MaterialTheme.colorScheme.primary
    val tokens = LocalHangryTokens.current
    // Health marks the selected tab with colour alone.
    if (tokens.style == AppStyle.HEALTH) return
    val shape = RoundedCornerShape(if (tokens.style == AppStyle.VOLT) 6.dp else 18.dp)
    val look = when (tokens.style) {
        AppStyle.STICKER -> Modifier.background(StickerSelectedYellow).border(2.dp, tokens.cardBorder, shape)
        AppStyle.VOLT -> Modifier.background(primary)
        AppStyle.GRAPHITE -> Modifier.background(primary.copy(alpha = 0.12f))
        else -> Modifier
            .background(brush = Brush.verticalGradient(listOf(primary.copy(alpha = 0.14f), primary.copy(alpha = 0.06f))))
            .border(width = 1.dp, color = primary.copy(alpha = 0.24f), shape = shape)
    }
    Box(
        modifier = Modifier
            .align(Alignment.CenterStart)
            // Moved at layout time with the lambda overload, so the slide doesn't recompose the dock.
            .offset { IntOffset((offset + itemWidth * 0.04f).roundToPx(), 0) }
            .width(itemWidth * 0.92f)
            .height(if (classicDock) itemHeight * 0.86f else itemHeight)
            .clip(shape)
            .then(look)
    )
}

@Composable
private fun RowScope.FloatingNavItem(
    destination: BottomNavDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    val label = stringResource(destination.labelRes)
    val animatedScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1.0f,
        animationSpec = HangryMotion.bouncy(),
        label = "nav_scale_${destination.route}"
    )

    // What sits on the selected pill: ink on Sticker's yellow, black on Volt's lime.
    val selectedColor = when (LocalHangryTokens.current.style) {
        AppStyle.STICKER -> MaterialTheme.colorScheme.onSurface
        AppStyle.VOLT -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.primary
    }

    val iconTint by animateColorAsState(
        targetValue = if (selected) selectedColor else LocalHangryTokens.current.textMuted,
        animationSpec = tween(durationMillis = HangryMotion.fast),
        label = "nav_icon_tint_${destination.route}"
    )

    val textColor by animateColorAsState(
        targetValue = if (selected) selectedColor else LocalHangryTokens.current.textMuted,
        animationSpec = tween(durationMillis = HangryMotion.fast),
        label = "nav_text_tint_${destination.route}"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .semantics {
                role = Role.Tab
                this.selected = selected
                contentDescription = label
            },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = animatedScale
                    scaleY = animatedScale
                }
                .padding(vertical = 2.dp)
        ) {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(23.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = textColor,
                maxLines = 1
            )
        }
    }
}
