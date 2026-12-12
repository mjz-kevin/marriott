package com.marriott.mrt.v10.features.loyalty.sub_features.sna

import android.content.Context
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.isDarkModeEnabled
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.AvailableOrExpired
import com.marriott.mrt.v10.core.persistence.models.user.Details
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view.SuiteNightAwardsFooterItem
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view.SuiteNightAwardsItem
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model.SuiteNightAwardsAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model.SuiteNightAwardsEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model.SuiteNightAwardsState
import com.marriott.mrt.v10.features.loyalty.sub_features.sna.view_model.SuiteNightAwardsViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.flowOf
import org.junit.Test
import java.util.Date

class SuiteNightAwardsViewModelTest :
        MarriottBaseViewModelTest<SuiteNightAwardsState, SuiteNightAwardsEvents, SuiteNightAwardsViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val analytics: SuiteNightAwardsAnalytics = mockk(relaxed = true)
    private val issueDate = Date(0L)
    private val expirationDate = Date(0L)

    override fun viewModelProvider(): SuiteNightAwardsViewModel = SuiteNightAwardsViewModel(
            userRepository = userRepository,
            dateResolver = dateResolver,
            contentResolver = contentResolver,
            featureFlagRepository = featureFlagRepository,
            analytics = analytics,
    )

    override fun tearDown() {
        unmockkStatic(MainApplication::class)
        unmockkStatic(Context::class)
        super.tearDown()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state check`() {
        //given
        setupUserRewards()
        //when
        setupViewModel()
        //then
        val viewState = viewModel.buildInitialState()
        viewState.header isEqualTo ""
        viewState.totalSnaAwards isEqualTo ""
        viewState.snaAwardsThisYear isEqualTo ""
        viewState.backgroundColor isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
        viewState.textColor isEqualTo 0
        viewState.snaList.isEmpty() isEqualTo true
    }

    @Test
    fun `given viewModel is initialized when building initial state then default data state check`() {
        //given
        setupUserRewards()
        //when
        setupViewModel()
        //then
        currentState.header isEqualTo ""
        currentState.totalSnaAwards isEqualTo "0"
        currentState.snaAwardsThisYear isEqualTo "0"
        currentState.backgroundColor isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
        currentState.snaList.isEmpty() isEqualTo false
    }

    @Test
    fun `given viewModel is initialized when back pressed then event shall be NavigateBack`() {
        //given
        setupUserRewards()
        setupViewModel()
        //when
        viewModel.navigateBack()
        //then
        verifyEvents(SuiteNightAwardsEvents.NavigateBack)
    }

    @Test
    fun `given dark mode enabled when viewmodel initialized then state build correctly`() {
        //given
        mockDarkMode(true)
        mockUserRewards()
        //when
        setupViewModel()
        //then
        currentState.header isEqualTo "Nightly Upgrade Awards"
        currentState.totalSnaAwards isEqualTo "1"
        currentState.snaAwardsThisYear isEqualTo "0"
        currentState.backgroundColor isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
        currentState.snaList.isEmpty() isEqualTo false
        val itemList = currentState.snaList
        (itemList[0] as SuiteNightAwardsItem).snaDescription isEqualTo "5 Nightly Upgrade Awards"
    }

    @Test
    fun `given dark mode disabled when viewmodel initialized then state build correctly`() {
        //given
        mockDarkMode()
        mockUserRewards()
        //when
        setupViewModel()
        //then
        currentState.header isEqualTo "Nightly Upgrade Awards"
        currentState.totalSnaAwards isEqualTo "1"
        currentState.snaAwardsThisYear isEqualTo "0"
        currentState.backgroundColor isEqualTo R.drawable.bg_rewards_account_level_rewards_member_10
        currentState.snaList.isEmpty() isEqualTo false
        val itemList = currentState.snaList
        (itemList[0] as SuiteNightAwardsItem).snaDescription isEqualTo "5 Nightly Upgrade Awards"
    }

    @Test
    fun `given feature flag MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW is true when buildDialogItem is called then noteText is set to REWARDS_NUA_NOTE_FIVE_DAYS`() {
        //given
        mockDarkMode()
        mockUserRewards()
        setupNUAFiveDaysFeatureFlagMock(true)
        every {
            contentResolver.getString(R.string.REWARDS_NUA_ABOUT_FIVE_DAYS_SUBTITLE)
        } returns "REWARDS_NUA_ABOUT_FIVE_DAYS_SUBTITLE"

        //when
        setupViewModel()

        //then
        currentState.snaList[1].isInstanceOf(SuiteNightAwardsFooterItem::class.java)
        val suiteNightAwardsFooterItem = currentState.snaList[1] as SuiteNightAwardsFooterItem
        suiteNightAwardsFooterItem.aboutSubTitle.isEqualTo("REWARDS_NUA_ABOUT_FIVE_DAYS_SUBTITLE")
    }

    @Test
    fun `given feature flag MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW is false when buildDialogItem is called then noteText is set to REWARDS_NUA_NOTE`() {
        //given
        mockDarkMode()
        mockUserRewards()
        setupNUAFiveDaysFeatureFlagMock(false)
        every {
            contentResolver.getString(R.string.REWARDS_NUA_ABOUT_SUBTITLE)
        } returns "REWARDS_NUA_ABOUT_SUBTITLE"

        //when
        setupViewModel()

        //then
        currentState.snaList[1].isInstanceOf(SuiteNightAwardsFooterItem::class.java)
        val suiteNightAwardsFooterItem = currentState.snaList[1] as SuiteNightAwardsFooterItem
        suiteNightAwardsFooterItem.aboutSubTitle.isEqualTo("REWARDS_NUA_ABOUT_SUBTITLE")
    }

    private fun setupUserRewards(userRewardsModel: UserRewardsModel? = null) {
        every { userRewardsModelState.observeUser() } returns flowOf(
                LoadingState.Success(
                        userRewardsModel ?: DataDefaults.defaultData<UserRewardsModel>().copy(
                                rewardsNumber = "123456"
                        )
                )
        )
        every { userRepository.rewards } returns userRewardsModelState
    }

    private fun mockUserRewards(userRewardsModel: UserRewardsModel? = null) {
        every {
            dateResolver.dateToString(issueDate, R.string.DATE_MONTH_DAY_YEAR_SHORT)
        } returns "dd MMM, yyyy"
        every {
            dateResolver.dateToString(expirationDate, R.string.DATE_MONTH_DAY_YEAR_SHORT)
        } returns "dd MMM, yyyy"
        every {
            contentResolver.getString(R.string.NUA_ABOUT_HEADER)
        } returns "Nightly Upgrade Awards"
        every {
            contentResolver.getString(R.string.REWARDS_NUA_AWARDS_COUNT)
        } returns "5 Nightly Upgrade Awards"
        every { userRewardsModelState.observeUser() } returns flowOf(
                LoadingState.Success(
                        userRewardsModel ?: DataDefaults.defaultData<UserRewardsModel>().copy(
                                rewardsNumber = "123456",
                                availableSNA = AvailableOrExpired(
                                        1,
                                        listOf(
                                                Details(
                                                        count = 1,
                                                        issueDate = "2025-01-01",
                                                        expirationDate = "2026-12-31",
                                                )
                                        )
                                ),
                                expiredSNA = AvailableOrExpired(
                                        1,
                                        listOf(
                                                Details(
                                                        1, "dd MMM, yyyy", "dd MMM, yyyy"
                                                )
                                        )
                                ),
                                currentLevelType = RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
                        )
                )
        )
        every { userRepository.rewards } returns userRewardsModelState
    }

    private fun mockDarkMode(darkModeFf: Boolean = false) {
        mockkObject(MainApplication)
        val mockedApp = mockk<MainApplication>(relaxed = true)
        val mockedContext = mockk<Context>(relaxed = true)
        every { MainApplication.instance } returns mockedApp
        every { mockedApp.applicationContext } returns mockedContext
        mockkStatic(Context::isDarkModeEnabled)
        every { mockedContext.isDarkModeEnabled() } returns darkModeFf
    }

    private fun setupNUAFiveDaysFeatureFlagMock(
            enableNUAFiveDayWindow: Boolean = FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW.defaultValueAsBoolean
    ) {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_LOYALTY_ENABLE_NUA_FIVE_DAY_WINDOW
            )
        } returns enableNUAFiveDayWindow
    }
}
