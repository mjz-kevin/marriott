package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import android.Manifest
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.app.ActivityCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.distinctUntilChanged
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.openApplicationSettings
import com.marriott.mrt.core.extensions.openLocationServices
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.persistence.models.filter.FilterChipType
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.BookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.FeeDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SEARCH_RESULT_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsEvents
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsViewModel
import com.marriott.mrt.v10.features.common.utils.CommonConstants
import com.marriott.mrt.v10.features.search.sub_features.location_input.view.LocationInputDialogFragment
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view.SpecialRatesDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragment
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale

@AndroidEntryPoint
class SearchResultsFragment : MarriottBaseComposeFragment<SearchResultsViewModel>() {

    companion object {
        val TAG: String by lazy {
            SearchResultsFragment::class.simpleName ?: "SearchResultsFragment"
        }

        const val SHOW_YOUR_SEARCH_ARGS_KEY = "isYourSearchVisible"
    }

    override val pageName = SEARCH_RESULT_TRACKING_PAGE_NAME

    override val viewModel: SearchResultsViewModel by viewModels()

    private val locationPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                val shouldShowRationale = ActivityCompat.shouldShowRequestPermissionRationale(
                        requireActivity(),
                        Manifest.permission.ACCESS_FINE_LOCATION
                )
                viewModel.locationPermissionReceived(shouldShowRationale)
            }

    private val args: SearchResultsFragmentArgs by navArgs()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun extendsIntoNavigationBarArea(): Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.updateGlobalVariables(args.searchCount)
    }

    @Composable
    override fun Content() {
        SearchResultsView(
                viewModel = viewModel
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeRationaleDialogResult()
        findNavController().getNavigationResult<WishListUtils.SelectedWishListData>(
                CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
                ?.observe(viewLifecycleOwner) { selectedWishList ->
                    displayWishlistSavedSnackBar(
                            selectedWishList.title,
                            selectedWishList.propertyId
                    )
                    findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
                            CreateWishListFragment.KEY_WISHLIST_SELECTED
                    )
                }

        findNavController().getNavigationResult<Boolean>(LocationInputDialogFragment.IS_MAP_VIEW_SEARCH)
                ?.observe(viewLifecycleOwner) { isMapViewSearch ->
                    if (isMapViewSearch) {
                        viewModel.updateFilterForMapViewSearch()
                        findNavController().setNavigationResult(LocationInputDialogFragment.IS_MAP_VIEW_SEARCH, false)
                    }
                }

        observeEvents()

        viewModel.viewState.distinctUntilChanged().observe(viewLifecycleOwner) {
            val geocoder = Geocoder(requireContext(), Locale.getDefault())
            viewModel.getAddressFromLatLong(geocoder, it.searchLocationLat, it.searchLocationLong)
        }

        // Home/SignedOut -> navigateSafe creates a new SRP: data arrives as nav args (onViewCreated).
        val appliedRecentSearch = applyRecentSearchIfPresent(arguments)
        arguments?.clear()

        // SRP -> dialog -> recent: existing SRP is reused (no second onViewCreated); dialog writes
        // to this entry's SavedStateHandle before navigateUp().
        findNavController().getNavigationResult<Bundle>(
                LocationInputDialogFragment.RECENT_SEARCH_SELECTION
        )?.observe(viewLifecycleOwner) { applyRecentSearchIfPresent(it) }

        if (!appliedRecentSearch) {
            when {
                args.requireLocation -> requestLocationPermission()
                else -> viewModel.startSearching()
            }
        }
    }

    private fun applyRecentSearchIfPresent(selection: Bundle?): Boolean {
        val recentSearchId =
                selection?.getString(LocationInputDialogFragment.RECENT_SEARCH_ID) ?: return false
        viewModel.closeTopModalAfterRecentSearch(
                id = recentSearchId,
                enablePointsAndRate = selection.getBoolean(
                        CommonConstants.IS_POINTS_RATES_ENABLED,
                        false
                ),
        )
        // Must clear by writing an empty Bundle: removeNavigationResult() calls
        // SavedStateHandle.remove(), which also removes + detaches the LiveData from
        // liveDatas, so this observer would never receive another selection again.
        // An explicit destination id is required because while the location dialog is
        // still on top of the stack, currentBackStackEntry is the dialog, not SRP.
        findNavController().setNavigationResult(
                LocationInputDialogFragment.RECENT_SEARCH_SELECTION,
                bundleOf(),
                R.id.searchResultsFragment,
        )
        return true
    }

    override fun onResume() {
        super.onResume()
        viewModel.skipRLMAnalytics = false
    }

    private fun observeEvents() = viewModel.observeEvents(lifecycleScope) {
        when (it) {
            SearchResultsEvents.NavigateToHotelDetails -> navigateToHotelDetails()
            SearchResultsEvents.NavigateBack -> navigateBack()
            SearchResultsEvents.NavigateToSearchResultsFilters -> navigateToSearchResultsFilters()
            SearchResultsEvents.NavigateToFreeNightAwardsInfo -> navigateToFreeNightAwardsInfo()
            SearchResultsEvents.LocationDisabledError -> displayLocationDisabledError()
            SearchResultsEvents.LocationPermissionError -> displayPermissionError()
            SearchResultsEvents.NavigateToWishListPrompt -> navigateToWishListPrompt()
            is SearchResultsEvents.NavigateToLocation -> navigateToLocation(it.shouldPopUpTo)

            is SearchResultsEvents.NavigateToCalendar -> navigateToSearchCalendarDialog(it.applyChangesToSearch)

            is SearchResultsEvents.NavigateToFlexCalendar -> navigateToFlexCalendar()

            is SearchResultsEvents.NavigateToRoomsAndGuests -> navigateToRoomsAndGuests(it.applyChangesToSearch)

            is SearchResultsEvents.NavigateToSpecialRates -> navigateToSpecialRates()

            SearchResultsEvents.NavigateToRoomList -> navigateToRoomList()

            is SearchResultsEvents.DisplayMaxOccupancyMessage -> displayMaxOccupancyMessage(
                    it.message
            )

            is SearchResultsEvents.DisplayMessage -> displayMessage(it.message)
            is SearchResultsEvents.DisplayLARFailureRetryMessage -> displayLARFailureRetryMessage(
                    it.message,
                    it.onRetry
            )

            is SearchResultsEvents.NavigateToDialer -> safeNavigateToDialer(it.phoneNumber)
            is SearchResultsEvents.NavigateToSingleChoiceFilter -> navigateToSingleChoiceFilter(
                    it.filterChipType
            )

            is SearchResultsEvents.DisplayWishlistSavedMessage -> displayWishlistSavedSnackBar(
                    it.defaultWishList,
                    it.propertyId
            )

            is SearchResultsEvents.NavigateToCreateWishList -> navigateToCreateWishList(
                    it.propertyId,
                    it.mode
            )

            is SearchResultsEvents.NavigateToFeeDescription -> navigateToFeeDetails(it.propertyId)
            is SearchResultsEvents.ShowLocationRationaleDialog -> showLocationRationaleDialog(it)
            is SearchResultsEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessageResId = it.stringResId
            )
        }
    }

    /**
     * observe the result of the Location Rationale Dialog
     */
    private fun observeRationaleDialogResult() {
        findNavController().getNavigationResult<ActionDialogResult?>(
                ActionDialogFragment.ACTION_DIALOG_RESULT
        )
                ?.observe(viewLifecycleOwner) { dialogResult ->
                    dialogResult?.let { result ->
                        if (viewModel.isLocationPermissionRequestResult(result.titleRes)) {
                            if (result.positivePressed == true) {
                                // If users clicked the button "Enable Now", show loading dialog
                                locationPermission.launch(
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            } else {
                                viewModel.locationPermissionReceived(true)
                            }
                        }
                        findNavController().setNavigationResult(
                                ActionDialogFragment.ACTION_DIALOG_RESULT,
                                null
                        )
                    }
                }
    }

    private fun requestLocationPermission() {
        if (viewModel.isNeedsLocationPermissions()) {
            viewModel.handlePermissionChecking()
        } else {
            viewModel.locationPermissionReceived(false)
        }
    }

    private fun showLocationRationaleDialog(
            event: SearchResultsEvents.ShowLocationRationaleDialog
    ) {
        ActionDialogFragmentArgs(
                iconRes = R.drawable.ic_location_10,
                titleRes = event.titleRes,
                subtitleRes = event.contentRes,
                buttonRes = event.buttonRes,
                brandCode = ""
        ).let {
            findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_components_10,
                    resId = R.id.actionDialogFragment,
                    args = it.toBundle(),
            )
        }
    }

    private fun navigateToCreateWishList(
            propertyId: String,
            mode: WishListMode,
            isChangeClicked: Boolean = false
    ) {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_wishlist_10,
                resId = R.id.createNewWishListFragment,
                args = CreateWishListFragmentArgs(
                        propertyId = propertyId,
                        wishlistMode = mode,
                        isChangeClicked = isChangeClicked
                ).toBundle()
        )
    }

    private fun navigateToFeeDetails(propertyId: String) {
        findNavController().navigateSafe(
                resId = R.id.action_searchResultsFragment_to_feeDetailsDialogFragment,
                args = FeeDetailsFragmentArgs(
                        propertyId = propertyId
                ).toBundle()
        )
    }

    private fun navigateToWishListPrompt() {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.sign_in,
                resId = R.id.wishListPromptFragment,
        )
    }

    private fun displayWishlistSavedSnackBar(
            wishlistName: String,
            propertyId: String
    ) {
        MRTSnackbar.makeMessageWithUserDismiss(
                requireView().rootView,
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                Snackbar.LENGTH_LONG
        ).setIcon(
                R.drawable.ic_heart_filled_wishlist_10
        ).addAction(R.string.WISHLIST_CHANGE, HapticType.HAPTIC_TYPE_ACTION) {
            navigateToCreateWishList(
                    propertyId = propertyId,
                    mode = WishListMode.VIEW,
                    isChangeClicked = true
            )
        }.setMarginBottom(R.dimen.space_xlarge).showHaptic()
    }

    private fun navigateToHotelDetails() {
        val bundle = bundleOf(HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG)
        findNavController().navigateSafe(
                R.id.action_searchResultsFragment_to_hotelDetailsFragment,
                bundle
        )
    }

    private fun navigateToRoomList() {
        findNavController().navigateSafe(R.id.action_searchResultsFragment_to_roomListFragment)
    }

    private fun navigateToSearchResultsFilters() {
        findNavController().navigateSafe(
                R.id.action_searchResultsFragment_to_searchResultsFiltersFragment
        )
    }

    private fun navigateToLocation(shouldPopUpTo: Boolean) {
        val navOptions: NavOptions? = if (shouldPopUpTo) {
            navOptions { popUpTo(R.id.homeFragment) }
        } else {
            null
        }
        findNavController().navigateSafe(
                resId = R.id.action_searchResultsFragment_to_locationInputDialogFragment,
                navOptions = navOptions
        )
    }

    private fun navigateToSpecialRates() {
        findNavController().navigateSafe(
                R.id.action_searchResultsFragment_to_specialRatesDialogFragment,
                SpecialRatesDialogFragmentArgs(
                        applyChangesToSearch = false
                ).toBundle()
        )
    }

    private fun navigateToFlexCalendar() {
        findNavController().navigateSafe(
                R.id.action_searchResultsFragment_to_flexBookingCalendarDialogFragment
        )
    }

    private fun navigateToSearchCalendarDialog(applyChangesToSearch: Boolean) {
        findNavController().navigateSafe(
                R.id.action_searchResultsFragment_to_searchCalendarDialogFragment,
                BookingCalendarDialogFragmentArgs(applyChangesToSearch = applyChangesToSearch).toBundle()
        )
    }

    private fun navigateToFreeNightAwardsInfo() {
        findNavController().navigateSafe(
                R.id.action_searchResultsFragment_to_freeNightAwardsInfoFragment
        )
    }

    private fun navigateToRoomsAndGuests(applyChangesToSearch: Boolean) {
        findNavController().navigateSafe(
                R.id.action_searchResultsFragment_to_roomsAndGuestsDialogFragment,
                RoomsAndGuestsDialogFragmentArgs(
                        applyChangesToSearch = applyChangesToSearch
                ).toBundle()
        )
    }

    private fun navigateToSingleChoiceFilter(filterChipType: FilterChipType) {
        findNavController().navigateSafe(
                SearchResultsFragmentDirections.actionSearchResultsFragmentToSingleChoiceFilterFragment(
                        filterChipType
                )
        )
    }

    private fun displayMessage(message: String) {
        MRTSnackbar.makeMessageWithUserDismiss(requireView().rootView, message).show()
    }

    private fun displayLARFailureRetryMessage(message: String, onRetry: () -> Unit) {
        MRTSnackbar.makeMessageAutoDismiss(requireView().rootView, message)
                .addAction(R.string.TRY_AGAIN, HapticType.HAPTIC_TYPE_ACTION) {
                    onRetry.invoke()
                }.show()
    }

    private fun displayMaxOccupancyMessage(message: String) {
        MRTSnackbar.makeMessageWithUserDismiss(requireView().rootView, message)
                .addAction(R.string.GENERAL_EDIT) {
                    navigateToRoomsAndGuests(true)
                }
                .show()
    }

    private fun displayLocationDisabledError() {
        context?.simpleDialog(
                title = null,
                body = R.string.SEARCH_LOCATION_SERVICES_DISABLED,
                positive = R.string.SETTINGS_PAGE_TITLE,
                negative = R.string.CANCEL_BUTTON_TITLE
        ) {
            when (it) {
                DialogSelection.Positive -> {
                    // navigate the user to their app settings to grant permission there.
                    context?.openLocationServices()
                }

                else -> {}
            }
        }
    }

    private fun displayPermissionError() {
        context?.simpleDialog(
                title = R.string.SEARCH_LOCATION_REQUEST_ACCESS,
                body = R.string.SEARCH_LOCATION_REQUEST_ACCESS_BODY,
                positive = R.string.CONFIRM_BUTTON_TITLE,
                negative = R.string.GENERAL_DISMISS_BUTTON
        ) {
            when (it) {
                DialogSelection.Positive -> {
                    // navigate the user to their app settings to grant permission there.
                    context?.openApplicationSettings()
                }

                else -> {}
            }
        }
    }
}
