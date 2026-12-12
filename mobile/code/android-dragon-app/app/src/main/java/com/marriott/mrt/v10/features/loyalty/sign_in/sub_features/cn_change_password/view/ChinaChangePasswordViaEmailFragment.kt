package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViaEmailEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViaEmailViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChinaChangePasswordViaEmailFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ChinaChangePasswordViaEmailViewModel>() {

    override val viewModel: ChinaChangePasswordViaEmailViewModel by viewModels()

    private val args: ChinaChangePasswordViaEmailFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        ChinaChangePasswordViaEmailView(
                viewModel = viewModel
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initData(args)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is ChinaChangePasswordViaEmailEvent.NavigateBackEvent -> navigateUp()
                is ChinaChangePasswordViaEmailEvent.ShowErrorEvent -> showErrorMsg(it.errorMessage)
                is ChinaChangePasswordViaEmailEvent.ShowSuccessEvent -> showSuccessMsg(
                        it.successMessage
                )
            }
        }
    }

    private fun showSuccessMsg(message: String?) {
        message?.let { msg ->
            (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
                MRTSnackbar.makeMessageWithUserDismiss(view, msg).show()
            }
        }
        navigateBack()
    }

    private fun showErrorMsg(errorMessage: String?) {
        errorMessage?.let {
            MRTSnackbar.makeAlertWithUserDismiss(requireView(), errorMessage).show()
        }
        navigateUp()
    }
}
