package com.kevan.hangry.ui.widget

import android.content.Context
import android.content.res.ColorStateList
import android.os.Build
import android.widget.RemoteViews
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.LayoutRes
import androidx.compose.ui.graphics.toArgb
import com.kevan.hangry.R
import com.kevan.hangry.data.prefs.AppStyle
import com.kevan.hangry.data.prefs.ThemePrefs
import com.kevan.hangry.ui.theme.paletteFor

/** A chosen style's widget colours, taken from the app's palette for it (ui/theme/Styles.kt). */
internal class WidgetPalette(
    val card: Int, val text: Int, val secondary: Int, val track: Int, val outline: Int,
    val accent: Int, val onAccent: Int,
    val blue: Int, val green: Int, val gold: Int, val warn: Int, val red: Int, val purple: Int,
    val surface: Drawables
) {
    class Drawables(
        @param:DrawableRes val surface: Int, @param:DrawableRes val chip: Int,
        @param:DrawableRes val button: Int, @param:DrawableRes val iconButton: Int
    )

    /** The style's colour standing in for one of Classic's widget colour resources. */
    @ColorInt
    fun color(@ColorRes classic: Int): Int = when (classic) {
        R.color.widget_surface -> card
        R.color.widget_text -> text
        R.color.widget_text_secondary -> secondary
        R.color.widget_track -> track
        R.color.widget_outline -> outline
        R.color.widget_orange -> warn
        R.color.widget_amber -> gold
        R.color.widget_green, R.color.widget_teal -> green
        R.color.widget_red -> red
        R.color.widget_blue, R.color.widget_azure, R.color.widget_sky -> blue
        R.color.widget_purple, R.color.widget_pink -> purple
        else -> text
    }

    companion object {
        /** Null for Classic, whose widgets keep their own resources. */
        fun of(style: AppStyle): WidgetPalette? {
            val palette = paletteFor(style) ?: return null
            val tokens = palette.tokens
            val drawables = when (style) {
                AppStyle.CLASSIC -> return null
                AppStyle.STICKER -> Drawables(
                    R.drawable.bg_widget_sticker_surface, R.drawable.bg_widget_sticker_chip,
                    R.drawable.bg_widget_sticker_button, R.drawable.bg_widget_sticker_icon_button
                )
                AppStyle.GRAPHITE -> Drawables(
                    R.drawable.bg_widget_graphite_surface, R.drawable.bg_widget_graphite_chip,
                    R.drawable.bg_widget_graphite_button, R.drawable.bg_widget_graphite_icon_button
                )
                AppStyle.HEALTH -> Drawables(
                    R.drawable.bg_widget_health_surface, R.drawable.bg_widget_health_chip,
                    R.drawable.bg_widget_health_button, R.drawable.bg_widget_health_icon_button
                )
                AppStyle.VOLT -> Drawables(
                    R.drawable.bg_widget_volt_surface, R.drawable.bg_widget_volt_chip,
                    R.drawable.bg_widget_volt_button, R.drawable.bg_widget_volt_icon_button
                )
            }
            return WidgetPalette(
                card = tokens.cardBackground.toArgb(),
                text = tokens.textPrimary.toArgb(),
                secondary = tokens.textSecondary.toArgb(),
                track = palette.colors.surfaceVariant.toArgb(),
                outline = palette.colors.outlineVariant.toArgb(),
                accent = tokens.cta.first().toArgb(),
                onAccent = tokens.onCta.toArgb(),
                blue = tokens.chartColors.steps.toArgb(),
                green = tokens.scoreColors.primed.toArgb(),
                gold = tokens.scoreColors.balanced.toArgb(),
                warn = tokens.scoreColors.rebuild.toArgb(),
                red = palette.colors.error.toArgb(),
                purple = tokens.macroColors.fiber.toArgb(),
                surface = drawables
            )
        }
    }
}

/**
 * Builds every widget's RemoteViews in the chosen [AppStyle]: backgrounds, text, icons and progress
 * bars, listed per layout below. Colours that code changes afterwards go through
 * [WidgetColors.setTextColor], which follows the style too.
 */
internal object WidgetStyle {

