package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsViewModel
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

@AndroidEntryPoint
class AccountDetailsFragment :
    MarriottBaseComposeFragment<AccountDetailsViewModel>() {

    override val viewModel: AccountDetailsViewModel by viewModels()

    val args: AccountDetailsFragmentArgs by navArgs()

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        args.accountActivityItem?.let {
            viewModel.setAccountActivityDetails(
                    accountActivityItem = it
            )
        }
    }

    @Composable
    override fun Content() {
        AccountDetailsView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        observeWishlistSelected()

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                AccountDetailsEvents.NavigateBack -> navigateBack()
                is AccountDetailsEvents.OnLocationClicked -> navigateToLocation(
                        it.latitude,
                        it.longitude,
                        it.name,
                        it.address,
                        it.countryCode
                )

                is AccountDetailsEvents.OnHotelBillClicked -> navigateToHotelBill(
                        it.folioId, it.propertyId
                )
                is AccountDetailsEvents.OnStayAgainClicked -> navigateToHotelDetail(it.propertyId)
                is AccountDetailsEvents.OnPhoneNumberClicked -> navigateToPhoneDialer(
                        it.phoneNumber
                )
                is AccountDetailsEvents.DisplayErrorMessage -> showErrorMessage(
                        errorMessage = it.errorMessage
                )
                is AccountDetailsEvents.DisplayMessage -> showMessageSnackbarWithUserDismiss(
                        it.message
                )
                is AccountDetailsEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        it.isVisible
                )
                is AccountDetailsEvents.DisplayConfirmationMessage -> displaySaveConfirmationSnackBar(
                        it.defaultWishList,
                        it.propertyId
                )
                is AccountDetailsEvents.NavigateToCreateWishList -> navigateToCreateWishList(
                        it.propertyId
                )
            }
        }
    }

    override fun onDestroyView() {
        findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
                CreateWishListFragment.KEY_WISHLIST_SELECTED
        )
        super.onDestroyView()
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

    private fun navigateToHotelBill(folioId: String, propertyId: String) {
        findNavController().navigateSafe(
                AccountDetailsFragmentDirections.actionAccountActivityDetailsFragmentToAccountActivityHotelBillFragment(
                        startDate = args.accountActivityItem?.startDate.getOrDefault(),
                        endDate = args.accountActivityItem?.endDate.getOrDefault(),
                        folioId = folioId,
                        propertyId = propertyId
                )
        )
    }

    private fun navigateToLocation(
            latitude: Double, longitude: Double, name: String, address: String, countryCode: String
    ) =
            DeviceUtils.Intents.openMaps(latitude, longitude, name, address, countryCode)?.let {
                startActivity(it)
            }

    private fun navigateToHotelDetail(propertyId: String) {
        val bundle = bundleOf(HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyId)
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.hotelDetailsFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }

    private fun navigateToPhoneDialer(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    /**
     * Displays [errorMessage] in an Alert
     *
     */
    private fun showErrorMessage(
            errorMessage: String,
            @BaseTransientBottomBar.Duration duration: Int = Snackbar.LENGTH_LONG
    ) {
        MRTSnackbar.makeAlertWithUserDismiss(requireView(), errorMessage, duration).show()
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
                        propertyId = propertyId, isChangeClicked = isChangeClicked
                ).toBundle()
        )
    }
}
