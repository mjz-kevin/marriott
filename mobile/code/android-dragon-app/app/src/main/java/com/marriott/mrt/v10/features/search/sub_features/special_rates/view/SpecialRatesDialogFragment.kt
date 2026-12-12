package com.marriott.mrt.v10.features.search.sub_features.special_rates.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesEvents
import com.marriott.mrt.v10.features.search.sub_features.special_rates.view_model.SpecialRatesViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SpecialRatesDialogFragment :
        MarriottBaseComposeBottomSheetDialogFragment<SpecialRatesViewModel>() {

    override val viewModel: SpecialRatesViewModel by viewModels()

    @Composable
    override fun Content() {
        SpecialRatesDialogView(viewModel)
    }

    companion object {
        val TAG: String by lazy {
            SpecialRatesDialogFragment::class.java.simpleName ?: "SpecialRatesDialogFragment"
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                SpecialRatesEvents.ApplyRateOptions,
                SpecialRatesEvents.CancelRateOptions -> navigateUp()

                is SpecialRatesEvents.NavigateToSearchLocation -> navigateToSearchLocation()

                SpecialRatesEvents.DisplayRetryErrorMessage -> {
                    displayErrorMessage(
                            errorMessageResId = R.string.OOPS_SOMETHING_WENT_WRONG,
                            tryAgainCallback = {
                                viewModel.processRateCode()
                            }
                    )
                }

                is SpecialRatesEvents.DisplayErrorMessage -> {
                    if (it.clearInput) {
                        clearInputField()
                    }
                    displayErrorMessage(it.errorRes, overrideInsets = false)
                }

                is SpecialRatesEvents.RateCodeProcessed -> rateCodeProcessed(it.msg)
            }
        }
    }

    private fun clearInputField() {
        dismissKeyboard()
        viewModel.clearRateCodeEditText()
    }

    private fun rateCodeProcessed(msg: String?) {
        clearInputField()
        msg?.let {
            MRTSnackbar.makeMessageWithUserDismiss(requireView(), msg).show()
        }
    }

    private fun navigateToSearchLocation() {
        findNavController().navigateSafe(R.id.action_specialRatesDialogFragment_to_locationInputDialogFragment)
    }
}
