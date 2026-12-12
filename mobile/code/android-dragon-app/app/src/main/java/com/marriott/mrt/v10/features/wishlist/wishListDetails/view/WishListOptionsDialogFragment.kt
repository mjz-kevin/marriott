package com.marriott.mrt.v10.features.wishlist.wishListDetails.view

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import androidx.fragment.app.setFragmentResultListener
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentWishlistOptionsDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view.CreateWishListFragmentArgs
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsEvent
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListDetailsViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

/**
 * This screen/dialog is presented to show options for modifying the wishlist
 */
@AndroidEntryPoint
class WishListOptionsDialogFragment : MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentWishlistOptionsDialog10Binding, WishListDetailsViewModel>() {

    override val viewModel: WishListDetailsViewModel by viewModels()

    private val args: WishListOptionsDialogFragmentArgs by navArgs()

    companion object {
        const val REQUEST_KEY_WISHLIST_RENAME = "REQUEST_KEY_WISHLIST_RENAME"
        const val RESULT_KEY_WISHLIST_RENAME = "RESULT_KEY_WISHLIST_RENAME"
    }

    override fun bindingInflater(): Inflater<LoyaltyFragmentWishlistOptionsDialog10Binding> {
        return LoyaltyFragmentWishlistOptionsDialog10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is WishListDetailsEvent.DeleteWishListEvent -> openDeleteConfirmationDialog()
                is WishListDetailsEvent.DisplayAPIErrorMessage -> showFailureMessage(it.errorMessage)
                is WishListDetailsEvent.NavigateBack -> navigateToWishlistFragment()
                is WishListDetailsEvent.DisplayProgressLoader -> toggleFullScreenLoaderVisibility(it.isVisible)
                is WishListDetailsEvent.OpenCreateWishListPopup -> navigateToCreateWishList(
                        args.wishListId,
                        args.propertyId,
                        args.propertyIds?.toList().orEmpty()
                )

                else -> {}
            }
        }
        setFragmentResultListener(RESULT_KEY_WISHLIST_RENAME) { _, bundle ->
            if (bundle.getBoolean(REQUEST_KEY_WISHLIST_RENAME)) {
                navigateUp()
            }
        }
    }

    @SuppressLint("StringFormatInvalid")
    private fun openDeleteConfirmationDialog() {
        context?.simpleDialog(
                title = resources.getString(R.string.MANAGE_WISHLIST_CONFIRM_DELETE_TITLE, args.title),
                body = resources.getString(R.string.MANAGE_WISHLIST_CONFIRM_DELETE_BODY),
                positive = resources.getString(R.string.WISHLIST_OPTIONS_DELETE),
                negative = resources.getString(R.string.CANCEL_BUTTON_TITLE),
                cancelable = false
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> viewModel.deleteWishList(args.wishListId)
                DialogSelection.Negative -> navigateUp()
                else -> {}
            }
        }
    }

    private fun showFailureMessage(errorMessage: String?) {
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(binding.root, it).show()
        }
    }

    private fun navigateToWishlistFragment() {
        findNavController().navigateSafe(
                WishListOptionsDialogFragmentDirections.actionWishlistOptionsDialogFragmentToWishlistFragment()
        )
    }

    private fun navigateToCreateWishList(wishListId: String, propertyId: String, propertyIds: List<String>) {
        val navOptions: NavOptions = navOptions {
            popUpTo(R.id.createNewWishListFragment) {
                inclusive = true
            }
        }

        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_wishlist_10,
                resId = R.id.createNewWishListFragment,
                args = CreateWishListFragmentArgs(
                        propertyId = propertyId,
                        wishListId = wishListId,
                        wishlistMode = WishListMode.RENAME,
                        propertyIds = propertyIds.toTypedArray()
                ).toBundle(),
                navOptions = navOptions
        )
    }
}
