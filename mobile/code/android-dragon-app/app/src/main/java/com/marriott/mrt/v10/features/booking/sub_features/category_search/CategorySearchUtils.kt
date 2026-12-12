package com.marriott.mrt.v10.features.booking.sub_features.category_search

import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Category search utilities
 */
@Singleton
class CategorySearchUtils @Inject constructor(
        private val lookupsRepository: LookupsRepository
) {
    private var defaultBookingModel: BookingModel? = null
    private val unitedStatesStateMap = mutableMapOf<String, String>()

    companion object {
        // The default number of days in the future to start a category search.
        const val DEFAULT_CATEGORY_SEARCH_START_DATE = 14

        /**
         * Returns [UserFiltersModel.amenities] plus a list of
         * amenities to add.
         */
        fun UserFiltersModel.applyAmenities(amenitiesToAdd: List<Amenity>?) =
                (
                        amenities + amenitiesToAdd?.filter {
                            it.isPrimaryOrSecondaryAmenity()
                        }.orEmpty()
                        ).distinct()

        /**
         * Returns [UserFiltersModel.propertyTypes] plus a list of
         * property types to add.
         */
        fun UserFiltersModel.applyPropertyTypes(propertyTypesToAdd: List<Amenity>?) =
                (
                        propertyTypes + propertyTypesToAdd?.filter {
                            it.isPropertyTypeAmenity()
                        }.orEmpty()
                        ).distinct()

        /**
         * Returns the [UserFiltersModel.brands] plus a list of
         * brands to add.
         */
        fun UserFiltersModel.applyBrands(brandsToAdd: List<FilterBrand>?) =
                (brands + brandsToAdd.orEmpty()).distinct()

        /**
         * Determines whether or not the selected dates are the default dates
         * for a category search.
         */
        private fun hasDefaultCategorySearchDates(startDate: Long?, endDate: Long?): Boolean {
            val defaultStartDate = Calendar.getInstance().apply {
                clear(Calendar.HOUR_OF_DAY)
                clear(Calendar.MINUTE)
                clear(Calendar.SECOND)
                clear(Calendar.MILLISECOND)
                add(Calendar.DAY_OF_YEAR, DEFAULT_CATEGORY_SEARCH_START_DATE)
            }.timeInMillis
            val defaultEndDate = Calendar.getInstance().apply {
                timeInMillis = defaultStartDate
                clear(Calendar.HOUR_OF_DAY)
                clear(Calendar.MINUTE)
                clear(Calendar.SECOND)
                clear(Calendar.MILLISECOND)
                add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis
            return startDate == defaultStartDate && endDate == defaultEndDate
        }
    }

    /**
     * Get category list from a comma separated list of categories.
     * If the value of [categories] is "true" (as a string), return
     * an empty list.
     *
     * @param categories comma separated list of categories
     */
    fun getCategoryList(categories: String) = when (categories) {
        "true" -> emptyList()
        else -> categories.split(",").mapNotNull { Amenity.getValue(it) }
    }

    /**
     * Clear the default booking model
     */
    fun clearDefaultBookingModel() {
        defaultBookingModel = null
    }

    /**
     * Set the default booking model. This will be compared to an existing booking model
     * to decide if a category search should end.
     */
    fun setDefaultBookingModel(bookingModel: BookingModel) {
        defaultBookingModel = bookingModel
    }

    /**
     * If the user is in an category search (which is considered exploratory),
     * determines whether or not the user has made enough edits that we should
     * consider that "exploratory" phase over. Also, restores the category within
     * the filters if it was removed.
     */
    fun syncCategorySearch(newSearch: SearchModel) = if (newSearch.isCategorySearch) {
        defaultBookingModel?.let { default ->
            var changed = newSearch
            if (shouldEndCategorySearch(default.search, newSearch)) {
                changed = changed.copy(
                        area = changed.area.copy(
                                category = null
                        )
                )
            }
            // Restore the category within the filters
            val categories = newSearch.area.category?.categoryAmenities
            val brands = newSearch.area.category?.brands
            val changedFilters = changed.filters
            if (changedFilters != null && categories != null) {
                changed = changed.copy(
                        filters = changedFilters.copy(
                                amenities = changedFilters.applyAmenities(categories),
                                propertyTypes = changedFilters.applyPropertyTypes(categories),
                                brands = changedFilters.applyBrands(brands),
                        )
                )
            }
            return changed
        }
                ?: newSearch // This should never happen: defaultBookingModel is always set in BookingDeepLinkBuilder for category searches
    } else {
        newSearch
    }

    /**
     * Get state full name from the state abbreviation. The preload DB stores state abbreviations in
     * it's region variable, this method converts those to the full state names. It also leverages
     * the lookRepo to store the state information used
     *
     * @param stateAbbreviation
     * @return
     */
    suspend fun getStateFullName(stateAbbreviation: String): String? {
        if (unitedStatesStateMap.isEmpty()) {
            lookupsRepository.countryRegionList.observeLookup().filterTerminalValues().first().let { loadingState ->
                loadingState.value()?.takeIf { loadingState.isSuccess }?.let { lookupModel ->
                    lookupModel.dataItemList.forEach { dataItem ->
                        if (dataItem.country.equals(Locale.US.country, true) && dataItem.description != null) {
                            unitedStatesStateMap[dataItem.code] = dataItem.description
                        }
                    }
                }
            }
        }

        return unitedStatesStateMap[stateAbbreviation]
    }

    /**
     * Determines whether or not the user has made enough search edits
     * that we should consider that "exploratory" phase over.
     *
     * (1) For MARSHA code searches: the "exploratory" phase is considered over when the user has selected a location/property
     *
     * (2) For location-based searches: The "exploratory" phase is considered over when the user has
     *     selected a location/property OR updated at least ONE "key search param" (dates, rate codes, # rooms, # guests)
     *
     * (3) For non-location-based searches: The "exploratory" phase is considered over when the user
     *      has selected a location/property AND updated at least ONE "key search param" (dates, rate codes, # rooms, # guests)
     */
    private fun shouldEndCategorySearch(defaultSearch: SearchModel, newSearch: SearchModel): Boolean {
        val hasChangedLocation = newSearch.area.location != defaultSearch.area.location
        val hasChangedKeySearchParam = (
                newSearch.rateNameCodes != defaultSearch.rateNameCodes ||
                        newSearch.numberOfRooms != defaultSearch.numberOfRooms ||
                        newSearch.numberOfGuests != defaultSearch.numberOfGuests ||
                        !hasDefaultCategorySearchDates(newSearch.startDate, newSearch.endDate)
                )
        return when {
            defaultSearch.area.category?.isMarshaCodeSearch == true -> {
                hasChangedLocation
            }

            defaultSearch.area.location == null -> {
                hasChangedLocation && hasChangedKeySearchParam
            }

            else -> {
                hasChangedLocation || hasChangedKeySearchParam
            }
        }
    }
}
