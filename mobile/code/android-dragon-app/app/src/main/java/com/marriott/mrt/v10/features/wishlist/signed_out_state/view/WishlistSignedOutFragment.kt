package com.marriott.mrt.v10.features.wishlist.signed_out_state.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentWishlistSignedOut10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_IS_SIGN_IN
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.wishlist.signed_out_state.view_model.WishlistSignedOutEvents
import com.marriott.mrt.v10.features.wishlist.signed_out_state.view_model.WishlistSignedOutViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WishlistSignedOutFragment : MarriottBaseViewDataBindingFragment<LoyaltyFragmentWishlistSignedOut10Binding, WishlistSignedOutViewModel>() {

    override val viewModel: WishlistSignedOutViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_IS_SIGN_IN

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    override fun bindingInflater(): Inflater<LoyaltyFragmentWishlistSignedOut10Binding> = LoyaltyFragmentWishlistSignedOut10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { wishlistEvents ->
            when (wishlistEvents) {
                WishlistSignedOutEvents.NavigateToSignIn -> navigateToSignIn()
                WishlistSignedOutEvents.NavigateToJoin -> navigateToCreateAccount()
            }
        }
    }

    private fun navigateToSignIn() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.signInDialogFragment)
    }

    private fun navigateToCreateAccount() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.joinDialogFragment)
    }

}
