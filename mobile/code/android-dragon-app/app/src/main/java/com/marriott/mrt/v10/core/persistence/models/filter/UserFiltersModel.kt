package com.marriott.mrt.v10.core.persistence.models.filter

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Model used to cache an authenticated user's filter preferences between bookings.
 * Also used to provide default filters for booking flow if the user has no filter preferences saved.
 *
 * @param priceFilters - when null, the user has NOT specified a preferred currency
 *                       and prices will be shown in the default Hotel Currency
 * @param pointsFilters - when null, the user has NOT specified a points range
 *                        and all results will be displayed.
 * @param distance - when null, the user has NOT specified a max distance and will default to the
 *                   maximum distance found in the result set and thus will include all properties
 * @param allInclusivePropertiesInResults - Set after LAR results are processed. Used to determine
 *                   whether to disable/enable the all-inclusive filter, disabling filter if false
 */
@Entity
data class UserFiltersModel(
        @PrimaryKey var customerId: String,
        val sortOrder: FilterSortOrder = FilterSortOrder.DISTANCE,
        val showAvailableOnly: Boolean = true,
        val priceFilters: PriceFilterModel? = null, // null when LAR is multi-currency
        val pointsFilters: PointsFilterModel? = null,
        val amenities: List<Amenity> = emptyList(),
        val brands: List<FilterBrand> = emptyList(),
        val propertyTypes: List<Amenity> = emptyList(), // contains AmenityType.PROPERTY_TYPE only
        val distance: DistanceFilterModel? = null,
        var allInclusivePropertiesInResults: Boolean = false
) : BaseModel(currentModelVersion = 1) {

    companion object {
        /**
         * This [DEFAULT_CUSTOMER_ID_FOR_BOOKING] is used in the Booking model but is
         * NOT cached between bookings unless the user is signed in and has opted to
         * save their filter preferences.
         *
         * If the authenticated user is saving their filter preferences,
         * the [customerId] will NOT be this default value.
         */
        const val DEFAULT_CUSTOMER_ID_FOR_BOOKING = "DEFAULT_CUSTOMER_ID_FOR_BOOKING"
    }

    /**
     * Returns total # of applied filters. Any sort of price range filter counts as 1.
     */
    fun getNumberOfAppliedFilters(isSearchUsePoints: Boolean): Int {
        var filtersCount = amenities.size + brands.size + propertyTypes.size

        if (priceFilters?.isPriceFilterApplied() == true) {
            filtersCount += 1
        }
        if (pointsFilters?.isPointsFilterApplied() == true && isSearchUsePoints) {
            filtersCount += 1
        }
        if (distance != null) {
            filtersCount += 1
        }
        return filtersCount
    }

    /**
     * Returns true if these filter preferences are saved to the user's profile.
     */
    fun isSavedToUserProfile(): Boolean = customerId != DEFAULT_CUSTOMER_ID_FOR_BOOKING

    /**
     * Returns true if these filter preferences are searching for pet-friendly properties.
     */
    fun isPetFilterOn(): Boolean = amenities.contains(Amenity.PETS)
}

/**
 * Used to store the price filter selections made.
 *
 * @param priceMin          the user's selected minimum price filter in the [filterCurrency]
 *                              when null, the user has NOT chosen a minimum price
 *
 * @param priceMax          the user's selected maximum price filter in the [filterCurrency]
 *                              when null, the user has NOT chosen a maximum price
 *
 * @param filterCurrency    the currency associated with the selected [priceMin] and [priceMax] filters
 */
data class PriceFilterModel(
        val priceMin: Double? = null,
        val priceMax: Double? = null,
        val filterCurrency: CurrencyType
) {
    /**
     * @return true if there is a specified price filter
     */
    fun isPriceFilterApplied(): Boolean = priceMin != null || priceMax != null
}

/**
 * Used to store the points filter selections made.
 *
 * @param pointsMin          The user's selected maximum points filter.
 *                           When null, the user has NOT chosen a minimum points.
 *
 * @param pointsMax          The user's selected minimum points filter.
 *                           When null, the user has NOT chosen a maximum points.
 */
data class PointsFilterModel(
        val pointsMin: Int? = null,
        val pointsMax: Int? = null
) {
    /**
     * @return true if there is a specified price filter
     */
    fun isPointsFilterApplied(): Boolean = pointsMin != null || pointsMax != null
}

/**
 * Used to store the distance filter selections made.
 *
 * @param distance - The distance selected (in either mi or km based on locale)
 * @param formattedDistance - The distance formatted as a localized string (ex: 25mi, 10km). This
 *                            is mainly used for analytics.
 */
data class DistanceFilterModel(
        val distance: Int,
        val formattedDistance: String,
)
