package com.marriott.mrt.v10.features.trips.sub_features.room_notification.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentRoomNotification10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.features.trips.sub_features.room_notification.viewmodel.RoomNotificationEvents
import com.marriott.mrt.v10.features.trips.sub_features.room_notification.viewmodel.RoomNotificationViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

/**
 * The purpose of this fragment is to display the bottomSheetDialog that is displayed after
 * a push notification
 */
@AndroidEntryPoint
class RoomNotificationFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<
                TripsFragmentRoomNotification10Binding,
                RoomNotificationViewModel
                >() {

    override val viewModel: RoomNotificationViewModel by viewModels()

    private val args: RoomNotificationFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<TripsFragmentRoomNotification10Binding> {
        return TripsFragmentRoomNotification10Binding::inflate
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(viewLifecycleOwner.lifecycle) { event ->
            when (event) {
                RoomNotificationEvents.HowToUseMobileKey -> navigateToMobileKeyTutorial()
                RoomNotificationEvents.OnBackPressed -> navigateUp()
            }
        }
        binding.roomNotificationsRecyclerView.addItemDecoration(GenericSectionDecorator(false))

        viewModel.initNotification(args.tripId, DeepLinkUtils.fidForIntent(activity?.intent).orEmpty())
    }

    private fun navigateToMobileKeyTutorial() {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.mobile_key,
                resId = R.id.mobileKeyTutorialFragment
        )
    }
}
