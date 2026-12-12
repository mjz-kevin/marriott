package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.benefits

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.benefits.AccountHubBenefitsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsCarouselListItem
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsState
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkClass
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkObject
import io.mockk.unmockkStatic
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalCoroutinesApi::class)
class AccountHubBenefitsViewModelTest :
        MarriottBaseViewModelTest<AccountHubBenefitsState, AccountHubBenefitsEvent, AccountHubBenefitsViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val benefitsRepository: AccountHubBenefitsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> = mockk(
            relaxed = true
    )
    private val userPromotionsModelState: MRTCustomerModelState<UserPromotionsModel> = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val formatter: DateTimeFormatter = mockkClass(DateTimeFormatter::class)
    private val mrtDateResolver: MRTDateResolver = mockk(relaxed = true)
    private val analytics: AccountHubBenefitsAnalytics = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)

    private val MEMBER_RANKING = 0
    private val SILVER_RANKING = 1
    private val GOLD_RANKING = 2
    private val PLATINUM_RANKING = 3
    private val TITANIUM_RANKING = 4
    private val AMBASSADOR_RANKING = 5

    override fun viewModelProvider() =
            AccountHubBenefitsViewModel(
                    coBrandRepository = coBrandRepository,
                    userRepository = userRepository,
                    configRepository = configRepository,
                    contentResolver = contentResolver,
                    benefitsRepository = benefitsRepository,
                    mrtDateResolver = mrtDateResolver,
                    authManager = authManager,
                    analytics = analytics
            )

    override fun setup() {
        mockkStatic(DateTimeFormatter::class)
        mockkObject(RewardLevelTypes)
        super.setup()
    }

    override fun tearDown() {
        unmockkStatic(DateTimeFormatter::class)
        unmockkObject(RewardLevelTypes)
        super.tearDown()
    }

    @Test
    fun `given benefit card is clicked when sending event then the correct event is sent`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        val benefitsCard = AccountHubBenefitsTileItem(
                iconRes = 0,
                title = "title",
                partnerPlusTitle = "partnerTextBelowHeader",
                subTitle = "subTitle",
                tooltip = "tooltip",
                ctaText = "ctaText",
                ctaLink = "ctaLink",
                isActive = true,
                tier = "Silver",
                details = emptyList()
        )
        // when
        viewModel.onBenefitsCardClicked(benefitsCard)

        // then
        verifyEvent(AccountHubBenefitsEvent.NavigateToPartnerBenefitsBottomSheet(benefitsCard))
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        val accountHubBenefitsState = viewModel.buildInitialState()

        // then
        accountHubBenefitsState.headerItems.size isEqualTo 0
        accountHubBenefitsState.benefitsItems isEqualTo null
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is member level when building header carousel then higher levels are shown as locked`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        val headerItemList = viewModel.viewState.value?.headerItems as List<AccountHubBenefitsCarouselListItem>
        // then

        // Test member card values
        assertEquals(
                headerItemList[0].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[0].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[0].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_member_10
        )
        assertEquals(headerItemList[0].memberLevelRanking, MEMBER_RANKING)

        // Test silver card values
        assertEquals(
                headerItemList[1].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[1].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[1].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_silver_10
        )
        assertEquals(headerItemList[1].memberLevelRanking, SILVER_RANKING)

        // Test gold card values
        assertEquals(
                headerItemList[2].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[2].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[2].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_gold_10
        )
        assertEquals(headerItemList[2].memberLevelRanking, GOLD_RANKING)

        // Test platinum card values
        assertEquals(
                headerItemList[3].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[3].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[3].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_platinum_10
        )
        assertEquals(headerItemList[3].memberLevelRanking, PLATINUM_RANKING)

        // Test titanium card values
        assertEquals(
                headerItemList[4].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[4].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[4].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_titanium_10
        )
        assertEquals(headerItemList[4].memberLevelRanking, TITANIUM_RANKING)

        // Test ambassador card values
        assertEquals(
                headerItemList[5].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[5].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[5].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_ambassador_10
        )
        assertEquals(headerItemList[5].memberLevelRanking, AMBASSADOR_RANKING)
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is silver level when building header carousel then higher levels are shown as locked`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.SILVER)
        setupViewModel()

        // when
        val headerItemList = viewModel.viewState.value?.headerItems as List<AccountHubBenefitsCarouselListItem>
        // then

        // Test member card values
        assertEquals(
                headerItemList[0].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[0].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[0].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_member_10
        )
        assertEquals(headerItemList[0].memberLevelRanking, MEMBER_RANKING)

        // Test silver card values
        assertEquals(
                headerItemList[1].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[1].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[1].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_silver_10
        )
        assertEquals(headerItemList[1].memberLevelRanking, SILVER_RANKING)

        // Test gold card values
        assertEquals(
                headerItemList[2].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[2].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[2].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_gold_10
        )
        assertEquals(headerItemList[2].memberLevelRanking, GOLD_RANKING)

        // Test platinum card values
        assertEquals(
                headerItemList[3].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[3].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[3].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_platinum_10
        )
        assertEquals(headerItemList[3].memberLevelRanking, PLATINUM_RANKING)

        // Test titanium card values
        assertEquals(
                headerItemList[4].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[4].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[4].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_titanium_10
        )
        assertEquals(headerItemList[4].memberLevelRanking, TITANIUM_RANKING)

        // Test ambassador card values
        assertEquals(
                headerItemList[5].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[5].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[5].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_ambassador_10
        )
        assertEquals(headerItemList[5].memberLevelRanking, AMBASSADOR_RANKING)
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is gold level when building header carousel then higher levels are shown as locked`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.GOLD)
        setupViewModel()

        // when
        val headerItemList = viewModel.viewState.value?.headerItems as List<AccountHubBenefitsCarouselListItem>
        // then

        // Test member card values
        assertEquals(
                headerItemList[0].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[0].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[0].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_member_10
        )
        assertEquals(headerItemList[0].memberLevelRanking, MEMBER_RANKING)

        // Test silver card values
        assertEquals(
                headerItemList[1].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[1].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[1].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_silver_10
        )
        assertEquals(headerItemList[1].memberLevelRanking, SILVER_RANKING)

        // Test gold card values
        assertEquals(
                headerItemList[2].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[2].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[2].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_gold_10
        )
        assertEquals(headerItemList[2].memberLevelRanking, GOLD_RANKING)

        // Test platinum card values
        assertEquals(
                headerItemList[3].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[3].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[3].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_platinum_10
        )
        assertEquals(headerItemList[3].memberLevelRanking, PLATINUM_RANKING)

        // Test titanium card values
        assertEquals(
                headerItemList[4].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[4].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[4].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_titanium_10
        )
        assertEquals(headerItemList[4].memberLevelRanking, TITANIUM_RANKING)

        // Test ambassador card values
        assertEquals(
                headerItemList[5].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[5].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[5].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_ambassador_10
        )
        assertEquals(headerItemList[5].memberLevelRanking, AMBASSADOR_RANKING)
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is platinum level when building header carousel then higher levels are shown as locked`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.PLATINUM)
        setupViewModel()

        // when
        val headerItemList = viewModel.viewState.value?.headerItems as List<AccountHubBenefitsCarouselListItem>
        // then

        // Test member card values
        assertEquals(
                headerItemList[0].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[0].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[0].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_member_10
        )
        assertEquals(headerItemList[0].memberLevelRanking, MEMBER_RANKING)

        // Test silver card values
        assertEquals(
                headerItemList[1].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[1].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[1].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_silver_10
        )
        assertEquals(headerItemList[1].memberLevelRanking, SILVER_RANKING)

        // Test gold card values
        assertEquals(
                headerItemList[2].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[2].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[2].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_gold_10
        )
        assertEquals(headerItemList[2].memberLevelRanking, GOLD_RANKING)

        // Test platinum card values
        assertEquals(
                headerItemList[3].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[3].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[3].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_platinum_10
        )
        assertEquals(headerItemList[3].memberLevelRanking, PLATINUM_RANKING)

        // Test titanium card values
        assertEquals(
                headerItemList[4].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[4].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[4].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_titanium_10
        )
        assertEquals(headerItemList[4].memberLevelRanking, TITANIUM_RANKING)

        // Test ambassador card values
        assertEquals(
                headerItemList[5].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[5].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[5].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_ambassador_10
        )
        assertEquals(headerItemList[5].memberLevelRanking, AMBASSADOR_RANKING)
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is titanium level when building header carousel then higher levels are shown as locked`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.TITANIUM)
        setupViewModel()

        // when
        val headerItemList = viewModel.viewState.value?.headerItems as List<AccountHubBenefitsCarouselListItem>
        // then

        // Test member card values
        assertEquals(
                headerItemList[0].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[0].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[0].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_member_10
        )
        assertEquals(headerItemList[0].memberLevelRanking, MEMBER_RANKING)

        // Test silver card values
        assertEquals(
                headerItemList[1].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[1].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[1].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_silver_10
        )
        assertEquals(headerItemList[1].memberLevelRanking, SILVER_RANKING)

        // Test gold card values
        assertEquals(
                headerItemList[2].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[2].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[2].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_gold_10
        )
        assertEquals(headerItemList[2].memberLevelRanking, GOLD_RANKING)

        // Test platinum card values
        assertEquals(
                headerItemList[3].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[3].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[3].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_platinum_10
        )
        assertEquals(headerItemList[3].memberLevelRanking, PLATINUM_RANKING)

        // Test titanium card values
        assertEquals(
                headerItemList[4].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[4].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[4].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_titanium_10
        )
        assertEquals(headerItemList[4].memberLevelRanking, TITANIUM_RANKING)

        // Test ambassador card values
        assertEquals(
                headerItemList[5].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[5].memberIcon, R.drawable.ic_lock_10)
        assertEquals(
                headerItemList[5].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_ambassador_10
        )
        assertEquals(headerItemList[5].memberLevelRanking, AMBASSADOR_RANKING)
    }

    @Suppress("LongMethod")
    @Test
    fun `given user is ambassador level when building header carousel then all levels are shown as unlocked`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.AMBASSADOR)
        setupViewModel()

        // when
        val headerItemList = viewModel.viewState.value?.headerItems as List<AccountHubBenefitsCarouselListItem>
        // then

        // Test member card values
        assertEquals(
                headerItemList[0].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[0].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[0].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_member_10
        )
        assertEquals(headerItemList[0].memberLevelRanking, MEMBER_RANKING)

        // Test silver card values
        assertEquals(
                headerItemList[1].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[1].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[1].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_silver_10
        )
        assertEquals(headerItemList[1].memberLevelRanking, SILVER_RANKING)

        // Test gold card values
        assertEquals(
                headerItemList[2].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[2].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[2].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_gold_10
        )
        assertEquals(headerItemList[2].memberLevelRanking, GOLD_RANKING)

        // Test platinum card values
        assertEquals(
                headerItemList[3].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[3].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[3].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_platinum_10
        )
        assertEquals(headerItemList[3].memberLevelRanking, PLATINUM_RANKING)

        // Test titanium card values
        assertEquals(
                headerItemList[4].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[4].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[4].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_titanium_10
        )
        assertEquals(headerItemList[4].memberLevelRanking, TITANIUM_RANKING)

        // Test ambassador card values
        assertEquals(
                headerItemList[5].memberLevelText,
                R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI
        )
        assertEquals(headerItemList[5].memberIcon, R.drawable.ic_ico_elitestatus_10)
        assertEquals(
                headerItemList[5].memberGradientBackground,
                R.drawable.bg_account_tab_redesign_gradient_ambassador_10
        )
        assertEquals(headerItemList[5].memberLevelRanking, AMBASSADOR_RANKING)
    }

    @Test
    fun `given back button is pressed when emitting the event then event is captured correctly`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        viewModel.onBackClicked()

        // then
        verifyEvent(
                AccountHubBenefitsEvent.OnBackClicked
        )
    }

    @Test
    fun `given user is basic member when loading benefits page then starting position is below 0 to indicate that items haven't been loaded yet`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)

        // when
        setupViewModel()

        // then
        currentState.startPos isEqualTo -1
    }

    @Test
    fun `given user is navigated when member level is silver then the startPos is correct`() {
        // given
        val memberLevel = RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
        setupInitialMockks(RewardLevelTypes.RewardsLevels.SILVER)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection(memberLevel)

        // then
        currentState.startPos isEqualTo 1
    }

    @Test
    fun `given user is navigated when member level is gold then the startPos is correct`() {
        // given
        val memberLevel = RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER
        setupInitialMockks(RewardLevelTypes.RewardsLevels.GOLD)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection(memberLevel)

        // then
        currentState.startPos isEqualTo 2
    }

    @Test
    fun `given user is navigated when member level is platinum then the startPos is correct`() {
        // given
        val memberLevel = RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
        setupInitialMockks(RewardLevelTypes.RewardsLevels.PLATINUM)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection(memberLevel)

        // then
        currentState.startPos isEqualTo 3
    }

    @Test
    fun `given user is navigated when member level is titanium then the startPos is correct`() {
        // given
        val memberLevel = RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
        setupInitialMockks(RewardLevelTypes.RewardsLevels.TITANIUM)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection(memberLevel)

        // then
        currentState.startPos isEqualTo 4
    }

    @Test
    fun `given user is navigated when member level is ambassador then the startPos is correct`() {
        // given
        val memberLevel = RewardLevelTypes.LevelType.AMBASSADOR_ACHIEVER_MEMBER
        setupInitialMockks(RewardLevelTypes.RewardsLevels.AMBASSADOR)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection(memberLevel)

        // then
        currentState.startPos isEqualTo 5
    }

    @Test
    fun `given user is Basic level when benefits are fetched then show basic benefits Icons`() {
        runTest {
            // given
            setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
            setupViewModel()

            every {
                contentResolver.getString(any())
            } returns "Ultimate Reservation Guarantee"

            every {
                benefitsRepository.getBenefits("Basic")
            } returns getTestBenefits()

            // when
            viewModel.buildBenefitsForCarouselPosition(0)
            advanceTimeBy(200L)

            val actual = currentState.benefitsItems!![0] as AccountHubBenefitsTileItem
            val expected = FilteredBenefitItem(
                    order = 1,
                    tier = "Basic",
                    active = "Yes",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    fullTextKey = 0,
                    iconId = R.drawable.ic_car_rental_10,
                    ctaCopy = "",
                    ctaLink = "",
                    ctaKey = 0,
                    isSecondaryIconVisible = true
            )
            // then
            assertEquals(actual.title, expected.title)
            assertEquals(actual.iconRes, expected.iconId)
        }
    }

    @Test
    fun `given user is Silver level when benefits are fetched then show Silver benefits Icons`() {
        runTest {
            // given
            setupInitialMockks(RewardLevelTypes.RewardsLevels.SILVER)
            coEvery {
                coBrandRepository.loadCoBrandContent(any())
            } returns LoadingState.Error()
            setupViewModel()

            every {
                contentResolver.getString(any())
            } returns "Ultimate Reservation Guarantee"

            every {
                benefitsRepository.getBenefits("Silver")
            } returns getTestBenefits()

            // when
            viewModel.buildBenefitsForCarouselPosition(1)
            advanceTimeBy(200L)

            val filteredBenefitItem = currentState.benefitsItems!![0]
            val benefits = FilteredBenefitItem(
                    order = 1,
                    tier = "Silver",
                    active = "Yes",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    fullTextKey = 0,
                    iconId = R.drawable.ic_car_rental_10,
                    ctaCopy = "",
                    ctaLink = "",
                    ctaKey = 0,
                    isSecondaryIconVisible = false
            )
            // then
            assertEquals(filteredBenefitItem.title, benefits.title)
            assertEquals(filteredBenefitItem.iconRes, benefits.iconId)
        }
    }

    @Test
    fun `given user is Gold level when benefits are fetched then show Gold benefits Icons`() {
        runTest {
            // given
            setupInitialMockks(RewardLevelTypes.RewardsLevels.GOLD)
            setupViewModel()

            every {
                contentResolver.getString(any())
            } returns "Ultimate Reservation Guarantee"

            every {
                benefitsRepository.getBenefits("Gold")
            } returns getTestBenefits()

            // when
            viewModel.buildBenefitsForCarouselPosition(2)
            advanceTimeBy(200L)

            val filteredBenefitItem = currentState.benefitsItems!![0]
            val benefits = FilteredBenefitItem(
                    order = 1,
                    tier = "Gold",
                    active = "Yes",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    fullTextKey = 0,
                    iconId = R.drawable.ic_car_rental_10,
                    ctaCopy = "",
                    ctaLink = "",
                    ctaKey = 0,
                    isSecondaryIconVisible = false
            )
            // then
            assertEquals(filteredBenefitItem.title, benefits.title)
            assertEquals(filteredBenefitItem.iconRes, benefits.iconId)
        }
    }

    @Test
    fun `given user is Platinum level when benefits are fetched then show Platinum benefits Icons`() {
        runTest {
            // given
            setupInitialMockks(RewardLevelTypes.RewardsLevels.PLATINUM)
            setupViewModel()

            every {
                contentResolver.getString(any())
            } returns "Ultimate Reservation Guarantee"

            every {
                benefitsRepository.getBenefits("Platinum")
            } returns getTestBenefits()

            // when
            viewModel.buildBenefitsForCarouselPosition(3)
            advanceTimeBy(200L)

            val filteredBenefitItem = currentState.benefitsItems!![0]
            val benefits = FilteredBenefitItem(
                    order = 1,
                    tier = "Platinum",
                    active = "Yes",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    fullTextKey = 0,
                    iconId = R.drawable.ic_car_rental_10,
                    ctaCopy = "",
                    ctaLink = "",
                    ctaKey = 0,
                    isSecondaryIconVisible = false
            )
            // then
            assertEquals(filteredBenefitItem.title, benefits.title)
            assertEquals(filteredBenefitItem.iconRes, benefits.iconId)
        }
    }

    @Test
    fun `given user is Titanium level when benefits are fetched then show Titanium benefits Icons`() {
        runTest {
            // given
            setupInitialMockks(RewardLevelTypes.RewardsLevels.TITANIUM)
            setupViewModel()

            every {
                contentResolver.getString(any())
            } returns "Ultimate Reservation Guarantee"

            every {
                benefitsRepository.getBenefits("Titanium")
            } returns getTestBenefits()

            // when
            viewModel.buildBenefitsForCarouselPosition(4)
            advanceTimeBy(200L)

            val filteredBenefitItem = currentState.benefitsItems!![0]
            val benefits = FilteredBenefitItem(
                    order = 1,
                    tier = "Titanium",
                    active = "Yes",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    fullTextKey = 0,
                    iconId = R.drawable.ic_car_rental_10,
                    ctaCopy = "",
                    ctaLink = "",
                    ctaKey = 0,
                    isSecondaryIconVisible = false
            )
            // then
            assertEquals(filteredBenefitItem.title, benefits.title)
            assertEquals(filteredBenefitItem.iconRes, benefits.iconId)
        }
    }

    @Test
    fun `given user is Ambassador level when benefits are fetched then show Ambassador benefits Icons`() {
        runTest {
            // given
            setupInitialMockks(RewardLevelTypes.RewardsLevels.AMBASSADOR)
            setupViewModel()

            every {
                contentResolver.getString(any())
            } returns "Ultimate Reservation Guarantee"

            every {
                benefitsRepository.getBenefits("Ambassador")
            } returns getTestBenefits()

            // when
            viewModel.buildBenefitsForCarouselPosition(5)
            advanceTimeBy(200L)

            val filteredBenefitItem = currentState.benefitsItems!![0]
            val benefits = FilteredBenefitItem(
                    order = 1,
                    tier = "Ambassador",
                    active = "No",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    fullTextKey = 0,
                    iconId = R.drawable.ic_car_rental_10,
                    ctaCopy = "",
                    ctaLink = "",
                    ctaKey = 0,
                    isSecondaryIconVisible = false
            )
            // then
            assertEquals(filteredBenefitItem.title, benefits.title)
            assertEquals(filteredBenefitItem.iconRes, benefits.iconId)
        }
    }

    @Test
    fun `given member deeplink is sent when building the benefits page then the correct benefits are shown`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection("basic")

        // then
        currentState.startPos isEqualTo 0
    }

    @Test
    fun `given silver deeplink is sent when building the benefits page then the correct benefits are shown`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection("silver")

        // then
        currentState.startPos isEqualTo 1
    }

    @Test
    fun `given gold deeplink is sent when building the benefits page then the correct benefits are shown`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection("gold")

        // then
        currentState.startPos isEqualTo 2
    }

    @Test
    fun `given platinum deeplink is sent when building the benefits page then the correct benefits are shown`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection("platinum")

        // then
        currentState.startPos isEqualTo 3
    }

    @Test
    fun `given titanium deeplink is sent when building the benefits page then the correct benefits are shown`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection("titanium")

        // then
        currentState.startPos isEqualTo 4
    }

    @Test
    fun `given ambassador deeplink is sent when building the benefits page then the correct benefits are shown`() {
        // given
        setupInitialMockks(RewardLevelTypes.RewardsLevels.BASIC)
        setupViewModel()

        // when
        viewModel.handleBenefitArgRedirection("ambassador")

        // then
        currentState.startPos isEqualTo 5
    }

    private fun setupInitialMockks(rewardsLevel: RewardLevelTypes.RewardsLevels) {
        mockkObject(LocaleManager.Companion)
        val localeManager = mockk<LocaleManager>(relaxed = true)
        every { LocaleManager.INSTANCE } returns localeManager
        every { localeManager.getApplicationLocale() } returns LocaleManager.US

        coEvery {
            userRepository.rewards
        } returns userRewardsModelState

        coEvery {
            userRewardsModelState.observeUser()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<UserRewardsModel>()
                )
        )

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

        coEvery {
            configRepository.config()
        } returns flowOf(
                defaultData<ConfigModel>()
        )

        every {
            RewardLevelTypes.getRewardsLevel(FakeModels.userRewardsModel().currentLevelType)
        } returns rewardsLevel

        every {
            DateTimeFormatter.ofPattern("yyyy-MM-dd")
        } returns formatter

        every {
            formatter.parse(any())
        } returns any()

        every {
            DateTimeFormatter.ofPattern("MMMM yyyy").format(any())
        } returns any()
    }

    private fun getTestBenefits(): List<FilteredBenefitItem> = listOf(
            defaultData<FilteredBenefitItem>().copy(
                    order = 1,
                    tier = "Basic",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    iconId = R.drawable.ic_car_rental_10
            ),
            defaultData<FilteredBenefitItem>().copy(
                    order = 2,
                    tier = "Silver",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    iconId = R.drawable.ic_car_rental_10
            ),
            defaultData<FilteredBenefitItem>().copy(
                    order = 3,
                    tier = "Gold",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    iconId = R.drawable.ic_car_rental_10
            ),
            defaultData<FilteredBenefitItem>().copy(
                    order = 4,
                    tier = "Platinum",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    iconId = R.drawable.ic_car_rental_10
            ),
            defaultData<FilteredBenefitItem>().copy(
                    order = 5,
                    tier = "Titanium",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    iconId = R.drawable.ic_car_rental_10
            ),
            defaultData<FilteredBenefitItem>().copy(
                    order = 6,
                    tier = "Ambassador",
                    title = "Ultimate Reservation Guarantee",
                    titleKey = R.string.BENEFITS_TITLE_RESERVATION_GUARANTEE,
                    iconId = R.drawable.ic_car_rental_10
            )
    )
}
