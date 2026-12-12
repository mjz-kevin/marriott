package com.marriott.mrt.v10.features.common.country_state.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.addTransactionTimerProperty
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.country_state.adapter.CountryOrStateListItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class CountryOrStateListViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
) : MarriottBaseViewModel<CountryListState, CountryOrStateListEvent>() {

    private var filteredResultList = emptyList<CountryOrStateListItem>()
    private var countryList = emptyList<CountryOrStateListItem>()
    private var dialingCountryCodeList = emptyList<CountryOrStateListItem>()
    private var stateList = emptyList<CountryOrStateListItem>()
    private var argIsRegionCodeSelect = false
    private var argIsStateList = false
    private var defaultCountryCode = Locale.getDefault().country
    private var argCountryCodeSelected = defaultCountryCode
    private val stateListModelCall: Deferred<LookupModel?> = viewModelScope.async {
        lookupsRepository.countryRegionList.observeLookup().filterTerminalValues().first().let {
            if (it.isSuccess) {
                it.value()
            } else {
                null
            }
        }
    }

    val searchTextWatcher = fun(searchText: String) {
        filteredResultList =
                when {
                    argIsRegionCodeSelect -> {
                        dialingCountryCodeList.filter {
                            (it.countryName?.contains(searchText, true) == true) ||
                                    it.regionCode.contains(searchText)
                        }
                    }

                    argIsStateList -> {
                        stateList.filter {
                            (it.countryName?.contains(searchText, true) == true) ||
                                    it.countryCode.contains(searchText)
                        }
                    }

                    else -> {
                        countryList.filter {
                            it.countryName?.contains(searchText, true) == true
                        }
                    }
                }
        updateState {
            copy(
                    countryNameFilterResult = filteredResultList,
            )
        }
    }

    init {
        viewModelScope.launch {
            dialingCountryCodeList =
                    lookupsRepository.countryDialingCode.observeLookup()
                            .addTransactionTimerProperty(
                                    CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION,
                                    CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_JOIN_FETCH_DIALING_COUNTRY_CODES,
                                    true
                            )
                            .filterSuccessfulValues()
                            .first().dataItemList.filter { it.description != null }.map {
                                it.copy(code = it.code.filter { c -> c.isDigit() }) // removes the extra + returned by API for +0
                            }.mapDialingCountryListToCountryListItem()

            updateFilteredCountryList()

        }

        viewModelScope.launch {
            lookupsRepository.sortedCountryList.observeLookup()
                    .addTransactionTimerProperty(
                            CrashReporter.CrashReporterConstants.JoinScreen.TRANSACTION,
                            CrashReporter.CrashReporterConstants.JoinScreen.PROPERTY_TIMER_JOIN_SORTED_COUNTRY_LIST,
                            true
                    )
                    .filterSuccessfulValues()
                    .collect {
                        countryList = it.dataItemList.mapCountryListToCountryListItem()
                        updateFilteredCountryList()
                    }
        }
    }

    override fun buildInitialState(): CountryListState = CountryListState(
            titleId = R.string.FORM_ITEM_COUNTRY_TITLE
    )

    fun onCountryOrStateListItemSelected(countryOrStateListItem: CountryOrStateListItem) {
        if (argIsStateList) {
            sendEvent(
                    CountryOrStateListEvent.StateSelectEvent(
                            countryOrStateListItem.countryCode,
                            countryOrStateListItem.countryName.orEmpty()
                    )
            )
        } else {
            var dialingCode = dialingCountryCodeList.firstOrNull {
                it.countryCode == countryOrStateListItem.countryCode
            }?.regionCode?.replace("+", "")

            // If dialing code for the selected country is not found, then the dialing code of
            // default country is shown
            if (dialingCode == null) {
                dialingCode = dialingCountryCodeList.firstOrNull {
                    it.countryCode == defaultCountryCode
                }?.regionCode?.replace("+", "")
            }
            sendEvent(
                    CountryOrStateListEvent.CountryOrStateSelectEvent(
                            countryOrStateListItem.countryCode,
                            countryOrStateListItem.countryName.orEmpty(),
                            dialingCode.orEmpty()
                    )
            )
        }
    }

    /**
     * This method initializes the default CountryCode and RegionCode
     */
    fun initializeSelection(
            countryCode: String,
            isRegionCodeSelect: Boolean,
            isStateList: Boolean = false
    ) {
        this.argIsRegionCodeSelect = isRegionCodeSelect
        this.argCountryCodeSelected = countryCode
        this.argIsStateList = isStateList
        updateFilteredCountryList()
    }

    fun onCancelClicked() {
        sendEvent(CountryOrStateListEvent.CancelEvent)
    }

    private fun updateFilteredCountryList() {
        val titleId: Int
        when {
            argIsRegionCodeSelect -> {
                filteredResultList = dialingCountryCodeList
                titleId = R.string.FORM_DIALING_PREFIX_FIELD_PICKER_TITLE
            }

            argIsStateList -> {
                titleId = R.string.EDIT_PROFILE_STATE_TITLE
                loadStateOrRegion()
            }

            else -> {
                filteredResultList = countryList
                titleId = R.string.FORM_ITEM_COUNTRY_TITLE
            }
        }
        filteredResultList = filteredResultList.map {
            it.copy(
                    selected = it.countryCode == argCountryCodeSelected
            )
        }.sortedBy { it.countryName }
        updateState {
            copy(
                    titleId = titleId,
                    countryNameFilterResult = filteredResultList
            )
        }
    }

    private fun List<DataItem>.mapCountryListToCountryListItem(): List<CountryOrStateListItem> =
            map { dataItem ->
                CountryOrStateListItem(
                        countryCode = dataItem.code,
                        countryName = dataItem.label,
                        displayName = dataItem.description,
                        onCountryOrStateListItemSelected = {item -> onCountryOrStateListItemSelected(item) }
                )
            }

    private fun List<DataItem>.mapDialingCountryListToCountryListItem(): List<CountryOrStateListItem> =
            map { dataItem ->
                CountryOrStateListItem(
                        countryCode = dataItem.label.orEmpty(),
                        countryName = dataItem.description,
                        regionCode = "+${dataItem.code}",
                        displayName = "${dataItem.description} (+${dataItem.code})",
                        onCountryOrStateListItemSelected = {item -> onCountryOrStateListItemSelected(item) }
                )
            }

    private fun loadStateOrRegion() {
        viewModelScope.launch {
            stateListModelCall.await()?.let {
                onStateListLoaded(it)
            }
        }
    }

    private fun onStateListLoaded(lookupModel: LookupModel) {
        argCountryCodeSelected.let {
            stateList = lookupModel.dataItemList.filter {
                it.country.contentEquals(argCountryCodeSelected)
            }.mapCountryListToCountryListItem().sortedBy { it.countryName }
            filteredResultList = stateList

            updateState {
                copy(
                        countryNameFilterResult = filteredResultList
                )
            }
        }
    }
}
