package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences

import androidx.annotation.StringRes
import com.marriott.mrt.R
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
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesEvent
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesState
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class GPCPreferencesViewModelTest :
    MarriottBaseViewModelTest<GPCPreferencesState, GPCPreferencesEvent, GPCPreferencesViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val gpcLookupsRepository: GPCLookupsRepository = mockk(relaxed = true)
    private val analytics: GPCPreferencesAnalytics = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)

    override fun viewModelProvider(): GPCPreferencesViewModel = GPCPreferencesViewModel(
            userRepository,
            contentResolver,
            gpcLookupsRepository,
            analytics,
            featureFlagRepository
    )

    override fun setup() {
        super.setup()
        mockkStatic(GPCViewType::class)
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            )
        } returns "Interests and Passions"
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
        initialState.title isEqualTo "Interests and Passions"
        initialState.subTitle isEqualTo R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE
    }

    @Test
    fun `given viewmodel initialized when user opted the personalization consent then check opted out personalization nudge event correctly invoked`() {
        //given
        setupOptedOutPersonalizationMocks()
        setupViewModel()

        //then
        verifyEvent(GPCPreferencesEvent.NavigateToOptOutPersonalizationNudgeDialog)
    }

    @Test
    fun `given user preferences page header label is {Interest & Passions} and preferences category is {Spa} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            )
        } returns "Interests and Passions"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupInterestAndHobbiesGPCLookupMocks(R.string.GPC_SPA_TITLE)
        setupViewModel()

        //when
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }
        viewModel.getLabel(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)

        //then
        currentState.title isEqualTo "Interests and Passions"
        currentState.subTitle isEqualTo R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val spa = currentState.list[0] as GPCPreferencesItem
        spa.labelResId isEqualTo R.string.GPC_SPA_TITLE
        spa.bodyText isEqualTo "Enthusiast"
        verify {
            analytics.trackPageState(
                    R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            )
        }
    }

    @Test
    fun `given user preferences header label is {Interest & Hobbies} and preferences category is {Spa & Wellness} when isGPC8FeatureEnabledFF = {FALSE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_HOBBIES_PREFERENCES
            )
        } returns "Interests and Hobbies"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns false
        setupInterestAndHobbiesGPCLookupMocks(R.string.GPC_SPA_WELLNESS_TITLE, false)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_HOBBIES_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_HOBBIES_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Interests and Hobbies"
        currentState.subTitle isEqualTo R.string.GPC_DIR_INTEREST_HOBBIES_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val spaAndWellness = currentState.list[0] as GPCPreferencesItem
        spaAndWellness.labelResId isEqualTo R.string.GPC_SPA_WELLNESS_TITLE
        spaAndWellness.bodyText isEqualTo "Enthusiast"
        verify {
            analytics.trackPageState(R.string.PROFILE_HEADER_HOBBIES_PREFERENCES)
        }
    }

    @Test
    fun `given user preferences header label is {Interest & Passions} and preferences category is {Golf} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            )
        } returns "Interests and Passions"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupInterestAndHobbiesGPCLookupMocks(R.string.GPC_GOLF_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Interests and Passions"
        currentState.subTitle isEqualTo R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val spaAndWellness = currentState.list[1] as GPCPreferencesItem
        spaAndWellness.labelResId isEqualTo R.string.GPC_GOLF_TITLE
        spaAndWellness.bodyText isEqualTo "Casual"
        verify {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }
    }

    @Test
    fun `given user preferences header label is {Interest & Passions} and preferences category is {Activities} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            )
        } returns "Interests and Passions"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupInterestAndHobbiesGPCLookupMocks(R.string.GPC_ACTIVITIES_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }
        //then
        currentState.title isEqualTo "Interests and Passions"
        currentState.subTitle isEqualTo R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val spaAndWellness = currentState.list[2] as GPCPreferencesItem
        spaAndWellness.labelResId isEqualTo R.string.GPC_ACTIVITIES_TITLE
        spaAndWellness.bodyText isEqualTo "Beach/Water Sports, Cooking"
        verify {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }
    }

    @Test
    fun `given user preferences header label is {Interest & Passions} and preferences category is {Hobbies} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            )
        } returns "Interests and Passions"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupInterestAndHobbiesGPCLookupMocks(R.string.GPC_HOBBIES_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Interests and Passions"
        currentState.subTitle isEqualTo R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val spaAndWellness = currentState.list[3] as GPCPreferencesItem
        spaAndWellness.labelResId isEqualTo R.string.GPC_FITNESS_TITLE
        spaAndWellness.bodyText isEqualTo null
        verify {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }
    }

    @Test
    fun `given user preferences header label is {Interest & Passions} and preferences category is {Fitness} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES
            )
        } returns "Interests and Passions"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupInterestAndHobbiesGPCLookupMocks(R.string.GPC_FITNESS_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Interests and Passions"
        currentState.subTitle isEqualTo R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val spaAndWellness = currentState.list[3] as GPCPreferencesItem
        spaAndWellness.labelResId isEqualTo R.string.GPC_FITNESS_TITLE
        spaAndWellness.bodyText isEqualTo "Cardio, Cycling"
        verify {
            analytics.trackPageState(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES)
        }
    }

    @Test
    fun `given user preferences header label is {Food & Beverage} and preferences category is {Food} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            )
        } returns "Food and Beverage"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupFoodAndBeverageGPCLookupMocks(R.string.GPC_FOOD_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Food and Beverage"
        currentState.subTitle isEqualTo R.string.GPC_DIR_FOOD_BEVERAGE_GPC8_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val dietaryPreferences = currentState.list[0] as GPCPreferencesItem
        dietaryPreferences.labelResId isEqualTo R.string.GPC_FOOD_TITLE
        dietaryPreferences.bodyText isEqualTo "Appetizers, Breakfast Foods"
        verify { analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES) }
    }

    @Test
    fun `given user preferences header label is {Food & Beverage} and preferences category is {Dietary Preference} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            )
        } returns "Food and Beverage"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupFoodAndBeverageGPCLookupMocks(R.string.GPC_DIETARY_PREFERENCES_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Food and Beverage"
        currentState.subTitle isEqualTo R.string.GPC_DIR_FOOD_BEVERAGE_GPC8_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val dietaryPreferences = currentState.list[1] as GPCPreferencesItem
        dietaryPreferences.labelResId isEqualTo R.string.GPC_DIETARY_PREFERENCES_TITLE
        dietaryPreferences.bodyText isEqualTo "Gluten Free, Kosher/Halal, Low Fat"
        verify { analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES) }
    }

    @Test
    fun `given user preferences header label is {Food & Beverage} and preferences category is {Dietary} when isGPC8FeatureEnabledFF = {FALSE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            )
        } returns "Food and Beverage"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns false
        setupFoodAndBeverageGPCLookupMocks(R.string.GPC_DIETARY_TITLE, false)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Food and Beverage"
        currentState.subTitle isEqualTo R.string.GPC_DIR_FOOD_BEVERAGE_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val dietary = currentState.list[1] as GPCPreferencesItem
        dietary.labelResId isEqualTo R.string.GPC_DIETARY_TITLE
        dietary.bodyText isEqualTo "Gluten Free, Kosher/Halal, Low Fat"
        verify { analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES) }
    }

    @Test
    fun `given user preferences header label is {Food & Beverage} and preferences category is {Beverages} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            )
        } returns "Food and Beverage"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupFoodAndBeverageGPCLookupMocks(R.string.GPC_BEVERAGE_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Food and Beverage"
        currentState.subTitle isEqualTo R.string.GPC_DIR_FOOD_BEVERAGE_GPC8_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val dietaryPreferences = currentState.list[2] as GPCPreferencesItem
        dietaryPreferences.labelResId isEqualTo R.string.GPC_BEVERAGE_TITLE
        dietaryPreferences.bodyText isEqualTo "Coffee - Decaf, Coffee - Regular"
        verify { analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES) }
    }

    @Test
    fun `given user preferences header label is {Food & Beverage} and preferences category is {Beer, Wine and Spirits} when isGPC8FeatureEnabledFF = {TRUE} then check state correctly updated`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            )
        } returns "Food and Beverage"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupFoodAndBeverageGPCLookupMocks(R.string.GPC_ALCO_BEVERAGE_TITLE)
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Food and Beverage"
        currentState.subTitle isEqualTo R.string.GPC_DIR_FOOD_BEVERAGE_GPC8_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val dietaryPreferences = currentState.list[3] as GPCPreferencesItem
        dietaryPreferences.labelResId isEqualTo R.string.GPC_ALCO_BEVERAGE_TITLE
        dietaryPreferences.bodyText isEqualTo "Beer, Bourbon"
        verify { analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES) }
    }

    @Test
    fun `given user preferences header label is {Food & Beverage} and preferences category is {Beer, Wine and Spirits} when isGPC8FeatureEnabledFF = {TRUE} and API response throwing error then check event correctly invoked`() {
        //given
        every {
            contentResolver.getString(
                    R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES
            )
        } returns "Food and Beverage"
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
        } returns true
        setupGPCErrorMocks()
        setupViewModel()

        //when
        viewModel.getLabel(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        justRun {
            analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES)
        }

        //then
        currentState.title isEqualTo "Food and Beverage"
        currentState.subTitle isEqualTo R.string.GPC_DIR_FOOD_BEVERAGE_GPC8_SUBTITLE
        currentState.list.isNotEmpty() isEqualTo true
        val dietaryPreferences = currentState.list[3] as GPCPreferencesItem
        dietaryPreferences.labelResId isEqualTo R.string.GPC_ALCO_BEVERAGE_TITLE
        dietaryPreferences.bodyText isEqualTo null
        verify { analytics.trackPageState(R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES) }
        verifyEvent(GPCPreferencesEvent.ShowErrorEvent(""))
    }

    @Test
    fun `given viewmodel is initialized when clicked on GPC tile item then verify the event for navigating to GPC sub screen`() {
        //given
        setupViewModel()

        //when
        viewModel.onPickerTileClicked(0)

        //then
        verifyEvent(GPCPreferencesEvent.NavigateToSubScreen(0))
    }

    @Test
    fun `given viewmodel is initialized when clicked on back button then check back navigation event correctly invoked`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(GPCPreferencesEvent.BackEvent)
    }

    private fun setupUserPreferencesMocks() {
        coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>().copy(
                                customerId = "customerId",
                                featuresByGroup = defaultData<FeaturesByGroupModel>()
                                        .copy(
                                                preferencesFeatures = buildPreferencesFeatures()
                                        )
                        )
                )
        )
    }

    private fun setupOptedOutPersonalizationMocks() {
        coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(
                        defaultData<UserInfoModel>().copy(
                                customerId = "customerId",
                                featuresByGroup = defaultData<FeaturesByGroupModel>()
                                        .copy(
                                                preferencesFeatures = listOf(
                                                        buildFeatureModel(
                                                                "OPT", "Y",
                                                                "OPTED_OUT_PERSONALIZATION"
                                                        )
                                                )
                                        )
                        )
                )
        )
    }

    private fun setupInterestAndHobbiesGPCLookupMocks(
            @StringRes labelResId: Int,
        isGpc8Enabled: Boolean = true
    ) {
        when (labelResId) {
            R.string.GPC_SPA_TITLE, R.string.GPC_SPA_WELLNESS_TITLE -> {
                setupSpaWellnessMocks(isGpc8Enabled)
            }

            R.string.GPC_GOLF_TITLE -> {
                setupGolfMocks(isGpc8Enabled)
            }

            R.string.GPC_ACTIVITIES_TITLE -> {
                setupActivitiesMocks(isGpc8Enabled)
            }

            R.string.GPC_HOBBIES_TITLE -> {
                setupHobbiesMocks()
            }

            R.string.GPC_FITNESS_TITLE -> {
                setupFitnessMocks(isGpc8Enabled)
            }
        }
    }

    private fun setupFoodAndBeverageGPCLookupMocks(
            @StringRes labelResId: Int,
        isGpc8Enabled: Boolean = true
    ) {
        when (labelResId) {
            R.string.GPC_FOOD_TITLE -> {
                setupFoodMocks(isGpc8Enabled)
            }

            R.string.GPC_DIETARY_PREFERENCES_TITLE, R.string.GPC_DIETARY_TITLE -> {
                setupDietaryPreferencesMocks(isGpc8Enabled)
            }

            R.string.GPC_BEVERAGE_TITLE -> {
                setupNonAlcoholBeverageMocks(isGpc8Enabled)
            }

            R.string.GPC_ALCO_BEVERAGE_TITLE -> {
                setupAlcoholBeverageMocks(isGpc8Enabled)
            }

        }
    }

    private fun setupSpaWellnessMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.InterestAndHobbies)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Spa_interest_options_list_gpc8" else "Spa_interest_options_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("ENTHU", "Enthusiast"),
                                            buildGPCLookupDataItem("CASUAL", "Casual"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupGolfMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.InterestAndHobbies)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Golf_interest_options_list_gpc8" else "Golf_interest_options_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("ENTHU", "Enthusiast"),
                                            buildGPCLookupDataItem("CASUAL", "Casual"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupActivitiesMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.InterestAndHobbies)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Activities_options_list_gpc8" else "Activities_options_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("BCH", "Beach/Water Sports"),
                                            buildGPCLookupDataItem("COOK", "Cooking"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupHobbiesMocks() {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.InterestAndHobbies)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = "Hobbies_options_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("BCH", "Beach/Water Sports"),
                                            buildGPCLookupDataItem("COOK", "Cooking"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupFitnessMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.InterestAndHobbies)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Fitness_options_list_gpc8" else "Fitness_options_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("AROBCS", "Cardio"),
                                            buildGPCLookupDataItem("CYCL", "Cycling"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupFoodMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.FoodAndBeverage)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Food_preferences_options_list_gpc8" else "Food_preferences_options_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("APPTZR", "Appetizers"),
                                            buildGPCLookupDataItem("BRKFAST", "Breakfast Foods"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupDietaryPreferencesMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.FoodAndBeverage)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Dietary_alert_list_gpc8" else "Dietary_alert_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("AGLUFRE", "Gluten Free"),
                                            buildGPCLookupDataItem("KOSHAL", "Kosher/Halal"),
                                            buildGPCLookupDataItem("LOWFAT", "Low Fat")
                                    )
                            )
                        }
                )
        )
    }

    private fun setupNonAlcoholBeverageMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.FoodAndBeverage)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Beverage_non_alcohol_list_gpc8" else "Beverage_non_alcohol_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("COFDECAF", "Coffee - Decaf"),
                                            buildGPCLookupDataItem("COFFEE", "Coffee - Regular"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupAlcoholBeverageMocks(isGpc8Enabled: Boolean = true) {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.FoodAndBeverage)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        defaultDataList<GPCLookupsModel>(1) { _, obj ->
                            obj.copy(
                                    label = if (isGpc8Enabled) "Bevarage_alcohol_options_list_gpc8" else "Bevarage_alcohol_options_list",
                                    dataItem = listOf(
                                            buildGPCLookupDataItem("BEER", "Beer"),
                                            buildGPCLookupDataItem("BORBN", "Bourbon"),
                                    )
                            )
                        }
                )
        )
    }

    private fun setupGPCErrorMocks() {
        coEvery {
            gpcLookupsRepository.loadGPCLookups(GPCViewType.FoodAndBeverage)
                    .observe(any(), any())
        } returns flowOf(
                LoadingState.Error(null)
        )
    }

    private fun buildPreferencesFeatures() = listOf(
            /**
             * Food & Beverage
             */
            buildFeatureModel("food-lov", "APPTZR:BRKFAST"),
            buildFeatureModel("alerts", "AGLUFRE;KOSHAL;LOWFAT"),
            buildFeatureModel("beverage-non-alcoholic-lov", "COFDECAF:COFFEE"),
            buildFeatureModel("beverage-alcoholic-lov", "BEER:BORBN"),

            /**
             * Interests & Hobbies
             */
            buildFeatureModel("spa-lov", "ENTHU"),
            buildFeatureModel("golf-lov", "CASUAL"),
            buildFeatureModel("interests-and-hobbies-lov", "BCH:COOK"),
            buildFeatureModel("fitness-lov", "AROBCS:CYCL"),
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
