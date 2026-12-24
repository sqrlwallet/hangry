package com.kevan.hangry.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.kevan.hangry.R
import com.kevan.hangry.data.prefs.AppStyle
import com.kevan.hangry.data.prefs.ThemeMode
import com.kevan.hangry.data.prefs.ThemePrefs
import com.kevan.hangry.ui.theme.BackgroundDark
import com.kevan.hangry.ui.theme.BackgroundLight
import com.kevan.hangry.ui.theme.DarkHangryTokens
import com.kevan.hangry.ui.theme.HangryTokens
import com.kevan.hangry.ui.theme.LightHangryTokens
import com.kevan.hangry.ui.theme.LocalHangryTokens
import com.kevan.hangry.ui.theme.paletteFor
import com.kevan.hangry.ui.widget.HangryWidgetUpdater

@Composable
internal fun AppearanceSection() {
    val context = LocalContext.current
    val currentMode = ThemePrefs.themeMode(context)
    val currentStyle = ThemePrefs.appStyle(context)
    val styleLabels = mapOf(
        AppStyle.CLASSIC to stringResource(R.string.style_picker_classic),
        AppStyle.STICKER to stringResource(R.string.style_picker_sticker),
        AppStyle.GRAPHITE to stringResource(R.string.style_picker_graphite),
        AppStyle.HEALTH to stringResource(R.string.style_picker_health),
        AppStyle.VOLT to stringResource(R.string.style_picker_volt)
    )

    val modeLabels = mapOf(
        ThemeMode.SYSTEM to stringResource(R.string.settings_appearance_theme_system),
        ThemeMode.DARK to stringResource(R.string.settings_appearance_theme_dark),
        ThemeMode.LIGHT to stringResource(R.string.settings_appearance_theme_light)
    )

    SettingsCollapsibleSection(
        title = stringResource(R.string.settings_appearance_title),
        summary = if (currentStyle == AppStyle.CLASSIC) {
            stringResource(
                R.string.style_picker_summary_classic,
                styleLabels.getValue(currentStyle),
                modeLabels.getValue(currentMode)
            )
        } else {
            stringResource(R.string.style_picker_summary, styleLabels.getValue(currentStyle))
        },
        icon = Icons.Default.Palette
    ) {
        StylePicker(
            labels = styleLabels,
            selected = currentStyle,
            classicDark = when (currentMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
            },
            onSelect = {
                if (it != currentStyle) {
                    ThemePrefs.setAppStyle(context, it)
                    HangryWidgetUpdater.updateAllWidgets(context)
                }
            }
        )
        // Only Classic follows light/dark; every other style has a fixed appearance.
        if (currentStyle == AppStyle.CLASSIC) {
            Spacer(modifier = Modifier.height(HangryTokens.Spacing.m))
            ThemeChoiceRow(
                icon = Icons.Default.DarkMode,
                title = stringResource(R.string.settings_appearance_theme_title),
                options = modeLabels,
                selected = currentMode,
                onSelect = { ThemePrefs.setThemeMode(context, it) }
            )
        }
    }
}

/** One full-width row per style, so names never truncate on a narrow phone. */
@Composable
private fun StylePicker(
    labels: Map<AppStyle, String>,
    selected: AppStyle,
    classicDark: Boolean,
    onSelect: (AppStyle) -> Unit
) {
    val tokens = LocalHangryTokens.current
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier.selectableGroup(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEach { (style, label) ->
            val isSelected = style == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(shape)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else tokens.cardBorder,
                        shape = shape
                    )
                    .selectable(selected = isSelected, role = Role.RadioButton) { onSelect(style) }
                    .padding(horizontal = HangryTokens.Spacing.m, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StyleSwatch(style, classicDark)
                Spacer(modifier = Modifier.width(HangryTokens.Spacing.m))
                Text(
                    label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = tokens.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                RadioButton(selected = isSelected, onClick = null)
            }
        }
    }
}

/** A tiny screen in the style's own colours: its background, a card and the accent. Decorative. */
@Composable
private fun StyleSwatch(style: AppStyle, classicDark: Boolean) {
    val palette = paletteFor(style)
    val swatch = palette?.tokens ?: if (classicDark) DarkHangryTokens else LightHangryTokens
    val background = palette?.colors?.background ?: if (classicDark) BackgroundDark else BackgroundLight
    val outline = LocalHangryTokens.current.cardBorder
    val cardShape = RoundedCornerShape(6.dp)
    Box(
        modifier = Modifier
            .size(width = 56.dp, height = 40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .border(1.dp, outline, RoundedCornerShape(8.dp))
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .clip(cardShape)
                .background(swatch.cardBackground)
                .border(1.dp, swatch.cardBorder, cardShape)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(swatch.cta.first()))
            Box(Modifier.width(14.dp).height(4.dp).clip(CircleShape).background(swatch.textPrimary))
        }
    }
}

@Composable
private fun ThemeChoiceRow(
    icon: ImageVector,
    title: String,
    options: Map<ThemeMode, String>,
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit
) {
    val tokens = LocalHangryTokens.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tokens.textSecondary, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(HangryTokens.Spacing.m))
        Text(title, style = MaterialTheme.typography.bodyLarge, color = tokens.textPrimary, modifier = Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            options.forEach { (mode, label) ->
                FilterChip(selected = mode == selected, onClick = { onSelect(mode) }, label = { Text(label) })
            }
        }
    }
}
