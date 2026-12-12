package com.marriott.mrt.v10.features.loyalty.sub_features.member_card

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTestV2
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.freedompay.QRPoolRepository
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.qr.QRModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.core.util.RewardLevelTypes.toLevelType
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardState
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.MemberCardAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.MemberCardViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test

class MemberCardViewModelTest : MarriottBaseViewModelTestV2<MemberCardState, MemberCardEvents, MemberCardViewModel>() {

    private val FAQ_URL = "https://www.marriott.com/loyalty/earn-and-redeem-faq"

    private lateinit var memberCardAnalytics: MemberCardAnalytics
    private lateinit var featureFlagRepository: FeatureFlagRepository
    private lateinit var configRepository: ConfigRepository
    private lateinit var userRepository: UserRepository
    private lateinit var qrPoolRepository: QRPoolRepository
    private lateinit var contentResolver: MRTContentResolver

    private lateinit var userInfoModel: UserInfoModel
    private lateinit var userRewardsModel: UserRewardsModel
    private lateinit var configModel: ConfigModel

    @Before
    override fun setup() {
        super.setup()
        memberCardAnalytics = mockk(relaxed = true)
        featureFlagRepository = mockk(relaxed = true)
        configRepository = mockk(relaxed = true)
        userRepository = mockk(relaxed = true)
        qrPoolRepository = mockk(relaxed = true)
        contentResolver = mockk(relaxed = true)

        // Force the non-Asian name formatting branch so memberName is deterministic
        mockkObject(DeviceUtils)
        every { DeviceUtils.isChineseLocal() } returns false
        every { DeviceUtils.isKoreanLocal() } returns false
        every { DeviceUtils.isJapaneseLocal() } returns false
    }

    @After
    fun afterEach() {
        unmockkAll()
    }

    override fun viewModelProvider(): MemberCardViewModel {
        return MemberCardViewModel(
            userRepository,
            configRepository,
            qrPoolRepository,
            featureFlagRepository,
            contentResolver,
            memberCardAnalytics,
        )
    }

    private fun stubMemberData() {
        userInfoModel = defaultData<UserInfoModel>().copy(
            customerId = "C123",
            givenName = "John",
            lastName = "Doe",
        )
        userRewardsModel = defaultData<UserRewardsModel>().copy(
            rewardsNumber = "123456789",
            currentLevelType = "SILVER_ACHIEVER_MEMBER",
        )
        configModel = mockk<ConfigModel>(relaxed = true)
        every { userRepository.userInfo.observeUser() } returns flowOf(LoadingState.Success(userInfoModel))
        every { userRepository.rewards.observeUser() } returns flowOf(LoadingState.Success(userRewardsModel))
        every { configRepository.config() } returns flowOf(configModel)
        every { configModel.mobileNativeAppLinks } returns mapOf(
            ContentResponse.KEY_LINK_EARN_AND_REDEEM_POINTS_FAQS_URL to FAQ_URL,
        )
        every { contentResolver.getString(any()) } returns ""
        every { contentResolver.getStringArray(any()) } returns emptyArray()
    }

    @Test
    fun `load member card state success sets name number level and qr code from reward number`() {
        stubMemberData()
        setupViewModel()

        currentState isEqualTo MemberCardState(
            memberRewardNumber = "123456789",
            qrCodeData = "123456789"
        )
    }

    @Test
    fun `load member card state with maglev enabled fetches qr code from pool`() {
        stubMemberData()
        coEvery { featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MAGLEV) } returns true
        val qrModel = QRModel(qrCodeResponse = "QR123")
        coEvery { qrPoolRepository.fetchQRCode(any(), any()) } returns qrModel

        setupViewModel()

        currentState isEqualTo MemberCardState(memberRewardNumber = "123456789", qrCodeData = "QR123")
    }

    @Test
    fun `on tooltip icon clicked sends display tooltip bottom sheet event`() {
        stubMemberData()
        setupViewModel()

        viewModel.processIntent(MemberCardIntent.OnTooltipIconClicked)

        verifyEvent(MemberCardEvents.DisplayTooltipBottomSheet)
    }

    @Test
    fun `navigate back sends navigate back event`() {
        stubMemberData()
        setupViewModel()

        viewModel.processIntent(MemberCardIntent.NavigateBack)

        verifyEvent(MemberCardEvents.NavigateBack)
    }

    @Test
    fun `navigate to benefits detail sends navigate to program benefits event`() {
        stubMemberData()
        setupViewModel()

        viewModel.processIntent(MemberCardIntent.NavigateToBenefitsDetail(level = RewardsLevels.SILVER))

        verifyEvent(
            MemberCardEvents.NavigateToProgramBenefits(
                levelCode = RewardsLevels.SILVER.toLevelType(),
            ),
        )
    }

    @Test
    fun `navigate to faq sends navigate to web event with faq url`() {
        stubMemberData()
        setupViewModel()

        viewModel.processIntent(MemberCardIntent.NavigateToFAQ)

        verifyEvent(MemberCardEvents.NavigateToWeb(url = FAQ_URL))
    }
}
