package com.marriott.mrt.v10.features.wishlist.wishListDetails.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentWishlistDetails10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.util.ADAUtils.accessibilityManager
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsEvent
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WishListDetailsFragment : MarriottBaseViewDataBindingFragment<LoyaltyFragmentWishlistDetails10Binding, WishListDetailsViewModel>() {

    companion object {
        val TAG: String by lazy {
            WishListDetailsFragment::class.simpleName ?: "WishListDetailsFragment"
        }

        private const val REMOVE_CARD_ANIMATION_DURATION = 200L
        private const val MOVE_CARD_ANIMATION_DURATION = 270L
    }

    override val viewModel: WishListDetailsViewModel by viewModels()

    private val args: WishListDetailsFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //if no id, we will pop the user back. Should never happen.
        args.wishListId?.let { viewModel.setData(it) } ?: kotlin.run { navigateBack() }

        binding.wishlistDetailsRecyclerView.itemAnimator?.removeDuration = REMOVE_CARD_ANIMATION_DURATION
        binding.wishlistDetailsRecyclerView.itemAnimator?.moveDuration = MOVE_CARD_ANIMATION_DURATION
        viewModel.isTalkBackTurnedOn = accessibilityManager.isEnabled

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                WishListDetailsEvent.NavigateBack -> {
                    viewModel.clearFilter()
                    navigateBack()
                }

                is WishListDetailsEvent.NavigateToHotelDetails -> navigateToHotelDetail(it.propertyCode)
                is WishListDetailsEvent.NavigateToWishlistOptionsDialogFragment -> navigateToWishlistOptionsDialogFragment(
                        it
                )

                is WishListDetailsEvent.FavoriteIsClicked -> {
                    showRemovePropertyDialog(it.propertyCode)
                }

                is WishListDetailsEvent.NavigateToHome -> navigateToHome()

                is WishListDetailsEvent.NavigateToMapView -> navigateToWishlistDetailsMapView(it.wishlistId)

                else -> {}
            }
        }
    }

    override fun onDestroy() {
        viewModel.clearFilter()
        super.onDestroy()
    }

    private fun navigateToWishlistDetailsMapView(wishlistId: String) {
        findNavController().navigateSafe(
                WishListDetailsFragmentDirections.actionWishlistDetailsFragmentToWishlistDetailsMapViewFragment(
                        wishListId = wishlistId
                )
        )
    }

    override fun getSignInDestinationId(): Int = R.id.wishlistSignedOutFragment

    override fun bindingInflater(): Inflater<LoyaltyFragmentWishlistDetails10Binding> = LoyaltyFragmentWishlistDetails10Binding::inflate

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

    private fun navigateToWishlistOptionsDialogFragment(event: WishListDetailsEvent.NavigateToWishlistOptionsDialogFragment) {
        findNavController().navigateSafe(
                WishListDetailsFragmentDirections.actionWishlistDetailsFragmentToWishlistOptionsDialogFragment(
                        title = event.title,
                        wishListId = event.wishListId,
                        propertyId = event.propertyIds.firstOrNull().orEmpty(),
                        propertyIds = event.propertyIds.toTypedArray()
                )
        )
    }

    private fun navigateToHome() {
        (activity as? MainActivity)?.navigateToHome()
        startActivity(
            MRTNavigationBuilder(
                deepLinkGraphId = R.navigation.home_10,
                deepLinkDestinationId = R.id.locationInputDialogFragment
            ).addGraphIdsToClear(R.navigation.loyalty_account_hub_10)
                .buildIntent(context)
        )
    }

    private fun showRemovePropertyDialog(propertyCode: String) {
        context?.simpleDialog(
                title = R.string.WISHLIST_DETAIL_PROPERTY_DELETE_ALERT_TITLE,
                body = R.string.WISHLIST_DETAIL_PROPERTY_DELETE_ALERT_BODY,
                positive = R.string.REWARDS_FREE_NIGHT_UNLINK_TEXT,
                negative = R.string.LANGUAGE_SELECTION_DIALOG_CANCEL_BUTTON
        ) { dialogSelection ->
            (dialogSelection as? DialogSelection.Positive)?.let {
                viewModel.removePropertyFromWishList(propertyCode)
            }
        }
    }

}
