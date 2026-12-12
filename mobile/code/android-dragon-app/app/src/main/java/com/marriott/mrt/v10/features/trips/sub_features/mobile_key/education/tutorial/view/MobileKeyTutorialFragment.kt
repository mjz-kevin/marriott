package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view_model.MobileKeyTutorialEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.tutorial.view_model.MobileKeyTutorialViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MobileKeyTutorialFragment :
    MarriottBaseComposeBottomSheetDialogFragment<MobileKeyTutorialViewModel>() {

    override val viewModel: MobileKeyTutorialViewModel by viewModels()

    @Composable
    override fun Content() {
        MobileKeyTutorialView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                MobileKeyTutorialEvent.NavigateBack -> navigateUp()
            }
        }
    }
}
