package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view_model

import android.content.SharedPreferences
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNull
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.FeatureDetailModel
import com.marriott.mrt.v10.core.persistence.models.user.FeatureModel
import com.marriott.mrt.v10.core.persistence.models.user.FeaturesByGroupModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.unmockkObject
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class OnboardingPhaseOneWelcomeCelebrationViewModelTest : MarriottBaseViewModelTest<OnboardingPhaseOneWelcomeCelebrationViewState, OnboardingPhaseOneWelcomeCelebrationEvents, OnboardingPhaseOneWelcomeCelebrationViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val demContentRepository: DEMContentRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val onboardingPhaseOneWelcomeAnalytics: OnboardingPhaseOneWelcomeAnalytics = mockk(
            relaxed = true
    )
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val loyaltySharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private var userInfoModel: UserInfoModel = mockk(relaxed = true)
    private val userPromotionsModelState: MRTCustomerModelState<UserPromotionsModel> = mockk(relaxed = true)

    override fun viewModelProvider() = OnboardingPhaseOneWelcomeCelebrationViewModel(
            userRepository = userRepository,
            celebrationRepository = celebrationRepository,
            demContentRepository = demContentRepository,
            mrtContentResolver = mrtContentResolver,
            onboardingPhaseOneWelcomeAnalytics = onboardingPhaseOneWelcomeAnalytics,
            featureFlagRepository = featureFlagRepository,
            loyaltySharedPrefs = loyaltySharedPrefs
    )

    override fun setup() {
        super.setup()
        mockkObject(LocaleManager::class)
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        setupInitialMocks()
    }

    override fun tearDown() {
        unmockkObject(LocaleManager)
        unmockkObject(MainApplication)
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `given viewmodel is initialized then initial state is built correctly`() {
        //given
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()

        //then
        with(viewState) {
            welcomeTitle.isEmpty()
            buttonTitle.isEmpty()
            tileItem.isNull()
        }
    }

    @Test
    fun `given IsNewJoinerFromTrips is true when building initial state then buttonTitle is set to BOOK_A_TRIP_BUTTON_TITLE`() {
        //given
        every {
            celebrationRepository.getIsNewJoinerFromTrips()
        } returns true
        every {
            mrtContentResolver.getString(
                    R.string.BOOK_A_TRIP_BUTTON_TITLE
            )
        } returns "BOOK_A_TRIP"

        //when
        setupViewModel()

        //then
        currentState.buttonTitle.isEqualTo("BOOK_A_TRIP")
    }

    @Test
    fun `given IsNewJoinerFromTrips is false when building initial state then buttonTitle is set to ONBOARDING_WELCOME_BUTTON_TITLE`() {
        //given
        every {
            celebrationRepository.getIsNewJoinerFromTrips()
        } returns false
        every {
            mrtContentResolver.getString(R.string.ONBOARDING_WELCOME_BUTTON_TITLE)
        } returns "onboarding"

        //when
        setupViewModel()

        //then
        currentState.buttonTitle.isEqualTo("onboarding")
    }

    @Test
    fun `given valid user firstname when viewmodel is setup then welcomeTitle is set correctly`() {
        //given
        every {
            mrtContentResolver.getString(
                    R.string.ONBOARDING_WELCOME_TITLE_TEXT,
                    userInfoModel.getUserFirstName()
            )
        } returns "Welcome, user"

        //when
        setupViewModel()

        //then
        currentState.welcomeTitle.isEqualTo("Welcome, user")
    }

    @Test
    fun `given viewmodel is initialized when onClickCloseDialog is called then NavigateBack event is triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onClickCloseDialog()

        //then
        verifyEvent(OnboardingPhaseOneWelcomeCelebrationEvents.NavigateBack)
    }

    @Test
    fun `given IsNewJoinerFromTrips true when onClickExploreHotels is called then NavigateToBookATrip event is triggered`() {
        //given
        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN)
        } returns true
        every {
            celebrationRepository.getIsNewJoinerFromTrips()
        } returns true
        setupViewModel()

        //when
        viewModel.onClickExploreHotels()

        //then
        verifyEvent(
            OnboardingPhaseOneWelcomeCelebrationEvents.NavigateToBookATrip(
                isMGPLocationSearchRedesignEnabled = true
            )
        )
    }

    @Test
    fun `given IsNewJoinerFromTrips false when onClickExploreHotels is called then NavigateToHome event is triggered`() {
        //given
        every {
            celebrationRepository.getIsNewJoinerFromTrips()
        } returns false
        justRun {
            onboardingPhaseOneWelcomeAnalytics.trackSaveButtonClick()
        }
        setupViewModel()

        //when
        viewModel.onClickExploreHotels()

        //then
        verifyEvent(OnboardingPhaseOneWelcomeCelebrationEvents.NavigateToHome)
    }

    private fun setupInitialMocks() {
        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(buildUserInfoModelMock())
        )

        every {
            userRepository.rewards
        } returns mockCustomerModelStateSuccess(DataDefaults.defaultData<UserRewardsModel>())

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN)
        } returns true

        coEvery {
            userRepository.promotions
        } returns userPromotionsModelState

        coEvery {
            userPromotionsModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<UserPromotionsModel>()
                )
        )

        mockDemContent(
            listOf(
                DEMModel(
                    position = 1,
                                       adobeTargetKey = "key",
                                       demContentList = mutableListOf(
                                               DataDefaults.defaultData<DEMContent>().copy(
                                                       destinationUrl = "destinationUrl",
                                                       headLineText = "headLineText",
                                                       imageUrl = "imageUrl"
                                               )
                                       )
                )
            )
        )
    }

    private fun buildUserInfoModelMock(): UserInfoModel {
        userInfoModel = DataDefaults.defaultData<UserInfoModel>().copy(
                customerId = "id",
                featuresByGroup = DataDefaults.defaultData<FeaturesByGroupModel>().copy(
                        listOf(buildFeatureModelMock())
                ),
                givenName = "user",
                lastName = "last"
        )
        return userInfoModel
    }

    private fun buildFeatureModelMock() = FeatureModel(
            FeatureDetailModel(
                    code = "opted-out-personalization",
                    enumCode = ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.toString(),
                    description = "Opted out personalization"
            ),
            CONSENT_YES
    )

    private fun mockDemContent(demModelList: List<DEMModel> = emptyList()) {
        coEvery {
            demContentRepository.fetchDynamicContent(
                    demList = any(),
                    cachePolicy = any(),
                    targetExpPolicy = any(),
            )
        } returns flowOf(
                LoadingState.Success(ArrayList<DEMModel>(demModelList))
        )
    }
}
