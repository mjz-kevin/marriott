package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils

import androidx.annotation.StringRes

/**
 * A class responsible for collecting data displayed by [CustomBrandInfoViewModel].
 *
 * @param headerTextRes - Resource for the text displayed in the info sheet header.
 * @param subheaderTextRes - Resource for the text displayed in the info sheet subheader.
 * @param roomlistHeaderDescriptionRes - Resource for the text on the custom brand Header for Room List page
 * @param roomlistHeaderButtonRes - Resource for the button text on the custom brand Header for Room List pag
 * @param features - List of [CustomBrandFeature], each consisting of an icon resource and accompanying text.
 */
data class CustomBrandInfo(
        @StringRes val infoSheetHeaderTextRes: Int,
        @StringRes val infoSheetSubheaderTextRes: Int,
        @StringRes val roomlistHeaderDescriptionRes: Int,
        @StringRes val roomlistHeaderButtonRes: Int,
        val features: List<CustomBrandFeature>
)
