package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CPOptedOutPersonalizationEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.CPOptedOutPersonalizationViewModel
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CPOptedOutPersonalizationBottomSheetFragment : MarriottBaseComposeBottomSheetDialogFragment<CPOptedOutPersonalizationViewModel>() {
    @Composable
    override fun Content() {
        CPOptedOutPersonalizationBottomSheetView(viewModel = viewModel)
    }

    override val viewModel: CPOptedOutPersonalizationViewModel by viewModels()

    private val args by navArgs<CPOptedOutPersonalizationBottomSheetFragmentArgs>()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.updatePageSource(args.pageSource)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is CPOptedOutPersonalizationEvents.DisplayErrorEvent -> displayError(it.errorMessage)
                is CPOptedOutPersonalizationEvents.DismissDialog -> navigateUp()
            }
        }
    }

    private fun displayError(errorMessage: String) {
        (activity as? MainActivity)?.mainCoordinatorLayout?.let { view ->
            MRTSnackbar.makeAlertWithUserDismiss(view, errorMessage).show()
        }
    }
}
