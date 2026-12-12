package com.marriott.mrt.v10.features.wishlist.create_wishlist.view

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.setFragmentResult
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.util.HapticUtils
import com.marriott.mrt.v10.features.wishlist.common.WishListUtils
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model.CreateWishListEvent
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model.CreateWishListViewModel
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view.WishListDetailsFragmentArgs
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view.WishListOptionsDialogFragment.Companion.REQUEST_KEY_WISHLIST_RENAME
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view.WishListOptionsDialogFragment.Companion.RESULT_KEY_WISHLIST_RENAME
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CreateWishListFragment :
    MarriottBaseComposeBottomSheetDialogFragment<CreateWishListViewModel>() {
    override val viewModel: CreateWishListViewModel by viewModels()

    @Composable
    override fun Content() {
        CreateWishListView(viewModel)
    }

    private val args: CreateWishListFragmentArgs by navArgs()

    companion object {
        const val KEY_WISHLIST_SELECTED = "wishlistSelected"
        const val KEY_WISHLIST_REMOTE_UPDATED = "wishlistRemoteUpdated"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.updateWishlistDataFromFragment(
                args.wishListId,
                args.propertyId,
                args.wishlistMode,
                args.isChangeClicked,
                args.isCreateNewWishList
        )
    }

    override fun onDismiss(dialog: DialogInterface) {
        lifecycleScope.launch {
            viewModel.updateRemoteWishlist()
            super.onDismiss(dialog)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val bottomSheetDialog = dialog as BottomSheetDialog
        val bottomSheetBehavior = bottomSheetDialog.behavior
        //setting max to height of the device
        bottomSheetBehavior.maxHeight = resources.displayMetrics.heightPixels
        //Setting peek height of half of device height, as per req user must drag the sheet
        //manually after sheet reaches half of the device height
        bottomSheetBehavior.peekHeight = (resources.displayMetrics.heightPixels * 0.5).toInt()
        bottomSheetBehavior.isDraggable = true

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                CreateWishListEvent.WishListSaved -> {
                    dismissKeyboard()
                }

                CreateWishListEvent.NavigateBack -> {
                    if (args.propertyIds != null) {
                        navigateToWishListDetails(
                                args.wishListId.orEmpty(),
                                args.propertyIds?.toList().orEmpty(),
                                viewModel.viewState.value?.wishlistName.orEmpty()
                        )
                    } else {
                        (dialog as? BottomSheetDialog)?.let { dialog ->
                            onDismiss(dialog)
                        }
                    }
                }

                is CreateWishListEvent.PostSelectedWishlistData -> setSelectedWishlistNamesResult(it.selectedWishlist)
                is CreateWishListEvent.DisplayErrorMessage -> displayErrorMessage(it.errorMessage)
                is CreateWishListEvent.RemoteUpdateStatus -> setWishlistRemoteUpdated(it.success)
                is CreateWishListEvent.DismissDialog -> handleDismissDialog()
                is CreateWishListEvent.PerformHapticFeedback -> performHapticFeedback()
            }
        }

    }

    override fun onDestroyView() {
        findNavController().removeNavigationResult<WishListUtils.SelectedWishListData>(
                KEY_WISHLIST_SELECTED
        )
        super.onDestroyView()
    }

    private fun handleDismissDialog() {
        navigateUp()
        setFragmentResult(
                RESULT_KEY_WISHLIST_RENAME,
                bundleOf(
                        REQUEST_KEY_WISHLIST_RENAME to true
                )
        )
    }

    private fun performHapticFeedback() {
        // This will perform the haptic effect when heart is filled.
        context?.let {
            HapticUtils.performHapticFeedback(context = it)
        }
    }

    private fun displayErrorMessage(errorMessage: String?) {
        errorMessage?.let {
            displayErrorMessage(errorMessage = errorMessage, navigateBack = false)
        }
    }

    private fun navigateToWishListDetails(wishListId: String, propertyIds: List<String>, title: String) {
        val navOptions: NavOptions = navOptions {
            popUpTo(R.id.wishlistDetailsFragment) {
                inclusive = true
            }
        }

        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_wishlist_10,
                resId = R.id.wishlistDetailsFragment,
                args = WishListDetailsFragmentArgs(wishListId = wishListId).toBundle(),
                navOptions = navOptions
        )
    }

    //Set selected wishlist names to navigation state holder
    private fun setSelectedWishlistNamesResult(selectedWishlist: WishListUtils.SelectedWishListData) {
        findNavController().setNavigationResult(KEY_WISHLIST_SELECTED, selectedWishlist)
    }

    private fun setWishlistRemoteUpdated(isSuccess: Boolean) {
        findNavController().setNavigationResult(KEY_WISHLIST_REMOTE_UPDATED, isSuccess)
        navigateUp()
    }
}
