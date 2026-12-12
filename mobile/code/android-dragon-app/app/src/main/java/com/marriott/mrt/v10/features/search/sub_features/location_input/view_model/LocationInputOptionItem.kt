package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

data class LocationInputOptionItem(
    val headlineText: String,
    val placeId: String? = null,
    val highlightIndex: Pair<Int, Int>? = null,
    val isLastItem: Boolean = false
) {
    val key = placeId?.takeIf { it.isNotBlank() } ?: headlineText
}
