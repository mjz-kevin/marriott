package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.key_sharing.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.NomadFragmentMobileKeySharingEducationDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.key_sharing.view_model.MobileKeySharingEducationEvents
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.key_sharing.view_model.MobileKeySharingEducationViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * A bottom sheet that displays informational content about mobile key sharing.
 */
@AndroidEntryPoint
class MobileKeySharingEducationDialogFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<NomadFragmentMobileKeySharingEducationDialog10Binding, MobileKeySharingEducationViewModel>() {

    override val viewModel: MobileKeySharingEducationViewModel by viewModels()

    override fun bindingInflater(): Inflater<NomadFragmentMobileKeySharingEducationDialog10Binding> =
            NomadFragmentMobileKeySharingEducationDialog10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                MobileKeySharingEducationEvents.NavigateBack -> navigateUp()
            }
        }
    }
}
