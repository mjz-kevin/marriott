package com.marriott.mrt.v10.features.trips.sub_features.nua.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.coroutineScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentNuaRequestInfo10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.nua.view_model.NUARequestFlowEvent
import com.marriott.mrt.v10.features.trips.sub_features.nua.view_model.NUARequestInfoViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NUARequestInfoFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<FragmentNuaRequestInfo10Binding, NUARequestInfoViewModel>() {

    override val viewModel: NUARequestInfoViewModel by viewModels()

    override fun bindingInflater(): Inflater<FragmentNuaRequestInfo10Binding> =
            FragmentNuaRequestInfo10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycle.coroutineScope) {
            when (it) {
                NUARequestFlowEvent.BackPressed -> navigateUp()
                else -> {
                    //do nothing
                }
            }
        }
    }
}
