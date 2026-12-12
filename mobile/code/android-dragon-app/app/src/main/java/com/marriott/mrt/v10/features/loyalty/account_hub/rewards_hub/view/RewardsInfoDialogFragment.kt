package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.common.utils.CommonConstants
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsInfoDialogEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsInfoDialogViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RewardsInfoDialogFragment : MarriottBaseComposeBottomSheetDialogFragment<RewardsInfoDialogViewModel>() {
    @Composable
    override fun Content() {
        RewardsInfoDialogView(viewModel)
    }

    override val viewModel: RewardsInfoDialogViewModel by viewModels()

    private val args: RewardsInfoDialogFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.buildDialogItem(
                args.rewardsTypeIcon,
                args.rewardLevelCode,
                args.rewardName,
                args.expireDate
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is RewardsInfoDialogEvent.DismissDialog -> {
                    navigateUp()
                }
                is RewardsInfoDialogEvent.NavigateToBooking -> {
                    navigateUp()
                    navigateToBooking(it.isMGPLocationSearchRedesignEnabled)
                }
            }
        }
    }

    private fun navigateToBooking(isMGPLocationSearchRedesignEnabled: Boolean) {
        MGPSearchUtils.getFragmentNavigationToSearchLocationId(
                origin = RewardsHubFragment.TAG,
                isRedesignEnabled = isMGPLocationSearchRedesignEnabled
        ) {
            val bundle = Bundle().apply {
                putInt(CommonConstants.HOST_GRAPH_ID, findNavController().graph.id)
                putBoolean(CommonConstants.IS_POINTS_RATES_ENABLED, true)
            }
            startActivity(
                    MRTNavigationBuilder(
                            deepLinkGraphId = R.navigation.home_10,
                            deepLinkDestinationId = it
                    ).addExtras(bundle)
                            .buildIntent(context)
            )
        }
    }
}
