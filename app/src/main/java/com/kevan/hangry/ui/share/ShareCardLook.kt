package com.kevan.hangry.ui.share

import androidx.annotation.ColorInt
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.Dp
import com.kevan.hangry.data.prefs.AppStyle
import com.kevan.hangry.ui.fasting.FastingColor
import com.kevan.hangry.ui.theme.AzureRadiance
import com.kevan.hangry.ui.theme.BackgroundDark
import com.kevan.hangry.ui.theme.BlueRibbonLight
import com.kevan.hangry.ui.theme.Cream
import com.kevan.hangry.ui.theme.GreenHaze
import com.kevan.hangry.ui.theme.Pumpkin
import com.kevan.hangry.ui.theme.Supernova
import com.kevan.hangry.ui.theme.SurfaceVariantDark
import com.kevan.hangry.ui.theme.TextMutedDark
import com.kevan.hangry.ui.theme.TextSecondaryDark
import com.kevan.hangry.ui.theme.paletteFor

/** Card pixels per dp of the app's shapes: the 1080px card is roughly a phone screen wide. */
private const val PX_PER_DP = 2.5f

/** The colours and shapes [ShareCardRenderer] paints with, for one [AppStyle]. */
internal class ShareCardLook(
    @ColorInt val backgroundTop: Int,
    @ColorInt val backgroundBottom: Int,
    /** Headline, brand and baseline marks. */
    @ColorInt val ink: Int,
    /** Date, message and stat labels. */
    @ColorInt val sub: Int,
    /** Chart axis and footer link. */
    @ColorInt val muted: Int,
    @ColorInt val tile: Int,
    @ColorInt val footer: Int,
    val tileRadius: Float,
    /** Solid border round tiles, footer, panel and bars; 0 for none. */
    val outlineWidth: Float = 0f,
    @ColorInt val outline: Int = 0,
    /** Offset of the solid shadow under tiles, footer and panel; 0 for none. */
    val shadow: Float = 0f,
    /** A card behind the chart, like the app's chart cards. */
    val chartPanel: Boolean = false,
    /** Tile borders tinted with the stat's own colour. */
    val tintedTileBorder: Boolean = false,
    val gradientBars: Boolean = false,
    val maxBarRadius: Float = 14f,
    /** Headline and big numbers in the condensed bold italic face. */
    val condensed: Boolean = false,
    /** Turns a card's colour (picked for a dark background) into this style's equivalent. */
    val color: (Int) -> Int = { it }
) {
    companion object {
        fun of(style: AppStyle): ShareCardLook {
            val palette = paletteFor(style) ?: return classic()
            val colors = palette.colors
            val tokens = palette.tokens
            val ink = colors.onSurface.toArgb()
            val sub = colors.onSurfaceVariant.toArgb()
            val card = colors.surface.toArgb()
            val good = tokens.scoreColors.primed.toArgb()
            val gold = tokens.scoreColors.balanced.toArgb()
            val warn = tokens.scoreColors.rebuild.toArgb()
            val blue = tokens.chartColors.sleep.toArgb()
            val purple = tokens.macroColors.fiber.toArgb()
            val equivalents = mapOf(
                GreenHaze.toArgb() to good,
                Supernova.toArgb() to gold,
                Pumpkin.toArgb() to warn,
                AzureRadiance.toArgb() to blue,
                BlueRibbonLight.toArgb() to blue,
                FastingColor.toArgb() to purple,
                TextMutedDark.toArgb() to sub
            )
            val px = { dp: Dp -> dp.value * PX_PER_DP }
            val background = colors.background.toArgb()
            return ShareCardLook(
                backgroundTop = background,
                backgroundBottom = background,
                ink = ink,
                sub = sub,
                muted = sub,
                tile = card,
                footer = card,
                tileRadius = tokens.cardRadius?.let(px) ?: 40f,
                outlineWidth = px(tokens.cardBorderWidth),
                outline = tokens.cardBorder.toArgb(),
                shadow = px(tokens.hardShadow),
                chartPanel = true,
                maxBarRadius = if (style == AppStyle.VOLT) 4f else 14f,
                condensed = style == AppStyle.VOLT,
                color = { equivalents[it] ?: it }
            )
        }

        /** The original card: always dark, whichever theme the phone is in. */
        private fun classic() = ShareCardLook(
            backgroundTop = 0xFF2B2630.toInt(),
            backgroundBottom = BackgroundDark.toArgb(),
            ink = Cream.toArgb(),
            sub = TextSecondaryDark.toArgb(),
            muted = TextMutedDark.toArgb(),
            tile = SurfaceVariantDark.copy(alpha = 0xD9 / 255f).toArgb(),
            footer = SurfaceVariantDark.copy(alpha = 0xB3 / 255f).toArgb(),
            tileRadius = 40f,
            tintedTileBorder = true,
            gradientBars = true
        )
    }
}
