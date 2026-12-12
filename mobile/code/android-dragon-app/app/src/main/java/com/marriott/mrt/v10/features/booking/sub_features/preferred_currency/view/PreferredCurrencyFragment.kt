package com.marriott.mrt.v10.features.booking.sub_features.preferred_currency.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.preferred_currency.view_model.PreferredCurrencyEvents
import com.marriott.mrt.v10.features.booking.sub_features.preferred_currency.view_model.PreferredCurrencyViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PreferredCurrencyFragment :
    MarriottBaseComposeBottomSheetDialogFragment<PreferredCurrencyViewModel>() {

    override val viewModel: PreferredCurrencyViewModel by viewModels()

    @Composable
    override fun Content() {
        PreferredCurrencyView(viewModel = viewModel)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                PreferredCurrencyEvents.NavigateBack -> navigateUp()
            }
        }
    }
}
