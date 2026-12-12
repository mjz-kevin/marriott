package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model

import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base.SearchFiltersActions

interface SearchResultsFiltersDependencyProvider : SearchFiltersActions {
    val filterRepository: FilterRepository
    val bookingRepository: BookingRepository
    val larRepository: LARRepository
    val contentResolver: MRTContentResolver
    val featureFlagRepository: FeatureFlagRepository
    val configRepository: ConfigRepository
    val authManager: AuthManager

    fun processContentIntent(intent: SearchResultsFiltersIntent)

    fun dispatchEvent(event: SearchResultsFiltersEvents) {
        processContentIntent(SearchResultsFiltersIntent.OnDispatchEvent(event))
    }
}
