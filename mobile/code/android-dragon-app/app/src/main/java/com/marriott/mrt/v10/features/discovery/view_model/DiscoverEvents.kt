package com.marriott.mrt.v10.features.discovery.view_model

import com.marriott.mrt.v10.core.location.Location
import com.marriott.mrt.v10.features.discovery.utils.DiscoverTab

sealed class DiscoverEvents {
    data class ShowLocationRationaleDialog(
        val titleRes: Int,
        val contentRes: Int,
        val buttonRes: Int
    ) : DiscoverEvents()

    data class NavigateToSearchResults(val brands: String = "") : DiscoverEvents() // brands are separated by ","
    data class LocationResult(val location: Location?) : DiscoverEvents()
    object NavigateToSignIn : DiscoverEvents()
    object NavigateToJoinNow : DiscoverEvents()
    data class TabSelected(val tab: DiscoverTab) : DiscoverEvents()
}