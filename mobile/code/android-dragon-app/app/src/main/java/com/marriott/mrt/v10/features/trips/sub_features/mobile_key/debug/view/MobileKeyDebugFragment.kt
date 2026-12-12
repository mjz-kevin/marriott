package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentMobileKeyDebug10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.viewmodel.MobileKeyDebugEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.debug.viewmodel.MobileKeyDebugViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Mobile Key Debug menu that includes device, bluetooth, and vendor information
 */
@AndroidEntryPoint
class MobileKeyDebugFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<
                NomadFragmentMobileKeyDebug10Binding,
                MobileKeyDebugViewModel
                >() {

    override val viewModel: MobileKeyDebugViewModel by viewModels()

    override fun bindingInflater(): Inflater<NomadFragmentMobileKeyDebug10Binding> {
        return NomadFragmentMobileKeyDebug10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                MobileKeyDebugEvents.OnBackPressed -> navigateBack()
            }
        }

        binding.mobileKeyDebugRecyclerView.addItemDecoration(GenericSectionDecorator(false))
    }

}
