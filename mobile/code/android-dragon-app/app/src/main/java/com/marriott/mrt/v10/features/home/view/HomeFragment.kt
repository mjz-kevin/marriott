package com.marriott.mrt.v10.features.home.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.core.net.toUri
import androidx.core.os.bundleOf
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.card.MaterialCardView
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils.isBopDeeplink
import com.marriott.mrt.v10.core.location.Location
import com.marriott.mrt.v10.core.location.LocationFailure
import com.marriott.mrt.v10.core.location.LocationNoGPS
import com.marriott.mrt.v10.core.location.LocationNoPermissions
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.networking.dem.response.TargetResponse
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupEventType
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.BookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.GroupReservationLandingFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view.OfferDetailsFragmentArgs
import com.marriott.mrt.v10.features.common.location.LocationService
import com.marriott.mrt.v10.features.common.location.displayLocationDisabledError
import com.marriott.mrt.v10.features.common.location.displayPermissionError
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.common.utils.CommonConstants
import com.marriott.mrt.v10.features.home.tracker.HOME_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.home.view_model.HomeEvents
import com.marriott.mrt.v10.features.home.view_model.HomeViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view.NewPromotionDetailsFragment
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view.CheckInFragment
import com.marriott.mrt.v10.features.trips.sub_features.checkout.view.CheckoutFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view.MobileKeyBottomSheetFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view.MobileKeyBottomSheetFragmentArgs
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragment
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResultForEntry
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResultForEntry
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view.CheckInFragment as LegacyCheckInFragment

@AndroidEntryPoint
class HomeFragment : MarriottBaseComposeFragment<HomeViewModel>() {

    override val viewModel: HomeViewModel by viewModels()

    val args: HomeFragmentArgs by navArgs()

    override val pageName: String
        get() = HOME_TRACKING_PAGE_NAME

    @Inject
    lateinit var webController: WebController
    @Inject
    lateinit var locationService: LocationService

    companion object {
        val TAG: String by lazy { HomeFragment::class.simpleName ?: "HomeFragment" }
        private const val SEARCH_BAR_ANIMATION_DURATION: Long = 200
    }

    private val locationPermission =
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {
                viewModel.requestLocationPromission()
            }
    override fun statusBarIconDisplayColor(): StatusIconColors {
        return StatusIconColors.LIGHT
    }

    override fun getSignInDestinationId() = R.id.homeSignedOutFragment

