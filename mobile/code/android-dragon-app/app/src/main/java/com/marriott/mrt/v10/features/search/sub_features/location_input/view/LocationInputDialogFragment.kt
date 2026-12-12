package com.marriott.mrt.v10.features.search.sub_features.location_input.view

import android.Manifest
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.openApplicationSettings
import com.marriott.mrt.core.extensions.openLocationServices
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeAuthBottomSheetFragment
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationLandingFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.SearchResultsFragment
import com.marriott.mrt.v10.features.common.utils.CommonConstants
import com.marriott.mrt.v10.features.home.view.HomeFragment
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputEvents
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputViewModel
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.MRTBottomNavigationController
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResultForEntry
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.ExperimentalCoroutinesApi

/**
 * Fragment that will contain the new UI for the SearchLocation redesign.
 *
 * https://www.figma.com/design/a85SQte9MEklzgJSPKP4wT/Search-animation?node-id=683-16580&t=ERPZcJHl2qcy2Nxa-0
 *
 * https://confluence.marriott.com/pages/viewpage.action?pageId=184874945
 *
 */
@OptIn(ExperimentalCoroutinesApi::class)
@AndroidEntryPoint
class LocationInputDialogFragment :
    MarriottBaseComposeAuthBottomSheetFragment<LocationInputViewModel>() {

    companion object {
        val TAG: String by lazy {
            LocationInputDialogFragment::class.simpleName ?: "LocationInputDialogFragment"
        }

        const val IS_MAP_VIEW_SEARCH = "IS_MAP_VIEW_SEARCH"

        /**
         * SavedStateHandle key for delivering a recent-search selection back to an existing SRP
         * instance (launchSingleTop would not re-run [SearchResultsFragment.onViewCreated]).
         */
        const val RECENT_SEARCH_SELECTION = "RECENT_SEARCH_SELECTION"

        /**
         * Id of the recent search entry the user tapped, passed to Search Results so it can
         * restore the corresponding criteria and run the search.
         */
        const val RECENT_SEARCH_ID = "RECENT_SEARCH_ID"
    }

    private var hostGraphId = -1
    private var isPointsRatesEnabled = false

    /**
     * The destinations that support the "run a search with the restored recent search criteria"
     * flow when a recent search tile is tapped from this dialog.
     */
    private val recentSearchDestinationIds = intArrayOf(
            R.id.homeFragment,
            R.id.homeSignedOutFragment,
            R.id.searchResultsFragment
    )

    override val viewModel: LocationInputViewModel by viewModels()

    private val locationPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                viewModel.handleLocationPromissionGrantedFlow(it)
            }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        LocationInputView(viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.apply {
            hostGraphId = getInt(CommonConstants.HOST_GRAPH_ID, -1)
            isPointsRatesEnabled = getBoolean(CommonConstants.IS_POINTS_RATES_ENABLED, false)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                LocationInputEvents.NavigateBack -> onNavigateBack()
                LocationInputEvents.OnCancelSearch -> onCancelSearch()
                LocationInputEvents.NavigateToMapView -> navigateToMapView()
                LocationInputEvents.NavigateToRoomList -> navigateToRoomList()
                LocationInputEvents.NavigateToReviewReservation -> navigateToReviewReservation()
                is LocationInputEvents.NavigateToSearchOptions -> navigateToSearchOptions(
                        it.isMGPYourSearchEnabled
                )

                is LocationInputEvents.NavigateToCalendar -> navigateToCalendar()

                is LocationInputEvents.NavigateToSearchResults -> navigateToSearchResults()

                is LocationInputEvents.NavigateToHotelDetails -> navigateToHotelDetails(
                        it.propertyCode
                )

                is LocationInputEvents.NavigateToEventDetails -> navigateToEventDetails(
                        it.eventId
                )

                is LocationInputEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = it.errorMessage,
                        navigateBack = it.navigateBack
                )

                is LocationInputEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        it.isVisible
                )

                is LocationInputEvents.RequestLocationPermission -> requestLocationPermission()
                is LocationInputEvents.ShowLocationRationaleDialog -> showLocationRationaleDialog(
                        it
                )

                is LocationInputEvents.LocationDisabledError -> displayLocationDisabledError()
                is LocationInputEvents.LocationPermissionError -> displayPermissionError()
                is LocationInputEvents.NavigateBackWithRecentSearch -> navigateBackWithRecentSearch(it.recentSearchId)
                is LocationInputEvents.NavigateToConfirmationDeletionSearchHistoryPage -> navigateToConfirmationDeletionSearchHistoryPage()
            }
        }
        observeRationaleDialogResult()
        initLandingDestination()
    }

    private fun initLandingDestination() {
        val landingId = findNavController().previousBackStackEntry?.destination?.id
        val isSupportedLandingDestination = landingId != null && recentSearchDestinationIds.contains(landingId)
        viewModel.onLandingDestinationResolved(isSupportedLandingDestination)
    }

    override fun onResume() {
        super.onResume()
        viewModel.clearSelectedProperty()
    }

    private fun navigateBackWithRecentSearch(recentSearchId: String) {
        val landingId = findNavController().previousBackStackEntry?.destination?.id
        if (fromOtherTabs()) {
            resetDeepLinkNavigationArguments()
        }
        val carryPointsRates = landingId == R.id.homeFragment && fromOtherTabs()
        val extras = recentSearchExtras(recentSearchId, carryPointsRates)
        when (landingId) {
            R.id.homeFragment, R.id.homeSignedOutFragment -> {
                // Pop the dialog (and nested booking_location_selections graph when present) back to
                // the landing screen, then push SRP so the stack is landing -> searchResultsFragment.
                findNavController().navigateSafe(
                        R.id.action_locationInputDialogFragment_to_searchResultsFragment,
                        extras,
                        navOptions {
                            popUpTo(landingId) { inclusive = false }
                        },
                )
            }
            R.id.searchResultsFragment -> {
                findNavController().setNavigationResult(
                        RECENT_SEARCH_SELECTION,
                        extras,
                        R.id.searchResultsFragment,
                )
                navigateUp()
            }
            else -> navigateUp()
        }
    }

    private fun recentSearchExtras(recentSearchId: String, carryPointsRates: Boolean): Bundle =
            bundleOf(RECENT_SEARCH_ID to recentSearchId).apply {
                if (carryPointsRates) {
                    putBoolean(CommonConstants.IS_POINTS_RATES_ENABLED, isPointsRatesEnabled)
                }
            }

    private fun onNavigateBack() {
        if (fromOtherTabs()) {
            resetDeepLinkNavigationArguments()
            findNavController().setNavigationResultForEntry(
                    R.id.homeFragment, CommonConstants.IS_POINTS_RATES_ENABLED, isPointsRatesEnabled
            )
        }
        navigateUp()
    }

    private fun fromOtherTabs(): Boolean {
        val previousDestination = findNavController().previousBackStackEntry?.destination?.id
        return R.id.homeFragment == previousDestination && hostGraphId != R.id.homeFragment && hostGraphId != -1
    }

    /**
     * Clears the "came from another tab" markers that were recorded on the host NavHostFragment
     * when this dialog was opened through a cross-tab deep link.
     *
     * Without this, BackPressHelper keeps sending the user back to the tab they came from, even
     * while they are browsing normally inside the home tab:
     * FNA -> locationInput (on top of home) -> select a city -> back to home -> open any 2nd level
     * page of home -> back, would return to the FNA page.
     */
    private fun resetDeepLinkNavigationArguments() {
        val hostFragment =
                activity?.supportFragmentManager?.findFragmentById(R.id.content_layout) as? NavHostFragment
        hostFragment?.arguments?.apply {
            putInt(MRTBottomNavigationController.KEY_BACK_PRESS_SELECTED_ITEM_ID, -1)
            putInt(MRTBottomNavigationController.KEY_DEEP_LINK_STARTING_DESTINATION_ID, -1)
            putInt(MRTBottomNavigationController.KEY_DEEP_LINK_STARTING_SIGN_IN_DESTINATION_ID, -1)
        }
    }

    /**
     * when tapping right top "X" icon
     * if it is triggered by deeplink from other tabs ,need to back to previous tab
     * else , just popup
     */
    private fun onCancelSearch() {
        if (fromOtherTabs()) {
            navigateBack()
        }
        navigateUp()
    }

    private fun navigateToMapView() {
        val destinationId = findNavController().previousBackStackEntry?.destination?.id
        when (destinationId) {
            R.id.searchResultsFragment -> {
                findNavController().setNavigationResult(IS_MAP_VIEW_SEARCH, true)
                navigateUp()
            }

            R.id.homeFragment, R.id.homeSignedOutFragment -> {
                viewModel.applyStagingChange(isPointsRatesEnabled)
            }

            else -> navigateUp()
        }
    }

    private fun navigateToCalendar() {
        findNavController().navigateSafe(R.id.action_locationInputDialogFragment_to_searchCalendarDialogFragment)
    }

    /**
     *  Navigates to either the search option screen or Your Search if FF is on.
     *
     *  @param isMGPYourSearchEnabled: if true navigate to Your Search
     */
    private fun navigateToSearchOptions(isMGPYourSearchEnabled: Boolean) {
        MGPSearchUtils.getSearchInputNavId(
                originFragmentID = TAG,
                yourSearchFF = isMGPYourSearchEnabled,
        )?.let {
            val bundle = bundleOf(SearchResultsFragment.SHOW_YOUR_SEARCH_ARGS_KEY to true)
            findNavController().navigateSafe(it, bundle)
        }
    }

    /**
     * Navigates to the search results based on user's recent search data.
     */
    private fun navigateToSearchResults() {
        findNavController().navigateSafe(R.id.action_locationInputDialogFragment_to_searchResultsFragment)
    }

    /**
     * Navigates to the room list menu with users selected property.
     */
    private fun navigateToRoomList() {
        findNavController().navigateSafe(R.id.action_locationInputDialogFragment_to_roomListFragment)
    }

    /**
     * Navigates to the review reservation screen with the users selected property.
     */
    private fun navigateToReviewReservation() {
        findNavController().navigateSafe(
                R.id.action_locationInputDialogFragment_to_reviewReservationFragment
        )
    }

    /**
     * Navigates to the specific property's hotel details page.
     *
     * @param propertyCode: the property being viewed by the user
     */
    private fun navigateToHotelDetails(propertyCode: String) {
        val bundle = bundleOf(
                HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode,
                HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to HomeFragment.TAG
        )
        findNavController().navigateSafe(
                R.id.action_locationInputDialogFragment_to_hotelDetailsFragment,
                args = bundle
        )
    }

    private fun navigateToEventDetails(eventId: String) {
        // TODO: Refine and test in https://marriottcloud.atlassian.net/browse/APP-32722
        findNavController().navigateSafe(
                R.id.action_locationInputDialogFragment_to_groupReservationFragment,
                args = GroupReservationLandingFragmentArgs(
                    eventId = eventId
                ).toBundle()
        )
    }

    private fun navigateToConfirmationDeletionSearchHistoryPage(){
        findNavController().navigateSafe(
                R.id.action_locationInputDialogFragment_to_confirmDeletionSearchHistoryFragment
        )
    }

    /**
     * If the user denied location permissions, alert the user the app needs location access
     * for this activity. Prompts them to go to app settings.
     */
    private fun displayPermissionError() {
        context?.simpleDialog(
                title = R.string.SEARCH_LOCATION_REQUEST_ACCESS,
                body = R.string.SEARCH_LOCATION_REQUEST_ACCESS_BODY,
                positive = R.string.GO_TO_SETTINGS,
                negative = R.string.GENERAL_DISMISS_BUTTON
        ) {
            if (it == DialogSelection.Positive) {
                // navigate the user to their app settings to grant permission there.
                context?.openApplicationSettings()
            }
        }
    }

    /**
     * If the user granted location permissions but their location is turned off, alert the user
     * the app needs location services on for this activity. Prompts them to go to location
     * settings.
     */
    private fun displayLocationDisabledError() {
        context?.simpleDialog(
                title = null,
                body = R.string.SEARCH_LOCATION_SERVICES_DISABLED,
                positive = R.string.GO_TO_SETTINGS,
                negative = R.string.GENERAL_DISMISS_BUTTON
        ) {
            if (it == DialogSelection.Positive) {
                // navigate the user to their location settings to turn on GPS.
                context?.openLocationServices()
            }
        }
    }

    /**
     * Show custom rationale dialog before showing the system location dialog,
     * in order to strictly to Huawei's application market rules.
     */
    private fun showLocationRationaleDialog(
            events: LocationInputEvents.ShowLocationRationaleDialog
    ) {
        ActionDialogFragmentArgs(
                iconRes = R.drawable.ic_location_10,
                titleRes = events.titleRes,
                subtitleRes = events.contentRes,
                buttonRes = events.buttonRes,
                brandCode = ""
        ).let {
            findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_components_10,
                    resId = R.id.actionDialogFragment,
                    args = it.toBundle(),
            )
        }
    }

    /**
     * Request location permission for the activity.
     */
    private fun requestLocationPermission() {
        locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    /**
     * Observe the action taken by the user.
     */
    private fun observeRationaleDialogResult() =
            findNavController().getNavigationResult<ActionDialogResult?>(
                    ActionDialogFragment.ACTION_DIALOG_RESULT
            )
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let { result ->
                            if (result.positivePressed == true &&
                                viewModel.isLocationPermissionRequestResult(result.titleRes)
                            ) {
                                // If users clicked the button "Enable Now", show loading dialog
                                toggleFullScreenLoaderVisibility(true)
                                requestLocationPermission()
                            }
                            findNavController().setNavigationResult(
                                    ActionDialogFragment.ACTION_DIALOG_RESULT,
                                    null
                            )
                        }
                    }
}
