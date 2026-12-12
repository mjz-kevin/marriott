package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragmentV2
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel.AccountActivityMissingStayBillEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.viewmodel.AccountActivityMissingStayBillViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class AccountActivityMissingStayBillFragment :
    MarriottBaseComposeBottomSheetDialogFragmentV2<AccountActivityMissingStayBillViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: AccountActivityMissingStayBillViewModel by viewModels()

    @Composable
    override fun Content() {
        AccountActivityMissingStayBillUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                AccountActivityMissingStayBillEvents.NavigateBack -> navigateUp()
                is AccountActivityMissingStayBillEvents.NavigateToWebView -> navigateToWeb(it.url)
            }
        }
    }

    private fun navigateToWeb(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                AccountActivityMissingStayBillFragmentDirections
                    .actionAccountActivityMissingStayBillFragmentToWebViewFragment(url)
            )
        }
        dismiss()
    }
}
