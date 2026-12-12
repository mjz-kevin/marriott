package com.marriott.mrt.v10.features.trips.common.actiondialog.view_model

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.annotation.StyleRes
import com.marriott.mrt.R

data class ActionDialogState(
        @DrawableRes val iconRes: Int? = null,
        @DrawableRes val imageRes: Int? = null,
        @StringRes val titleRes: Int? = null,
        val titleString: String? = null,
        @StyleRes val titleStyleRes: Int = R.style.Text_Title_Small,
        @StringRes val subtitleRes: Int? = null,
        @StringRes val buttonRes: Int? = null,
        @StringRes val negativeButtonRes: Int? = null,
        val brandCode: String? = null
)
