package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view.adapter_items.CustomBrandInfoFeatureItem

/**
 * State describing the custom brand info bottom sheet.
 *
 * @param headerTextResource - Resource for the header of the custom brand info bottom sheet
 * @param subheaderTextResource - Resource for the sub-header of the custom brand info bottom sheet
 * @param brandFeatureItems - List of CustomBrandInfoFeatureItem
 * @param isButtonVisible - Boolean to set visibility of the custom brand info bottom sheet button
 */
data class CustomBrandInfoState(
        @StringRes val headerTextResource: Int = Int.MIN_VALUE,
        @StringRes val subheaderTextResource: Int = Int.MIN_VALUE,
        val brandFeatureItems: List<CustomBrandInfoFeatureItem> = emptyList(),
        val isButtonVisible: Boolean = true
)
