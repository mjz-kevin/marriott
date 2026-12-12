package com.marriott.mrt.v10.features.common.country_state.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateListUtils
import com.marriott.mrt.v10.features.common.country_state.common.CountryOrStateSelectionData
import com.marriott.mrt.v10.features.common.country_state.view_model.CountryOrStateListEvent
import com.marriott.mrt.v10.features.common.country_state.view_model.CountryOrStateListViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CountryOrStateListFragment : MarriottBaseComposeBottomSheetDialogFragment<CountryOrStateListViewModel>() {
    private val args: CountryOrStateListFragmentArgs? by navArgs()

    @Composable
    override fun Content() {
        CountryOrStateListView(viewModel = viewModel)
    }

    override val viewModel: CountryOrStateListViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.initializeSelection(
                args?.countryCode.orEmpty(),
                args?.isRegionCodeSelect.getOrDefault(),
                args?.isStateList.getOrDefault()
        )
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                CountryOrStateListEvent.CancelEvent -> navigateUp()
                is CountryOrStateListEvent.CountryOrStateSelectEvent -> setNavigationResultAndExit(
                        it.countryOrStateCode,
                        it.countryOrStateName,
                        it.regionCode
                )

                is CountryOrStateListEvent.StateSelectEvent -> setNavigationResultAndExit(it.stateCode, it.stateName)
            }
        }
    }

    private fun setNavigationResultAndExit(countryCode: String, countryName: String = "", regionCode: String = "") {
        var navigationResultKey = CountryOrStateListUtils.KEY_COUNTRY_SELECT_RESULT
        if (args?.isStateList.getOrDefault()) {
            navigationResultKey = CountryOrStateListUtils.KEY_STATE_SELECT_RESULT
        }
        findNavController().setNavigationResult(
                navigationResultKey,
                CountryOrStateSelectionData(
                        countryOrStateName = countryName,
                        countryOrStateCode = countryCode,
                        regionCode = regionCode
                )
        )
        navigateUp()
    }
}
