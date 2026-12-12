package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationLandingEvents
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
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

/**
 * Fragment for display of group reservation details - we arrive here via a group reslink (deep link)
 * and subsequently link out to hotel details and room list for booking of a room with a
 * group rate.
 */
@AndroidEntryPoint
class GroupReservationLandingFragment :
    MarriottBaseComposeFragment<GroupReservationViewModel>() {

    override val viewModel: GroupReservationViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    private val args: GroupReservationLandingFragmentArgs by navArgs()

    companion object {
        private val TAG = GroupReservationLandingFragment::class.simpleName
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        BonvoyTheme {
            GroupReservationScreen(viewModel)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // fetch event details
        viewModel.fetchEventDetails(
            eventId = args.eventId,
            eventType = args.eventType
        )

        viewModel.clearGroupReservationEventInBookingModel()

        setupDefaultWishlistNavigation()

        // observe events
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                GroupReservationLandingEvents.NavigateBack -> navigateBack()
                GroupReservationLandingEvents.NavigateToWishListPrompt -> navigateToWishListPrompt()
                is GroupReservationLandingEvents.OpenLink -> openEventLink(
                    url = it.url
                )

                is GroupReservationLandingEvents.NavigateToHotelDetails -> navigateToHotelDetails()
                GroupReservationLandingEvents.NavigateToRoomList -> navigateToRoomList()
                is GroupReservationLandingEvents.DisplayErrorMessage -> navigateBackWithError(
                    errorMessage = it.errorMessage
                )

                is GroupReservationLandingEvents.DisplayWishlistSavedMessage -> displayWishlistSavedSnackBar(
                    it.wishlistName,
                    it.propertyId
                )

                is GroupReservationLandingEvents.NavigateToCreateWishList -> navigateToCreateWishList(
                    propertyId = it.propertyId,
                    wishListMode = it.mode,
                )
            }
        }
    }

    private fun openEventLink(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                GroupReservationLandingFragmentDirections.actionGroupReservationFragmentToStandardWebViewFragment(
                    url = it,
                )
            )
        }
    }

    private fun navigateToHotelDetails() {
        val bundle = bundleOf(
            HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG
        )
        findNavController().navigateSafe(R.id.action_groupReservationFragment_to_hotelDetailsFragment, args = bundle)
    }

    private fun navigateToRoomList() {
        findNavController().navigateSafe(R.id.action_groupReservationFragment_to_roomRateListFragment)
    }

    private fun setupDefaultWishlistNavigation() {
        // add property directly to wishlist in the event thwt there is a default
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
        view?.run {
            MRTSnackbar.makeMessageWithUserDismiss(
                this,
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                Snackbar.LENGTH_LONG
            ).setIcon(R.drawable.ic_heart_filled_wishlist_10)
                .addAction(R.string.WISHLIST_CHANGE, HapticType.HAPTIC_TYPE_ACTION) {
                    navigateToCreateWishList(
                        propertyId = propertyId,
                        wishListMode = WishListMode.VIEW,
                        isChangeClicked = true
                    )
                }
                .showHaptic()
        }
    }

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

    /**
     * A temporary workaround (described in https://marriottcloud.atlassian.net/browse/APP-30513)
     * to ensure we actually show the error snackbar when navigating back.
     */
    private fun navigateBackWithError(errorMessage: String) {
        activity?.window?.decorView?.rootView?.let {
            MRTSnackbar.makeMessageWithUserDismiss(it, errorMessage).show()
        }
        navigateBack()
    }
}