    private const val FILE = "hangry_widget_style"
    private const val KEY_STYLED = "styled"

    fun palette(context: Context): WidgetPalette? = WidgetPalette.of(ThemePrefs.appStyle(context))

    /** A colour for drawing into bitmaps: the style's version of [role], or [classic] on Classic. */
    @ColorInt
    fun color(context: Context, @ColorRes role: Int, @ColorInt classic: Int): Int = palette(context)?.color(role) ?: classic

    fun views(context: Context, @LayoutRes layout: Int): RemoteViews {
        val views = RemoteViews(context.packageName, layout)
        val palette = palette(context)
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        if (palette != null) {
            if (!prefs.getBoolean(KEY_STYLED, false)) prefs.edit().putBoolean(KEY_STYLED, true).apply()
        } else if (!prefs.getBoolean(KEY_STYLED, false)) {
            // Never styled: Classic is just the layout.
            return views
        }
        // The launcher reuses a widget's views between updates, so going back to Classic has to
        // put its own values back rather than leave the last style's behind.
        Painter(context, views, palette).paint(layout)
        return views
    }

    /** Sets one view's look; a null [palette] restores Classic. */
    private class Painter(val context: Context, val views: RemoteViews, val palette: WidgetPalette?) {

        fun surface(id: Int) = background(id, palette?.surface?.surface ?: R.drawable.bg_widget_surface)
        fun chip(id: Int) = background(id, palette?.surface?.chip ?: R.drawable.bg_widget_chip)
        fun button(id: Int) = background(id, palette?.surface?.button ?: R.drawable.bg_widget_button)
        fun iconButton(id: Int) = background(id, palette?.surface?.iconButton ?: R.drawable.bg_widget_icon_button)
        fun divider(id: Int) {
            if (palette != null) views.setInt(id, "setBackgroundColor", palette.outline)
            else background(id, R.color.widget_outline)
        }

        fun text(id: Int, @ColorRes color: Int) {
            if (palette != null) views.setTextColor(id, palette.color(color))
            else WidgetColors.setClassicTextColor(context, views, id, color)
        }

        /** Text on a button; [classic] is the literal colour in the layout. */
        fun onAccent(id: Int, @ColorInt classic: Int) = views.setTextColor(id, palette?.onAccent ?: classic)

        // A transparent filter leaves the vector's own colour, which is Classic.
        fun icon(id: Int, @ColorRes color: Int) = views.setInt(id, "setColorFilter", palette?.color(color) ?: 0)
        fun onAccentIcon(id: Int) = views.setInt(id, "setColorFilter", palette?.onAccent ?: 0)

        /** Bar colours can only be changed from Android 12; older phones keep Classic's. */
        fun bar(id: Int, @ColorRes color: Int) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
            views.setColorStateList(id, "setProgressTintList", palette?.let { ColorStateList.valueOf(it.color(color)) })
            views.setColorStateList(id, "setProgressBackgroundTintList", palette?.let { ColorStateList.valueOf(it.track) })
        }

        private fun background(id: Int, @DrawableRes res: Int) {
            views.setInt(id, "setBackgroundResource", res)
        }

