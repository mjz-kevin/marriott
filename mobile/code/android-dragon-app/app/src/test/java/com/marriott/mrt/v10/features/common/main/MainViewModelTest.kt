package com.marriott.mrt.v10.features.common.main

import android.content.SharedPreferences
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.push.PushNotificationModel
import com.marriott.mrt.core.push.PushNotificationProvider.Companion.DESTINATION_URL
import com.marriott.mrt.core.util.AJOBlock
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.defaultDataList
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.feature_highlights.FeatureHighlightsRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.AdsPageUtils
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatCal
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationService
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.util.ProfileRefreshUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.AnnualEliteProgramRepository
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeUtilsTest.Companion.CONFIRMATION_NUMBER
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.common.NudgeViewType
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest : MarriottBaseViewModelTest<MainState, MainEvents, MainViewModel>() {

    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val inspirationService: InspirationService = mockk(relaxed = true)
    private val reservationRepository: ReservationRepository = mockk(relaxed = true)
    private val chatRepository: ChatRepository = mockk(relaxed = true)
    private val pushNotificationRepository: PushNotificationRepository = mockk(relaxed = true)
    private val featureHighlightsRepository: FeatureHighlightsRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val analytics: MainNavAnalytics = mockk(relaxed = true)
    private val nudgeUtils: NudgeUtils = mockk(relaxed = true)
    private val annualEliteProgramRepository: AnnualEliteProgramRepository = mockk(relaxed = true)
    private val notificationPreferences: SharedPreferences = mockk(relaxed = true)
    private val profileRefreshUtils: ProfileRefreshUtils = mockk(relaxed = true)
    private val demRepository: DEMContentRepository = mockk(relaxed = true)
    private val adsPageUtils: AdsPageUtils = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val tripDetailModelState: MRTCustomerModelState<TripDetailsModel> =
            mockk(relaxed = true)
    private val loyaltySharedPrefs: SharedPreferences = mockk(relaxed = true)

    private val nudgeDelayTimeMillis = 1000L + 500L

    override fun viewModelProvider(): MainViewModel = MainViewModel(
            celebrationRepository,
            authManager,
            userRepository,
            dateResolver,
            featureFlagRepository,
            tripsRepository,
            reservationRepository,
            inspirationService,
            chatRepository,
            pushNotificationRepository,
            featureHighlightsRepository,
            configRepository,
            sharedPrefs,
            analytics,
            nudgeUtils,
            annualEliteProgramRepository,
            adsPageUtils,
            notificationPreferences,
            profileRefreshUtils,
            UnconfinedTestDispatcher(),
            loyaltySharedPrefs
    )

    override fun setup() {
        super.setup()
        every { configRepository.config() } returns flowOf(FakeModels.configModel())
        mockkObject(TripUtils)
        registerDefaultValue(TripStatus::class, TripStatus.ACTIVE)
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(TripUtils)
    }

    @Test
    fun `initial state check`() {
        setupViewModel()
        currentState.hasUnread isEqualTo false
    }

    @Test
    fun `trip updates - found`() {
        every { tripsRepository.hasUnreadActiveTripUpdates() } returns flowOf(true)
        every { chatRepository.observeUnreadMessages() } returns flowOf(false)

        setupViewModel()
        currentState.hasUnread isEqualTo true
    }

    @Test
    fun `trip updates - none`() {
        every { tripsRepository.hasUnreadActiveTripUpdates() } returns flowOf(false)
        every { chatRepository.observeUnreadMessages() } returns flowOf(false)

        setupViewModel()
        currentState.hasUnread isEqualTo false
    }

    @Test
    fun `celebratory moment - birthday - within 7 days`() {
        runTest {
            val birthdayDateFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
            val todayPlusSevenDays = Calendar.getInstance().apply {
                clear(Calendar.HOUR_OF_DAY)
                clear(Calendar.MINUTE)
                clear(Calendar.SECOND)
                clear(Calendar.MILLISECOND)
                add(Calendar.DAY_OF_YEAR, 7)
            }

            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    birthday = birthdayDateFormat.formatCal(todayPlusSevenDays)
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_BIRTHDAY_FEATURE
                )
            } returns true
            every {
                dateResolver.getDateFormatter(
                        R.string.CELEBRATORY_MOMENTS_BIRTHDAY_MONTH_DATE_YEAR_LONG
                )
            } returns birthdayDateFormat
            every { celebrationRepository.getBirthdayCelebrationShownYearValue() } returns 0
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION
                    )
            )
        }
    }

    @Test
    fun `celebratory moment - birthday - already shown`() {
        runTest {
            val birthdayDateFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
            val todayPlusSevenDays = Calendar.getInstance().apply {
                clear(Calendar.HOUR_OF_DAY)
                clear(Calendar.MINUTE)
                clear(Calendar.SECOND)
                clear(Calendar.MILLISECOND)
                add(Calendar.DAY_OF_YEAR, 7)
            }

            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    birthday = birthdayDateFormat.formatCal(todayPlusSevenDays)
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_BIRTHDAY_FEATURE
                )
            } returns true
            every {
                dateResolver.getDateFormatter(
                        R.string.CELEBRATORY_MOMENTS_BIRTHDAY_MONTH_DATE_YEAR_LONG
                )
            } returns birthdayDateFormat
            every { celebrationRepository.getBirthdayCelebrationShownYearValue() } returns Calendar.getInstance()
                    .get(Calendar.YEAR)
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - birthday - too far away`() {
        runTest {
            val birthdayDateFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
            val todayPlusEightDays = Calendar.getInstance().apply {
                clear(Calendar.HOUR_OF_DAY)
                clear(Calendar.MINUTE)
                clear(Calendar.SECOND)
                clear(Calendar.MILLISECOND)
                add(Calendar.DAY_OF_YEAR, 8)
            }

            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    birthday = birthdayDateFormat.formatCal(todayPlusEightDays)
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_BIRTHDAY_FEATURE
                )
            } returns true
            every {
                dateResolver.getDateFormatter(
                        R.string.CELEBRATORY_MOMENTS_BIRTHDAY_MONTH_DATE_YEAR_LONG
                )
            } returns birthdayDateFormat
            every { celebrationRepository.getBirthdayCelebrationShownYearValue() } returns 0
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - birthday - feature flag disabled`() {
        runTest {
            val birthdayDateFormat = SimpleDateFormat("MM-dd-yyyy", Locale.getDefault())
            val todayPlusSevenDays = Calendar.getInstance().apply {
                clear(Calendar.HOUR_OF_DAY)
                clear(Calendar.MINUTE)
                clear(Calendar.SECOND)
                clear(Calendar.MILLISECOND)
                add(Calendar.DAY_OF_YEAR, 7)
            }

            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    birthday = birthdayDateFormat.formatCal(todayPlusSevenDays)
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_BIRTHDAY_FEATURE
                )
            } returns false
            every {
                dateResolver.getDateFormatter(
                        R.string.CELEBRATORY_MOMENTS_BIRTHDAY_MONTH_DATE_YEAR_LONG
                )
            } returns birthdayDateFormat
            every { celebrationRepository.getBirthdayCelebrationShownYearValue() } returns 0
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - welcome elite level - new level`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userRewardsModel(
                                    currentLevelType = RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_NEXT_LEVEL_FEATURE
                )
            } returns true
            every { celebrationRepository.getMemberLevelCode() } returns
                    RewardLevelTypes.getRewardsLevel(
                            RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
                    ).toString()
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify {
                celebrationRepository.saveMemberLevelCode(
                        RewardLevelTypes.getRewardsLevel(
                                RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                        ).toString()
                )
            }
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL
                    )
            )
        }
    }

    @Test
    fun `celebratory moment - welcome elite level - level downgraded`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userRewardsModel(
                                    currentLevelType = RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_NEXT_LEVEL_FEATURE
                )
            } returns true
            every { celebrationRepository.getMemberLevelCode() } returns
                    RewardLevelTypes.getRewardsLevel(
                            RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                    ).toString()

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - welcome elite level - lifetime level found`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userRewardsModel(
                                    currentLevelType = RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER,
                                    eliteLifeTimeLevelCode = RewardLevelTypes.LevelType.TITANIUM_LIFETIME_ELITE_MEMBER
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_NEXT_LEVEL_FEATURE
                )
            } returns true
            every { celebrationRepository.getMemberLevelCode() } returns
                    RewardLevelTypes.getRewardsLevel(
                            RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER
                    ).toString()

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - welcome elite level - no previous rewards level known`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userRewardsModel(
                                    currentLevelType = RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_NEXT_LEVEL_FEATURE
                )
            } returns true
            every { celebrationRepository.getMemberLevelCode() } returns null

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify {
                celebrationRepository.saveMemberLevelCode(
                        RewardLevelTypes.getRewardsLevel(
                                RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                        ).toString()
                )
            }
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - welcome elite level - next level feature flag off`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userRewardsModel(
                                    currentLevelType = RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                            )
                    )
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_NEXT_LEVEL_FEATURE
                )
            } returns false
            every { celebrationRepository.getMemberLevelCode() } returns
                    RewardLevelTypes.getRewardsLevel(
                            RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
                    ).toString()

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - lifetime achievement - new level`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns
                    flowOf(
                            LoadingState.Success(
                                    FakeModels.userRewardsModel(
                                            eliteLifeTimeLevelCode = RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                                            achieveLevelReasonCode = ""
                                    )
                            )
                    )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_LIFETIME_FEATURE
                )
            } returns true
            every { celebrationRepository.getSavedLifeTimeLevelValue() } returns
                    RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { AJOBlock.blockAJOTemporarily() }
            verify {
                celebrationRepository.saveLifeTimeLevelValue(
                        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER
                )
            }
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION
                    )
            )
        }
    }

    @Test
    fun `celebratory moment - lifetime achievement - lifetime achievement flag off`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns
                    flowOf(
                            LoadingState.Success(
                                    FakeModels.userRewardsModel(
                                            eliteLifeTimeLevelCode = RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                                            achieveLevelReasonCode = ""
                                    )
                            )
                    )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_LIFETIME_FEATURE
                )
            } returns false
            every { celebrationRepository.getSavedLifeTimeLevelValue() } returns
                    RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - lifetime achievement - level downgraded`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns
                    flowOf(
                            LoadingState.Success(
                                    FakeModels.userRewardsModel(
                                            eliteLifeTimeLevelCode = RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER,
                                            achieveLevelReasonCode = "DN"
                                    )
                            )
                    )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_LIFETIME_FEATURE
                )
            } returns true
            every { celebrationRepository.getSavedLifeTimeLevelValue() } returns
                    RewardLevelTypes.LevelType.GOLD_LIFETIME_MEMBER

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - lifetime achievement - no previous lifetime level known`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns
                    flowOf(
                            LoadingState.Success(
                                    FakeModels.userRewardsModel(
                                            eliteLifeTimeLevelCode = RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER,
                                            achieveLevelReasonCode = ""
                                    )
                            )
                    )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.CELEBRATORY_MOMENTS_LIFETIME_FEATURE
                )
            } returns true
            every { celebrationRepository.getSavedLifeTimeLevelValue() } returns null

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify {
                celebrationRepository.saveLifeTimeLevelValue(
                        RewardLevelTypes.LevelType.PLATINUM_LIFETIME_MEMBER
                )
            }
            verifyEvent(
                    MainEvents.NavigateToMRTCelebrationFragment(
                            MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION
                    ),
                    0
            )
        }
    }

    @Test
    fun `celebratory moment - renew current level - renewed`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE
                )
            } returns true
            mockkObject(RewardLevelTypes)
            every {
                RewardLevelTypes.isRenewingCurrentLevel(
                        any(), any(), any(), any(), any()
                )
            } returns false
            every { configRepository.config() } returns flowOf(FakeModels.configModel())
            every { celebrationRepository.getRenewalYear() } returns Calendar.getInstance()
                    .get(Calendar.YEAR)
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { celebrationRepository.saveRenewalYear(0) }
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL
                    )
            )
            unmockkObject(RewardLevelTypes)
        }
    }

    @Test
    fun `celebratory moment - renew current level - no previous renewal saved`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE
                )
            } returns true
            mockkObject(RewardLevelTypes)
            every {
                RewardLevelTypes.isRenewingCurrentLevel(
                        any(), any(), any(), any(), any()
                )
            } returns false
            every { configRepository.config() } returns flowOf(FakeModels.configModel())
            every { celebrationRepository.getRenewalYear() } returns 0

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL
                    ),
                    0
            )
            unmockkObject(RewardLevelTypes)
        }
    }

    @Test
    fun `celebratory moment - renew current level - renewal in progress`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE
                )
            } returns true
            mockkObject(RewardLevelTypes)
            every {
                RewardLevelTypes.isRenewingCurrentLevel(
                        any(), any(), any(), any(), any()
                )
            } returns true
            every { configRepository.config() } returns flowOf(FakeModels.configModel())
            every { celebrationRepository.getRenewalYear() } returns Calendar.getInstance()
                    .get(Calendar.YEAR)
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify {
                celebrationRepository.saveRenewalYear(
                        Calendar.getInstance().get(Calendar.YEAR)
                )
            }
            //Todo: Check for this scenario
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL
                    ),
                    0
            )
            unmockkObject(RewardLevelTypes)
        }
    }

    @Test
    fun `celebratory moment - renew current level - renew rewards flag off`() {
        runTest {
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.SHOW_REWARDS_RENEW_NIGHTS_COPY_FEATURE
                )
            } returns false
            mockkObject(RewardLevelTypes)
            every {
                RewardLevelTypes.isRenewingCurrentLevel(
                        any(), any(), any(), any(), any()
                )
            } returns false
            every { configRepository.config() } returns flowOf(FakeModels.configModel())
            every { celebrationRepository.getRenewalYear() } returns Calendar.getInstance()
                    .get(Calendar.YEAR)

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify(exactly = 0) { celebrationRepository.saveRenewalYear(any()) }
            //todo: Check this scenario
            verifyEvent(
                    MainEvents.NavigateToWelcomeCelebrationFragment(
                            MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL
                    ),
                    0
            )
            unmockkObject(RewardLevelTypes)
        }
    }

    @Test
    fun `celebratory moment - feature highlights flag disabled`() {
        every { featureHighlightsRepository.shouldBypassInterrupt } returns false

        setupViewModel()
        verifyEvent(
                MainEvents.NavigateToMRTCelebrationFragment(
                        MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION
                ),
                0
        )
        verifyEvent(
                MainEvents.NavigateToWelcomeCelebrationFragment(
                        MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL
                ),
                0
        )
        verifyEvent(
                MainEvents.NavigateToMRTCelebrationFragment(
                        MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION
                ),
                0
        )
        //Todo: check this scenario
        verifyEvent(
                MainEvents.NavigateToWelcomeCelebrationFragment(
                        MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL
                ),
                0
        )
    }

    @Test
    fun `onboarding - RecipeB`() {
        every {
            sharedPrefs.getBoolean(
                    SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED, false
            )
        } returns false
        every { featureHighlightsRepository.shouldBypassInterrupt } returns false
        every { authManager.customerId } returns null
        mockkObject(AJOBlock)
        every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

        setupViewModel()
        verify { AJOBlock.blockAJOTemporarily() }
        verifyEvent(MainEvents.NavigateToOnboardingPhaseOneFragment)
    }

    @Test
    fun `onboarding - should Bypass Interrupt true`() {
        every {
            sharedPrefs.getBoolean(
                    SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED, false
            )
        } returns false
        every { featureHighlightsRepository.shouldBypassInterrupt } returns true
        every { authManager.customerId } returns null
        mockkObject(AJOBlock)
        every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

        setupViewModel()
        verify(exactly = 0) { AJOBlock.blockAJOTemporarily() }
        verifyEvent(MainEvents.NavigateToOnboardingPhaseOneFragment, 0)
    }

    @Test
    fun `onboarding - not shown twice`() {
        every {
            sharedPrefs.getBoolean(
                    SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED, false
            )
        } returns true
        every { featureHighlightsRepository.shouldBypassInterrupt } returns false
        every { authManager.customerId } returns null
        mockkObject(AJOBlock)
        every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

        setupViewModel()
        verify(exactly = 0) { AJOBlock.blockAJOTemporarily() }
        verifyEvent(MainEvents.NavigateToOnboardingPhaseOneFragment, 0)
    }

    @Test
    fun `onboarding - not shown signed in user`() {
        every {
            sharedPrefs.getBoolean(
                    SharedPreferenceConstants.OnboardPrefs.Keys.ON_BOARD_DISPLAYED, false
            )
        } returns false
        every { featureHighlightsRepository.shouldBypassInterrupt } returns false
        every { authManager.customerId } returns "someCustomerId"
        mockkObject(AJOBlock)
        every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

        setupViewModel()
        verify(exactly = 0) { AJOBlock.blockAJOTemporarily() }
        verifyEvent(MainEvents.NavigateToOnboardingPhaseOneFragment, 0)
    }

    @Test
    fun `push subscription - status mismatch`() {
        runTest {
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every {
                userRepository.userInfo.observeUser()
            } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel(isNotificationSubscribed = false))
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns false
            every { notificationPreferences.getBoolean(any(), any()) } returns true
            mockkObject(DeviceUtils.Application)
            every { DeviceUtils.Application.getDeviceId() } returns "someDeviceId"
            coEvery { pushNotificationRepository.getGuestServiceId() } returns "someGuestServiceId"
            every {
                userRepository.toggleStayPush(any(), any(), any())
            } returns flowOf(LoadingState.Success(Unit))

            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkTrips()

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify {
                userRepository.toggleStayPush(
                        stayPushInd = true,
                        deviceId = "someDeviceId",
                        guestServiceId = "someGuestServiceId"
                )
            }
            verify { userRepository.userInfo.forceUpdate() }
        }
    }

    @Test
    fun `push subscription - status already matches`() {
        every { authManager.customerIdFlow } returns flowOf("customerId")
        every {
            userRepository.userInfo.observeUser()
        } returns flowOf(
                LoadingState.Success(FakeModels.userInfoModel(isNotificationSubscribed = false))
        )
        every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns false
        every { notificationPreferences.getBoolean(any(), any()) } returns false
        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.getDeviceId() } returns "someDeviceId"
        coEvery { pushNotificationRepository.getGuestServiceId() } returns "someGuestServiceId"
        every {
            userRepository.toggleStayPush(true, "someDeviceId", "someGuestServiceId")
        } returns flowOf(LoadingState.Success(Unit))
        every { userRepository.rewards.observe() } returns flowOf(
                LoadingState.Success(FakeModels.userRewardsModel())
        )
        mockkTrips()

        setupViewModel()
        coVerify(exactly = 0) {
            userRepository.toggleStayPush(
                    true,
                    "someDeviceId",
                    "someGuestServiceId"
            )
        }
    }

    @Test
    fun `show annual elite program screen`() {
        runTest {
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel())
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 60
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                )
            } returns true
            every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns true
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToAnnualEliteProgramFragment
            )
        }
    }

    @Test
    fun `show feature highlights`() {
        runTest {
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel())
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                )
            } returns false
            every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns false
            every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns true
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToFeatureHighlightsFragment
            )
        }
    }

    @Test
    fun `given when dual nudge ff is On, when user lands on any screen, then dual nudge should be prompted`() {
        runTest {
            //given
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel())
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                )
            } returns false
            every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns false
            every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every {
                nudgeUtils.getNudgeViewType(
                        any(), any(), any()
                )
            } returns NudgeViewType.DUAL_NUDGE
            every { celebrationRepository.getIsNewJoiner() } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
            } returns true
            mockkTrips()
            //when
            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            //then
            verifyEvent(MainEvents.NavigateToEnableNotificationFragment)
            verify {
                featureHighlightsRepository.updateBypassInterrupt(
                        DeepLinkConstants.Value.BYPASS_INTERRUPT_NO
                )
            }
        }
    }

    @Test
    fun `given when dual nudge ff is Off, when user lands on any screen, then dual nudge should not be prompted`() {
        runTest {
            //given
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel())
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                )
            } returns false
            every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns false
            every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { nudgeUtils.getNudgeViewType(any(), any(), any()) } returns NudgeViewType.NONE
            every { celebrationRepository.getIsNewJoiner() } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
            } returns false
            mockkTrips()
            //when
            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            //then
            verifyEvent(MainEvents.NavigateToEnableNotificationNudgeFragment, 0)
            verify {
                featureHighlightsRepository.updateBypassInterrupt(
                        DeepLinkConstants.Value.BYPASS_INTERRUPT_NO
                )
            }
        }
    }

    @Test
    fun `given when marketing nudge ff is On, when user lands on any screen, then marketing nudge should be prompted`() {
        runTest {
            //given
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel())
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                )
            } returns false
            every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns false
            every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every {
                nudgeUtils.getNudgeViewType(
                        any(), any(), any()
                )
            } returns NudgeViewType.MARKETING_NUDGE
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
            } returns true
            mockkTrips()
            //when
            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            //then
            verifyEvent(MainEvents.NavigateToMarketingConsentFragment)
            verify {
                featureHighlightsRepository.updateBypassInterrupt(
                        DeepLinkConstants.Value.BYPASS_INTERRUPT_NO
                )
            }
        }
    }

    @Test
    fun `given when marketing nudge ff is Off, when user lands on any screen, then marketing nudge should not be prompted`() {
        runTest {
            //given
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel())
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                )
            } returns false
            every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns false
            every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { nudgeUtils.getNudgeViewType(any(), any(), any()) } returns NudgeViewType.NONE
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
            } returns false
            mockkTrips()
            //when
            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            //then
            verifyEvent(MainEvents.NavigateToMarketingConsentFragment, 0)
            verify {
                featureHighlightsRepository.updateBypassInterrupt(
                        DeepLinkConstants.Value.BYPASS_INTERRUPT_NO
                )
            }
        }
    }

    @Test
    fun `nudges - no prompt`() {
        runTest {
            every { authManager.customerIdFlow } returns flowOf("customerId")
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userInfoModel())
            )
            every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
            every { userRepository.rewards.observe() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
                )
            } returns false
            every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns false
            every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            every { nudgeUtils.getNudgeViewType(any(), any(), any()) } returns NudgeViewType.NONE
            mockkTrips()

            setupViewModel()
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(MainEvents.NavigateToEnableNotificationNudgeFragment, 0)
            verifyEvent(MainEvents.NavigateToMarketingConsentFragment, 0)
            verify {
                featureHighlightsRepository.updateBypassInterrupt(
                        DeepLinkConstants.Value.BYPASS_INTERRUPT_NO
                )
            }
        }
    }

    @Test
    fun `handle deep link - mobile key share - feature enabled - signed in user`() {
        mockkObject(DeepLinkUtils)
        val fid = DeepLinkConstants.Screen.MOBILE_KEY_SHARE
        val sharedKeyToken = "someKeyToken"
        every { DeepLinkUtils.parseUri(any<String>()) } returns mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to fid,
                DeepLinkConstants.Param.SHARED_KEY_TOKEN to sharedKeyToken
        )
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MOBILE_KEY_SHARE_RECIPIENT_FLOW
            )
        } returns true
        every { authManager.customerId } returns "customerId"

        setupViewModel()
        viewModel.handleDeepLink(
                DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL +
                        "?${DeepLinkConstants.Param.FUNCTION_ID}=$fid" +
                        "&${DeepLinkConstants.Param.SHARED_KEY_TOKEN}=$sharedKeyToken"
        )
        verifyEvent(MainEvents.NavigateToSharedMobileKeyInvitationFragment(sharedKeyToken))
    }

    @Test
    fun `handle deep link - mobile key share - feature enabled - signed in user - missing token`() {
        mockkObject(DeepLinkUtils)
        val fid = DeepLinkConstants.Screen.MOBILE_KEY_SHARE
        val sharedKeyToken = ""
        every { DeepLinkUtils.parseUri(any<String>()) } returns mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to fid,
                DeepLinkConstants.Param.SHARED_KEY_TOKEN to sharedKeyToken
        )
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MOBILE_KEY_SHARE_RECIPIENT_FLOW
            )
        } returns true
        every { authManager.customerId } returns "customerId"

        setupViewModel()
        viewModel.handleDeepLink(
                DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL +
                        "?${DeepLinkConstants.Param.FUNCTION_ID}=$fid" +
                        "&${DeepLinkConstants.Param.SHARED_KEY_TOKEN}=$sharedKeyToken"
        )
        verifyEvent(MainEvents.NavigateToSharedMobileKeyInvitationFragment(sharedKeyToken), 0)
    }

    @Test
    fun `handle deep link - mobile key share - feature enabled - signed out user`() {
        mockkObject(DeepLinkUtils)
        val fid = DeepLinkConstants.Screen.MOBILE_KEY_SHARE
        val sharedKeyToken = "someKeyToken"
        every { DeepLinkUtils.parseUri(any<String>()) } returns mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to fid,
                DeepLinkConstants.Param.SHARED_KEY_TOKEN to sharedKeyToken
        )
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MOBILE_KEY_SHARE_RECIPIENT_FLOW
            )
        } returns true
        every { authManager.customerId } returns null

        setupViewModel()
        viewModel.handleDeepLink(
                DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL +
                        "?${DeepLinkConstants.Param.FUNCTION_ID}=$fid" +
                        "&${DeepLinkConstants.Param.SHARED_KEY_TOKEN}=$sharedKeyToken"
        )
        verifyEvent(MainEvents.NavigateToSharedMobileKeyInvitationFragment(sharedKeyToken), 0)
    }

    @Test
    fun `handle deep link - mobile key share feature disabled`() {
        mockkObject(DeepLinkUtils)
        val fid = DeepLinkConstants.Screen.MOBILE_KEY_SHARE
        val sharedKeyToken = "someKeyToken"
        every { DeepLinkUtils.parseUri(any<String>()) } returns mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to fid,
                DeepLinkConstants.Param.SHARED_KEY_TOKEN to sharedKeyToken
        )
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MOBILE_KEY_SHARE_RECIPIENT_FLOW
            )
        } returns false

        setupViewModel()
        viewModel.handleDeepLink(
                DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL +
                        "?${DeepLinkConstants.Param.FUNCTION_ID}=$fid" +
                        "&${DeepLinkConstants.Param.SHARED_KEY_TOKEN}=$sharedKeyToken"
        )
        verifyEvent(MainEvents.NavigateToSharedMobileKeyInvitationFragment(sharedKeyToken), 0)
    }

    @Test
    fun `handle deep link - what to expect`() {
        mockkObject(DeepLinkUtils)
        val fid = DeepLinkConstants.Screen.WHAT_TO_EXPECT
        val confirmationNumber = "someConfirmationNumber"
        every { DeepLinkUtils.parseUri(any<String>()) } returns mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to fid,
                DeepLinkConstants.Param.CONFIRMATION_NUMBER to confirmationNumber
        )

        setupViewModel()
        viewModel.handleDeepLink(
                DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL +
                        "?${DeepLinkConstants.Param.FUNCTION_ID}=$fid" +
                        "&${DeepLinkConstants.Param.CONFIRMATION_NUMBER}=$confirmationNumber"
        )
        verifyEvent(MainEvents.NavigateToGuestExperienceFragment(confirmationNumber, fid))
    }

    @Test
    fun `handle deep link - what to expect - guestExperience`() {
        mockkObject(DeepLinkUtils)
        val fid = DeepLinkConstants.Screen.WHAT_TO_EXPECT
        val confirmationNumber = "someConfirmationNumber"
        every { DeepLinkUtils.parseUri(any<String>()) } returns mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to fid,
                DeepLinkConstants.Param.CONFIRMATION_NUMBER to confirmationNumber
        )

        setupViewModel()
        viewModel.handleDeepLink(
                DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL +
                        "?${DeepLinkConstants.Param.FUNCTION_ID}=$fid" +
                        "&${DeepLinkConstants.Param.CONFIRMATION_NUMBER}=$confirmationNumber"
        )
        verifyEvent(MainEvents.NavigateToGuestExperienceFragment(confirmationNumber, fid))
    }

    @Test
    fun `handle deep link - cobrand webview`() {
        mockkObject(DeepLinkUtils)
        val fid = DeepLinkConstants.Screen.COBRAND_WEB_VIEW
        val confirmationNumber = "someConfirmationNumber"
        val destinationUrl = "someUrl"
        every { DeepLinkUtils.parseUri(any<String>()) } returns mapOf(
                DeepLinkConstants.Param.FUNCTION_ID to fid,
                DeepLinkConstants.Param.CONFIRMATION_NUMBER to confirmationNumber,
                DESTINATION_URL.lowercase() to destinationUrl
        )

        setupViewModel()
        viewModel.handleDeepLink(
                DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL +
                        "?${DeepLinkConstants.Param.FUNCTION_ID}=$fid" +
                        "&${DeepLinkConstants.Param.CONFIRMATION_NUMBER}=$confirmationNumber" +
                        "&${DESTINATION_URL.lowercase()}=$destinationUrl"
        )
        verifyEvent(MainEvents.NavigateToCoBrandWebFragment(destinationUrl))
    }

    @Test
    fun `welcome celebration - new joiner`() {
        every { celebrationRepository.getIsNewJoiner() } returns true

        setupViewModel()
        viewModel.showWelcomeCelebrationDialog()
        verify { celebrationRepository.saveIsNewJoiner((false)) }
        verifyEvent(MainEvents.NavigateToOnboardingPhaseOneWelcomeScreenFragment)
    }

    @Test
    fun `welcome celebration - not new joiner`() {
        every { celebrationRepository.getIsNewJoiner() } returns false

        setupViewModel()
        viewModel.showWelcomeCelebrationDialog()
        verify(exactly = 0) { celebrationRepository.saveIsNewJoiner((false)) }
        verifyEvent(
                MainEvents.NavigateToOnboardingPhaseOneWelcomeScreenFragment,
                0
        )
    }

    @Test
    fun `enhanced security nudge - US country code`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_GLOBAL_FEATURE
                )
            } returns false
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
                )
            } returns true
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    mfaOptIn = false,
                                    addresses = listOf(
                                            FakeModels.userAddressModel(
                                                    isPrimaryAddress = true,
                                                    countryCode = Locale.US.country
                                            )
                                    )
                            )
                    )
            )
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
            every { celebrationRepository.getIsNewJoiner() } returns true

            setupViewModel()
            viewModel.showEnhancedSecurityNudge()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToEnhancedSecurityFragment
            )
        }
    }

    @Test
    fun `enhanced security nudge - Canada country code`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_GLOBAL_FEATURE
                )
            } returns false
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
                )
            } returns true
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    mfaOptIn = false,
                                    addresses = listOf(
                                            FakeModels.userAddressModel(
                                                    isPrimaryAddress = true,
                                                    countryCode = Locale.CANADA.country
                                            )
                                    )
                            )
                    )
            )
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
            every { celebrationRepository.getIsNewJoiner() } returns true

            setupViewModel()
            viewModel.showEnhancedSecurityNudge()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToEnhancedSecurityFragment
            )
        }
    }

    @Test
    fun `enhanced security nudge - global mfa enabled`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_GLOBAL_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
                )
            } returns false
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    mfaOptIn = false,
                                    addresses = listOf(
                                            FakeModels.userAddressModel(
                                                    isPrimaryAddress = true,
                                                    countryCode = Locale.GERMANY.country
                                            )
                                    )
                            )
                    )
            )
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
            every { celebrationRepository.getIsNewJoiner() } returns true

            setupViewModel()
            viewModel.showEnhancedSecurityNudge()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToEnhancedSecurityFragment
            )
        }
    }

    @Test
    fun `enhanced security nudge - global mfa enabled - China country code`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_GLOBAL_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
                )
            } returns true
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    mfaOptIn = false,
                                    addresses = listOf(
                                            FakeModels.userAddressModel(
                                                    isPrimaryAddress = true,
                                                    countryCode = Locale.CHINA.country,
                                            )
                                    )
                            )
                    )
            )
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
            every { celebrationRepository.getIsNewJoiner() } returns true

            setupViewModel()
            viewModel.showEnhancedSecurityNudge()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify(exactly = 0) { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToEnhancedSecurityFragment,
                    0
            )
        }
    }

    @Test
    fun `enhanced security nudge - feature disabled`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
                )
            } returns false
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_GLOBAL_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
                )
            } returns true
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    mfaOptIn = false,
                                    addresses = listOf(
                                            FakeModels.userAddressModel(
                                                    isPrimaryAddress = true,
                                                    countryCode = Locale.US.country
                                            )
                                    )
                            )
                    )
            )
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
            every { celebrationRepository.getIsNewJoiner() } returns true

            setupViewModel()
            viewModel.showEnhancedSecurityNudge()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify(exactly = 0) { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToEnhancedSecurityFragment,
                    0
            )
        }
    }

    @Test
    fun `enhanced security nudge - mfa already opted in`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_GLOBAL_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
                )
            } returns true
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    mfaOptIn = true,
                                    addresses = listOf(
                                            FakeModels.userAddressModel(
                                                    isPrimaryAddress = true,
                                                    countryCode = Locale.US.country
                                            )
                                    )
                            )
                    )
            )
            every { featureHighlightsRepository.shouldBypassInterrupt } returns false
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
            every { celebrationRepository.getIsNewJoiner() } returns true

            setupViewModel()
            viewModel.showEnhancedSecurityNudge()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify(exactly = 0) { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToEnhancedSecurityFragment,
                    0
            )
        }
    }

    @Test
    fun `enhanced security nudge - should bypass Interrupt true`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_SIGNIN_MODAL_NUDGE_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_GLOBAL_FEATURE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MFA_USA_AND_CANADA_ONLY_FEATURE
                )
            } returns true
            every { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel(
                                    mfaOptIn = false,
                                    addresses = listOf(
                                            FakeModels.userAddressModel(
                                                    isPrimaryAddress = true,
                                                    countryCode = Locale.US.country
                                            )
                                    )
                            )
                    )
            )
            every { featureHighlightsRepository.shouldBypassInterrupt } returns true
            mockkObject(AJOBlock)
            every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
            every { celebrationRepository.getIsNewJoiner() } returns true

            setupViewModel()
            viewModel.showEnhancedSecurityNudge()
            advanceTimeBy(nudgeDelayTimeMillis)
            verify(exactly = 0) { AJOBlock.blockAJOTemporarily() }
            verifyEvent(
                    MainEvents.NavigateToEnhancedSecurityFragment,
                    0
            )
        }
    }

    @Test
    fun `given navigation changes when user clicks on tabs and feature flag is enabled then call analytics`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_NAV_TAB_ANALYTICS
                )
            } returns true
            setupViewModel()
            viewModel.navChangeEvent(true)
            advanceTimeBy(600)
            verify { analytics.trackNavChange() }
        }
    }

    @Test
    fun `given navigation changes when user clicks on tabs and feature flag is disabled then don't call analytics`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_NAV_TAB_ANALYTICS
                )
            } returns false
            setupViewModel()
            viewModel.navChangeEvent(true)
            advanceTimeBy(600)
            verify(exactly = 0) { analytics.trackNavChange() }
        }
    }

    @Test
    fun `given navigation changes when user does not click on tabs then don't call analytics`() {
        runTest {
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_NAV_TAB_ANALYTICS
                )
            } returns true
            setupViewModel()
            viewModel.navChangeEvent(false)
            advanceTimeBy(600)
            verify(exactly = 0) { analytics.trackNavChange() }
        }
    }

    @Test
    fun `check for new chats`() {
        val confirmationNumber = "12345"
        setupViewModel()
        viewModel.checkForNewChats(PushNotificationModel(confirmationNumber = confirmationNumber))
        coVerify { chatRepository.checkForNewMessages(confirmationNumber) }
    }

    @Test
    fun `given FF is on and CN user sign in and already store launch ads when launch app then send showing launch ads event`() {
        runTest {
            //Given
            mockkObject(DeviceUtils.Application)
            mockkObject(LocaleUtils)
            mockkObject(LocaleManager)
            coEvery { adsPageUtils.shouldShowAdsScreen(any()) } returns true
            every { authManager.isUserSignedIn() } returns true
            every { LocaleUtils.isChineseLocale() } returns true
            every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
            coEvery { adsPageUtils.isCachedAdsExist() } returns true
            every { DeviceUtils.Application.getDeviceId() } returns "someDeviceId"
            every { authManager.customerIdOrEmpty } returns "customerId"
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_CN_LAUNCH_ADS_FEATURE
                )
            } returns true
            coEvery {
                demRepository.fetchDynamicContent(
                        demList = any(),
                        cachePolicy = any(),
                        targetExpPolicy = any()
                )
            } returns flowOf(LoadingState.Success(ArrayList(buildDemModelList())))
            coEvery {
                userRepository.toggleStayPush(any(), any(), any())
            } returns flowOf(LoadingState.Success(Unit))
            coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel()
                    )
            )
            coEvery { userRepository.rewards.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            coEvery { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                loyaltySharedPrefs.getString(
                        SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                        null
                )
            } returns "promotionId"
            setupViewModel()

            //When
            viewModel.showLogoRevealOrAdScreen("")

            //Then
            verifyEvent(MainEvents.NavigateToLaunchScreenAdsActivity)
            unmockkObject(DeviceUtils.Application)
            unmockkObject(LocaleUtils)
            unmockkObject(LocaleManager)
        }
    }

    @Test
    fun `given FF is OFF and CN user sign in and already store launch ads when launch app then send starting logo reveal event`() {
        runTest {
            //Given
            mockkObject(DeviceUtils.Application)
            mockkObject(LocaleUtils)
            every { authManager.isUserSignedIn() } returns true
            every { LocaleUtils.isChineseLocale() } returns true
            coEvery { adsPageUtils.isCachedAdsExist() } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_CN_LAUNCH_ADS_FEATURE
                )
            } returns false
            setupViewModel()

            //When
            viewModel.showLogoRevealOrAdScreen("")

            //Then
            verifyEvent(MainEvents.StartLogoReveal)
            unmockkObject(DeviceUtils.Application)
            unmockkObject(LocaleUtils)
        }
    }

    @Test
    fun `given FF is ON and non-CN user sign in and already store launch ads when launch app then send starting logo reveal event`() {
        runTest {
            //Given
            mockkObject(DeviceUtils.Application)
            mockkObject(LocaleUtils)
            every { authManager.isUserSignedIn() } returns true
            every { LocaleUtils.isChineseLocale() } returns false
            coEvery { adsPageUtils.isCachedAdsExist() } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_CN_LAUNCH_ADS_FEATURE
                )
            } returns true
            setupViewModel()

            //When
            viewModel.showLogoRevealOrAdScreen("")

            //Then
            verifyEvent(MainEvents.StartLogoReveal)
            unmockkObject(DeviceUtils.Application)
            unmockkObject(LocaleUtils)
        }
    }

    @Test
    fun `given FF is ON and user not sign in when launch app then send starting logo reveal event`() {
        runTest {
            //Given
            mockkObject(DeviceUtils.Application)
            mockkObject(LocaleUtils)
            every { authManager.isUserSignedIn() } returns false
            every { LocaleUtils.isChineseLocale() } returns true
            coEvery { adsPageUtils.isCachedAdsExist() } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_CN_LAUNCH_ADS_FEATURE
                )
            } returns true
            setupViewModel()

            //When
            viewModel.showLogoRevealOrAdScreen("")

            //Then
            verifyEvent(MainEvents.StartLogoReveal)
            unmockkObject(DeviceUtils.Application)
            unmockkObject(LocaleUtils)
        }
    }

    @Test
    fun `given FF is ON and CN user sign in and not store launch ads when launch app then send starting logo reveal event`() {
        runTest {
            //Given
            mockkObject(DeviceUtils.Application)
            mockkObject(LocaleUtils)
            mockkObject(LocaleManager)
            every { DeviceUtils.Application.getDeviceId() } returns "someDeviceId"
            every { authManager.isUserSignedIn() } returns true
            every { LocaleUtils.isChineseLocale() } returns true
            every { authManager.customerIdOrEmpty } returns "customerId"
            every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
            coEvery { adsPageUtils.isCachedAdsExist() } returns false
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_CN_LAUNCH_ADS_FEATURE
                )
            } returns true
            coEvery {
                demRepository.fetchDynamicContent(
                        demList = any(),
                        cachePolicy = any(),
                        targetExpPolicy = any()
                )
            } returns flowOf(LoadingState.Success(ArrayList(buildDemModelList())))
            coEvery {
                userRepository.toggleStayPush(any(), any(), any())
            } returns flowOf(LoadingState.Success(Unit))
            coEvery { userRepository.userInfo.observeUser() } returns flowOf(
                    LoadingState.Success(
                            FakeModels.userInfoModel()
                    )
            )
            coEvery { userRepository.rewards.observeUser() } returns flowOf(
                    LoadingState.Success(FakeModels.userRewardsModel())
            )
            mockkStatic(UserRewardsModel::daysSinceJoining)
            coEvery { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
            coEvery {
                loyaltySharedPrefs.getString(
                        SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                        null
                )
            } returns "promotionId"

            //When
            setupViewModel()
            viewModel.showLogoRevealOrAdScreen("")

            //Then
            verifyEvent(MainEvents.StartLogoReveal)
            unmockkObject(DeviceUtils.Application)
            unmockkObject(LocaleUtils)
            unmockkObject(LocaleManager)
        }
    }

    @Test
    fun `given default profile refresh nudge ask days is 60 when setup view model then save the value 60`() {
        //given
        every { configRepository.config() } returns flowOf(
                FakeModels.configModel(defaultProfileRefreshNudgeAskDays = 60)
        )
        every { nudgeUtils.getIntervalDaysOfDisplayProfileRefreshNudge() } returns 1

        //when
        setupViewModel()

        verify { nudgeUtils.setDefaultProfileRefreshNudgeAskDays(60) }
    }

    @Test
    fun `given profile refresh FF is on when setup view model then show profile refresh nudge`() {
        runTest {
            //given
            mockShowProfileRefreshNudge()

            //when
            setupViewModel()

            //then
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(MainEvents.NavigateToProfileRefreshNudgeFragment(true))
            verify { nudgeUtils.resetIntervalDaysOfDisplayProfileRefreshNudge(false) }
        }
    }

    @Test
    fun `given profile refresh success when show consent nudge then sent notification nudge event`() {
        runTest {
            //given
            mockShowProfileRefreshNudge()
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
            } returns true

            every { profileRefreshUtils.profileRefreshEvent } returns flowOf(
                    ProfileRefreshEvent.ProfileRefreshSuccess
            )

            //when
            setupViewModel()

            //then
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(MainEvents.NavigateToProfileRefreshNudgeFragment(true))
            verifyEvent(MainEvents.NavigateToEnableNotificationNudgeFragment)
        }
    }

    @Test
    fun `given profile refresh is closed when show consent nudge then sent notification nudge event`() {
        runTest {
            //given
            mockShowProfileRefreshNudge()
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_DUAL_NUDGE
                )
            } returns true
            coEvery {
                featureFlagRepository.isFlagEnabled(
                        FeatureFlagEntry.MRT_SHOW_MARKETING_NUDGE
                )
            } returns true

            every { profileRefreshUtils.profileRefreshEvent } returns flowOf(
                    ProfileRefreshEvent.CloseNudge
            )

            //when
            setupViewModel()

            //then
            advanceTimeBy(nudgeDelayTimeMillis)
            verifyEvent(MainEvents.NavigateToProfileRefreshNudgeFragment(true))
            verifyEvent(MainEvents.NavigateToEnableNotificationNudgeFragment)
        }
    }

    private fun mockShowProfileRefreshNudge() {
        every { authManager.customerIdFlow } returns flowOf("customerId")
        every { pushNotificationRepository.shouldUpdateStayNotificationFromSharedPrefs } returns true
        every { userRepository.rewards.observe() } returns flowOf(
                LoadingState.Success(FakeModels.userRewardsModel())
        )
        mockkStatic(UserRewardsModel::daysSinceJoining)
        every { any<UserRewardsModel>().daysSinceJoining(any()) } returns 59
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_ANNUAL_PROCESSING_INTERRUPT
            )
        } returns false
        every { annualEliteProgramRepository.hasLastSeenAnnualEliteProgramNudgeTimeElapsed() } returns false
        every { featureHighlightsRepository.hasUnshownFeatureHighlights(any()) } returns false
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_PROFILE_REFRESH_NUDGE_FEATURE
            )
        } returns true
        every { nudgeUtils.getNudgeViewType(any(), true, true) } returns NudgeViewType.DUAL_NUDGE
        every { celebrationRepository.getIsNewJoiner() } returns false
        every { userRepository.userInfo.observeUser() } returns flowOf(
                LoadingState.Success(FakeModels.userInfoModel())
        )
        every { nudgeUtils.hasLastSeenProfileRefreshNudgeElapsed() } returns true
        mockkObject(AJOBlock)
        every { AJOBlock.blockAJOTemporarily() } answers { callOriginal() }
        every { authManager.isUserSignedIn() } returns true
        mockkTrips()
    }

    private fun mockkTrips() {
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        defaultData<TripsModel>()
                                .copy(
                                        status = TripStatus.ACTIVE
                                )
                )
        )
        every { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        coEvery { tripDetailModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = CONFIRMATION_NUMBER,
                                currencyCode = "LOC",
                                status = Status.BOOKED
                        )
                )
        )
        coEvery {
            tripsRepository.getTripDetails(
                    confirmationNumber = "123456"
            )
        } returns tripDetailModelState
    }

    private fun buildDemModelList() = defaultDataList<DEMModel>(1) { _, obj ->
        obj.copy(
                position = 1,
                adobeTargetKey = "key",
                demContentList = mutableListOf(
                        defaultData<DEMContent>().copy(
                                destinationUrl = "destinationUrl",
                                headLineText = "headLineText",
                                imageUrl = "imageUrl"
                        )
                )
        )
    }
}
