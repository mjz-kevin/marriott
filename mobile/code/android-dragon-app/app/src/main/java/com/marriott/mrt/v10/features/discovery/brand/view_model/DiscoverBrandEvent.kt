package com.marriott.mrt.v10.features.discovery.brand.view_model

sealed class DiscoverBrandEvent {
    data class NavigateToWeb(val url: String = "", val title: String = "", val enableJsBridge: Boolean = true) :
        DiscoverBrandEvent()

    data class NearbySearch(val brands: String = "") : DiscoverBrandEvent() // brands are separated by ","
    data class DisplayErrorMessage(val message: String) : DiscoverBrandEvent()
    data class ScrollMoved(val scrollMoved: Boolean) : DiscoverBrandEvent()
}