package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.point_expired_reminder.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentPointExpiredReminderDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.point_expired_reminder.view_model.PointExpiredReminderDialogEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.point_expired_reminder.view_model.PointExpiredReminderDialogViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import dagger.hilt.android.AndroidEntryPoint

/**
 * Display the dialog when the point expired date is near 90 or 30 days.
 */
@AndroidEntryPoint
class PointExpiredReminderDialogFragment : MarriottBaseDataBindingBottomSheetDialogFragment<FragmentPointExpiredReminderDialog10Binding, PointExpiredReminderDialogViewModel>() {

    override val viewModel: PointExpiredReminderDialogViewModel by viewModels()

    companion object {
        val TAG: String by lazy {
            PointExpiredReminderDialogFragment::class.java.simpleName
                    ?: "PointExpiredReminderDialogFragment"
        }
    }

    override fun bindingInflater(): Inflater<FragmentPointExpiredReminderDialog10Binding> = FragmentPointExpiredReminderDialog10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                is PointExpiredReminderDialogEvent.DismissDialog -> dismiss()
                is PointExpiredReminderDialogEvent.NavigatorToBookingPage -> navigatorToSearchPage(
                        event.isMGPLocationSearchRedesignEnabled
                )
            }
        }
    }

    private fun navigatorToSearchPage(isMGPLocationSearchRedesignEnabled: Boolean) {
        MGPSearchUtils.getFragmentNavigationToSearchLocationId(
                origin = TAG,
                isRedesignEnabled = isMGPLocationSearchRedesignEnabled
        ) {
            startActivity(
                    MRTNavigationBuilder(
                            deepLinkGraphId = R.navigation.home_10,
                            deepLinkDestinationId = it
                    ).buildIntent(context)
            )
        }
        dismiss()
    }
}
