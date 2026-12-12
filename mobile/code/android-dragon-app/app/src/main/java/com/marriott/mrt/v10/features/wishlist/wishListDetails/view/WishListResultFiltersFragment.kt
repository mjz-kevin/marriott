package com.marriott.mrt.v10.features.wishlist.wishListDetails.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentWishlistResultsFilters10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListFiltersResultViewModel
import com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model.WishListResultFilterEvent
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WishListResultFiltersFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentWishlistResultsFilters10Binding, WishListFiltersResultViewModel>() {

    companion object {
        const val WISHLIST_FILTER_RESULT = "WISHLIST_FILTER_RESULT"
    }
    override fun bindingInflater(): Inflater<LoyaltyFragmentWishlistResultsFilters10Binding> {
        return LoyaltyFragmentWishlistResultsFilters10Binding::inflate
    }

    override val viewModel: WishListFiltersResultViewModel by viewModels()

    private val args: WishListResultFiltersFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.getWishListPropertyById(args.wishListId)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
               WishListResultFilterEvent.NavigateBack -> navigateUp()

               is WishListResultFilterEvent.SaveFilter -> {
                    getNavigationResult(it.propertyId, it.selectedFilterCount)
                }

            }
        }
    }

    private fun getNavigationResult(propertyId: List<String>, selectedFilterCount: String?) {
        // observe nav result to be notified when search button in pressed
        findNavController().setNavigationResult(WISHLIST_FILTER_RESULT, Pair(propertyId, selectedFilterCount))
        navigateUp()
    }
}
