package com.marriott.mrt.v10.features.wishlist.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentWishlist10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.core.util.HapticType
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.features.wishlist.view_model.WishListEvent
import com.marriott.mrt.v10.features.wishlist.view_model.WishListViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WishlistFragment : MarriottBaseViewDataBindingFragment<LoyaltyFragmentWishlist10Binding, WishListViewModel>() {

    companion object {
        val TAG: String by lazy {
            WishlistFragment::class.simpleName ?: "WishlistFragment"
        }
    }

    override val viewModel: WishListViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.wishlistSignedOutFragment

    override fun bindingInflater(): Inflater<LoyaltyFragmentWishlist10Binding> =
            LoyaltyFragmentWishlist10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.embraceMomentStartTransaction()
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is WishListEvent.NavigateToWishListDetails -> navigateToWishListDetails(it.wishListId)

                is WishListEvent.DisplayErrorMessage -> displayErrorMessage(it.errorMessage)
                is WishListEvent.DisplayProgressLoader -> toggleFullScreenLoaderVisibility(it.isVisible)

                is WishListEvent.NavigateToCreateWishList -> navigateToCreateWishList(
                    it.propertyId,
                    it.wishlistMode,
                    it.isCreateNewWishlist
                )
                is WishListEvent.DisplayConfirmationMessage -> displaySaveConfirmationSnackBar(
                        it.defaultWishList,
                        it.propertyId
                )

                is WishListEvent.NavigateToHotelDetails -> navigateToHotelDetail(it.propertyCode)
                is WishListEvent.ShowMaxWishlistLimitReachedMessage -> displayWishlistMaxLimitReachedSnackBar()
                is WishListEvent.NavigateBack -> navigateBack()
            }
        }
    }

    override fun onDestroyView() {
        viewModel.embraceMomentEndTransaction()
        super.onDestroyView()
    }

    private fun navigateToWishListDetails(wishListId: String) {
        findNavController().navigateSafe(
                WishlistFragmentDirections.actionWishlistFragmentToWishlistDetailsFragment(wishListId = wishListId)
        )
    }

    private fun displayErrorMessage(errorMessage: String?) {
        displayErrorMessage(
                errorMessage = errorMessage ?: getString(R.string.OOPS_SOMETHING_WENT_WRONG),
                navigateBack = false,
        )
    }

    private fun navigateToCreateWishList(propertyId: String, mode: WishListMode, isCreateNewWishlist: Boolean) {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_wishlist_10,
                resId = R.id.createNewWishListFragment,
                args = CreateWishListFragmentArgs(
                        propertyId = propertyId,
                        wishlistMode = mode,
                        isCreateNewWishList = isCreateNewWishlist
                ).toBundle()
        )
    }

    private fun displaySaveConfirmationSnackBar(
            wishlistName: String,
            propertyId: String
    ) {
        MRTSnackbar.makeMessageWithUserDismiss(
                binding.root,
                getString(R.string.SAVED_TO_WISHLIST_CONFIRMATION, wishlistName),
        ).setIcon(R.drawable.ic_heart_filled_10)
                .addAction(R.string.WISHLIST_CHANGE, HapticType.HAPTIC_TYPE_ACTION) {
                    navigateToCreateWishList(
                        propertyId = propertyId,
                        mode = WishListMode.VIEW,
                        isCreateNewWishlist = false
                    )
                }.showHaptic()
    }

    private fun navigateToHotelDetail(propertyCode: String) {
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

    private fun displayWishlistMaxLimitReachedSnackBar() {
        MRTSnackbar.makeAlertWithUserDismiss(
                binding.root,
                getString(R.string.WISHLIST_MAX_LIMIT_REACHED_MESSAGE),
                Snackbar.LENGTH_LONG
        ).show()
    }

}
