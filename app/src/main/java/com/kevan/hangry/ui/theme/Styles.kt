package com.kevan.hangry.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kevan.hangry.data.prefs.AppStyle

/** Everything a style needs: Material colours, Hangry's own tokens and the type scale. */
class StylePalette(val colors: ColorScheme, val tokens: HangryCustomTokens, val typography: Typography = Typography)

/** The handful of colours each style is built from. */
private data class Inks(
    val background: Color,
    val card: Color,
    val ink: Color,
    val sub: Color,
    val track: Color,
    val outline: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val good: Color,
    val warn: Color,
    val gold: Color,
    val blue: Color,
    val purple: Color
)

private fun tint(color: Color, over: Color) = androidx.compose.ui.graphics.lerp(over, color, 0.16f)

private fun palette(style: AppStyle, dark: Boolean, c: Inks, typography: Typography = Typography, shape: HangryCustomTokens.() -> HangryCustomTokens): StylePalette {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    val error = if (dark) Color(0xFFFF8A80) else Color(0xFFC62828)
    val colors = base.copy(
        primary = c.primary, onPrimary = c.onPrimary,
        primaryContainer = c.primaryContainer, onPrimaryContainer = c.ink,
        secondary = c.warn, onSecondary = c.background,
        secondaryContainer = tint(c.warn, c.card), onSecondaryContainer = c.ink,
        tertiary = c.good, onTertiary = c.background,
        tertiaryContainer = tint(c.good, c.card), onTertiaryContainer = c.ink,
        error = error, onError = c.background,
        errorContainer = tint(error, c.card), onErrorContainer = c.ink,
        background = c.background, onBackground = c.ink,
        surface = c.card, onSurface = c.ink,
        surfaceVariant = c.track, onSurfaceVariant = c.sub,
        surfaceTint = Color.Transparent,
        surfaceContainerLowest = c.card, surfaceContainerLow = c.card, surfaceContainer = c.card,
        surfaceContainerHigh = c.card, surfaceContainerHighest = c.track,
        inverseSurface = c.ink, inverseOnSurface = c.card, inversePrimary = c.primaryContainer,
        outline = c.sub, outlineVariant = c.outline
    )
    val tokens = HangryCustomTokens(
        scoreColors = ScoreStateColors(
            primed = c.good, primedContainer = tint(c.good, c.card),
            balanced = c.gold, balancedContainer = tint(c.gold, c.card),
            rebuild = c.warn, rebuildContainer = tint(c.warn, c.card),
            buildingBaseline = c.sub, buildingBaselineContainer = c.track
        ),
        chartColors = ChartMetricColors(
            sleep = c.blue, hrv = c.good, restingHeartRate = c.ink, trainingLoad = c.warn, steps = c.blue,
            sleepDeep = if (dark) Color(0xFF0C6FF9) else Color(0xFF0A5BD1),
            sleepRem = if (dark) Color(0xFF00A4FF) else Color(0xFF0086D1),
            sleepLight = if (dark) Color(0xFF7DBBFF) else Color(0xFF4F93DD),
            sleepAwake = c.warn,
            zones = if (dark) DarkChartMetricColors.zones else LightChartMetricColors.zones
        ),
        macroColors = MacroNutrientColors(
            protein = c.blue, carbs = c.good, fat = c.gold, fiber = c.purple, calories = c.warn, water = c.blue
        ),
        cardBackground = c.card,
        cardBorder = c.outline,
        textPrimary = c.ink,
        textSecondary = c.sub,
        textMuted = c.sub,
        brandAccent = c.warn,
        brandAccentContainer = tint(c.warn, c.card),
        glassSurface = c.card.copy(alpha = 0.96f),
        edgeHighlight = c.ink.copy(alpha = 0.08f),
        style = style,
        isDark = dark,
        cta = listOf(c.primary, c.primary),
        onCta = c.onPrimary
    )
    return StylePalette(colors, tokens.shape(), typography)
}

