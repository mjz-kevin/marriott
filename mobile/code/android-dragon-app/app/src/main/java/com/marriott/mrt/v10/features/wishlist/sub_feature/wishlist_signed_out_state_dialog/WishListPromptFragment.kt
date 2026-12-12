package com.marriott.mrt.v10.features.wishlist.sub_feature.wishlist_signed_out_state_dialog

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WishListPromptFragment : MarriottBaseComposeBottomSheetDialogFragment<WishListPromptViewModel>() {

    override val viewModel: WishListPromptViewModel by viewModels()

    @Composable
    override fun Content() {
        WishlistPromptView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                WishListPromptEvents.NavigateBack -> navigateUp()
                WishListPromptEvents.NavigateToJoinMarriott -> navigateToJoinMarriott()
                WishListPromptEvents.NavigateToSignIn -> navigateToSignIn()
            }
        }
    }

    private fun navigateToJoinMarriott() {
        findNavController().navigateSafe(WishListPromptFragmentDirections.wishlistToJoin())
    }

    private fun navigateToSignIn() {
        findNavController().navigateSafe(WishListPromptFragmentDirections.wishlistToSignIn())
    }
}
