package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model

/**
 * Search results filter chip item
 *
 * @property filterCount - add a circle count (optional)
 * @property filterActivatedText - add selected text that is different from default text (optional)
 * ex. -> "price" if user elects to sort items by price*
 */
data class SearchResultsChipItem(
        val filterCount: Int? = null,
        val filterActivatedText: String? = null
)
