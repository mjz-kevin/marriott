package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador.ambassador_elite_preferences.children.viewmodel

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.children.viewmodel.AmbassadorEliteChildrenViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AmbassadorEliteChildrenViewModelTest :
    MarriottBaseViewModelTest<AmbassadorEliteChildrenState, AmbassadorEliteChildrenEvent, AmbassadorEliteChildrenViewModel>() {
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: AmbassadorEliteChildrenAnalytics = mockk(relaxed = true)
    val ambassadorPreferencesRepository: AmbassadorPreferencesRepository = mockk(relaxed = true)

    override fun viewModelProvider(): AmbassadorEliteChildrenViewModel =
            AmbassadorEliteChildrenViewModel(
                    mrtContentResolver = mrtContentResolver,
                    analytics = analytics,
                    ambassadorPreferencesRepository = ambassadorPreferencesRepository
            )

    override fun setupViewModel() {
        setupChildAgeOptions()
        super.setupViewModel()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state check`() {
        //given
        setupViewModel()
        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState.ambassadorEliteChildList.isEmpty() isEqualTo true
        viewState.areAllInputsValid isEqualTo true
        viewState.childAgeOptions.size isEqualTo 18
        viewState.childAgeOptions.first() isEqualTo "0 to 12 Months"
        viewState.childAgeOptions.last() isEqualTo "17"
    }

    @Test
    fun `given viewModel initialized when onBackClicked called then verify NavigateBack event`() {
        //given
        setupViewModel()
        //when
        viewModel.onBackClicked()
        //then
        verifyEvent(AmbassadorEliteChildrenEvent.NavigateBack)
    }

    @Test
    fun `given viewModel initialized when onSaveClicked called then verify SavedChildrenEvent`() {
        //given
        setupPersonalInfoPreference()
        setupViewModel()
        //when
        viewModel.onSaveClicked()
        //then
        verifyEvent(AmbassadorEliteChildrenEvent.SavedChildrenEvent(emptyList()))
        verify { analytics.trackSaveButtonClick() }
    }

    @Test
    fun `given viewModel initialized when initChildren called then verify values`() {
        //given
        setupPersonalInfoPreference()
        setupViewModel()
        //when
        viewModel.initChildren(listOf(setupChildrenData()))
        viewModel.onSaveClicked()
        //then
        currentState.ambassadorEliteChildList.isEmpty() isEqualTo false
        val childItem = currentState.ambassadorEliteChildList[0]
        childItem.childName isEqualTo "childName"
    }

    @Test
    fun `given viewModel initialized when initChildren called with empty data then verify values`() {
        //given
        setupPersonalInfoPreference()
        setupViewModel()
        //when
        viewModel.initChildren(emptyList())
        //then
        currentState.ambassadorEliteChildList.isEmpty() isEqualTo false
    }

    @Test
    fun `given viewModel initialized when initChildren called with error state then verify event`() {
        //given
        setupPersonalInfoPreferenceWithError()
        setupViewModel()
        //when
        viewModel.initChildren(emptyList())
        //then
        currentState.ambassadorEliteChildList.isEmpty() isEqualTo true
        verifyEvent(AmbassadorEliteChildrenEvent.ApiFailureEvent("message"))
    }

    @Test
    fun `given child with infant age selected when onSaveClicked then age 0 is saved`() {
        //given
        setupViewModel()
        viewModel.initChildren(listOf(AmbassadorPersonalInfoModel.Children("childName", null)))
        val item = currentState.ambassadorEliteChildList[0]
        //when
        viewModel.onChildAgeChanged(0, item)
        viewModel.onSaveClicked()
        //then
        verifyEvent(
                AmbassadorEliteChildrenEvent.SavedChildrenEvent(
                        listOf(AmbassadorPersonalInfoModel.Children("childName", 0))
                )
        )
    }

    @Test
    fun `given child with no age selected when onSaveClicked then age is null`() {
        //given
        setupViewModel()
        viewModel.initChildren(listOf(AmbassadorPersonalInfoModel.Children("childName", null)))
        //when
        viewModel.onSaveClicked()
        //then
        verifyEvent(
                AmbassadorEliteChildrenEvent.SavedChildrenEvent(
                        listOf(AmbassadorPersonalInfoModel.Children("childName", null))
                )
        )
    }

    @Test
    fun `given viewModel initialized when initChildren called with infant age then selectedAge is 0`() {
        //given
        setupViewModel()
        //when
        viewModel.initChildren(listOf(AmbassadorPersonalInfoModel.Children("childName", 0)))
        //then
        currentState.ambassadorEliteChildList[0].selectedAge isEqualTo 0
    }

    @Test
    fun `given viewModel initialized when initChildren called with legacy age above 17 then selectedAge is unselected`() {
        //given
        setupViewModel()
        //when
        viewModel.initChildren(listOf(AmbassadorPersonalInfoModel.Children("childName", 50)))
        //then
        currentState.ambassadorEliteChildList[0].selectedAge isEqualTo -1
    }

    private fun setupChildAgeOptions() {
        every { mrtContentResolver.getString(R.string.LOWEST_CHILD_AGE_OPTION) } returns "0 to 12 Months"
    }

    private fun setupChildrenData(): AmbassadorPersonalInfoModel.Children {
        return defaultData<AmbassadorPersonalInfoModel.Children>().copy(
                name = "childName",
                age = 11
        )
    }

    private fun setupPersonalInfoPreference() {
        every {
            ambassadorPreferencesRepository.personalInfoPreference.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildAmbassadorPersonalInfoModel()))
    }

    private fun setupPersonalInfoPreferenceWithError() {
        val errorModel = defaultData<ApiError>().copy(
                message = "message"
        )
        every {
            ambassadorPreferencesRepository.personalInfoPreference.observe(any(), any())
        } returns flowOf(LoadingState.Error<AmbassadorPersonalInfoModel>().copy(error = errorModel))

    }

    private fun buildAmbassadorPersonalInfoModel() =
            defaultData<AmbassadorPersonalInfoModel>().copy(
                    customerId = "id",
                    preferredName = "preferredName",
                    partner = "partner",
                    industryOccupation = defaultData(),
                    pets = defaultDataList(size = 1) { _, obj ->
                        obj.copy(
                                name = "pet",
                                type = defaultData()
                        )
                    },
                    children = defaultDataList(size = 1) { _, obj ->
                        obj.copy(
                                name = "childName",
                                age = 11
                        )
                    }
            )
}
