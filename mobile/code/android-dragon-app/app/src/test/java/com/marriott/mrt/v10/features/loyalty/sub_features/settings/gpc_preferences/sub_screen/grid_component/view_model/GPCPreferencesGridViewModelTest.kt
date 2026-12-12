package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.gpc_lookups.GPCLookupsRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesAnalytics
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class GPCPreferencesGridViewModelTest : MarriottBaseViewModelTest<GPCPreferencesGridItemState, GPCPreferencesGridItemEvents, GPCPreferencesGridViewModel>() {

    private val gpcLookupsRepository: GPCLookupsRepository = mockk(relaxed = true)
    private val userInfoRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: GPCPreferencesAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    override fun viewModelProvider() = GPCPreferencesGridViewModel(
            gpcLookupsRepository = gpcLookupsRepository,
            userInfoRepository = userInfoRepository,
            contentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            analytics = analytics
    )

    override fun setup() {
        super.setup()
        mockkStatic(GPCViewType::class)
        mockGPC8FeatureEnabled(true)
        setupUserPreferencesMocks()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized verify initial state is built correctly`() {
        //given
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()

        //then
        with(viewState) {
            titleResId isEqualTo R.string.text_empty_string
            subTitleResId isEqualTo null
            isGPC8FeatureEnabled isEqualTo false
            list isEqualTo emptyList<GPCPreferencesGridTileItem>()
            isSaveButtonLoading isEqualTo false
        }
    }

    @Test
    fun `given viewmodel is initialized when onBackClicked then BackEvents is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(GPCPreferencesGridItemEvents.BackEvents)
    }

    @Test
    fun `given screen is Activities and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Activities_options_list_gpc8",
                                         dataItemCode = "COOK",
                                         dataItemLabel = "Cooking"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_ACTIVITIES_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_ACTIVITIES_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_ACTIVITIES_GPC8_SUB_TITLE
    }

    @Test
    fun `given screen is Hobbies and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Hobbies_options_list",
                                         dataItemCode = "BAKE",
                                         dataItemLabel = "Baking"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_HOBBIES_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_HOBBIES_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_HOBBIES_SUB_TITLE
    }

    @Test
    fun `given screen is Fitness and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Fitness_options_list_gpc8",
                                         dataItemCode = "CYCL",
                                         dataItemLabel = "Cycling"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_FITNESS_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_FITNESS_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_FITNESS_GPC8_SUB_TITLE
    }

    @Test
    fun `given screen is Food and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Food_preferences_options_list_gpc8",
                                         dataItemCode = "BRKFAST",
                                         dataItemLabel = "Breakfast Foods"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_FOOD_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_FOOD_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_FOOD_SUB_TITLE
    }

    @Test
    fun `given screen is Dietary and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Dietary_alert_list_gpc8",
                                         dataItemCode = "NODAIRY",
                                         dataItemLabel = "No Dairy"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_DIETARY_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_DIETARY_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_DIETARY_SUB_TITLE
    }

    @Test
    fun `given screen is Dietary Preferences and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Dietary_alert_list_gpc8",
                                         dataItemCode = "LOWFAT",
                                         dataItemLabel = "Low Fat"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_DIETARY_PREFERENCES_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_DIETARY_PREFERENCES_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_DIETARY_SUB_TITLE
    }

    @Test
    fun `given screen is Beverages and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Beverage_non_alcohol_list_gpc8",
                                         dataItemCode = "ENRGYDRK",
                                         dataItemLabel = "Energy Drink"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_BEVERAGE_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_BEVERAGE_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_BEVERAGE_SUB_TITLE
    }

    @Test
    fun `given screen is GPC_ALCO_BEVERAGE_TITLE and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Bevarage_alcohol_options_list_gpc8",
                                         dataItemCode = "BEER",
                                         dataItemLabel = "Beer"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_ALCO_BEVERAGE_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_ALCO_BEVERAGE_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_ALCO_BEVERAGE_SUB_TITLE
    }

    @Test
    fun `given viewmodel is initialized and loadGPCLookups returns error when buildScreenDetails is called then ShowErrorEvent is triggered`() {
        //given
        coEvery {
            gpcLookupsRepository.loadGPCLookups(
                    GPCViewType.PreferenceGrid
            ).observe(any(), any())
        } returns flowOf(LoadingState.Error(error = ApiError("API Error Message")))
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_ACTIVITIES_TITLE)

        //then
        verifyEvent(GPCPreferencesGridItemEvents.ShowErrorEvent("API Error Message"))
    }

    @Test
    fun `given viewmodel is initialized and initialSelectedPreferences is same as selectedPreferences when onSaveButtonClicked then BackEvents is triggered`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Activities_options_list_gpc8",
                                         dataItemCode = "COOK",
                                         dataItemLabel = "Cooking"
                )
        )
        setupViewModel()
        viewModel.buildScreenDetails(R.string.GPC_ACTIVITIES_TITLE)

        //when
        viewModel.onSaveButtonClicked()

        //then
        verifyEvent(GPCPreferencesGridItemEvents.BackEvents)
    }

    @Test
    fun `given viewmodel is initialized and updateCustomerFeatures returns success when onSaveButtonClicked then ShowSuccessEvent is triggered`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Activities_options_list_gpc8",
                                         dataItemCode = "COOK",
                                         dataItemLabel = "Cooking"
                )
        )
        every { contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT) } returns "Profile updated."
        every {
            contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT)
        } returns "Your changes have been saved."
        coEvery {
            userInfoRepository.updateCustomerFeatures(any())
        } returns flowOf(
                LoadingState.Success(
                        DataDefaults.defaultData<FeaturesByGroupModel>().copy(
                                privacyConsentFeatures = emptyList(),
                                ancillaryFeatures = emptyList(),
                                preferencesFeatures = emptyList()
                        )
                )
        )
        setupViewModel()
        viewModel.buildScreenDetails(R.string.GPC_ACTIVITIES_TITLE)

        //when
        viewModel.onTileItemSelected(currentState.list.first())
        viewModel.onSaveButtonClicked()

        //then
        verifyEvent(GPCPreferencesGridItemEvents.ShowSuccessEvent("Profile updated.\nYour changes have been saved."))
        currentState.isSaveButtonLoading.isFalse()
    }

    @Test
    fun `given viewmodel is initialized and updateCustomerFeatures returns error when onSaveButtonClicked then showErrorEvent is triggered`() {
        //given
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Activities_options_list_gpc8",
                                         dataItemCode = "COOK",
                                         dataItemLabel = "Cooking"
                )
        )
        coEvery {
            userInfoRepository.updateCustomerFeatures(any())
        } returns flowOf(
                LoadingState.Error(error = ApiError("API Error Message"))
        )
        setupViewModel()
        viewModel.buildScreenDetails(R.string.GPC_ACTIVITIES_TITLE)

        //when
        viewModel.onTileItemSelected(currentState.list.first())
        viewModel.onSaveButtonClicked()

        //then
        verifyEvent(GPCPreferencesGridItemEvents.ShowErrorEvent("API Error Message"))
        currentState.isSaveButtonLoading.isFalse()
        verify { analytics.trackSaveButtonCLick(R.string.GPC_ACTIVITIES_TITLE) }
    }

    @Test
    fun `given screen is Hobbies and GPC8FeatureEnabled is false and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        mockGPC8FeatureEnabled(false)
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Hobbies_options_list",
                                         dataItemCode = "BAKE",
                                         dataItemLabel = "Baking"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_HOBBIES_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_HOBBIES_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_HOBBIES_SUB_TITLE
    }

    @Test
    fun `given screen is Activities and GPC8FeatureEnabled is false and loadGPCLookups returns success when buildScreenDetails is called then state is correctly updated`() {
        //given
        mockGPC8FeatureEnabled(false)
        setupGPCLookUpsRepositorySuccessMock(
                buildGPCLookupsModelList(
                    label = "Activities_options_list",
                                         dataItemCode = "COOK",
                                         dataItemLabel = "Cooking"
                )
        )
        setupViewModel()

        //when
        viewModel.buildScreenDetails(R.string.GPC_ACTIVITIES_TITLE)

        //then
        currentState.titleResId isEqualTo R.string.GPC_ACTIVITIES_TITLE
        currentState.subTitleResId isEqualTo R.string.GPC_ACTIVITIES_GPC8_SUB_TITLE
    }

    private fun setupUserPreferencesMocks() {
        every { userInfoRepository.userInfo } returns mockCustomerModelStateSuccess(
                DataDefaults.defaultData<UserInfoModel>().copy(
                        customerId = "customerId",
                        featuresByGroup = DataDefaults.defaultData<FeaturesByGroupModel>()
                                .copy(
                                        preferencesFeatures = buildPreferencesFeatures()
                                )
                )
        )
    }

    private fun mockGPC8FeatureEnabled(isGPC8FeatureEnabled: Boolean) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_GPC8_FEATURE
            )
        } returns isGPC8FeatureEnabled
    }

    private fun buildPreferencesFeatures() = listOf(
            buildFeatureModel("spa-lov", "ENTHU"),
            buildFeatureModel("golf-lov", "NOINTR")
    )

    private fun buildFeatureModel(code: String = "", value: String = "", enumCode: String = "") =
            DataDefaults.defaultData<FeatureModel>().copy(
                    feature = DataDefaults.defaultData<FeatureDetailModel>().copy(
                            code = code,
                            enumCode = enumCode
                    ),
                    value = value
            )

    private fun setupGPCLookUpsRepositorySuccessMock(
            mockGPCLookupsModelList: List<GPCLookupsModel> = DataDefaults.defaultData()
    ) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(
                    GPCViewType.PreferenceGrid
            ).observe(any(), any())
        } returns flowOf(LoadingState.Success(mockGPCLookupsModelList))
    }

    private fun buildGPCLookupsModelList(label: String, dataItemCode: String, dataItemLabel: String): List<GPCLookupsModel> {
        return DataDefaults.defaultDataList(size = 1) { _, obj ->
            obj.copy(
                    label = label,
                    dataItem = listOf(
                            DataItems(
                                code = dataItemCode,
                                      label = dataItemLabel,
                                      description = null
                            )
                    )
            )
        }
    }
}