        fun paint(@LayoutRes layout: Int) {
            when (layout) {
                R.layout.widget_activity -> {
                    surface(R.id.widget_activity_root)
                    icon(R.id.iv_activity_flame, R.color.widget_orange)
                    text(R.id.tv_activity_daily_activity, R.color.widget_text_secondary)
                    chip(R.id.tv_activity_sync_status)
                    text(R.id.tv_activity_sync_status, R.color.widget_blue)
                    icon(R.id.iv_activity_steps, R.color.widget_blue)
                    text(R.id.tv_steps_value, R.color.widget_text)
                    text(R.id.tv_steps_label, R.color.widget_text_secondary)
                    icon(R.id.iv_activity_flame_2, R.color.widget_orange)
                    text(R.id.tv_calories_value, R.color.widget_text)
                    text(R.id.tv_activity_active_kcal, R.color.widget_text_secondary)
                    icon(R.id.iv_activity_timer, R.color.widget_green)
                    text(R.id.tv_active_minutes_value, R.color.widget_text)
                    text(R.id.tv_activity_active_min, R.color.widget_text_secondary)
                    bar(R.id.pb_activity_steps, R.color.widget_blue)
                }
                R.layout.widget_bedtime -> {
                    surface(R.id.widget_bedtime_root)
                    icon(R.id.iv_bedtime_bedtime, R.color.widget_purple)
                    text(R.id.tv_bedtime_bedtime, R.color.widget_text_secondary)
                    chip(R.id.tv_bedtime_goal)
                    text(R.id.tv_bedtime_goal, R.color.widget_purple)
                    text(R.id.tv_bedtime_label, R.color.widget_text_secondary)
                    text(R.id.tv_bedtime_time, R.color.widget_text)
                    text(R.id.tv_bedtime_subtitle, R.color.widget_text_secondary)
                    text(R.id.tv_bedtime_last_night, R.color.widget_text)
                }
                R.layout.widget_calories -> {
                    surface(R.id.widget_calories_root)
                    icon(R.id.iv_calories_flame, R.color.widget_orange)
                    text(R.id.tv_calories_eaten_today, R.color.widget_text_secondary)
                    chip(R.id.tv_calories_percent)
                    text(R.id.tv_calories_percent, R.color.widget_orange)
                    text(R.id.tv_calories_value, R.color.widget_text)
                    text(R.id.tv_calories_kcal, R.color.widget_text_secondary)
                    text(R.id.tv_calories_subtitle, R.color.widget_text_secondary)
                }
                R.layout.widget_cycle -> {
                    surface(R.id.widget_cycle_root)
                    icon(R.id.iv_cycle_cycle, R.color.widget_pink)
                    text(R.id.tv_cycle_cycle, R.color.widget_text_secondary)
                    chip(R.id.tv_cycle_badge)
                    text(R.id.tv_cycle_badge, R.color.widget_pink)
                    text(R.id.tv_cycle_day, R.color.widget_text)
                    text(R.id.tv_cycle_subtitle, R.color.widget_text_secondary)
                }
                R.layout.widget_fasting -> {
                    surface(R.id.widget_fasting_root)
                    icon(R.id.iv_fasting_fasting, R.color.widget_purple)
                    text(R.id.tv_fasting_label, R.color.widget_text_secondary)
                    chip(R.id.tv_fasting_streak)
                    text(R.id.tv_fasting_streak, R.color.widget_purple)
                    text(R.id.ch_fasting_elapsed, R.color.widget_text)
                    text(R.id.tv_fasting_headline, R.color.widget_text)
                    text(R.id.tv_fasting_subtitle, R.color.widget_text_secondary)
                    bar(R.id.pb_fasting, R.color.widget_purple)
                    button(R.id.btn_fasting_action)
                    onAccent(R.id.btn_fasting_action, 0xFFF9F4F2.toInt())
                }
                R.layout.widget_goals -> {
                    surface(R.id.widget_goals_root)
                    icon(R.id.iv_goals_flag, R.color.widget_amber)
                    text(R.id.tv_goals_goals, R.color.widget_text_secondary)
                    chip(R.id.tv_goals_count)
                    text(R.id.tv_goals_count, R.color.widget_amber)
                    text(R.id.tv_goal_1_label, R.color.widget_text)
                    text(R.id.tv_goal_1_detail, R.color.widget_text_secondary)
                    bar(R.id.pb_goal_1, R.color.widget_orange)
                    text(R.id.tv_goal_2_label, R.color.widget_text)
                    text(R.id.tv_goal_2_detail, R.color.widget_text_secondary)
                    bar(R.id.pb_goal_2, R.color.widget_orange)
                    text(R.id.tv_goal_3_label, R.color.widget_text)
                    text(R.id.tv_goal_3_detail, R.color.widget_text_secondary)
                    bar(R.id.pb_goal_3, R.color.widget_orange)
                    text(R.id.tv_goals_empty, R.color.widget_text_secondary)
                }
                R.layout.widget_heart -> {
                    surface(R.id.widget_heart_root)
                    icon(R.id.iv_heart_pulse, R.color.widget_red)
                    text(R.id.tv_heart_heart, R.color.widget_text_secondary)
                    text(R.id.tv_heart_resting_hr, R.color.widget_text_secondary)
                    text(R.id.tv_heart_rhr, R.color.widget_text)
                    text(R.id.tv_heart_rhr_delta, R.color.widget_text_secondary)
                    text(R.id.tv_heart_hrv_2, R.color.widget_text_secondary)
                    text(R.id.tv_heart_hrv, R.color.widget_text)
                    text(R.id.tv_heart_hrv_delta, R.color.widget_text_secondary)
                    text(R.id.tv_heart_subtitle, R.color.widget_text_secondary)
                }
                R.layout.widget_markers -> {
                    surface(R.id.widget_markers_root)
                    icon(R.id.iv_markers_drop, R.color.widget_red)
                    text(R.id.tv_markers_health_markers, R.color.widget_text_secondary)
                    iconButton(R.id.btn_markers_add)
                    onAccentIcon(R.id.btn_markers_add)
                    text(R.id.tv_markers_blood_pressure, R.color.widget_text_secondary)
                    chip(R.id.tv_markers_bp_status)
                    text(R.id.tv_markers_bp_status, R.color.widget_text_secondary)
                    text(R.id.tv_markers_bp, R.color.widget_text)
                    text(R.id.tv_markers_blood_sugar, R.color.widget_text_secondary)
                    chip(R.id.tv_markers_glucose_status)
                    text(R.id.tv_markers_glucose_status, R.color.widget_text_secondary)
                    text(R.id.tv_markers_glucose, R.color.widget_text)
                }
                R.layout.widget_nutrition -> {
                    surface(R.id.widget_nutrition_root)
                    icon(R.id.iv_nutrition_food, R.color.widget_orange)
                    text(R.id.tv_nutrition_nutrition_today, R.color.widget_text_secondary)
                    chip(R.id.tv_nutrition_percent)
                    text(R.id.tv_nutrition_percent, R.color.widget_orange)
                    text(R.id.tv_nutrition_value, R.color.widget_text)
                    text(R.id.tv_nutrition_kcal, R.color.widget_text_secondary)
                    text(R.id.tv_nutrition_subtitle, R.color.widget_text)
                    text(R.id.tv_nutrition_protein_2, R.color.widget_text_secondary)
                    text(R.id.tv_nutrition_protein, R.color.widget_text)
                    bar(R.id.pb_nutrition_protein, R.color.widget_blue)
                    text(R.id.tv_nutrition_carbs_2, R.color.widget_text_secondary)
                    text(R.id.tv_nutrition_carbs, R.color.widget_text)
                    bar(R.id.pb_nutrition_carbs, R.color.widget_green)
                    text(R.id.tv_nutrition_fat_2, R.color.widget_text_secondary)
                    text(R.id.tv_nutrition_fat, R.color.widget_text)
                    bar(R.id.pb_nutrition_fat, R.color.widget_amber)
                    chip(R.id.btn_nutrition_add_1)
                    text(R.id.btn_nutrition_add_1, R.color.widget_text)
                    chip(R.id.btn_nutrition_add_2)
                    text(R.id.btn_nutrition_add_2, R.color.widget_text)
                    chip(R.id.btn_nutrition_add_3)
                    text(R.id.btn_nutrition_add_3, R.color.widget_text)
                    iconButton(R.id.btn_nutrition_camera)
                    onAccentIcon(R.id.btn_nutrition_camera)
                }
                R.layout.widget_overview -> {
                    surface(R.id.widget_overview_root)
                    icon(R.id.iv_overview_flame, R.color.widget_orange)
                    text(R.id.tv_overview_hangry, R.color.widget_text)
                    button(R.id.btn_overview_log_meal)
                    onAccentIcon(R.id.iv_overview_camera)
                    onAccent(R.id.tv_overview_log_meal, 0xFFFFFFFF.toInt())
                    text(R.id.tv_overview_recovery, R.color.widget_text_secondary)
                    text(R.id.tv_overview_recovery_score, R.color.widget_text)
                    chip(R.id.tv_overview_recovery_badge)
                    text(R.id.tv_overview_recovery_badge, R.color.widget_green)
                    divider(R.id.v_overview_divider)
                    text(R.id.tv_overview_steps, R.color.widget_blue)
                    text(R.id.tv_overview_calories, R.color.widget_orange)
                    text(R.id.tv_overview_sleep, R.color.widget_azure)
                }
                R.layout.widget_posture -> {
                    surface(R.id.widget_posture_root)
                    icon(R.id.iv_posture_posture, R.color.widget_teal)
                    text(R.id.tv_posture_posture, R.color.widget_text_secondary)
                    chip(R.id.tv_posture_badge)
                    text(R.id.tv_posture_badge, R.color.widget_teal)
                    text(R.id.tv_posture_score, R.color.widget_text)
                    text(R.id.tv_posture_out_of, R.color.widget_text_secondary)
                    text(R.id.tv_posture_subtitle, R.color.widget_text_secondary)
                    button(R.id.btn_posture_new)
                    onAccent(R.id.btn_posture_new, 0xFFF9F4F2.toInt())
                }
                R.layout.widget_quick_log -> {
                    surface(R.id.widget_quick_log_root)
                    button(R.id.btn_widget_log_meal)
                    onAccentIcon(R.id.iv_quick_log_camera)
                    onAccent(R.id.tv_quick_log_label, 0xFFFFFFFF.toInt())
                }
                R.layout.widget_recovery -> {
                    surface(R.id.widget_recovery_root)
                    icon(R.id.iv_recovery_heart, R.color.widget_green)
                    text(R.id.tv_recovery_recovery, R.color.widget_text_secondary)
                    chip(R.id.tv_recovery_badge)
                    text(R.id.tv_recovery_badge, R.color.widget_green)
                    text(R.id.tv_recovery_score, R.color.widget_text)
                    text(R.id.tv_recovery_subtitle, R.color.widget_text_secondary)
                }
                R.layout.widget_sleep -> {
                    surface(R.id.widget_sleep_root)
                    icon(R.id.iv_sleep_moon, R.color.widget_azure)
                    text(R.id.tv_sleep_sleep, R.color.widget_text_secondary)
                    chip(R.id.tv_sleep_score)
                    text(R.id.tv_sleep_score, R.color.widget_azure)
                    text(R.id.tv_sleep_duration, R.color.widget_text)
                    text(R.id.tv_sleep_subtitle, R.color.widget_text_secondary)
                }
                R.layout.widget_strain -> {
                    surface(R.id.widget_strain_root)
                    icon(R.id.iv_strain_bolt, R.color.widget_azure)
                    text(R.id.tv_strain_strain, R.color.widget_text_secondary)
                    chip(R.id.tv_strain_target)
                    text(R.id.tv_strain_target, R.color.widget_azure)
                    text(R.id.tv_strain_value, R.color.widget_text)
                    text(R.id.tv_strain_out_of, R.color.widget_text_secondary)
                    text(R.id.tv_strain_subtitle, R.color.widget_text_secondary)
                    text(R.id.tv_strain_workouts, R.color.widget_text)
                }
                R.layout.widget_supplements -> {
                    surface(R.id.widget_supplements_root)
                    icon(R.id.iv_supplements_supplement, R.color.widget_amber)
                    text(R.id.tv_supplements_supplements, R.color.widget_text_secondary)
                    chip(R.id.tv_supplements_count)
                    text(R.id.tv_supplements_count, R.color.widget_amber)
                    text(R.id.tv_supplements_next, R.color.widget_text)
                    text(R.id.tv_supplements_subtitle, R.color.widget_text_secondary)
                }
                R.layout.widget_weight -> {
                    surface(R.id.widget_weight_root)
                    icon(R.id.iv_weight_scale, R.color.widget_blue)
                    text(R.id.tv_weight_weight, R.color.widget_text_secondary)
                    chip(R.id.tv_weight_change)
                    text(R.id.tv_weight_change, R.color.widget_blue)
                    text(R.id.tv_weight_value, R.color.widget_text)
                    text(R.id.tv_weight_subtitle, R.color.widget_text_secondary)
                }
            }
        }
    }
}
