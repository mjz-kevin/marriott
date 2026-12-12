package com.marriott.mrt.v10.features.trips.sub_features.home.view

import android.os.Bundle
import android.view.View
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.snackbar.Snackbar
import com.marriott.components.generic_adapter.GenericAdapter
import com.marriott.components.view_extensions.setGenericAdapter
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.startShareIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentTripsHome10Binding
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LONG_PRESS_MENU
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.persistence.models.booking.OrderAddedToProfile
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.common.message_dialog.MessageDialogResult
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogFragment
import com.marriott.mrt.v10.features.common.message_dialog.view.MessageDialogFragmentArgs
import com.marriott.mrt.v10.features.common.message_dialog.view.MessageDialogWithButtonFragmentArgs
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view.MobileKeyBottomSheetFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.card.key_card.view.MobileKeyBottomSheetFragmentArgs
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragment
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class TripsFragment :
    MarriottBaseViewDataBindingFragment<TripsFragmentTripsHome10Binding, TripsViewModel>() {

    override val viewModel: TripsViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    companion object {
        val TAG: String by lazy { TripsFragment::class.java.simpleName ?: "TripsFragment" }
    }

    private var deeplinkToPage: Int? = null
    private val tabListAdapter = GenericAdapter()

    override fun getSignInDestinationId() = R.id.tripsSignedOutFragment
    override fun bindingInflater(): Inflater<TripsFragmentTripsHome10Binding> =
            TripsFragmentTripsHome10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //hold onto the adapter in fragment so it doesn't get destroyed with the view.
        binding.tripsPager.setGenericAdapter(tabListAdapter)

        observeTripEvents()
        observeActionDialogResult()
        observeMessageDialogResult()
        observeWishlistSelectedResult()

        arguments?.let { arguments ->
            TripsFragmentArgs.fromBundle(arguments).let { navArgs ->
                if (navArgs.isFromPush) {
                    navArgs.shareToken?.let { sharedToken ->
                        viewModel.handleSharedMobileKeyNotification(
                                sharedToken = sharedToken,
                                fid = DeepLinkUtils.fidForIntent(activity?.intent),
                                isFromPushNotification = true
                        )
                    }
                }
                when (navArgs.orderAdded) {
                    OrderAddedToProfile.SUCCESS -> displayOrderAddedSnackBar()
                    OrderAddedToProfile.FAILURE -> displayFailedToAddOrderSnackBar()
                    OrderAddedToProfile.NONE -> {
                    } // no action needed
                }
                // check if we need to scroll to a particular page
                deeplinkToPage = navArgs.tripsPage
            }
            arguments.clear()
        }

        binding.tripsPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                viewModel.onPageSelected(position)
            }
        })

        binding.tripsPager.setPageTransformer { _, _ ->
            deeplinkToPage?.let { index ->
                binding.tripsTabLayout.getTabAt(index)?.let { tab ->
                    // clear deeplink value and page transformer because we only need to scroll once.
                    deeplinkToPage = null
                    binding.tripsPager.setPageTransformer(null)
                    // select the page at index
                    tab.select()
                }
            }
        }
    }

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    private fun observeTripEvents() = viewModel.observeEvents(lifecycleScope) {
        when (it) {
            TripEvents.ScrollToTop -> binding.tripsPager.findViewById<RecyclerView>(R.id.trips_tab_item_recycler_view)
                    ?.smoothScrollToPosition(0)

            TripEvents.OnLoading -> binding.swipeRefreshLayout.isRefreshing = true
            TripEvents.OnUpdate -> binding.swipeRefreshLayout.isRefreshing = false
            TripEvents.NavigateToChatConversation -> navigateToChatConversation()
            is TripEvents.NavigateToBookSearchLocation -> navigateToBookSearchLocation()
            is TripEvents.NavigateToPreArrivalSonderBottomSheet -> navigateToPreArrivalSonderBottomSheet(
                    it.confirmationNumber
            )

            is TripEvents.NavigateToWebView -> startWebView(it.url)
            is TripEvents.NavigateToCheckIn -> navigateToCheckIn(
                it.confirmationNumber,
                it.pageName,
                it.isRedesignEnabled
            )
            is TripEvents.NavigateToChatMessage -> navigateToChatMessage(it.confirmationNumber)
            is TripEvents.NavigateToCheckOut -> navigateToCheckOutFragment(it.confirmationNumber)
            is TripEvents.NavigateToServiceRequests -> navigateToServiceRequestsFragment(it.confirmationNumber)
            is TripEvents.NavigateToCreateWishList -> navigateToCreateWishList(it.propertyCode)
            is TripEvents.NavigateToTripAlerts -> navigateToTripAlerts(it.confirmationNumber)
            is TripEvents.NavigateToGuestExperience -> navigateToGuestExperienceFragment(
                    it.confirmationNumber,
                    it.isFadeEnabled
            )
            is TripEvents.NavigateToFindReservation -> {
                navigateToFindReservationFragment()
            }

            is TripEvents.NavigateToHotelDetails -> {
                navigateToHotelDetails(it.propertyCode)
            }

            is TripEvents.NavigateToMobileKey -> navigateToMobileKeyFragment(
                    tripId = it.confirmationNumber,
                    sharedKeyToken = it.sharedKeyToken,
                    shouldTriggerUnlock = it.shouldTriggerUnlock
            )
            is TripEvents.NavigateToShare -> requireContext().startShareIntent(
                    text = it.message,
                    subject = it.emailSubject,
                    broadcastReceiver = ActionableShareReceiver(),
                    pageName = it.analyticsPageName,
                    location = LONG_PRESS_MENU
            )
            is TripEvents.NavigateToHotelBill -> navigateToHotelBill(
                    startDate = it.startDate,
                    endDate = it.endDate,
                    propertyCode = it.propertyCode
            )
            is TripEvents.DisplayMessageModal -> navigateToMessageDialog(
                    title = it.titleRes,
                    body = it.bodyRes,
                    detailsResList = it.detailResList,
                    button = it.buttonRes
            )
            is TripEvents.DisplayMessageModalWithButton -> navigateToMessageDialogWithButton(
                    title = it.titleRes,
                    body = it.bodyRes,
                    detailsResList = it.detailResList,
                    button = it.buttonRes
            )
            is TripEvents.NavigateToActionDialog -> navigateToActionDialog(
                    icon = it.icon,
                    title = it.title,
                    subtitle = it.subtitle,
                    button = it.button,
                    brandCode = it.brandCode,
                    dialogId = it.dialogId.orEmpty()
            )
            is TripEvents.NavigateToHotelBillUnavailable -> navigateToHotelBillUnavailable(
                    propertyName = it.propertyName,
                    phoneNumber = it.phoneNumber,
                    brandCode = it.brandCode,
                    endDate = it.endDate
            )
            is TripEvents.DisplayMessage -> {
                MRTSnackbar.makeMessageWithUserDismiss(requireView(), it.message).show()
            }
            is TripEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessage = it.errorMessage,
                    navigateBack = false
            )
            is TripEvents.DisplayConfirmationMessage -> displaySaveConfirmationSnackBar(
                    wishlistName = it.defaultWishList,
                    propertyId = it.propertyId
            )
        }
    }

    private fun observeWishlistSelectedResult() {
        findNavController().getNavigationResult<WishListUtils.SelectedWishListData>(
                CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
                ?.observe(viewLifecycleOwner) { selectedWishList ->
                    if (selectedWishList.title.isNotEmpty() && selectedWishList.propertyId.isNotEmpty()) {
                        displaySaveConfirmationSnackBar(
                                selectedWishList.title,
                                selectedWishList.propertyId
                        )
                        findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
                                CreateWishListFragment.KEY_WISHLIST_SELECTED
                        )
                    }
                }
    }

    private fun observeActionDialogResult() =
            findNavController().getNavigationResult<ActionDialogResult?>(ActionDialogFragment.ACTION_DIALOG_RESULT)
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let { result ->
                            viewModel.handleAction(
                                    titleRes = result.titleRes,
                                    positivePressed = result.positivePressed,
                                    dialogId = result.dialogId
                            )
                            findNavController().setNavigationResult(ActionDialogFragment.ACTION_DIALOG_RESULT, null)
                        }
                    }

    private fun observeMessageDialogResult() =
            findNavController().getNavigationResult<MessageDialogResult?>(
                    GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT
            )
                    ?.observe(viewLifecycleOwner) { dialogResult ->
                        dialogResult?.let {
                            viewModel.handleMessage(
                                    buttonRes = it.buttonRes,
                                    buttonPressed = it.buttonPressed
                            )
                            findNavController().setNavigationResult(
                                    GenericMessageDialogFragment.MESSAGE_DIALOG_RESULT,
                                    null
                            )
                        }
                    }

    private fun navigateToGuestExperienceFragment(tripId: String, isFadeEnabled: Boolean) = findNavController()
            .navigateSafe(
                TripsFragmentDirections
                                  .actionCurrentTripsCardToGuestExperienceFragment(
                                          tripId = tripId,
                                          enableFadeItems = isFadeEnabled
                                  )
            )

    private fun navigateToCheckIn(id: String, pageName: String, isRefresh: Boolean) {
        if (isRefresh) {
            findNavController().navigateSafe(
                    TripsFragmentDirections.actionTripsFragmentToCheckInFragment(
                            confirmationNumber = id,
                            originPageName = pageName
                    )
            )
        } else {
            findNavController().navigateSafe(
                TripsFragmentDirections.actionTripsFragmentToLegacyCheckInFragment(
                    tripId = id,
                    originPageName = pageName
                )
            )
        }
    }

    private fun navigateToFindReservationFragment() = findNavController()
            .navigateSafe(TripsFragmentDirections.actionTripsFragmentToFindReservationFragment())

    private fun navigateToCheckOutFragment(confirmationNumber: String) = findNavController()
            .navigateSafe(TripsFragmentDirections.actionTripsFragmentToCheckoutFragment(tripId = confirmationNumber))

    private fun navigateToServiceRequestsFragment(tripId: String) = findNavController()
            .navigateSafe(TripsFragmentDirections.actionCurrentTripsCardQuickActionToServiceRequest(tripId = tripId))

    private fun navigateToMobileKeyFragment(
            tripId: String,
            sharedKeyToken: String?,
            shouldTriggerUnlock: Boolean = false
    ) {
        mobileKeyFragmentResultListener()
        val args = MobileKeyBottomSheetFragmentArgs(
                tripId = tripId,
                sharedKeyToken = sharedKeyToken,
                shouldTriggerUnlock = shouldTriggerUnlock
        )

        findNavController().navigateSafeNestedGraph(
                args = args.toBundle(),
                nestedGraphId = R.id.mobile_key,
                resId = R.id.mobileKeyBottomSheetFragment
        )
    }

    private fun navigateToBookSearchLocation() {
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.homeFragment
                ).buildIntent(context)
        )
    }

    private fun navigateToPreArrivalSonderBottomSheet(
            confirmationNumber: String
    ) = findNavController().navigateSafe(
            TripsFragmentDirections.actionTripsFragmentToTripsSonderPreArrivalBottomSheet(
                    confirmationNumber = confirmationNumber
            )
        )

    private fun startWebView(url: String) =
            webController.openWeb(url, activity) {
                findNavController().navigateSafe(
                        TripsFragmentDirections.actionTripsFragmentToWebFragment(url)
                )
            }

    private fun navigateToHotelBill(startDate: String, endDate: String, propertyCode: String) =
            findNavController().navigateSafe(
                    TripsFragmentDirections.actionTripsFragmentToHotelBillFragment(
                            startDate,
                            endDate,
                            propertyCode
                    )
            )

    private fun navigateToChatMessage(confirmationNumber: String) = findNavController()
            .navigateSafe(TripsFragmentDirections.actionTripsFragmentToChatMessage(confirmationNumber))

    private fun navigateToChatConversation() = findNavController()
            .navigateSafe(TripsFragmentDirections.actionTripsFragmentToChatConversation())

    private fun navigateToHotelDetails(propertyCode: String) {
        val bundle = bundleOf(
                HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode,
                HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG
        )
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.hotelDetailsFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }

    private fun navigateToActionDialog(
            @DrawableRes icon: Int,
            @StringRes title: Int,
            @StringRes subtitle: Int,
            @StringRes button: Int,
            brandCode: String,
            dialogId: String?
    ) = ActionDialogFragmentArgs(
            brandCode = brandCode,
            iconRes = icon,
            titleRes = title,
            subtitleRes = subtitle,
            buttonRes = button,
            dialogId = dialogId
    ).let {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_components_10,
                resId = R.id.actionDialogFragment,
                args = it.toBundle(),
        )
    }

    private fun navigateToCreateWishList(propertyId: String, isChangeClicked: Boolean = false) = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_wishlist_10,
                    resId = R.id.createNewWishListFragment,
                    args = CreateWishListFragmentArgs(
                            propertyId = propertyId,
                            isChangeClicked = isChangeClicked
                    ).toBundle()
            )

    private fun navigateToTripAlerts(confirmationNumber: String) = findNavController()
            .navigateSafe(
                    TripsFragmentDirections.actionCurrentTripsCardToTripUpdatesFragment(
                            tripId = confirmationNumber
                    )
            )

    private fun navigateToMessageDialog(
            @StringRes title: Int,
            @StringRes body: Int,
            detailsResList: List<Int>,
            @StringRes button: Int
    ) {
        val args = MessageDialogFragmentArgs(
                titleRes = title,
                bodyRes = body,
                detailsResList = detailsResList.toIntArray(),
                buttonRes = button
        )
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_components_10,
                resId = R.id.messageDialogFragment,
                args = args.toBundle()
        )
    }

    private fun navigateToMessageDialogWithButton(
            @StringRes title: Int,
            @StringRes body: Int,
            detailsResList: List<Int>,
            @StringRes button: Int
    ) {
        val args = MessageDialogWithButtonFragmentArgs(
                titleRes = title,
                bodyRes = body,
                detailsResList = detailsResList.toIntArray(),
                buttonRes = button
        )
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_components_10,
                resId = R.id.messageDialogWithButtonFragment,
                args = args.toBundle()
        )
    }

    private fun navigateToHotelBillUnavailable(
            propertyName: String,
            phoneNumber: String,
            brandCode: String,
            endDate: String
    ) = findNavController().navigateSafe(
            TripsFragmentDirections.actionTripsFragmentToHotelBillUnavailableFragment(
                    propertyName = propertyName,
                    phoneNumber = phoneNumber,
                    brandCode = brandCode,
                    endDate = endDate
            )
    )

    /**
     * This function creates a fragment listener for SharedMobileKeyResult
     * When we receive this result, TripsFragment will reDisplay MobileKeyBottomSheet.
     */
    private fun mobileKeyFragmentResultListener() {
        setFragmentResultListener(MobileKeyBottomSheetFragment.MOBILE_KEY_DIALOG_REQUEST) { _, bundle ->
            val tripId = bundle.getString(MobileKeyBottomSheetFragment.MOBILE_KEY_CONFIRMATION_NUMBER)
            if (tripId != null) {
                viewModel.navigateToMobileKey(
                        confirmationNumber = tripId,
                        shouldTriggerUnlock = false
                )
            }
        }
    }

    private fun displayFailedToAddOrderSnackBar(
            @StringRes errorMessageResId: Int = R.string.TRIPS_UNABLE_TO_ADD_ORDER_TO_PROFILE
    ) = MRTSnackbar.makeMessageWithUserDismiss(requireView(), errorMessageResId, dismissOnDetach = true)
            .addAction(R.string.CONTINUE_BUTTON_TITLE) { navigateToFindReservationFragment() }
            .show()

    private fun displayOrderAddedSnackBar(
            @StringRes successMessageResId: Int = R.string.TRIPS_ORDER_ADDED_TO_PROFILE
    ) {
        MRTSnackbar.makeMessageWithUserDismiss(requireView(), successMessageResId).show()
        viewModel.refreshActiveTrips()
    }

    private fun displaySaveConfirmationSnackBar(
            wishlistName: String,
            propertyId: String
    ) {
        MRTSnackbar.makeMessageWithUserDismiss(
                binding.root,
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
                Snackbar.LENGTH_LONG
        ).setIcon(R.drawable.ic_heart_filled_wishlist_10)
                .addAction(R.string.WISHLIST_CHANGE, HapticType.HAPTIC_TYPE_ACTION) {
                    navigateToCreateWishList(propertyId = propertyId, isChangeClicked = true)
                }.showHaptic()
    }

}