    @Composable
    override fun Content() {
        HomeView(viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isBopDeeplink()) {
            viewModel.updateSearchHubCollapsed(false)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeWishlistSelected()
        observeEvents()
        if (!isBopDeeplink()) {
            viewModel.refreshSearchHubFromRecentSearch()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.handleDeeplink(args.url, args.title)
        if (isBopDeeplink()) {
            activity?.intent = Intent()
        }
    }

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    private fun observeEvents() {
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is HomeEvents.NavigateToAccountHub -> handleNavigateToAccountHubEvent()
                is HomeEvents.NavigateToRoomsAndGuestsInput -> navigateToRoomsAndGuests()
                is HomeEvents.NavigateToSpecialRatesInputScreen -> navigateToSpecialRatesInputScreen()
                is HomeEvents.NavigateToLocationInputScreen -> navigateToLocationInputScreen()

                is HomeEvents.NavigateToWeb -> navigateToWeb(it.url, it.title)
                is HomeEvents.NavigateToPromotionDetail -> navigateToPromotionDetail(it.promotionId)

                is HomeEvents.NavigateToHotelDetails -> navigateToHotelDetails(it.propertyCode)
                is HomeEvents.NavigateToEventDetails -> navigateToEventDetails(it.eventId, it.eventType)
                is HomeEvents.NavigateToOfferDetails -> navigateToOfferDetails(
                        it.offerId,
                        it.pageName
                )

                is HomeEvents.NavigateToMobileKey -> navigateToMobileKeyBottomSheetFragment(
                        confirmationNumber = it.confirmationId,
                        shouldTriggerUnlock = true
                )

                is HomeEvents.NavigateToCheckIn -> navigateToCheckIn(
                        it.confirmationId,
                        it.pageName,
                        it.isRedesignEnabled,
                )

                is HomeEvents.NavigateToCheckOut -> navigateToCheckOut(it.confirmationId)
                is HomeEvents.StartMapNavigation -> startMapIntent(
                        it.lat,
                        it.long,
                        it.name,
                        it.address,
                        it.countryCode
                )

                is HomeEvents.DisplayMessage -> displayMessage(it)
                is HomeEvents.DisplayErrorMessage -> displayErrorMessage(it.message)
                is HomeEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        it.isVisible
                )

                is HomeEvents.NavigateToCoBrandWeb -> navigateToCoBrandWeb(it.url)
                is HomeEvents.NavigateToShare -> handleNavigateToShareEvent(it)
                is HomeEvents.DismissFullScreenLoader -> showErrorMsg(it.errorMessage)
                HomeEvents.NavigateToMobileKeyDebug -> navigateToMobileKeyDebug()
                HomeEvents.LoadDefaultHeroContent -> loadDefaultHeroContent(requireContext())?.let {
                    viewModel.defaultHeroContentLoaded(it)
                }
                HomeEvents.NavigateToSearchResults -> navigateToSearchResults()
                is HomeEvents.ShowLocationRationaleDialog -> locationService.showLocationRationaleDialog(
                        this, it.titleRes, it.contentRes, it.buttonRes
                )
                HomeEvents.RequestLocationPermission -> {
                    locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
                is HomeEvents.LocationResult -> handleLocationResult(it.location)
                is HomeEvents.NavigateToDialogCalendar -> navigateToSearchCalendarDialog()
            }
        }
        locationService.observeRationaleDialogResult(this) {
            toggleFullScreenLoaderVisibility(true)
            locationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        findNavController().getNavigationResultForEntry<Boolean>(
                R.id.homeFragment, CommonConstants.IS_POINTS_RATES_ENABLED
        )?.observe(viewLifecycleOwner) { isPointsRatesEnabled ->
            if (isPointsRatesEnabled) {
                viewModel.enablePointsAndRates()
                findNavController().setNavigationResultForEntry(
                        R.id.homeFragment, CommonConstants.IS_POINTS_RATES_ENABLED, false
                )
            }
        }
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

    private fun navigateToSearchCalendarDialog() {
        findNavController().navigateSafe(
                R.id.action_homeFragment_to_searchCalendarDialogFragment,
                BookingCalendarDialogFragmentArgs(applyChangesToSearch = false).toBundle()
        )
    }

    private fun loadDefaultHeroContent(context: Context): TargetResponse? {
        return ResourceUtils.readJsonResourceFile(
                context,
                R.raw.look_default_home_herotile,
                TargetResponse::class.java
        )
    }

    private fun navigateToRoomsAndGuests() {
        findNavController().navigateSafe(
            HomeFragmentDirections.actionHomeFragmentToRoomsAndGuestsDialogFragment(false)
        )
    }

    private fun navigateToSpecialRatesInputScreen() {
        findNavController().navigateSafe(
            HomeFragmentDirections.actionHomeFragmentToSpecialRatesDialogFragment(false)
        )
    }

    private fun handleNavigateToShareEvent(
            it: HomeEvents.NavigateToShare
    ) {
        requireContext().startShareIntent(
                text = it.text,
                broadcastReceiver = ActionableShareReceiver(),
                pageName = it.analyticsPageName,
                location = LONG_PRESS_MENU
        )
    }

    private fun displayMessage(message: HomeEvents.DisplayMessage) {
        showMessageSnackbarWithUserDismiss(getString(message.msgResId))
    }

    private fun handleNavigateToAccountHubEvent() {
        navigateToAccountHub()
    }

    override fun onDestroyView() {
        // for the case like :back_press -> show snack bar -> click any item or other tab
        (activity as? MainActivity)?.backPressSnackBar?.dismiss()
        findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
            CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
        super.onDestroyView()
        // todo should remove once search hub view state is separated from staging
        if (!isBopDeeplink()) {
            viewModel.restoreStagingFromSearch()
        }
    }

    private fun isBopDeeplink(): Boolean {
        return activity?.intent?.dataString?.toUri()?.isBopDeeplink() ?: false
    }

    fun navigateToHotelDetails(propertyCode: String) {
        val bundle = bundleOf(
            HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode,
            HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG
        )
        startActivity(
            MRTNavigationBuilder(R.navigation.home_10, R.id.hotelDetailsFragment)
                .addExtras(bundle)
                .buildIntent(context)
        )
    }

    private fun navigateToEventDetails(eventId: String, eventType: String) {
        val groupEventType = GroupEventType.fromString(eventType)
        startActivity(
            MRTNavigationBuilder(R.navigation.home_10, R.id.groupReservationFragment)
                .addExtras(
                    GroupReservationLandingFragmentArgs(
                        eventId = eventId,
                        groupEventType = groupEventType
                    ).toBundle()
                )
                .buildIntent(context)
        )
    }

    private fun observeWishlistSelected() {
        findNavController().getNavigationResult<WishListUtils.SelectedWishListData>(
            CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
            ?.observe(viewLifecycleOwner) { selectedWishList ->
                if (selectedWishList.title.isNotEmpty() && selectedWishList.propertyId.isNotEmpty()) {
                    displaySaveConfirmationSnackBar(
                        selectedWishList.title,
                        selectedWishList.propertyId
                    )
                }
            }
    }

    private fun navigateToWeb(url: String, title: String? = null) {
        webController.openWeb(url, this, title)
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun navigateToCoBrandWeb(url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                    HomeFragmentDirections.actionHomeFragmentToCoBrandWebFragment(webUrl = url)
            )
        }
    }

    private fun navigateToAccountHub() =
            startActivity(
                    MRTNavigationBuilder(
                            R.navigation.loyalty_account_hub_10,
                            R.id.accountHubFragment
                    )
                            .buildIntent(context)
            )

    /**
     * Triggers the exit animation for the search bar. When clicked, the search bar's
     * y position is animated, then the [endAction] is called to navigate the user to Location Input.
     */
    private fun animateSearchBarExit(searchBar: MaterialCardView, endAction: () -> Unit) {
        val location = IntArray(2)
        searchBar.getLocationOnScreen(location)
        val currentY = location[1]
        val statusBarHeight = ViewCompat.getRootWindowInsets(searchBar)
                ?.getInsets(WindowInsetsCompat.Type.systemBars())?.top ?: 0
        val targetY = statusBarHeight + resources.getDimension(R.dimen.space_large)
        val translationY = targetY - currentY
        searchBar.animate().translationYBy(translationY)
                .setDuration(SEARCH_BAR_ANIMATION_DURATION)
                .withEndAction(endAction).start()
    }

    /**
     * Navigates to Location Input.
     */
    private fun navigateToLocationInputScreen() {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.booking_location_selections_10,
                resId = R.id.locationInputDialogFragment
        )
    }

    private fun startMapIntent(
            lat: Double,
            long: Double,
            name: String,
            address: String,
            countryCode: String
    ) =
            DeviceUtils.Intents.openMaps(lat, long, name, address, countryCode)?.let {
                startActivity(it)
            }

    private fun navigateToMobileKeyDebug() =
            startActivity(
                    MRTNavigationBuilder(R.navigation.trips_10, R.id.mobileKeyDebugFragment)
                            .buildIntent(context)
            )

    /**
     * This function navigates to the MobileKey BottomSheet Fragment, where the user
     * can unlock and share their keys.
     */
    private fun navigateToMobileKeyBottomSheetFragment(confirmationNumber: String, shouldTriggerUnlock: Boolean) {
        mobileKeyBottomSheetFragmentListener()
        val args = MobileKeyBottomSheetFragmentArgs(
                tripId = confirmationNumber,
                shouldTriggerUnlock = shouldTriggerUnlock
        ).toBundle()

        findNavController().navigateSafeNestedGraph(
                args = args,
                nestedGraphId = R.id.mobile_key,
                resId = R.id.mobileKeyBottomSheetFragment
        )
    }

    /**
     * This creates a fragment listener that listens for the SharedMobileKey result
     * When we receive this result, HomeFragment will know to redisplay the mobileKeyBottomSheetFragment
     */
    private fun mobileKeyBottomSheetFragmentListener() {
        setFragmentResultListener(
                MobileKeyBottomSheetFragment.MOBILE_KEY_DIALOG_REQUEST
        ) { _, bundle ->
            val tripId =
                    bundle.getString(MobileKeyBottomSheetFragment.MOBILE_KEY_CONFIRMATION_NUMBER)
            if (tripId != null) {
                navigateToMobileKeyBottomSheetFragment(
                        confirmationNumber = tripId,
                        shouldTriggerUnlock = false
                )
            }
        }
    }

    private fun navigateToCheckOut(confirmationNumber: String) {
        val bundle = bundleOf(CheckoutFragment.CHECK_OUT_CONFIRMATION_NUMBER to confirmationNumber)
        startActivity(
                MRTNavigationBuilder(R.navigation.trips_10, R.id.checkoutFragment)
                        .addExtras(bundle)
                        .buildIntent(context)
        )
    }

    private fun navigateToCheckIn(
            confirmationNumber: String, pageName: String, isRedesignEnabled: Boolean
    ) {
        if (isRedesignEnabled) {
            val bundle = bundleOf(
                    CheckInFragment.CHECK_IN_CONFIRMATION_NUMBER to confirmationNumber,
                    CheckInFragment.CHECK_IN_SOURCE_PAGE_NAME to pageName
            )
            startActivity(
                    MRTNavigationBuilder(R.navigation.trips_10, R.id.checkInFragment)
                            .addExtras(bundle)
                            .buildIntent(context)
            )
        } else {
            val bundle = bundleOf(
                    LegacyCheckInFragment.CHECK_IN_CONFIRMATION_NUMBER to confirmationNumber,
                    LegacyCheckInFragment.CHECK_IN_SOURCE_PAGE_NAME to pageName
            )
            startActivity(
                    MRTNavigationBuilder(R.navigation.trips_10, R.id.legacyCheckInFragment)
                            .addExtras(bundle)
                            .buildIntent(context)
            )
        }
    }

    private fun navigateToPromotionDetail(promotionId: String) {
        val bundle = bundleOf(
                NewPromotionDetailsFragment.NEW_PROMOTION_DETAILS_PROMOTION_ID to promotionId
        )
        startActivity(
                MRTNavigationBuilder(
                        deepLinkGraphId = R.navigation.loyalty_account_hub_10,
                        R.id.newPromotionDetailFragment
                ).addExtras(bundle)
                        .buildIntent(context)
        )
    }

    private fun navigateToOfferDetails(offerId: String, pageName: String) {
        startActivity(
                MRTNavigationBuilder(R.navigation.home_10, R.id.offerDetailsFragment)
                        .addExtras(OfferDetailsFragmentArgs(offerId, pageName).toBundle())
                        .buildIntent(context)
        )
    }

    private fun showErrorMsg(errorMessage: Int?) {
        toggleFullScreenLoaderVisibility(false)
        errorMessage?.let {
            displayErrorMessage(errorMessageResId = it)
        }
    }

    private fun displaySaveConfirmationSnackBar(
            wishlistName: String,
            propertyId: String
    ) {
        showMessageSnackbarWithUserDismiss(
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                SnackbarDuration.Long,
                R.drawable.ic_heart_filled_wishlist_10,
                SnackbarAction(
                        getString(R.string.WISHLIST_CHANGE),
                        action = {
                            navigateToCreateWishList(
                                    propertyId = propertyId, isChangeClicked = true
                            )
                        },
                        hapticType = com.marriott.mrt.bonvoy_components.utils.HapticType.HAPTIC_TYPE_ACTION
                )
        )
    }

    private fun navigateToCreateWishList(propertyId: String, isChangeClicked: Boolean = false) {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_wishlist_10,
                resId = R.id.createNewWishListFragment,
                args = CreateWishListFragmentArgs(
                        propertyId = propertyId,
                        isChangeClicked = isChangeClicked
                ).toBundle()
        )
    }
}
