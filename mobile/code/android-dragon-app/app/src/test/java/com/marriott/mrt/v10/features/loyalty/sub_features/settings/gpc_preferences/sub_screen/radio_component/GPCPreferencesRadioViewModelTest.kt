package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.gpc_lookups.GPCLookupsRepository
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view_model.GPCPreferencesRadioItemEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view_model.GPCPreferencesRadioItemState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view_model.GPCPreferencesRadioViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesAnalytics
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateError
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import org.mockito.kotlin.any

class GPCPreferencesRadioViewModelTest :
    MarriottBaseViewModelTest<GPCPreferencesRadioItemState, GPCPreferencesRadioItemEvents, GPCPreferencesRadioViewModel>() {
    private val gpcLookupsRepository: GPCLookupsRepository = mockk(relaxed = true)
    private val userInfoRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: GPCPreferencesAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun viewModelProvider() = GPCPreferencesRadioViewModel(
            gpcLookupsRepository,
        userInfoRepository,
        contentResolver,
        analytics,
            featureFlagRepository
    )

    override fun setup() {
        super.setup()
        mockkStatic(GPCViewType::class)
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_GPC8_FEATURE
            )
        } returns true
        setupUserPreferencesMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewmodel initialized when initial state built then check state correctly updated`() {
        //given
        setupViewModel()

        //when
        val initialState = viewModel.buildInitialState()

        //then
        initialState.titleResId isEqualTo R.string.text_empty_string
        initialState.subTitleResId isEqualTo null
        initialState.list.isEmpty() isEqualTo true
        initialState.isSaveButtonLoading isEqualTo false
    }

    @Test
    fun `given preference page title = {Spa} when requesting to building the screen then check requested state objects correctly updated`() {
        //given
        setupSpaWellnessMocks()
        justRun {
            analytics.trackPageState(R.string.GPC_SPA_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_SPA_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_SPA_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_SPA_GPC8_SUB_TITLE
        currentState.isSaveButtonLoading isEqualTo false
        currentState.list.isNotEmpty() isEqualTo true
        currentState.list[0].labelTile isEqualTo "Enthusiast"
        currentState.list[0].buttonSelected isEqualTo true
        currentState.list[1].buttonSelected isEqualTo false
        currentState.list[2].buttonSelected isEqualTo false
        verify { analytics.trackPageState(R.string.GPC_SPA_TITLE) }
    }

    @Test
    fun `given preference page title = {Spa & Wellness} when requesting to building the screen then check requested state objects correctly updated`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns false
        setupSpaWellnessMocks(false)
        justRun {
            analytics.trackPageState(R.string.GPC_SPA_WELLNESS_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_SPA_WELLNESS_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_SPA_WELLNESS_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_SPA_SUB_TITLE
        currentState.isSaveButtonLoading isEqualTo false
        currentState.list.isNotEmpty() isEqualTo true
        currentState.list[0].labelTile isEqualTo "Enthusiast"
        currentState.list[0].buttonSelected isEqualTo true
        currentState.list[1].buttonSelected isEqualTo false
        currentState.list[2].buttonSelected isEqualTo false
        verify { analytics.trackPageState(R.string.GPC_SPA_WELLNESS_TITLE) }
    }

    @Test
    fun `given preference page title = {Golf} when requesting to building the screen then check requested state objects correctly updated`() {
        //given
        setupGolfMocks()
        justRun {
            analytics.trackPageState(R.string.GPC_GOLF_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_GOLF_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_GOLF_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_GOLF_SUB_TITLE
        currentState.isSaveButtonLoading isEqualTo false
        currentState.list.isNotEmpty() isEqualTo true
        currentState.list[2].labelTile isEqualTo "Not Interested"
        currentState.list[0].buttonSelected isEqualTo false
        currentState.list[1].buttonSelected isEqualTo false
        currentState.list[2].buttonSelected isEqualTo true
        verify { analytics.trackPageState(R.string.GPC_GOLF_TITLE) }
    }

    @Test
    fun `given page title = {Spa} when requesting to building the screen and API returns error response then expect ShowErrorEvent being triggered`() {
        //given
        setupGPCLookupsErrorMocks()
        justRun {
            analytics.trackPageState(R.string.GPC_SPA_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_SPA_TITLE)

        //then
        verifyEvent(GPCPreferencesRadioItemEvents.ShowErrorEvent("general error"))
        verify { analytics.trackPageState(R.string.GPC_SPA_TITLE) }
    }

    @Test
    fun `given page title = {Golf} when requesting to building the screen and API returns error response then expect ShowErrorEvent being triggered`() {
        //given
        setupGPCLookupsErrorMocks()
        justRun {
            analytics.trackPageState(R.string.GPC_GOLF_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_GOLF_TITLE)

        //then
        verifyEvent(GPCPreferencesRadioItemEvents.ShowErrorEvent("general error"))
        verify { analytics.trackPageState(R.string.GPC_GOLF_TITLE) }
    }

    @Test
    fun `given selected preferences = {Spa} input when click on save button and API returns success response then expect ShowSuccessEvent being triggered`() {
        //given
        every { contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT) } returns "Profile updated."
        every {
            contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT)
        } returns "Your changes have been saved."
        setupPairMock()
        setupSpaWellnessMocks()
        setupSpaAndWellnessCustomerFeaturesSuccessMock()
        justRun {
            analytics.trackPageState(R.string.GPC_SPA_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_SPA_TITLE)
        viewModel.onGpcPreferencesRadioTileSelected(currentState.list[0])
        viewModel.onSaveButtonClicked()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(GPCPreferencesRadioItemEvents.ShowSuccessEvent("Profile updated.\nYour changes have been saved."))
        verify { analytics.trackPageState(R.string.GPC_SPA_TITLE) }

    }

    @Test
    fun `given selected preferences = {Spa} input when click on save button and API returns error response then expect ShowErrorEvent being triggered`() {
        //given
        setupPairMock()
        setupSpaWellnessMocks()
        setupSpaAndWellnessCustomerFeaturesErrorMock()
        justRun {
            analytics.trackPageState(R.string.GPC_SPA_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_SPA_TITLE)
        viewModel.onGpcPreferencesRadioTileSelected(currentState.list[0])
        viewModel.onSaveButtonClicked()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(GPCPreferencesRadioItemEvents.ShowErrorEvent(any()))
        verify { analytics.trackPageState(R.string.GPC_SPA_TITLE) }

    }

    @Test
    fun `given selected preferences = {Golf} input when click on save button and API returns success response then expect ShowSuccessEvent being triggered`() {
        //given
        every { contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT) } returns "Profile updated."
        every {
            contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT)
        } returns "Your changes have been saved."
        setupPairMock()
        setupGolfMocks()
        setupGolfCustomerFeaturesSuccessMock()
        justRun {
            analytics.trackPageState(R.string.GPC_GOLF_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_GOLF_TITLE)
        viewModel.onGpcPreferencesRadioTileSelected(currentState.list[2])
        viewModel.onSaveButtonClicked()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(GPCPreferencesRadioItemEvents.ShowSuccessEvent("Profile updated.\nYour changes have been saved."))
        verify { analytics.trackPageState(R.string.GPC_GOLF_TITLE) }

    }

    @Test
    fun `given selected preferences = {Golf} input when click on save button and API returns error response then expect ShowErrorEvent being triggered`() {
        //given
        setupPairMock()
        setupGolfMocks()
        setupGolfCustomerFeaturesErrorMock()
        justRun {
            analytics.trackPageState(R.string.GPC_GOLF_TITLE)
        }
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_GOLF_TITLE)
        viewModel.onGpcPreferencesRadioTileSelected(currentState.list[2])
        viewModel.onSaveButtonClicked()

        //then
        currentState.isSaveButtonLoading isEqualTo false
        verifyEvent(GPCPreferencesRadioItemEvents.ShowErrorEvent(any()))
        verify { analytics.trackPageState(R.string.GPC_GOLF_TITLE) }

    }

    @Test
    fun `given viewmodel initialized when clicked on save button and user doesn't selected any preferences then expect BackEvent for navigation`() {
        //given
        setupViewModel()

        //when
        viewModel.onSaveButtonClicked()

        //then
        verifyEvent(GPCPreferencesRadioItemEvents.BackEvent)
    }

    @Test
    fun `given viewmodel initialized when clicked on back button then expect BackEvent for navigation`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(GPCPreferencesRadioItemEvents.BackEvent)
    }

    private fun setupUserPreferencesMocks() {
        every { userInfoRepository.userInfo } returns mockCustomerModelStateSuccess(
            defaultData<UserInfoModel>().copy(
                customerId = "customerId",
                featuresByGroup = defaultData<FeaturesByGroupModel>()
                        .copy(
                                preferencesFeatures = buildPreferencesFeatures()
                        )
        )
        )
    }

    private fun setupSpaWellnessMocks(isGpc8Enabled: Boolean = true) {
        every {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.PreferenceRadio)
        } returns mockModelStateSuccess(
            defaultDataList<GPCLookupsModel>(1) { _, obj ->
            obj.copy(
                    label = if (isGpc8Enabled) "Spa_interest_options_list_gpc8" else "Spa_interest_options_list",
                    dataItem = listOf(
                            buildGPCLookupDataItem("ENTHU", "Enthusiast"),
                            buildGPCLookupDataItem("CASUAL", "Casual"),
                            buildGPCLookupDataItem("NOINTR", "Not Interested")
                    )
            )
        }
        )
    }

    private fun setupGolfMocks(isGpc8Enabled: Boolean = true) {
        every {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.PreferenceRadio)
        } returns mockModelStateSuccess(
            defaultDataList<GPCLookupsModel>(1) { _, obj ->
            obj.copy(
                    label = if (isGpc8Enabled) "Golf_interest_options_list_gpc8" else "Golf_interest_options_list",
                    dataItem = listOf(
                            buildGPCLookupDataItem("ENTHU", "Enthusiast"),
                            buildGPCLookupDataItem("CASUAL", "Casual"),
                            buildGPCLookupDataItem("NOINTR", "Not Interested")
                    )
            )
        }
        )
    }

    private fun setupGPCLookupsErrorMocks() {
        every {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.PreferenceRadio)
        } returns mockModelStateError()
    }

    private fun setupSpaAndWellnessCustomerFeaturesSuccessMock() {
        every {
            userInfoRepository.updateCustomerFeatures(
                    listOf(
                            CustomerFeatureInput("ENTHU", ConsumerFeatureTypes.SPA_LOV.rawValue),
                            CustomerFeatureInput(
                                    "ENTHU",
                                        ConsumerFeatureTypes.SPA_LOV.rawValue.replace(
                                    "_LOV", "_DESC"
                            )
                            )
                    )
            )
        } returns flowOf(
            LoadingState.Success(
                defaultData<FeaturesByGroupModel>().copy(
                privacyConsentFeatures = emptyList(),
                ancillaryFeatures = emptyList(),
                preferencesFeatures = emptyList()
        )
            )
        )
    }

    private fun setupSpaAndWellnessCustomerFeaturesErrorMock() {
        every {
            userInfoRepository.updateCustomerFeatures(
                    listOf(
                            CustomerFeatureInput("ENTHU", ConsumerFeatureTypes.SPA_LOV.rawValue),
                            CustomerFeatureInput(
                                    "ENTHU",
                                        ConsumerFeatureTypes.SPA_LOV.rawValue.replace(
                                    "_LOV", "_DESC"
                            )
                            )
                    )
            )
        } returns flowOf(LoadingState.Error())
    }

    private fun setupGolfCustomerFeaturesSuccessMock() {
        every {
            userInfoRepository.updateCustomerFeatures(
                    listOf(
                            CustomerFeatureInput("NOINTR", ConsumerFeatureTypes.GOLF_LOV.rawValue),
                            CustomerFeatureInput(
                                    "NOINTR",
                                        ConsumerFeatureTypes.GOLF_LOV.rawValue.replace(
                                    "_LOV", "_DESC"
                            )
                            )
                    )
            )
        } returns flowOf(
            LoadingState.Success(
                defaultData<FeaturesByGroupModel>().copy(
                privacyConsentFeatures = emptyList(),
                ancillaryFeatures = emptyList(),
                preferencesFeatures = emptyList()
        )
            )
        )
    }

    private fun setupGolfCustomerFeaturesErrorMock() {
        every {
            userInfoRepository.updateCustomerFeatures(
                    listOf(
                            CustomerFeatureInput("NOINTR", ConsumerFeatureTypes.GOLF_LOV.rawValue),
                            CustomerFeatureInput(
                                    "NOINTR",
                                        ConsumerFeatureTypes.GOLF_LOV.rawValue.replace(
                                    "_LOV", "_DESC"
                            )
                            )
                    )
            )
        } returns flowOf(LoadingState.Error())
    }

    private fun setupPairMock() {
        val mockPair: Pair<String, String> = mockk()
        every { mockPair.first } returns "Test"
        every { mockPair.second } returns "Test"
    }

    private fun buildPreferencesFeatures() = listOf(
            buildFeatureModel("spa-lov", "ENTHU"),
            buildFeatureModel("golf-lov", "NOINTR")
    )

    private fun buildFeatureModel(code: String = "", value: String = "", enumCode: String = "") =
            defaultData<FeatureModel>().copy(
                    feature = defaultData<FeatureDetailModel>().copy(
                            code = code,
                            enumCode = enumCode
                    ),
                    value = value
            )

    private fun buildGPCLookupDataItem(code: String = "", label: String = "") =
            defaultData<DataItems>().copy(
                    code = code,
                    label = label
            )
}
