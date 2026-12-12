package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.addCalendarEvent
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.persistence.models.booking.OrderAddedToProfile
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.PhotoFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view.MemberPromptFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.ReservationConfirmationViewModel
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.RESERVATION_CONFIRMATION_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationEvents
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view.RoomDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.SearchResultsFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.one_click_join.view.OneClickJoinFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view.CheckInFragment
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUAModifyMenuFragment
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUAModifyMenuFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUARequestFlowFragment
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUARequestFlowFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view.ReservationDetailsFragment
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragment
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.marriott.mrt.v10.features.trips.sub_features.check_in_legacy.view.CheckInFragment as LegacyCheckInFragment

@AndroidEntryPoint
class ReservationConfirmationFragment :
    MarriottBaseViewModelComposableFragmentV2<ReservationConfirmationViewModel>() {

    @Composable
    override fun Content() {
        ReservationConfirmationComposeUi.BuildComposeUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent
        )
    }

    override val pageName = RESERVATION_CONFIRMATION_TRACKING_PAGE_NAME

    @Inject
    lateinit var webController: WebController

    override val viewModel: ReservationConfirmationViewModel by viewModels()

    private val args: ReservationConfirmationFragmentArgs by navArgs()

    companion object {
        val TAG: String by lazy {
            ReservationConfirmationFragment::class.simpleName ?: "ReservationConfirmationComposeFragment"
        }
        const val RESERVATION_CONFIRMATION_ADD_ORDER_TO_PROFILE = "orderAdded"
        const val RESERVATION_CONFIRMATION_PAGE_SOURCE = "Reservation confirmation"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //Added this, as we are reusing room preference tiles from Review Reservation where we have header layout which need the GenericSectionDecorator
        //binding.reservationConfirmationPreferencesRecyclerView.addItemDecoration(GenericSectionDecorator(false))

        observeWishlistSelected()

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                ReservationConfirmationEvents.NavigateBack -> navigateBack()
                ReservationConfirmationEvents.NavigateToRateDetails -> navigateToRateDetails()
                ReservationConfirmationEvents.NavigateToPreferredCurrencyDialog -> navigateToPreferredCurrencyDialog()
                ReservationConfirmationEvents.DisplayNUACancelSuccess -> MRTSnackbar.makeMessageWithUserDismiss(
                    requireView(),
                    R.string.SNA_CANCEL_SUCCESS
                ).show()

                is ReservationConfirmationEvents.DisplayErrorMessage -> displayErrorMessage(it.errorMessage)
                is ReservationConfirmationEvents.NavigateToTrips -> navigateToTrips(it.orderAdded)
                is ReservationConfirmationEvents.NavigateToReservationDetails -> navigateToReservationDetails(
                    it.confirmationNumber
                )

                is ReservationConfirmationEvents.NavigateToLegacyReservationDetails -> navigateToLegacyReservationDetails(
                    it.confirmationNumber
                )

                is ReservationConfirmationEvents.NavigateToWebView -> startWebView(it.url)
                is ReservationConfirmationEvents.NavigateToMemberPrompt -> navigateToMemberPrompt(
                    it.prefillJoinUserInfo
                )
                is ReservationConfirmationEvents.NavigateToOneClickJoinPage -> navigateToOneClickJoin()
                is ReservationConfirmationEvents.NavigateToNUARequest -> navigateToNUA(it.confirmationNumber, it.isEdit)
                is ReservationConfirmationEvents.DisplayFullScreenLoader -> toggleFullScreenLoaderVisibility(
                    it.isVisible
                )

                is ReservationConfirmationEvents.NavigateToNUAModify -> navigateToModifyNUA(it.brandCode)
                is ReservationConfirmationEvents.NavigateToCheckIn -> navigateToCheckIn(
                    it.tripId,
                    it.pageName,
                    it.isRedesignEnabled
                )
                is ReservationConfirmationEvents.NavigateToCoBrandWebView -> startCoBrandWebView(it.url)
                is ReservationConfirmationEvents.NavigateToCreateWishList -> navigateToCreateWishList(
                    it.propertyId,
                    it.wishListMode
                )

                is ReservationConfirmationEvents.DisplayConfirmationMessage -> displaySaveConfirmationSnackBar(
                    it.defaultWishList,
                    it.propertyId
                )

                is ReservationConfirmationEvents.NavigateToSearchOptions -> navigateToSearchOptions(
                    it.isMGPYourSearchEnabled
                )

                is ReservationConfirmationEvents.NavigateToShareReservation -> requireContext().startShareIntent(
                    text = it.shareText,
                    subject = it.emailSubject,
                    pageName = it.analyticsPageName,
                    location = LONG_PRESS_MENU,
                    broadcastReceiver = ActionableShareReceiver()
                )

                is ReservationConfirmationEvents.AddToCalendar -> requireContext().addCalendarEvent(
                    it.title,
                    it.description,
                    it.location,
                    it.startMillis,
                    it.endMillis
                )

                is ReservationConfirmationEvents.NavigateToReviewReservation -> navigateToReviewReservation()
                is ReservationConfirmationEvents.NavigateToPhotoFragment -> navigateToPhotoFragment(
                    it.roomType,
                    it.imageURL,
                    it.propertyCode,
                    it.propertyName
                )

                is ReservationConfirmationEvents.NavigateToRoomDetails -> navigateToRoomDetails(
                    it.propertyCode,
                    it.roomType
                )
            }
        }

        viewModel.populatePaymentSummary(
            args.cardType,
            args.cardLabel,
            args.cardNumber,
            args.cardImage,
            args.summaryTiles.toList(),
            args.preferenceTiles.toList(),
            args.preferenceHeading
        )

        if (args.usedPoints) {
            viewModel.displayBalancePoints()
        }

        //Handle NUA Request Refreshes.
        findNavController().getNavigationResult<Boolean>(NUARequestFlowFragment.NUA_REQUEST_RESULT)
            ?.observe(this.viewLifecycleOwner) { nuaRefresh ->
                if (nuaRefresh) {
                    viewModel.refreshNUA()
                }
            }
    }

    override fun onResume() {
        super.onResume()
        viewModel.dataForAnalytics(args.usedPoints, args.isModifyBooking)

        /**
         * Call create room cards for scenarios where the user clicks back from room upgrade
         * or the screen comes back from background.  Making this call as the existing list may
         * have timed out or changed.
         */

        viewModel.updateRoomUpgradeCards()
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onDestroy() {
        findNavController().removeNavigationResult<Boolean>(NUARequestFlowFragment.NUA_REQUEST_RESULT)
        findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
            CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
        super.onDestroy()
    }

    override fun onPause() {
        /**
         * Call this to cancel the upgrade rooms job if it is still running.
         */
        viewModel.roomUpgradeVM.updateUpgradeRoomsJobStatus(shouldJobBeRunning = false)
        super.onPause()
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

    private fun navigateToSearchOptions(isMGPYourSearchEnabled: Boolean) {
        MGPSearchUtils.getSearchInputNavId(
            originFragmentID = TAG,
            yourSearchFF = isMGPYourSearchEnabled,
        )?.let {
            val bundle = bundleOf(SearchResultsFragment.SHOW_YOUR_SEARCH_ARGS_KEY to true)
            findNavController().navigateSafe(it, bundle)
        }
    }

    private fun navigateToTrips(addOrderToProfile: OrderAddedToProfile) {
        val bundle = bundleOf(
            RESERVATION_CONFIRMATION_ADD_ORDER_TO_PROFILE to addOrderToProfile
        )
        startActivity(
            MRTNavigationBuilder(
                R.navigation.trips_10,
                R.id.tripsFragment
            ).addGraphIdsToClear(
                R.navigation.home_10,
                R.navigation.loyalty_account_hub_10
            )
                .addExtras(bundle)
                .buildIntent(context)
        )
    }

    private fun navigateToReservationDetails(confirmationNumber: String) {
        val bundle = bundleOf(
            ReservationDetailsFragment.RESERVATION_DETAILS_CONFIRMATION_NUMBER to confirmationNumber
        )
        startActivity(
            MRTNavigationBuilder(
                R.navigation.trips_10,
                R.id.reservationDetailsFragment
            ).addGraphIdsToClear(
                R.navigation.home_10,
                R.navigation.loyalty_account_hub_10
            )
                .addExtras(bundle)
                .buildIntent(context)
        )
    }

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    private fun navigateToLegacyReservationDetails(confirmationNumber: String) {
        val bundle = bundleOf(
            ReservationDetailsFragment.RESERVATION_DETAILS_CONFIRMATION_NUMBER to confirmationNumber
        )
        startActivity(
            MRTNavigationBuilder(
                R.navigation.trips_10,
                R.id.legacyReservationDetailsFragment
            ).addGraphIdsToClear(
                R.navigation.home_10,
                R.navigation.loyalty_account_hub_10
            )
                .addExtras(bundle)
                .buildIntent(context)
        )
    }

    /**
     * After user has a successful booking goto CheckIn.
     */
    private fun navigateToCheckIn(tripId: String, pageName: String, isRedesignEnabled: Boolean) {
        if (isRedesignEnabled) {
            val bundle =
                bundleOf(
                    CheckInFragment.CHECK_IN_CONFIRMATION_NUMBER to tripId,
                    CheckInFragment.CHECK_IN_SOURCE_PAGE_NAME to pageName
                )
            startActivity(
                MRTNavigationBuilder(R.navigation.trips_10, R.id.checkInFragment)
                    .addGraphIdsToClear(R.navigation.home_10)
                    .skipTabBackStack()
                    .addExtras(bundle)
                    .buildIntent(context)
            )
        } else {
            val bundle =
                bundleOf(
                    LegacyCheckInFragment.CHECK_IN_CONFIRMATION_NUMBER to tripId,
                    LegacyCheckInFragment.CHECK_IN_SOURCE_PAGE_NAME to pageName
                )
            startActivity(
                MRTNavigationBuilder(R.navigation.trips_10, R.id.legacyCheckInFragment)
                    .addGraphIdsToClear(R.navigation.home_10)
                    .skipTabBackStack()
                    .addExtras(bundle)
                    .buildIntent(context)
            )
        }
    }

    private fun navigateToRateDetails() {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateDetailsFragment
        )
    }

    private fun navigateToPreferredCurrencyDialog() {
        findNavController().navigateSafe(R.id.action_reservationConfirmationFragment_to_preferredCurrencyFragment)
    }

    private fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                ReservationConfirmationFragmentDirections.actionReservationConfirmationFragmentToWebFragment(url)
            )
        }
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun startCoBrandWebView(url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                ReservationConfirmationFragmentDirections
                    .actionReservationConfirmationFragmentToCoBrandWebFragment(
                    webUrl = url
                )
            )
        }
    }

    private fun navigateToMemberPrompt(prefillJoinUserInfo: PrefillJoinUserInfo?) {
        val args = MemberPromptFragmentArgs(
            title = getString(R.string.RESERVATION_CONFIRMATION_MEMBER_PROMPT_TITLE),
            body = getString(R.string.RESERVATION_CONFIRMATION_MEMBER_PROMPT_BODY),
            prefillJoinUserInfo = prefillJoinUserInfo,
            pageSource = RESERVATION_CONFIRMATION_PAGE_SOURCE
        )
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.sign_in,
            resId = R.id.memberPromptFragment,
            args = args.toBundle()
        )
    }

    private fun navigateToOneClickJoin() {
        val args = OneClickJoinFragmentArgs(
            pageSource = RESERVATION_CONFIRMATION_PAGE_SOURCE
        )
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.sign_in,
            resId = R.id.oneClickJoinFragment,
            args = args.toBundle()
        )
    }

    private val nuaModifyObserver = Observer<String> { nuaModifyEvent ->
        findNavController().getNavigationResult<String>(
            NUAModifyMenuFragment.NUA_MODIFY_MENU_SELECTED
        )?.removeObservers(viewLifecycleOwner)
        when (nuaModifyEvent) {
            NUAModifyMenuFragment.NUA_MODIFY_MENU_CANCEL -> showCancelNUADialog()
            NUAModifyMenuFragment.NUA_MODIFY_MENU_EDIT -> viewModel.editNUARequest()
        }
    }

    private fun navigateToModifyNUA(brandCode: String?) {
        findNavController().removeNavigationResult<String>(NUAModifyMenuFragment.NUA_MODIFY_MENU_SELECTED)
        findNavController().getNavigationResult<String>(NUAModifyMenuFragment.NUA_MODIFY_MENU_SELECTED)
            ?.observe(viewLifecycleOwner, nuaModifyObserver)

        val args = NUAModifyMenuFragmentArgs(brandCode = brandCode)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.nuaModifyFragment,
            args = args.toBundle()
        )
    }

    private fun navigateToNUA(confirmationNumber: String, isEdit: Boolean) {
        val args = NUARequestFlowFragmentArgs(tripId = confirmationNumber, isEdit = isEdit)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.nuaRequestFlowFragment,
            args = args.toBundle()
        )
    }

    /**
     * Shows cancel reservation confirmation dialog message.
     */
    private fun showCancelNUADialog() {
        viewModel.processIntent(ReservationConfirmationIntent.OnShowCancelNuaDialogRequested)
    }

    private fun displaySaveConfirmationSnackBar(
        wishlistName: String,
        propertyId: String
    ) {
        kotlin.runCatching {
            MRTSnackbar.makeMessageWithUserDismiss(
                requireView(),
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                Snackbar.LENGTH_LONG
            ).setIcon(R.drawable.ic_heart_filled_wishlist_10)
                .addAction(R.string.WISHLIST_CHANGE, com.marriott.mrt.v10.core.util.HapticType.HAPTIC_TYPE_ACTION) {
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
    ) {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_wishlist_10,
            resId = R.id.createNewWishListFragment,
            args = CreateWishListFragmentArgs(
                propertyId = propertyId,
                wishlistMode = wishListMode,
                isChangeClicked = isChangeClicked
            ).toBundle()
        )
    }

    private fun navigateToReviewReservation() {
        findNavController().navigateSafe(R.id.action_reservationConfirmationFragment_to_reviewReservationFragment)
    }

    private fun navigateToPhotoFragment(roomType: String, imageURL: String, propertyCode: String, propertyName: String?) {
        val args = PhotoFragmentArgs(
            roomType = roomType,
            image = imageURL,
            propertyCode = propertyCode,
            propertyName = propertyName
        )
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.photoFragment,
            args = args.toBundle()
        )
    }

    private fun navigateToRoomDetails(propertyCode: String, roomTypeId: String) {
        val args = RoomDetailsFragmentArgs(propertyCode = propertyCode, roomTypeId = roomTypeId)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.roomDetailsFragment,
            args = args.toBundle()
        )
    }
}
