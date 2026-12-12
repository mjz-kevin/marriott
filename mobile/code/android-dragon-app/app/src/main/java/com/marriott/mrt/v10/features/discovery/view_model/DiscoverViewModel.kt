package com.marriott.mrt.v10.features.discovery.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.features.discovery.brand.DiscoverBrandAnalytics
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationAnalytics
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyAnalytics
import com.marriott.mrt.v10.features.discovery.utils.DiscoverTab
import com.marriott.mrt.v10.features.discovery.view.TabPagerItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiscoverViewModel @Inject constructor(
    private val locationService: LocationService,
    private val analytics: DiscoverAnalytics,
) : MarriottBaseViewModel<DiscoverUIState, DiscoverEvents>(analytics) {

    private var searchBrands: String? = null

    override fun buildInitialState(): DiscoverUIState = DiscoverUIState()

    fun nearbySearch(brands: String) {
        when {
            locationService.needsLocationPermissions() -> {
                searchBrands = brands
                sendEvent(
                    DiscoverEvents.ShowLocationRationaleDialog(
                        titleRes = R.string.SEARCH_LOCATION_SERVICES_DISABLED_CN,
                        contentRes = R.string.LOCATION_DIALOG_SUBTITLE_CN,
                        buttonRes = R.string.LOCATION_DIALOG_POSITIVE
                    )
                )
            }

            else -> sendEvent(DiscoverEvents.NavigateToSearchResults(brands))
        }
    }

    fun checkPermission(granted: Boolean, userRejected: Boolean) {
        if (!granted && userRejected) {
            // deny just now, should use default location
            sendEvent(DiscoverEvents.LocationResult(null))
            searchBrands?.let {
                sendEvent(DiscoverEvents.NavigateToSearchResults(it))
            }
        } else {
            // no permission and not deny just now, show system dialog
            viewModelScope.launch {
                val location = locationService.requestCurrentLocation()
                sendEvent(DiscoverEvents.LocationResult(location))
                if (location is LocationSuccess) {
                    searchBrands?.let {
                        sendEvent(DiscoverEvents.NavigateToSearchResults(it))
                    }
                }
            }
        }
    }

    fun updateTab(tab: DiscoverTab) {
        updateState {
            copy(
                tab = tab,
            )
        }
    }

    fun updateSection(section: String) {
        updateState {
            copy(
                section = section
            )
        }
    }

    fun onTabSelected(tabPagerItem: TabPagerItem, index: Int) {
        val tab = DiscoverTab.fromIndex(index)
        updateTab(tab)
        sendEvent(DiscoverEvents.TabSelected(tab))
        when (index) {
            0 -> analytics.trackPageView(InspirationAnalytics.PAGE_NAME)
            1 -> analytics.trackPageView(DiscoverLoyaltyAnalytics.PAGE_NAME)
            2 -> analytics.trackPageView(DiscoverBrandAnalytics.PAGE_NAME)
        }
    }

    fun updateAuthState(isSignedIn: Boolean) {
        updateState {
            copy(isSignedIn = isSignedIn)
        }
    }

    fun onSignInClick() {
        analytics.trackSignInClick()
        sendEvent(DiscoverEvents.NavigateToSignIn)
    }

    fun onJoinClick() {
        analytics.trackJoinClick()
        sendEvent(DiscoverEvents.NavigateToJoinNow)
    }
}