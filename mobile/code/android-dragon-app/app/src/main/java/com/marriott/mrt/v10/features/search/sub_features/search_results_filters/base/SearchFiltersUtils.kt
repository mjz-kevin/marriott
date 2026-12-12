package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.services.SearchGQLService
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.persistence.models.filter.FilterSortOrder
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel
import com.marriott.mrt.v10.core.persistence.models.filter.UserFiltersModel.Companion.DEFAULT_CUSTOMER_ID_FOR_BOOKING
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import kotlinx.coroutines.flow.first
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class SearchFiltersUtils(
    private val bookingRepository: BookingRepository,
    private val larRepository: LARRepository,
    private val filterRepository: FilterRepository,
    private val featureFlagRepository: FeatureFlagRepository,
    private val authManager: AuthManager,
    private val contentResolver: MRTContentResolver
) : SearchFiltersActions {
    /**
     * Get search results calls to lar repo to update result list
     */
    override suspend fun getSearchResults() {
        val search = bookingRepository.booking().first().search
        larRepository.findLowestRates(search)
    }

    /**
     * Get the [FilterSortOrder] associated to the selected Sort Order string
     */
    override suspend fun getSortOrderFromSelectedString(selectedString: String) =
        FilterSortOrder.getEnumFromString(contentResolver, selectedString)

    /**
     * Get sort order options gets the
     * generated list of String options from the [FilterSortOrder]
     * enum with conditional logic.
     *
     * The order of the options are defined in the enum.
     *
     * @return array list of string sort options to display
     */
    override suspend fun getSortOrderOptions(): Array<String> {
        val search = bookingRepository.booking().first().search
        val isLocationlessCategorySearch = search.isCategorySearch && search.area.location == null
        val isCountryOrStateSearch = search.area.location?.isCountrySearch == true ||
            search.area.location?.isStateSearch == true
        return mutableListOf<String>().apply {
            addAll(FilterSortOrder.values().map { contentResolver.getString(it.textResId) })
            if (!search.isSearchingWithPoints()) {
                remove(contentResolver.getString(R.string.PROPERTY_SEARCH_SORT_OPTIONS_POINTS))
            }
            if (isCountryOrStateSearch || isLocationlessCategorySearch
            ) {
                remove(contentResolver.getString(R.string.PROPERTY_SEARCH_SORT_OPTIONS_DISTANCE_TITLE))
            }
            if (search.area.location == null || isCountryOrStateSearch ||
                !MGPSearchUtils.isRecommendedSortEligible(featureFlagRepository)
            ) {
                remove(contentResolver.getString(R.string.PROPERTY_SEARCH_SORT_OPTIONS_RECOMMENDED))
            }
        }.toTypedArray()
    }

    /**
     * update booking sort order updates filter in booking model
     *
     * @param selectedString - string value selected by user
     * @return [FilterSortOrder]
     */
    override suspend fun updateBookingSortOrder(selectedString: String) {
        getSortOrderFromSelectedString(selectedString)?.let {
            val booking = bookingRepository.booking().first()
            val filters = booking.search.filters?.copy(sortOrder = it)
            logFiltersBreadcrumb("updateBookingSortOrder", "sortOrder = ${it.name}")
            bookingRepository.updateSearch { copy(filters = filters) }
        }
    }

    /**
     * Persists user's filter selections in [BookingRepository] for current Booking flow.
     * If user has selected to save for future searches, also persists in [FilterRepository].
     *
     * @param newFilters the new selections to save
     * @param saveToProfile whether or not these new filters should be saved to [FilterRepository]
     */
    override suspend fun saveNewFilters(
        newFilters: UserFiltersModel?,
        saveToProfile: Boolean?,
        currencyCode: CurrencyType?
    ) {
        val booking = bookingRepository.booking().first()
        val filters = newFilters
            ?: booking.search.filters
            ?: filterRepository.getUserFiltersFlow().first()
        val shouldSave = saveToProfile
            ?: (booking.search.filters?.customerId != DEFAULT_CUSTOMER_ID_FOR_BOOKING)
        if (shouldSave) {
            filters.customerId = authManager.customerIdOrEmpty
            filterRepository.updateSavedFilters(filters)
        } else {
            filters.customerId = DEFAULT_CUSTOMER_ID_FOR_BOOKING
            filterRepository.clearFilters()
        }

        logFiltersBreadcrumb("saveNewFilters", "shouldSave = $shouldSave")
        bookingRepository.updateSearch { copy(filters = filters, currencyCode = currencyCode) }
    }

    /**
     * Apply sort order to the list of search results by either fetching new search results from
     * the API if there are 199+ properties, or by applying app side filters.
     */
    override suspend fun applySortOrderByFetchOrFilter() {
        val search = bookingRepository.booking().first().search
        val userFiltersModel = search.filters
        val includeTaxesAndFees = search.includeTaxesAndFees
        val userPreferredCurrency = search.currencyCode
        val isRecommendedSort = userFiltersModel?.sortOrder == FilterSortOrder.RECOMMENDED

        if (larRepository.filterLARList(null, includeTaxesAndFees, userPreferredCurrency).size >= SearchGQLService.MAX_LAR_QUERY || isRecommendedSort) {
            logFiltersBreadcrumb("applySortOrder", "re-fetching new search results...")
            getSearchResults()
        } else {
            logFiltersBreadcrumb("applySortOrder", "applying app side filtering")
            larRepository.applyAppSideFiltering(userFiltersModel, includeTaxesAndFees, userPreferredCurrency)
        }
    }

    /**
     * Applies app side filters
     */
    override suspend fun applySearchFilters() {
        val search = bookingRepository.booking().first().search
        val userFiltersModel = search.filters
        val includeTaxesAndFees = search.includeTaxesAndFees
        val userPreferredCurrency = search.currencyCode

        logFiltersBreadcrumb("applySortOrder", "applying app side filtering")
        larRepository.applyAppSideFiltering(userFiltersModel, includeTaxesAndFees, userPreferredCurrency)
    }

    /**
     * Gets the index of [sort] in the list of displayed sort order options.
     */
    override suspend fun getSortOrderIndex(sort: FilterSortOrder): Int {
        val index = getSortOrderOptions().indexOf(contentResolver.getString(sort.textResId))
        return max(index, 0)
    }

    /**
     * Submits a breadcrumb to Embrace.
     */
    private fun logFiltersBreadcrumb(methodName: String, message: String) {
        CrashReporter.leaveBreadCrumb(SearchFiltersUtils::class.java, methodName, message)
    }
}

interface SearchFiltersActions {
    suspend fun getSearchResults()
    suspend fun getSortOrderFromSelectedString(selectedString: String): FilterSortOrder?
    suspend fun getSortOrderOptions(): Array<String>
    suspend fun updateBookingSortOrder(selectedString: String)
    suspend fun saveNewFilters(
        newFilters: UserFiltersModel? = null,
        saveToProfile: Boolean? = null,
        currencyCode: CurrencyType?
    )

    suspend fun applySortOrderByFetchOrFilter()
    suspend fun applySearchFilters()
    suspend fun getSortOrderIndex(sort: FilterSortOrder): Int
}
