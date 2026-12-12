package com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view_model.HotelBillUnavailableEvents
import com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view_model.HotelBillUnavailableViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment that displays hotel bill unavailable information.
 */
@AndroidEntryPoint
class HotelBillUnavailableFragment :
    MarriottBaseComposeFragment<HotelBillUnavailableViewModel>() {

    override val viewModel: HotelBillUnavailableViewModel by viewModels()

    private val args: HotelBillUnavailableFragmentArgs by navArgs()

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.propertyName, args.phoneNumber, args.brandCode, args.endDate)
    }

    @Composable
    override fun Content() {
        HotelBillUnavailableView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                HotelBillUnavailableEvents.NavigateBack -> navigateBack()
                is HotelBillUnavailableEvents.NavigateToDialer -> safeNavigateToDialer(
                        event.phoneNumber
                )
            }
        }
    }

}
