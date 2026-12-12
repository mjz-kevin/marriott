package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador.ambassador_experiences

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_experiences.view_model.AmbassadorExperiencesViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AmbassadorExperiencesViewModelTest :
    MarriottBaseViewModelTest<AmbassadorExperiencesState, AmbassadorExperiencesEvent, AmbassadorExperiencesViewModel>() {
    private val analytics: AmbassadorExperiencesAnalytics = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository =
            mockk(relaxed = true)

    override fun viewModelProvider() = AmbassadorExperiencesViewModel(
            analytics = analytics,
            ambassadorPreferencesRepository = ambassadorPreferencesRepository
    )

    override fun setup() {
        super.setup()
        setupInitialMocks()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given AMB experiences lookup and user selected are in error state when viewmodel is initialized then verify ShowErrorEvent is called`() {
        //given
        val experiencesLookUpErrorState = LoadingState.Error<List<AmbassadorExperienceModel>>(
                error = ApiError(message = "Network Error"),
                isValueExpired = false,
                currentTime = System.currentTimeMillis()
        )
        val userSelectedExperiencesErrorState =
                LoadingState.Error<List<AmbassadorUserSelectedExperience>>(
                        error = ApiError(message = "Network Error"),
                        isValueExpired = false,
                        currentTime = System.currentTimeMillis()
                )
        setupInitialMocks(
                experiencesLookUpState = experiencesLookUpErrorState,
                userSelectedExperiencesState = userSelectedExperiencesErrorState
        )

        //when
        setupViewModel()

        //then
        verifyEvent(
                AmbassadorExperiencesEvent.ShowErrorEvent(
                        "Network Error"
                )
        )
    }

    @Test
    fun `given AMB experiences lookup and user selected data when viewmodel is initialized then verify eventList has three items`() {
        //given
        setupInitialMocks()

        //when
        setupViewModel()

        //then
        currentState.categoryList.size.isEqualTo(
                3
        )
    }

    @Test
    fun `given AMB experiences data when on save button clicked then verify the ShowSuccessEvent is triggered`() {
        //given
        setupInitialMocks()
        every {
            ambassadorPreferencesRepository.updateAmbassadorExperiencePreferences(
                    any()
            )
        } returns flowOf(
                LoadingState.Success(Unit)
        )
        setupViewModel()
        val preferencesCategory = currentState.categoryList[1]
        val preferencesItem = preferencesCategory.preferencesList!![0]

        //when
        viewModel.onItemSelected(preferencesItem, category = preferencesCategory)
        viewModel.onSaveButtonClicked()

        //then
        currentState.isLoading.isEqualTo(false)
        verifyEvent(AmbassadorExperiencesEvent.ShowSuccessEvent)
    }

    @Test
    fun `given AMB experiences data and updateAmbassadorExperiencePreferences is in error state when on save button clicked then verify the ShowErrorEvent is triggered`() {
        //given
        setupInitialMocks()
        every {
            ambassadorPreferencesRepository.updateAmbassadorExperiencePreferences(
                    any()
            )
        } returns flowOf(
                LoadingState.Error(
                        error = ApiError(
                                message = "Update AMB Experience Error"
                        )
                )
        )
        setupViewModel()
        val preferencesCategory = currentState.categoryList[1]
        val preferencesItem = preferencesCategory.preferencesList!![0]

        //when
        viewModel.onItemSelected(preferencesItem, category = preferencesCategory)
        viewModel.onSaveButtonClicked()

        //then
        verifyEvent(
                AmbassadorExperiencesEvent.ShowErrorEvent("Update AMB Experience Error")
        )
        currentState.isLoading.isEqualTo(false)
    }

    @Test
    fun `given ViewModel is initialized when on save button clicked and modifiedMusicList value is similar to actualMusicList value then verify the NavigateBackWhenNoPrefsSelectedEvent is triggered`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        viewModel.onSaveButtonClicked()

        //then
        verifyEvent(
                AmbassadorExperiencesEvent.NavigateBackWhenNoPrefsSelectedEvent
        )
    }

    @Test
    fun `given ViewModel is initialized and has changes when on back button clicked then show confirmation dialog`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        val preferencesCategory = currentState.categoryList[1]
        val preferencesItem = preferencesCategory.preferencesList!![0]

        viewModel.onItemSelected(preferencesItem, preferencesCategory)
        viewModel.onBackClicked()

        //then
        currentState.showExitConfirmationDialog isEqualTo true
    }

    @Test
    fun `given ViewModel is initialized and has changes when on confirmation dialog is displayed and exit is cliecked then verify the NavigateBackEvent is triggered`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        val preferencesCategory = currentState.categoryList[1]
        val preferencesItem = preferencesCategory.preferencesList!![0]

        viewModel.onItemSelected(preferencesItem, preferencesCategory)
        viewModel.onBackClicked()
        viewModel.onBackClicked()

        //then
        verifyEvent(AmbassadorExperiencesEvent.NavigateBackEvent)
    }

    @Test
    fun `given ViewModel is initialized when on back button clicked then verify the NavigateBackWhenNoPrefsSelectedEvent is triggered`() {
        //given
        setupInitialMocks()
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(AmbassadorExperiencesEvent.NavigateBackWhenNoPrefsSelectedEvent)
    }

    private fun setupInitialMocks(
            experiencesLookUpState: LoadingState<List<AmbassadorExperienceModel>> = LoadingState.Success(
                    buildExperiencesLookupListMock()
            ),
            userSelectedExperiencesState: LoadingState<List<AmbassadorUserSelectedExperience>> = LoadingState.Success(
                    buildUserSelectedExperiencesListMock()
            )
    ) {
        every {
            ambassadorPreferencesRepository.getExperiencesLookUp.observe(any(), any())
        } returns flowOf(experiencesLookUpState)

        every {
            ambassadorPreferencesRepository.getUserSelectedExperiences.observe(any(), any())
        } returns flowOf(userSelectedExperiencesState)
    }

    private fun buildExperiencesLookupListMock(): List<AmbassadorExperienceModel> {
        val categoryItems = mapOf(
                "Sports" to listOf("Cricket", "Golf", "Hockey"),
                "Music" to listOf("Pop", "Rock", "Latin"),
                "Other events" to listOf("Award", "Fashion", "Dining")
        )
        // labels list
        val labels = categoryItems.keys.toList()

        return DataDefaults.defaultDataList(size = labels.size) { index, obj ->
            val label = labels[index]
            val experienceItems = categoryItems[label]?.map { subItem ->
                DataItems(
                        code = "$label-$subItem",
                        label = subItem,
                        description = "description"
                )
            } ?: emptyList()
            obj.copy(
                    label = label,
                    experienceItems = experienceItems
            )
        }
    }

    private fun buildUserSelectedExperiencesListMock(): List<AmbassadorUserSelectedExperience> {
        val categoryItems = mapOf(
                "Sports" to listOf("Cricket", "Golf"),
                "Music" to listOf("Pop", "Rock"),
                "Other events" to listOf("Award", "Fashion")
        )
        // labels list
        val labels = categoryItems.keys.toList()

        return DataDefaults.defaultDataList(size = labels.size) { index, obj ->
            val label = labels[index]
            val events = categoryItems[label]?.map { subItem ->
                AmbassadorUserSelectedExperience.Events(
                        code = "$label-$subItem",
                        label = subItem
                )
            } ?: emptyList()
            obj.copy(
                    label = label,
                    events = events
            )
        }
    }
}
