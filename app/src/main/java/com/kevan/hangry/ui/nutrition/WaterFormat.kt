package com.kevan.hangry.ui.nutrition

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.kevan.hangry.R

/** Water synced from other apps through Health Connect, as text: "250 ml", "1.5 L". */
internal object WaterFormat {

    fun amount(ml: Int): Text =
        if (ml < 1000) Text(R.string.nutrition_water_ml, ml) else Text(R.string.nutrition_water_liters, ml / 1000.0)

    class Text(@StringRes val res: Int, vararg val args: Any)
}

@Composable
internal fun waterText(text: WaterFormat.Text): String = stringResource(text.res, *text.args)
