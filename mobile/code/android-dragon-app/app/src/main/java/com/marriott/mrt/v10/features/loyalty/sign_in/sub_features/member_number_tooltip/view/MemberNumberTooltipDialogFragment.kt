package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model.MemberNumberTooltipEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.member_number_tooltip.view_model.MemberNumberTooltipViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment which contains the UI for Lookup Member Number Tooltip
 *
 */
@AndroidEntryPoint
class MemberNumberTooltipDialogFragment : MarriottBaseComposeBottomSheetDialogFragment<MemberNumberTooltipViewModel>() {
    override val viewModel: MemberNumberTooltipViewModel by viewModels()

    @Composable
    override fun Content() {
        MemberNumberTooltipView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is MemberNumberTooltipEvent.NavigateBack -> navigateUp()
                is MemberNumberTooltipEvent.NavigateToLookUpMemberNumberFragment -> navigateLookupMemberNumberFragment()
            }
        }
    }

    private fun navigateLookupMemberNumberFragment() {
        findNavController().navigateSafe(
                MemberNumberTooltipDialogFragmentDirections.actionMemberNumberTooltipDialogFragmentToLookUpMemberNumberDialogFragment()
        )
    }
}
