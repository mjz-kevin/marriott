package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador.ambassador_elite_preferences.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_NO
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model.AmbassadorElitePreferencesAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model.AmbassadorElitePreferencesEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model.AmbassadorElitePreferencesLandingViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model.AmbassadorElitePreferencesState
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class AmbassadorElitePreferencesLandingViewModelTest : MarriottBaseViewModelTest<AmbassadorElitePreferencesState, AmbassadorElitePreferencesEvent, AmbassadorElitePreferencesLandingViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val analytics: AmbassadorElitePreferencesAnalytics = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository = mockk(
            relaxed = true
    )
    override fun viewModelProvider() = AmbassadorElitePreferencesLandingViewModel(
            userRepository = userRepository,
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
    fun `given viewmodel is initialized then initial state built correctly with empty ambassadorElitePreferencesList`() {
        //given
        setupViewModel()

        //when
        viewModel.buildInitialState()

        //then
        currentState.preferenceList.isEmpty()
    }

    @Test
    fun `given viewmodel is initialized when onBackNavigation is called then BackEvent is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackNavigation()

        //then
        verifyEvent(AmbassadorElitePreferencesEvent.BackEvent)
    }

    @Test
    fun `given viewmodel is initialized when onAmbassadorElitePreferencesItemClick on label AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_HEADER then NavigateToAmbassadorElitePersonalInfoPreferences event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onAmbassadorElitePreferencesItemClick(
                R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_HEADER
        )

        //then
        verifyEvent(
                AmbassadorElitePreferencesEvent.NavigateToAmbassadorElitePersonalInfoPreferences
        )
    }

    @Test
    fun `given viewmodel is initialized when onAmbassadorElitePreferencesItemClick on label AMBASSADOR_ELITE_PREFERENCES_AMBASSADOR_SERVICES_HEADER then NavigateToAmbassadorEliteAmbassadorServicesPreferences event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onAmbassadorElitePreferencesItemClick(
                R.string.AMBASSADOR_ELITE_PREFERENCES_AMBASSADOR_SERVICES_HEADER
        )

        //then
        verifyEvent(
                AmbassadorElitePreferencesEvent.NavigateToAmbassadorEliteAmbassadorServicesPreferences
        )
    }

    @Test
    fun `given viewmodel is initialized when onAmbassadorElitePreferencesItemClick on label AMBASSADOR_ELITE_PREFERENCES_EXPERIENCES_HEADER then NavigateToAmbassadorEliteExperiencesPreferences event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onAmbassadorElitePreferencesItemClick(
                R.string.AMBASSADOR_ELITE_PREFERENCES_EXPERIENCES_HEADER
        )

        //then
        verifyEvent(AmbassadorElitePreferencesEvent.NavigateToAmbassadorEliteExperiencesPreferences)
    }

    @Test
    fun `given getOptedOutPersonalizationModel is CONSENT_YES when viewmodel is initialized then NavigateToOptOutPersonalizationNudgeDialog event is triggered`() {
        //given
        setUpUserInfoModelWithConsentMock(CONSENT_YES)

        //when
        setupViewModel()

        //then
        verifyEvent(AmbassadorElitePreferencesEvent.NavigateToOptOutPersonalizationNudgeDialog)
    }

    private fun setupInitialMocks() {
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(buildUserInfoModelMock())
        )

        setUpUserInfoModelWithConsentMock(CONSENT_NO)

        every {
            ambassadorPreferencesRepository.personalInfoPreference.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildAmbassadorPersonalInfoModel()))

        every {
            ambassadorPreferencesRepository.ambassadorServiceLookUps.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildAmbassadorServiceLookUpsModel()))

        every {
            ambassadorPreferencesRepository.ambassadorServicesPreferences.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildAmbassadorServiceModel()))

        every {
            ambassadorPreferencesRepository.getExperiencesLookUp.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildExperiencesLookupListMock()))

        every {
            ambassadorPreferencesRepository.getUserSelectedExperiences.observe(any(), any())
        } returns flowOf(LoadingState.Success(buildUserSelectedExperiencesListMock()))
    }

    private fun buildUserInfoModelMock(): UserInfoModel {
        return DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = "id",
                featuresByGroup = DataDefaults.defaultData<FeaturesByGroupModel>().copy(
                        listOf(buildFeatureModelMock())
                )
        )
    }

    private fun buildFeatureModelMock() = FeatureModel(
            FeatureDetailModel(
                    code = "opted-out-personalization",
                    enumCode = ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                    description = "Opted out personalization"
            ),
            CONSENT_YES
    )

    private fun buildAmbassadorServiceLookUpsModel(): AmbassadorServiceLookUpsModel {
        return DataDefaults.defaultData<AmbassadorServiceLookUpsModel>().copy(
                label = "label1",
                contactMethodOptions = DataDefaults.defaultDataList(size = 1) { _, obj ->
                    obj.copy(
                            baseLookUpsModel = AmbassadorServiceLookUpsModel.BaseLookUpsModel(
                                    code = "EML",
                                    label = "Email",
                                    description = null
                            )
                    )
                },
                contactTimeOptions = DataDefaults.defaultDataList(size = 1) { _, obj ->
                    obj.copy(
                            baseLookUpsModel = AmbassadorServiceLookUpsModel.BaseLookUpsModel(
                                    code = "MOR",
                                    label = "Morning",
                                    description = null
                            )
                    )
                }
        )
    }

    private fun buildAmbassadorServiceModel(): AmbassadorServiceModel {
        return DataDefaults.defaultData<AmbassadorServiceModel>().copy(
                customerId = "id",
                contactMethod = AmbassadorServiceModel.ContactMethod(
                        AmbassadorServiceModel.BaseServiceModel(code = "EML", "EMAIL")
                ),
                contactTimes = DataDefaults.defaultDataList(size = 1) { _, obj ->
                    obj.copy(
                            baseServiceModel = AmbassadorServiceModel.BaseServiceModel(
                                code = "MOR",
                                value = "Morning"
                            )
                    )
                }
        )
    }

    private fun buildExperiencesLookupListMock(): List<AmbassadorExperienceModel> {
        return DataDefaults.defaultDataList(size = 1) { _, obj ->
            obj.copy(
                    label = "MUSIC",
                    experienceItems = listOf(
                            DataItems(
                                    label = "MUSIC",
                                    code = "MUSIC",
                                    description = "MUSIC"
                            )
                    )
            )
        }
    }

    private fun buildUserSelectedExperiencesListMock(): List<AmbassadorUserSelectedExperience> {
        return DataDefaults.defaultDataList(size = 1) { _, obj ->
            obj.copy(
                    label = "SPORTS",
                    events = listOf(
                            AmbassadorUserSelectedExperience.Events(
                                    code = "SPORTS",
                                    label = "SPORTS"
                            )
                    )
            )
        }
    }

    private fun buildAmbassadorPersonalInfoModel() =
            DataDefaults.defaultData<AmbassadorPersonalInfoModel>().copy(
                    customerId = "id",
                    preferredName = "preferredName",
                    partner = "partner",
                    industryOccupation = DataDefaults.defaultData(),
                    pets = DataDefaults.defaultDataList(size = 1) { _, obj ->
                        obj.copy(
                                name = "pet1",
                                type = DataDefaults.defaultData()
                        )
                    },
                    children = DataDefaults.defaultDataList(size = 1) { _, obj ->
                        obj.copy(
                                name = "childName",
                                age = 10
                        )
                    }
            )

    private fun setUpUserInfoModelWithConsentMock(consent: String) {
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<UserInfoModel>().copy(
                                featuresByGroup = DataDefaults.defaultData<FeaturesByGroupModel>().copy(
                                        preferencesFeatures = listOf(
                                                DataDefaults.defaultData<FeatureModel>().copy(
                                                        feature = DataDefaults.defaultData<FeatureDetailModel>().copy(
                                                                code = "code",
                                                                enumCode = ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.rawValue
                                                        ),
                                                        value = consent
                                                )
                                        )
                                )
                        )
                )
        )
    }
}
