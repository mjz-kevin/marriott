package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.entry

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GroupReservationEntryDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<GroupReservationEntryDialogViewModel>() {

    override val viewModel: GroupReservationEntryDialogViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                is GroupReservationEntryEvents.NavigateBackEvent -> navigateUp()
                is GroupReservationEntryEvents.OpenLink -> navigateToGroupReservation(event.deeplink)
            }
        }
    }

    @Composable
    override fun Content() {
        GroupReservationEntryDialogView(viewModel = viewModel)
    }

    private fun navigateToGroupReservation(deeplink: String) {
        dismiss()
        activity?.startActivity(MRTNavigationBuilder(deeplink.toUri()).buildIntent(context))
    }
}
