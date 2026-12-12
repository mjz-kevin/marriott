package com.marriott.mrt.v10.features.booking.sub_features.studio_res.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.components.view_extensions.setMaxHeightPercent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model.StudioResEvents
import com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model.StudioResViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * StudioRes Fragment
 * This feature introduces the StudioRes Brand, which is a low budget, long stay hotel.
 */
@AndroidEntryPoint
class StudioResDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<StudioResViewModel>() {

    private val maxHeightPercent = 0.8

    override val viewModel: StudioResViewModel by viewModels()

    @Composable
    override fun Content() {
        StudioResDialogView(viewModel = viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                StudioResEvents.NavigateUp -> navigateUp()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Used to set the max percentage
        this.setMaxHeightPercent(maxHeightPercent = maxHeightPercent)
    }
}
