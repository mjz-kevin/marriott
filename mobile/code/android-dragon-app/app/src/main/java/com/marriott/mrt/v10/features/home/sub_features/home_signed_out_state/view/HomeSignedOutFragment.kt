package com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view

import android.Manifest
import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_IS_SIGN_IN
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.location.Location
import com.marriott.mrt.v10.core.location.LocationFailure
import com.marriott.mrt.v10.core.location.LocationNoGPS
import com.marriott.mrt.v10.core.location.LocationNoPermissions
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.BookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view.OfferDetailsFragmentArgs
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.features.common.location.displayLocationDisabledError
import com.marriott.mrt.v10.features.common.location.displayPermissionError
import com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model.HomeSignedOutEvents
import com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model.HomeSignedOutViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Fragment which contains the UI for Home screen for Signed out state
 *
 *
 * https://marriott.invisionapp.com/console/3.0%E2%80%93N.App%E2%80%93Core-Master-ckqn0bo9zgese01y4n19jhbre/ckrf1bowt02p501zpeml187nw/inspect
 */
@AndroidEntryPoint
class HomeSignedOutFragment :
    MarriottBaseComposeFragment<HomeSignedOutViewModel>() {

    override val viewModel: HomeSignedOutViewModel by viewModels()

    @Inject
    lateinit var locationService: LocationService

    @Inject
    lateinit var webController: WebController

    companion object {
        val TAG: String by lazy {
            HomeSignedOutFragment::class.java.simpleName ?: "HomeSignedOutFragment"
        }
        private const val SEARCH_BAR_ANIMATION_DURATION: Long = 200
    }

    private val locationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            viewModel.requestLocationPromission()
        }

    override fun getSignInDestinationId() = DESTINATION_IS_SIGN_IN

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    override fun statusBarIconDisplayColor(): StatusIconColors {
        return StatusIconColors.LIGHT
    }

    @Composable
    override fun Content() {
        HomeSignedOutView(viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!viewModel.isSignIn()) {
            loadDefaultHeroContent(requireContext())?.let {
                viewModel.defaultHeroContentLoaded(it)
            }
            viewModel.loadContentFromMBOX()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                // Sign In
                HomeSignedOutEvents.NavigateToSignIn -> navigateToSignInScreen()
                //Create Account
                HomeSignedOutEvents.NavigateToJoinNow -> navigateToJoinNowScreen()
                //Select Location
                is HomeSignedOutEvents.NavigateToLocationInputScreen -> navigateToLocationInputScreen()
                HomeSignedOutEvents.NavigateToSpecialRatesInputScreen -> navigateToSpecialRatesInputScreen()
                HomeSignedOutEvents.NavigateToRoomsAndGuestsInput -> navigateToRoomsAndGuests()
                HomeSignedOutEvents.NavigateToSearchResults -> navigateToSearchResults()
                is HomeSignedOutEvents.DisplayErrorMessage -> displayErrorMessage(it.message)
                is HomeSignedOutEvents.ShowLocationRationaleDialog -> locationService.showLocationRationaleDialog(
                    this, it.titleRes, it.contentRes, it.buttonRes
                )

                HomeSignedOutEvents.RequestLocationPermission -> requestLocationPermission()
                is HomeSignedOutEvents.LocationResult -> handleLocationResult(it.location)
                is HomeSignedOutEvents.NavigateToDialogCalendar -> navigateToSearchCalendarDialog()
                is HomeSignedOutEvents.NavigateToWeb -> navigateToWeb(it.url, it.title)
                is HomeSignedOutEvents.NavigateToOfferDetails -> navigateToOfferDetails(
                    it.offerId,
                    it.pageName
                )
                is HomeSignedOutEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    it.isVisible
                )

                is HomeSignedOutEvents.NavigateToCoBrandWeb -> navigateToCoBrandWeb(it.url)
            }
        }
        locationService.observeRationaleDialogResult(this) {
            toggleFullScreenLoaderVisibility(true)
            requestLocationPermission()
        }

        viewModel.refreshSearchHubFromRecentSearch()
    }

    /**
     * Request location permission for the activity.
     */
    private fun requestLocationPermission() {
        locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun loadDefaultHeroContent(context: Context): TargetResponse? {
        return ResourceUtils.readJsonResourceFile(
            context,
            R.raw.look_default_home_herotile,
            TargetResponse::class.java
        )
    }

    private fun handleLocationResult(location: Location) {
        toggleFullScreenLoaderVisibility(false)
        when (location) {
            is LocationNoGPS -> context?.displayLocationDisabledError()
            is LocationNoPermissions -> {
                viewModel.updateDefaultCityLocation()
                context?.displayPermissionError()
            }

            is LocationFailure -> toggleFullScreenLoaderVisibility(false)
            is LocationSuccess -> Unit
        }
        toggleFullScreenLoaderVisibility(false)
    }

    private fun navigateToSearchResults() {
        startActivity(
            MRTNavigationBuilder(
                deepLinkGraphId = R.navigation.home_10,
                deepLinkDestinationId = R.id.searchResultsFragment
            ).buildIntent(context)
        )
    }

    private fun navigateToSignInScreen() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.signInDialogFragment)
    }

    private fun navigateToJoinNowScreen() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.joinDialogFragment)
    }

    private fun navigateToLocationInputScreen() {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.booking_location_selections_10,
            resId = R.id.locationInputDialogFragment
        )
    }

    private fun navigateToSearchCalendarDialog() {
        findNavController().navigateSafe(
                R.id.action_homeSignedOutFragment_to_searchCalendarDialogFragment,
                BookingCalendarDialogFragmentArgs(applyChangesToSearch = false).toBundle()
        )
    }

    private fun navigateToRoomsAndGuests() {
        findNavController().navigateSafe(
                HomeSignedOutFragmentDirections.actionHomeSignedOutFragmentToRoomsAndGuestsDialogFragment(false)
        )
    }

    private fun navigateToSpecialRatesInputScreen() {
        findNavController().navigateSafe(
                HomeSignedOutFragmentDirections.actionHomeSignedOutFragmentToSpecialRatesDialogFragment(false)
        )
    }

    private fun navigateToWeb(url: String, title: String? = null) {
        webController.openWeb(urlStr = url, fragment = this, title = title.orEmpty())
    }

    private fun navigateToOfferDetails(offerId: String, pageName: String) {
        startActivity(
            MRTNavigationBuilder(R.navigation.home_10, R.id.offerDetailsFragment)
                .addExtras(OfferDetailsFragmentArgs(offerId, pageName).toBundle())
                .buildIntent(context)
        )
    }

    private fun navigateToCoBrandWeb(url: String) {
        webController.openWeb(urlStr = url, this, useChromeTab = false) {
            findNavController().navigateSafe(
                HomeSignedOutFragmentDirections.actionHomeSignedOutFragmentToCoBrandWebFragment(webUrl = url)
            )
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // todo should remove once search hub view state is separated from staging
        if (!viewModel.isSignIn()) {
            viewModel.restoreStagingFromSearch()
        }
    }
}
