package com.marriott.mrt.v10.features.loyalty.sub_features.country_state.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.lookup.LookupModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.features.common.country_state.adapter.CountryOrStateListItem
import com.marriott.mrt.v10.features.common.country_state.view_model.CountryListState
import com.marriott.mrt.v10.features.common.country_state.view_model.CountryOrStateListEvent
import com.marriott.mrt.v10.features.common.country_state.view_model.CountryOrStateListViewModel
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.every
import io.mockk.mockk
import org.junit.Test

class CountryOrStateListViewModelTest :
    MarriottBaseViewModelTest<CountryListState, CountryOrStateListEvent, CountryOrStateListViewModel>() {

    private val lookupRepository: LookupsRepository = mockk(relaxed = true)
    override fun viewModelProvider() = CountryOrStateListViewModel(lookupRepository)

    @Test
    fun `given viewmodel is initialized then initial state is built correctly`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        val countryListState = viewModel.buildInitialState()

        //then
        countryListState.titleId isEqualTo R.string.FORM_ITEM_COUNTRY_TITLE
        countryListState.countryNameFilterResult isEqualTo emptyList<CountryOrStateListItem>()
    }

    @Test
    fun `given viewmodel is initialized when onCancelClicked then CancelEvent is triggered`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        viewModel.onCancelClicked()

        //then
        verifyEvent(CountryOrStateListEvent.CancelEvent)
    }

    @Test
    fun `given argIsStateList is false when onCountryOrStateListItemSelected is called then verify CountryOrStateSelectEvent is triggered`() {
        //given
        setupInitialMocks()
        setupViewModel()
        val countryOrStateListItem = DataDefaults.defaultData<CountryOrStateListItem>()
        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = true
        )

        //when
        viewModel.onCountryOrStateListItemSelected(countryOrStateListItem)

        //then
        verifyEvent(
                CountryOrStateListEvent.CountryOrStateSelectEvent(
                        countryOrStateListItem.countryCode,
                        countryOrStateListItem.countryName.orEmpty(),
                        regionCode = "1"
                )
        )
    }

    @Test
    fun `given argIsStateList is true when onCountryOrStateListItemSelected is called then verify StateSelectEvent is triggered`() {
        //given
        setupInitialMocks()
        setupViewModel()
        val countryOrStateListItem = DataDefaults.defaultData<CountryOrStateListItem>()

        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = true,
                isStateList = true
        )

        //when
        viewModel.onCountryOrStateListItemSelected(countryOrStateListItem)

        //then
        verifyEvent(
                CountryOrStateListEvent.StateSelectEvent(
                        countryOrStateListItem.countryCode,
                        countryOrStateListItem.countryName.orEmpty()
                )
        )
    }

    @Test
    fun `given viewmodel is initialized when initializeSelection is called with isRegionCodeSelect as true then title is set as FORM_DIALING_PREFIX_FIELD_PICKER_TITLE`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = true
        )

        //then
        currentState.titleId isEqualTo R.string.FORM_DIALING_PREFIX_FIELD_PICKER_TITLE
    }

    @Test
    fun `given viewmodel is initialized when initializeSelection is called with isStateList as true then title is set as EDIT_PROFILE_STATE_TITLE`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = false,
                isStateList = true
        )

        //then
        currentState.titleId isEqualTo R.string.EDIT_PROFILE_STATE_TITLE
    }

    @Test
    fun `given viewmodel is initialized when initializeSelection is called with both isRegionCodeSelect and isStateList as false then title is set as FORM_ITEM_COUNTRY_TITLE`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = false
        )

        //then
        currentState.titleId isEqualTo R.string.FORM_ITEM_COUNTRY_TITLE
    }

    @Test
    fun `given viewmodel is initialized when searchTextWatcher is called with isRegionCodeSelect as true then countryNameFilterResult is updated with expected filtered dialingCodeList`() {
        //given
        setupInitialMocks()
        setupViewModel()
        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = true
        )

        //when
        viewModel.searchTextWatcher("1")

        //expected dialingCountryCodeList filtered test data
        val expectedDialingCountryCodeList = listOf(
                DataItem(code = "1", label = "US", description = "USA"),
                DataItem(code = "91", label = "IN", description = "India"),
                DataItem(code = "1", label = "CA", description = "Canada")
        ).mapDialingCountryListToCountryListItem()

        //then
        currentState.countryNameFilterResult.containsAll(expectedDialingCountryCodeList)
        currentState.countryNameFilterResult.size isEqualTo 3

    }

    @Test
    fun `given viewmodel is initialized when searchTextWatcher is called with isStateList as true then countryNameFilterResult is updated with expected filtered stateList`() {
        //given
        setupInitialMocks()
        setupViewModel()
        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = false,
                isStateList = true
        )

        //when
        viewModel.searchTextWatcher("HI")

        //expected stateList filtered test data
        val expectedStateList = listOf(
                DataItem(
                        code = "HI",
                        label = "Hawaii",
                        description = "Hawaii",
                        country = "US"
                )
        ).mapCountryListToCountryListItem()

        //then
        currentState.countryNameFilterResult.containsAll(expectedStateList)
        currentState.countryNameFilterResult.size isEqualTo 1
    }

    @Test
    fun `given viewmodel is initialized when searchTextWatcher is called with both isRegionCodeSelect and isStateList as false then countryNameFilterResult is updated with expected filtered countryList`() {
        //given
        setupInitialMocks()
        setupViewModel()
        viewModel.initializeSelection(
                countryCode = "US",
                isRegionCodeSelect = false
        )

        //when
        viewModel.searchTextWatcher("US")

        //expected countryList filtered test data
        val expectedCountryList = listOf(
                DataItem(code = "US", label = "USA", description = "USA")
        ).mapCountryListToCountryListItem()

        //then
        currentState.countryNameFilterResult.containsAll(expectedCountryList)
        currentState.countryNameFilterResult.size isEqualTo 1
    }

    private fun setupInitialMocks() {
        val countryDialingCodeLookUpModel = DataDefaults.defaultData<LookupModel>().copy(
                typeId = "countryDialingLookup",
                dataItemList = dialingCountryCodeDataItemsList(),
                label = "countryDialingLookup"
        )

        every { lookupRepository.countryDialingCode } returns mockModelStateSuccess(
                countryDialingCodeLookUpModel
        )

        val sortedCountryListLookUpModel = DataDefaults.defaultData<LookupModel>().copy(
                typeId = "countryNameLookup",
                dataItemList = sortedCountryDataItemList(),
                label = "countryNameLookup"
        )
        every { lookupRepository.sortedCountryList } returns mockModelStateSuccess(
                sortedCountryListLookUpModel
        )

        val stateNamesList = DataDefaults.defaultData<LookupModel>().copy(
                typeId = "stateNamesLookup",
                dataItemList = stateNamesDataItemList(),
                label = "Country Regions"
        )

        every { lookupRepository.countryRegionList } returns mockModelStateSuccess(stateNamesList)
    }

    private fun stateNamesDataItemList() = listOf(
            DataItem("HI", "Hawaii", "Hawaii", country = "US"),
            DataItem("IL", "Illinois", "Illinois", country = "US"),
            DataItem("GA", "Georgia", "Georgia", country = "US")
    )

    private fun sortedCountryDataItemList() = listOf(
            DataItem("BT", "Bhutan", "Bhutan"),
            DataItem("CA", "Canada", "Canada"),
            DataItem("IN", "India", "India"),
            DataItem("US", "USA", "USA")
    )

    private fun dialingCountryCodeDataItemsList() = listOf(
            DataItem("1", "US", "USA"),
            DataItem("374", "ZW", "Armenia"),
            DataItem("63", "ZW", "Philippines"),
            DataItem("963", "ZW", "Syrian Arab Republic"),
            DataItem("91", "IN", "India"),
            DataItem("1", "CA", "Canada")
    )

    private fun List<DataItem>.mapCountryListToCountryListItem(): List<CountryOrStateListItem> =
            map { dataItem ->
                CountryOrStateListItem(
                        countryCode = dataItem.code,
                        countryName = dataItem.label,
                        displayName = dataItem.description,
                        onCountryOrStateListItemSelected = { item -> viewModel.onCountryOrStateListItemSelected(item) }
                )
            }

    private fun List<DataItem>.mapDialingCountryListToCountryListItem(): List<CountryOrStateListItem> =
            map { dataItem ->
                CountryOrStateListItem(
                        countryCode = dataItem.label.orEmpty(),
                        countryName = dataItem.description,
                        regionCode = "+${dataItem.code}",
                        displayName = "${dataItem.description} (+${dataItem.code})",
                        onCountryOrStateListItemSelected = { item -> viewModel.onCountryOrStateListItemSelected(item) }
                )
            }
}
