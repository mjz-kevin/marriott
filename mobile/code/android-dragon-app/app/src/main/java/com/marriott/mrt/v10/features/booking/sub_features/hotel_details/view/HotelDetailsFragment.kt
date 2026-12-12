package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.BookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view.CustomBrandInfoDialogFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HOTEL_DETAILS_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view.HotelDiningFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.SearchResultsFragment
import com.marriott.mrt.v10.features.search.sub_features.flex.view.FlexBookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragment
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HotelDetailsFragment :
    MarriottBaseComposeFragment<HotelDetailsViewModel>() {

    override val pageName = HOTEL_DETAILS_TRACKING_PAGE_NAME

    override val viewModel: HotelDetailsViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    companion object {
        val TAG: String by lazy { HotelDetailsFragment::class.simpleName ?: "HotelDetailsFragment" }

        const val HOTEL_DETAILS_PROPERTY_CODE = "HOTEL_DETAILS_PROPERTY_CODE"
        const val HOTEL_DETAILS_ORIGIN_NAME = "HOTEL_DETAILS_ORIGIN_NAME"
        const val HOTEL_DETAILS_BOOK_ENABLED = "HOTEL_DETAILS_BOOK_ENABLED"
    }

    @Composable
    override fun Content() {
        HotelDetailsView(viewModel, viewModel.hotelDetailsFooter)
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val propertyCode = arguments?.getString(HOTEL_DETAILS_PROPERTY_CODE)
        val originName = arguments?.getString(HOTEL_DETAILS_ORIGIN_NAME)
        //in some scenarios we show hotel details as informative rather than in the booking flow.
        val bookingEnabled = arguments?.getBoolean(HOTEL_DETAILS_BOOK_ENABLED, true).getOrTrue()

        viewModel.setNavArgs(originName, bookingEnabled)

        propertyCode?.let {
            viewModel.hotelDetailsFooter.updateGeneratedFromDeeplink(true)
            viewModel.setDeepLinkHotel(it)
        } ?: viewModel.getSelectedProperty()

        // clear any arguments so they aren't re-used.
        arguments?.clear()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.trackMarshaCode()
        findNavController().getNavigationResult<WishListUtils.SelectedWishListData>(
                CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
                ?.observe(viewLifecycleOwner) { selectedWishList ->
                    if (selectedWishList.title.isNotEmpty() && selectedWishList.propertyId.isNotEmpty()) {
                        viewModel.displaySaveConfirmationMessage(selectedWishList.title)
                    }
                    findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
                            CreateWishListFragment.KEY_WISHLIST_SELECTED
                    )
                }

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                HotelDetailsEvents.NavigateBack -> navigateBack()
                HotelDetailsEvents.NavigateToTransit -> navigateToTransit()
                HotelDetailsEvents.NavigateToAmenities -> navigateToAmenities()
                HotelDetailsEvents.NavigateToSpa -> navigateToSpa()
                HotelDetailsEvents.NavigateToFitness -> navigateToFitness()
                HotelDetailsEvents.NavigateToHousekeeping -> navigateToHousekeeping()
                HotelDetailsEvents.DisplayLoadingFailureMessage -> displayErrorMessage {
                    viewModel.getSelectedProperty(
                            true
                    )
                }

                HotelDetailsEvents.NavigateToWishListPrompt -> navigateToWishListPrompt()
                HotelDetailsEvents.NavigateToYourSearch -> navigateToYourSearch()
                is HotelDetailsEvents.NavigateToCustomBrandInfo -> navigateToCustomBrandInfo(
                        it.brandCode,
                        it.pageName
                )

                is HotelDetailsEvents.NavigateToCalendar -> navigateToCalendar()

                is HotelDetailsEvents.NavigateToFlexCalendar -> navigateToFlexCalendar(
                        it.isFromHotelDetailsOffer
                )

                is HotelDetailsEvents.NavigateToFlexDialogCalendar -> navigateToFlexDialogCalendar()

                is HotelDetailsEvents.NavigateToEditGuests -> navigateToEditGuests()

                is HotelDetailsEvents.NavigateToRoomList -> navigateToRoomList()
                is HotelDetailsEvents.NavigateToRoomRateList -> navigateToRoomRateList()
                is HotelDetailsEvents.NavigateToOfferCalendar -> navigateToOfferCalendar(
                        it.showOfferNudge,
                        it.isMGPYourSearchEnabled
                )

                is HotelDetailsEvents.NavigateToDining -> navigateToDining(
                        originPageName = it.originPageName
                )

                is HotelDetailsEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = it.errorMessage
                )

                is HotelDetailsEvents.StartMapNavigation -> startMapIntent(
                        it.lat,
                        it.long,
                        it.name,
                        it.address,
                        it.countryCode
                )

                is HotelDetailsEvents.NavigateToWebView -> startWebView(it.url, it.title)
                is HotelDetailsEvents.NavigateToAccessibility -> navigateToAccessibility()
                is HotelDetailsEvents.NavigateToAttractions -> navigateToAttractions()
                is HotelDetailsEvents.NavigateToShare -> requireContext().startShareIntent(
                        text = it.text,
                        pageName = it.pageName,
                        location = MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU,
                        propertyCode = it.propertyCode,
                        subject = it.emailSubject,
                        broadcastReceiver = ActionableShareReceiver()
                )

                is HotelDetailsEvents.NavigateToPhotoGallery -> navigateToPhotoGallery(it.category)
                is HotelDetailsEvents.NavigateToDialer -> safeNavigateToDialer(it.phoneNumber)
                is HotelDetailsEvents.NavigateToOfferDetails -> navigateToOfferDetails(
                        it.offerId,
                        it.pageName,
                        it.isFromHotelDetails,
                        it.fallbackRes
                )

                is HotelDetailsEvents.DisplayMessage -> {
                    MRTSnackbar.makeMessageWithUserDismiss(requireView(), it.message).show()
                }

                is HotelDetailsEvents.NavigateToCreateWishList -> navigateToCreateWishList(
                        it.propertyId,
                        it.wishlistMode
                )

                is HotelDetailsEvents.DisplayConfirmationMessage -> displaySaveConfirmationSnackBar(
                        it.defaultWishList,
                        it.propertyId
                )
            }
        }
    }

    private fun displaySaveConfirmationSnackBar(
            wishlistName: String,
            propertyId: String
    ) {
        showMessageSnackbarWithUserDismiss(
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                icon = R.drawable.ic_heart_filled_wishlist_10,
                additionalAction = SnackbarAction(
                        getString(R.string.WISHLIST_CHANGE),
                        action = {
                            navigateToCreateWishList(
                                    propertyId = propertyId,
                                    wishListMode = WishListMode.VIEW,
                                    isChangeClicked = true
                            )
                        },
                        hapticType = com.marriott.mrt.bonvoy_components.utils.HapticType.HAPTIC_TYPE_ACTION
                )
        )
    }

    private fun startWebView(url: String, title: String? = null) {
        webController.openWeb(url, this) {
            findNavController().navigateSafe(
                    HotelDetailsFragmentDirections.actionHotelDetailsToWebFragment(
                            url,
                            title.orEmpty()
                    )
            )
        }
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

    private fun navigateToCalendar() {
        findNavController().navigateSafe(R.id.action_hotelDetails_to_calendarDialogFragment)
    }

    private fun navigateToOfferCalendar(
            showOfferNudge: Boolean,
            isMGPYourSearchEnabled: Boolean
    ) {
        if (isMGPYourSearchEnabled) {
            val bundle = bundleOf(SearchResultsFragment.SHOW_YOUR_SEARCH_ARGS_KEY to true)
            findNavController().navigateSafe(
                    R.id.action_hotelDetails_to_searchResultsFragment,
                    bundle
            )
        } else {
            val args = BookingCalendarDialogFragmentArgs(
                    showOfferNudge = showOfferNudge,
                    moveToNextAfterApplying = true,
                    isFromHotelDetailsOffer = true,
            )
            findNavController().navigateSafe(
                    R.id.action_hotelDetails_to_calendarDialogFragment,
                    args.toBundle()
            )
        }
    }

    private fun navigateToFlexCalendar(isFromHotelDetailsOffer: Boolean = false) {
        val args = FlexBookingCalendarDialogFragmentArgs(
                isFromHotelDetailsOffer = isFromHotelDetailsOffer,
        )
        findNavController().navigateSafe(
                R.id.action_hotelDetails_to_flexBookingCalendarDialogFragment,
                args.toBundle(),
        )
    }

    private fun navigateToFlexDialogCalendar() {
        findNavController().navigateSafe(R.id.action_hotelDetails_to_flexBookingCalendarDialogFragment)
    }

    private fun navigateToEditGuests() {
        val bundle = bundleOf(
                RoomsAndGuestsDialogFragment.ROOMS_AND_GUEST_PRIORITIZED_PROPERTY to true
        )
        findNavController().navigateSafe(
                R.id.action_hotelDetails_to_roomsAndGuestsDialogFragment, bundle
        )
    }

    private fun navigateToRoomList() {
        findNavController().navigateSafe(R.id.action_hotelDetailsFragment_to_roomListFragment)
    }

    private fun navigateToRoomRateList() {
        findNavController().navigateSafe(R.id.action_hotelDetailsFragment_to_roomRateListFragment)
    }

    private fun navigateToTransit() = findNavController()
            .navigateSafe(R.id.action_hotelDetails_to_hotelTransitFragment)

    private fun navigateToAmenities() = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_booking_10,
                    resId = R.id.hotelAmenitiesFragment
            )

    private fun navigateToAccessibility() = findNavController()
            .navigateSafe(R.id.action_hotelDetails_to_hotelAccessibilityFragment)

    private fun navigateToAttractions() = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_booking_10,
                    resId = R.id.hotelAttractionsFragment
            )

    private fun navigateToDining(originPageName: String?) = findNavController()
            .navigateSafeNestedGraph(
                    args = HotelDiningFragmentArgs(
                            originPageName = originPageName
                    ).toBundle(),
                    nestedGraphId = R.id.shared_booking_10,
                    resId = R.id.hotelDiningFragment
            )

    private fun navigateToSpa() = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_booking_10,
                    resId = R.id.hotelSpaFragment
            )

    private fun navigateToFitness() = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_booking_10,
                    resId = R.id.hotelFitnessFragment
            )

    private fun navigateToOfferDetails(
            offerId: String,
            pageName: String,
            isFromHotelDetails: Boolean,
            fallbackImageRes: Int
    ) = findNavController().navigateSafe(
            HotelDetailsFragmentDirections.actionHotelDetailsToOfferDetailsFragment(
                    offerId,
                    pageName,
                    fallbackImageRes,
                    isFromHotelDetails
            )
    )

    private fun navigateToPhotoGallery(category: String?) = findNavController()
            .navigateSafe(
                    HotelDetailsFragmentDirections.actionHotelDetailsToPhotoGalleryFragment(
                            category
                    )
            )

    private fun navigateToCreateWishList(
            propertyId: String,
            wishListMode: WishListMode,
            isChangeClicked: Boolean = false
    ) = findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_wishlist_10,
            resId = R.id.createNewWishListFragment,
            args = CreateWishListFragmentArgs(
                    propertyId = propertyId,
                    wishlistMode = wishListMode,
                    isChangeClicked = isChangeClicked
            ).toBundle()
    )

    private fun navigateToWishListPrompt() = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.sign_in,
                    resId = R.id.wishListPromptFragment,
            )

    private fun navigateToHousekeeping() = findNavController()
            .navigateSafe(R.id.action_hotelDetails_to_hotelHousekeepingFragment)

    private fun navigateToYourSearch() {
        val bundle = bundleOf(SearchResultsFragment.SHOW_YOUR_SEARCH_ARGS_KEY to true)
        findNavController().navigateSafe(R.id.action_hotelDetails_to_searchResultsFragment, bundle)
    }

    private fun navigateToCustomBrandInfo(brandCode: String, pageName: String) =
            findNavController().navigateSafe(
                    resId = R.id.action_hotelDetails_to_customBrandInfoDialogFragment,
                    args = CustomBrandInfoDialogFragmentArgs(
                            brandCode = brandCode,
                            pageName = pageName,
                            showButton = false
                    ).toBundle()
            )
}
