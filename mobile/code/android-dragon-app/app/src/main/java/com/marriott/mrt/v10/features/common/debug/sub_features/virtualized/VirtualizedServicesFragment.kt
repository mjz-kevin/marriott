package com.marriott.mrt.v10.features.common.debug.sub_features.virtualized

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentVirtualizedServicesMenu10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.view_model.VirtualizedServicesEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.virtualized.view_model.VirtualizedServicesViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class VirtualizedServicesFragment : MarriottBaseViewDataBindingFragment<FragmentVirtualizedServicesMenu10Binding, VirtualizedServicesViewModel>() {

    override val viewModel: VirtualizedServicesViewModel by viewModels()
    override fun bindingInflater(): Inflater<FragmentVirtualizedServicesMenu10Binding> = FragmentVirtualizedServicesMenu10Binding::inflate

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                VirtualizedServicesEvents.NavigateBack -> navigateBack()
            }
        }
    }
}
