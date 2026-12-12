package com.marriott.mrt.v10.features.loyalty.actionable_sharing

import android.content.Context
import android.graphics.Bitmap
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DiskCacheUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType.SILVER_LIFETIME_MEMBER
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableSharingEvents
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableSharingState
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableSharingViewModel
import io.branch.indexing.BranchUniversalObject
import io.branch.referral.Branch
import io.branch.referral.util.LinkProperties
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.slot
import io.mockk.unmockkConstructor
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class ActionableSharingViewModelTest :
    MarriottBaseViewModelTest<ActionableSharingState, ActionableSharingEvents, ActionableSharingViewModel>() {
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val mrtContentResolver: MRTContentResolver = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val diskCacheUtils: DiskCacheUtils = mockk(relaxed = true)
    private val actionableShareAnalytics: ActionableShareAnalytics = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val bitmap: Bitmap = mockk(relaxed = true)
    override fun viewModelProvider(): ActionableSharingViewModel =
            ActionableSharingViewModel(
                    userRepository,
                    mrtContentResolver,
                    authManager,
                    diskCacheUtils,
                    actionableShareAnalytics
            )

    override fun setup() {
        super.setup()
        mockkStatic(MainApplication::class)
        mockkObject(RewardLevelTypes)
        mockkConstructor(BranchUniversalObject::class)
        MainApplication.instance = mainApplication
        setupUserDataMocks()
    }

    override fun tearDown() {
        super.tearDown()
        unmockkObject(RewardLevelTypes)
        unmockkStatic(MainApplication::class)
        unmockkConstructor(BranchUniversalObject::class)
    }

    @Test
    fun `given viewModel is initiated when building initial state then initial data should be initialized correctly`() {
        //given
        setupViewModel()
        //when
        val initialState = viewModel.buildInitialState()
        //then
        initialState.rewardsLevelName isEqualTo ""
        initialState.totalPoints isEqualTo "-"
        initialState.nightsThisYear isEqualTo "-"
        initialState.lifetimeNights isEqualTo "-"
        initialState.totalYears isEqualTo "-"
        initialState.rewardLevelCard isEqualTo null
        initialState.chooserTitle isEqualTo null
        initialState.intentType isEqualTo ""
        initialState.subject isEqualTo null
        initialState.text isEqualTo null
    }

    @Test
    fun `given viewModel is initiated when User's rewardsLevelType is lifetime then currentState should reflect it`() {
        //given
        every {
            RewardLevelTypes.getNameForCurrentRewardsLevel(
                    mrtContentResolver,
                    any()
            )
        } returns "Silver Elite"
        setupUserDataMocks(mockEliteLifetimeCode = SILVER_LIFETIME_MEMBER)
        //when
        setupViewModel()
        //then
        currentState.rewardsLevelName isEqualTo "Silver Elite"
        currentState.nightsThisYear isEqualTo "10"
        currentState.lifetimeNights isEqualTo "20"
        currentState.totalYears isEqualTo "3"
    }

    @Test
    fun `given viewModel is initiated when rewards response fails then currentState should reflect it`() {
        //given
        coEvery {
            userRepository.rewards.observeUser()
        } returns flowOf(LoadingState.Error())
        //when
        setupViewModel()
        //then
        currentState.rewardsLevelName isEqualTo ""
        currentState.totalPoints isEqualTo "-"
        currentState.nightsThisYear isEqualTo "-"
        currentState.lifetimeNights isEqualTo "-"
        currentState.totalYears isEqualTo "-"
        currentState.rewardLevelCard isEqualTo null
        currentState.chooserTitle isEqualTo null
        currentState.intentType isEqualTo ""
        currentState.subject isEqualTo null
        currentState.text isEqualTo null
    }

    @Test
    fun `given viewModel is initiated when user clicks on close button then NavigateCloseEvent should be triggered`() {
        //given
        setupViewModel()
        //when
        viewModel.onCloseClicked()
        //then
        verifyEvent(ActionableSharingEvents.NavigateCloseEvent)
    }

    @Test
    fun `given viewModel is initiated when user clicks on share button then ShareEvent should be triggered and currentState should be updated`() {
        //given
        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(
                    any<Context>(), any<LinkProperties>(), capture(capturedCallback)
            )
        } just runs
        setupViewModel()
        //when
        viewModel.onShareClicked(bitmap)
        capturedCallback.captured.onLinkCreate("ActionableSharingURL", null)
        //then
        currentState.chooserTitle isEqualTo "Share Your Achievements"
        currentState.intentType isEqualTo "image/*"
        currentState.subject isEqualTo "Check out my Marriott Bonvoy achievements!"
        currentState.text isEqualTo "\nActionableSharingURL"
    }

    private fun setupUserDataMocks(mockEliteLifetimeCode: String = "") {
        coEvery {
            userRepository.rewards.observeUser()
        } returns flowOf(LoadingState.Success(buildUserRewardsModel(mockEliteLifetimeCode)))

        coEvery {
            userRepository.userInfo.observeUser()
        } returns flowOf(LoadingState.Success(buildUserInfoModel()))

        every { authManager.customerIdOrEmpty } returns "customerId"

        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_TITLE
            )
        } returns "Share Your Achievements"
        every {
            mrtContentResolver.getString(
                    R.string.SHARE_ACHIEVEMENTS_SHARECARD_TEXT
            )
        } returns "Check out my Marriott Bonvoy achievements!"
    }

    private fun buildUserRewardsModel(
            mockEliteLifetimeCode: String = SILVER_LIFETIME_MEMBER
    ) = DataDefaults.defaultData<UserRewardsModel>().copy(
            altCustomerId = "customerId",
            currentLevelType = SILVER_LIFETIME_MEMBER,
            currentLevelDescription = "currentLevelDescription",
            enrollmentDate = "2023-01-01",
            totalLifeTimeNights = 20,
            totalNightsThisYear = 10,
            eliteLifetimeCode = mockEliteLifetimeCode
    )

    private fun buildUserInfoModel() = DataDefaults.defaultData<UserInfoModel>().copy(
            customerId = "customerId",
    )
}