private val Graphite = palette(
    AppStyle.GRAPHITE, dark = true,
    Inks(
        background = Color(0xFF0E0F12), card = Color(0xFF1A1C21), ink = Color(0xFFF4F4F5), sub = Color(0xFFA0A3AD),
        track = Color(0xFF2A2D34), outline = Color(0xFF2A2D34),
        primary = Color(0xFFE8C27A), onPrimary = Color(0xFF1D1606), primaryContainer = Color(0xFF3A3121),
        good = Color(0xFF7BD8A0), warn = Color(0xFFFF9B7A), gold = Color(0xFFE8C27A), blue = Color(0xFF9CC9FF), purple = Color(0xFFC9B2FF)
    )
) { copy(cardRadius = 20.dp, cardBorderWidth = 0.dp, cardElevation = 0.dp) }

private val Health = palette(
    AppStyle.HEALTH, dark = false,
    Inks(
        background = Color(0xFFF2F2F7), card = Color.White, ink = Color.Black, sub = Color(0xFF57575E),
        track = Color(0xFFECECF1), outline = Color(0xFFD1D1D6),
        primary = Color(0xFF0066D6), onPrimary = Color.White, primaryContainer = Color(0xFFDCEBFF),
        good = Color(0xFF00763A), warn = Color(0xFFB94700), gold = Color(0xFF8A6400), blue = Color(0xFF0B63C4), purple = Color(0xFF6A43B5)
    )
) { copy(cardRadius = 14.dp, cardBorderWidth = 0.dp, cardElevation = 0.dp) }

private val StickerInk = Color(0xFF2A1A12)

private val Sticker = palette(
    AppStyle.STICKER, dark = false,
    Inks(
        background = Color(0xFFBFE6FF), card = Color.White, ink = StickerInk, sub = Color(0xFF5B463B),
        track = Color(0xFFEAF5FD), outline = StickerInk,
        primary = Color(0xFF8A3B00), onPrimary = Color.White, primaryContainer = Color(0xFFFFE066),
        good = Color(0xFF00763A), warn = Color(0xFFB4500A), gold = Color(0xFF8A6400), blue = Color(0xFF0B63C4), purple = Color(0xFF6A43B5)
    )
) { copy(cardRadius = 22.dp, cardBorderWidth = 2.5.dp, hardShadow = 4.dp, cardElevation = 0.dp, cta = listOf(Color(0xFFFF9142), Color(0xFFFF9142)), onCta = StickerInk) }

/** Volt's headings and big numbers: the phone's condensed face, bold and italic. */
@OptIn(ExperimentalTextApi::class)
private val VoltFamily = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold, FontWeight.Black)
        .map { Font(DeviceFontFamilyName("sans-serif-condensed"), weight = it, style = FontStyle.Italic) }
)

private fun TextStyle.volt() = copy(
    fontFamily = VoltFamily, fontStyle = FontStyle.Italic, fontWeight = FontWeight.Bold,
    fontSize = fontSize * 1.1f, fontFeatureSettings = "tnum"
)

private val VoltTypography = Typography.copy(
    displayLarge = Typography.displayLarge.volt(),
    displayMedium = Typography.displayMedium.volt(),
    displaySmall = Typography.displaySmall.volt(),
    headlineLarge = Typography.headlineLarge.volt(),
    headlineMedium = Typography.headlineMedium.volt(),
    headlineSmall = Typography.headlineSmall.volt(),
    titleLarge = Typography.titleLarge.volt(),
    titleMedium = Typography.titleMedium.volt()
)

private val Volt = palette(
    AppStyle.VOLT, dark = true,
    Inks(
        background = Color.Black, card = Color(0xFF141414), ink = Color.White, sub = Color(0xFFA8A8A8),
        track = Color(0xFF262626), outline = Color(0xFF2C2C2C),
        primary = Color(0xFFD7FF3F), onPrimary = Color.Black, primaryContainer = Color(0xFF2E3A0A),
        good = Color(0xFFD7FF3F), warn = Color(0xFFFF6A3D), gold = Color(0xFFFFD23F), blue = Color(0xFF62D6FF), purple = Color(0xFFC79BFF)
    ),
    VoltTypography
) { copy(cardRadius = 8.dp, cardBorderWidth = 0.dp, cardElevation = 0.dp) }

/** Null for Classic, which keeps the light and dark schemes in Theme.kt. */
fun paletteFor(style: AppStyle): StylePalette? = when (style) {
    AppStyle.CLASSIC -> null
    AppStyle.STICKER -> Sticker
    AppStyle.GRAPHITE -> Graphite
    AppStyle.HEALTH -> Health
    AppStyle.VOLT -> Volt
}
