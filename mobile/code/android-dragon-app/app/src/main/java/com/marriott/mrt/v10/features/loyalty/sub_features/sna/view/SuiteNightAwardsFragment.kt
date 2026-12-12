package com.marriott.mrt.v10.features.loyalty.sub_features.sna.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentSna10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model.SuiteNightAwardsEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model.SuiteNightAwardsViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SuiteNightAwardsFragment : MarriottBaseViewDataBindingFragment<LoyaltyFragmentSna10Binding, SuiteNightAwardsViewModel>() {

    override val viewModel: SuiteNightAwardsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.isDarkModeEnabled = isDarkModeEnabled()
    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    override fun bindingInflater(): Inflater<LoyaltyFragmentSna10Binding> = LoyaltyFragmentSna10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is SuiteNightAwardsEvents.NavigateBack -> navigateBack()

                is SuiteNightAwardsEvents.ChangeStatusBarIconColors -> {
                    if (it.isLightColor) {
                        setStatusBarIconColor(StatusIconColors.LIGHT)
                    } else {
                        setStatusBarIconColor(StatusIconColors.DARK)
                    }
                }
            }
        }
    }
}
