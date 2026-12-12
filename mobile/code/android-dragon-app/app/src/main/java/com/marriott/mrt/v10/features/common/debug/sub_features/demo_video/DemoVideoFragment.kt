package com.marriott.mrt.v10.features.common.debug.sub_features.demo_video

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.PlatformFragmentDemoVideoMenu10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.debug.sub_features.demo_video.view_model.DemoVideoEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.demo_video.view_model.DemoVideoViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DemoVideoFragment : MarriottBaseViewDataBindingFragment<PlatformFragmentDemoVideoMenu10Binding, DemoVideoViewModel>() {

    override val viewModel: DemoVideoViewModel by viewModels()
    override fun bindingInflater(): Inflater<PlatformFragmentDemoVideoMenu10Binding> = PlatformFragmentDemoVideoMenu10Binding::inflate

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                DemoVideoEvents.NavigateBack -> navigateBack()
            }
        }
    }
}
