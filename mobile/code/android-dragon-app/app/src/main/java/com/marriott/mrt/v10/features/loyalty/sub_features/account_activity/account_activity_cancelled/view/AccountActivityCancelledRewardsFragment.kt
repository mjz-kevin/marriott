package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model.AccountActivityCancelledRewardsEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model.AccountActivityCancelledRewardsViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AccountActivityCancelledRewardsFragment :
        MarriottBaseComposeFragment<AccountActivityCancelledRewardsViewModel>() {

    override val viewModel: AccountActivityCancelledRewardsViewModel by viewModels()

    val args: AccountActivityCancelledRewardsFragmentArgs by navArgs()

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        AccountActivityCancelledRewardsView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                AccountActivityCancelledRewardsEvents.OnNavigateBack -> navigateBack()
                is AccountActivityCancelledRewardsEvents.DisplayErrorMessage ->  showAlertSnackbarWithUserDismiss(it.errorMessage)

                is AccountActivityCancelledRewardsEvents.DisplayMessage -> MRTSnackbar.makeMessageWithUserDismiss(
                        requireView(),
                        it.message
                ).show()

                is AccountActivityCancelledRewardsEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        it.isVisible
                )
            }
        }

        args.accountActivityItem?.let {
            viewModel.setCancelledStayDetails(
                    accountActivityItem = it
            )
        }
    }
}
