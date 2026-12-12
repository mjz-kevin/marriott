package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view.adapter_items

/**
 * Represents a row item containing an icon and textual information about a feature associated with a Custom Brand (e.g. Sonder).
 *
 * @param iconResource - Resource for the icon to be displayed with this feature line item
 * @param textResource - Resource for text to be displayed with this feature line item
 * @param brandCode - Properties brand code for icon colors for this feature line item
 */
data class CustomBrandInfoFeatureItem(
        val iconResource: Int,
        val textResource: Int,
        val brandCode: String
)