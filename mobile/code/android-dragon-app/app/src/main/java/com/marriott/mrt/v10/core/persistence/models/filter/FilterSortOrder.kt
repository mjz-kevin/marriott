package com.marriott.mrt.v10.core.persistence.models.filter

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SortDirection
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesRequest.SORT_CITY
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesRequest.SORT_DISTANCE
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesRequest.SORT_GUEST_RATINGS
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesRequest.SORT_HIGHEST_PRICE
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesRequest.SORT_LOWEST_PRICE
import com.marriott.mrt.core.network.services.search_results.lowest_available_rates.request.LowestAvailableRatesRequest.SORT_POINTS
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder.DISTANCE
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder.POINTS
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARBuilder.Companion.GQL_SORT_ORDER_CITY
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARBuilder.Companion.GQL_SORT_ORDER_DISTANCE
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARBuilder.Companion.GQL_SORT_ORDER_GUEST_RATINGS
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARBuilder.Companion.GQL_SORT_ORDER_POINTS
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARBuilder.Companion.GQL_SORT_ORDER_PRICE
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.SortDirection as SortDirectionDTT

/**
 * Enum class to define the available property sort order codes.
 *
 * @param textResId string resource corresponding to the sort type
 * @param apiValue sort type value for eapi
 * @param gqlValue sort type value for gql
 * @param gqlSortDirection sort direction value for gql
 *
 * [DISTANCE] is NOT displayed as an option for country searches.
 * [POINTS] is only displayed if the user is searching with points rates.
 */
enum class FilterSortOrder(
    val textResId: Int,
    val apiValue: String,
    val gqlValue: String,
    val gqlSortDirection: SortDirection,
    val gqlSortDirectionDTT: SortDirectionDTT
) {
    RECOMMENDED(
        textResId = R.string.PROPERTY_SEARCH_SORT_OPTIONS_RECOMMENDED,
        apiValue = SORT_POINTS,
        gqlValue = GQL_SORT_ORDER_POINTS,
        gqlSortDirection = SortDirection.ASC,
        gqlSortDirectionDTT = SortDirectionDTT.ASC
    ),
    DISTANCE(
        textResId = R.string.PROPERTY_SEARCH_SORT_OPTIONS_DISTANCE_TITLE,
        apiValue = SORT_DISTANCE,
        gqlValue = GQL_SORT_ORDER_DISTANCE,
        gqlSortDirection = SortDirection.ASC,
        gqlSortDirectionDTT = SortDirectionDTT.ASC
    ),
    LOWEST_PRICE(
        textResId = R.string.PROPERTY_SEARCH_SORT_OPTIONS_LOWEST_PRICE_TITLE,
        apiValue = SORT_LOWEST_PRICE,
        gqlValue = GQL_SORT_ORDER_PRICE,
        gqlSortDirection = SortDirection.ASC,
        gqlSortDirectionDTT = SortDirectionDTT.ASC
    ),
    HIGHEST_PRICE(
        textResId = R.string.PROPERTY_SEARCH_SORT_OPTIONS_HIGHEST_PRICE_TITLE,
        apiValue = SORT_HIGHEST_PRICE,
        gqlValue = GQL_SORT_ORDER_PRICE,
        gqlSortDirection = SortDirection.DESC,
        gqlSortDirectionDTT = SortDirectionDTT.DESC
    ),
    CITY(
        textResId = R.string.PROPERTY_SEARCH_SORT_OPTIONS_CITY_TITLE,
        apiValue = SORT_CITY,
        gqlValue = GQL_SORT_ORDER_CITY,
        gqlSortDirection = SortDirection.ASC,
        gqlSortDirectionDTT = SortDirectionDTT.ASC
    ),
    GUEST_RATINGS(
        textResId = R.string.PROPERTY_SEARCH_SORT_OPTIONS_GUEST_RATING,
        apiValue = SORT_GUEST_RATINGS,
        gqlValue = GQL_SORT_ORDER_GUEST_RATINGS,
        gqlSortDirection = SortDirection.DESC,
        gqlSortDirectionDTT = SortDirectionDTT.DESC
    ),
    POINTS(
        textResId = R.string.PROPERTY_SEARCH_SORT_OPTIONS_POINTS,
        apiValue = SORT_POINTS,
        gqlValue = GQL_SORT_ORDER_POINTS,
        gqlSortDirection = SortDirection.ASC,
        gqlSortDirectionDTT = SortDirectionDTT.ASC
    );

    companion object {
        fun getEnumFromString(contentResolver: MRTContentResolver, text: String): FilterSortOrder? =
            values().firstOrNull { text == contentResolver.getString(it.textResId) }
    }
}
