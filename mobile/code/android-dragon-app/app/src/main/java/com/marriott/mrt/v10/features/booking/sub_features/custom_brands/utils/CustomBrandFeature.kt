package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

/**
 * Represents an individual feature of a custom property - primarily used to display information within [CustomBrandInfoViewModel].
 *
 * @param iconRes - Resource for icon describing this feature
 * @param textDescriptionRes - Resource for text describing this feature
 */
data class CustomBrandFeature(
    @DrawableRes val iconRes: Int,
    @StringRes val textDescriptionRes: Int
)
