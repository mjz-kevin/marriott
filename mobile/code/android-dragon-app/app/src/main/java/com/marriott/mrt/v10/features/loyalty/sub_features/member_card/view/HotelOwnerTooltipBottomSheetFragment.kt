package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentHotelOwnerTooltipBottomSheet10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.HotelOwnerTooltipBottomSheetViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.HotelOwnerTooltipEvents
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelOwnerTooltipBottomSheetFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<FragmentHotelOwnerTooltipBottomSheet10Binding, HotelOwnerTooltipBottomSheetViewModel>() {

    override val viewModel: HotelOwnerTooltipBottomSheetViewModel by viewModels()

    override fun bindingInflater(): Inflater<FragmentHotelOwnerTooltipBottomSheet10Binding> =
            FragmentHotelOwnerTooltipBottomSheet10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                HotelOwnerTooltipEvents.DismissHotelOwnerTooltipBottomSheet -> navigateUp()
            }
        }
    }

}
