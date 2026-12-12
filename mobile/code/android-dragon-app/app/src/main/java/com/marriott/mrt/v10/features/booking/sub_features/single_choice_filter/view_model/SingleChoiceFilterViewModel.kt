package com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.filter.FilterChipType
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.filter.FilterRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.features.booking.sub_features.single_choice_filter.view.adapter_model.SingleChoiceFilterRadioTileItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base.SearchFiltersActions
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.base.SearchFiltersUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SingleChoiceFilterViewModel @Inject constructor(
        private val bookingRepository: BookingRepository,
        private val larRepository: LARRepository,
        private val filterRepository: FilterRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<SingleChoiceFilterState, SingleChoiceFilterEvents>(),
        SearchFiltersActions by SearchFiltersUtils(
                bookingRepository,
                larRepository,
                filterRepository,
                featureFlagRepository,
                authManager,
                contentResolver
        ) {

    private val bookingFlow = bookingRepository.booking()
    private var initialChoiceIndex: Int? = null

    override fun buildInitialState() = SingleChoiceFilterState()

    fun initializedChoiceInfo(filterType: FilterChipType) {
        when (filterType) {
            FilterChipType.SORT_ORDER -> {
                viewModelScope.launch {
                    val search = bookingFlow.first().search
                    initialChoiceIndex = search.filters?.sortOrder?.let {
                        getSortOrderIndex(it)
                    }

                    val strings = getSortOrderOptions()

                    val choiceList = strings.mapIndexed { index, string ->
                        SingleChoiceFilterRadioTileItem(
                                index = index,
                                label = string,
                                id = string.hashCode(),
                                defaultSelection = index == initialChoiceIndex,
                                buttonSelected = index == initialChoiceIndex,
                                onRadioSelected = { onSingleChoiceFilterRadioTileSelected(string.hashCode())}
                        )
                    }

                    updateState { copy(choiceItems = choiceList) }
                }
            }
        }
    }

    private fun onSingleChoiceFilterRadioTileSelected(id: Int) {
        updateState {
            currentState.copy(choiceItems = currentState.choiceItems.map { tile ->
                val isSelected = tile.id == id
                if (isSelected) {
                    CrashReporter.leaveBreadCrumb(
                            SingleChoiceFilterViewModel::class.java,
                            "onSingleChoiceFilterRadioTileSelected",
                            "${tile.label} selected"
                    )
                }
                tile.copy(buttonSelected = isSelected)
            })
        }
    }

    fun onBackClicked() {
        sendEvent(SingleChoiceFilterEvents.NavigateBack)
    }

    fun onApplyClicked() {
        viewModelScope.launch {
            val selectedIndex =
                    currentState.choiceItems.find { it.buttonSelected }?.index
            if (initialChoiceIndex != selectedIndex) {
                selectedIndex?.let { index ->
                    getSortOrderOptions().getOrNull(index)?.let { sortString ->
                        updateState { copy(isButtonLoading = true) }
                        updateBookingSortOrder(sortString)
                        saveNewFilters(saveToProfile = false, currencyCode = bookingFlow.first().search.currencyCode)
                        applySortOrderByFetchOrFilter()
                        updateState { copy(isButtonLoading = false) }
                    }
                }
            }

            sendEvent(SingleChoiceFilterEvents.NavigateBack)
        }
    }
}
