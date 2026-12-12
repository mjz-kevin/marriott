package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.earn_redeem

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isFalse
import com.marriott.mrt.core_test.isTrue
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.Relationship
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model.EarnRedeemPartnerFooterTile
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model.EarnRedeemPartnerHeaderTile
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.adapter_model.EarnRedeemPartnerTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model.EarnRedeemPartnerAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model.EarnRedeemPartnerEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model.EarnRedeemPartnerState
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model.EarnRedeemPartnerViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemModelDataWrapper
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerData
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.RedeemPointsModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class EarnRedeemPartnerViewModelTest :
    MarriottBaseViewModelTest<EarnRedeemPartnerState, EarnRedeemPartnerEvents, EarnRedeemPartnerViewModel>() {

    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val earnRedeemPartnerModel: EarnRedeemPartnerModel = mockk(relaxed = true)
    private val earnRedeemModelDataWrapper: EarnRedeemModelDataWrapper = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val userRewardsModelState: MRTCustomerModelState<UserRewardsModel> =
            mockk(relaxed = true)
    private val analytics: EarnRedeemPartnerAnalytics = mockk(relaxed = true)

    override fun viewModelProvider(): EarnRedeemPartnerViewModel = EarnRedeemPartnerViewModel(
            contentResolver = contentResolver,
            configRepository = configRepository,
            earnRedeemPartnerModel = earnRedeemPartnerModel,
            userRepository = userRepository,
            analytics = analytics
    )

    override fun setup() {
        super.setup()
        setEarnRedeemPartnerData()
        setupUserDataMocks()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `Given earn redeem partner page is loaded for EARN When building initial state Then current state is correct`() {
        //given
        every {
            earnRedeemModelDataWrapper.earnRedeemModelState
        } returns EarnPointsModel
        setupUserDataMocks(relationshipCode = "")
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState.isUserLinked.isFalse()
        viewState.partnerItems.isEmpty()
    }

    @Test
    fun `Given earn redeem partner page is loaded with User not linked for EARN When building initial state Then current state is correct`() {
        //given
        every {
            earnRedeemModelDataWrapper.earnRedeemModelState
        } returns EarnPointsModel
        setupUserDataMocks(relationshipCode = "")

        //when
        setupViewModel()

        //then
        currentState.isUserLinked.isFalse()
        currentState.partnerItems.isEmpty()
    }

    @Test
    fun `Given earn redeem partner page is loaded for REDEEM When building initial state Then current state is correct`() {
        //given
        every {
            earnRedeemModelDataWrapper.earnRedeemModelState
        } returns RedeemPointsModel
        setupUserDataMocks(relationshipCode = "")
        setupViewModel()

        //when
        val viewState = viewModel.buildInitialState()
        //then
        viewState.isUserLinked.isFalse()
        viewState.partnerItems.isEmpty()
    }

    @Test
    fun `Given onLearnMore clicked then verify NavigateToWeb event is triggered`() {
        //given
        setupConfigModelMocks(ConfigModelKeys.KEY_STARBUCKS_LEARN_MORE_URL)
        setupViewModel()

        //when
        viewModel.onNavigateToWebClicked("url")

        //then
        verifyEvent(
                EarnRedeemPartnerEvents.NavigateToWeb(
                        ConfigModelKeys.KEY_STARBUCKS_LEARN_MORE_URL
                )
        )
    }

    @Test
    fun `Given on EARN partner page When Open Starbucks clicked Then verify NavigateToWeb event is triggered`() {
        //given
        every {
            earnRedeemModelDataWrapper.earnRedeemModelState
        } returns EarnPointsModel
        setupConfigModelMocks(ConfigModelKeys.KEY_STARBUCKS_EARN_OPEN_URL)
        setupViewModel()

        //when
        viewModel.onNavigateToWebClicked("url")

        //then
        verifyEvent(
                EarnRedeemPartnerEvents.NavigateToWeb(
                        ConfigModelKeys.KEY_STARBUCKS_EARN_OPEN_URL
                )
        )
    }

    @Test
    fun `Given on REDEEM partner page When Open Starbucks clicked Then verify NavigateToWeb event is triggered`() {
        //given
        every {
            earnRedeemModelDataWrapper.earnRedeemModelState
        } returns RedeemPointsModel
        setupConfigModelMocks(ConfigModelKeys.KEY_STARBUCKS_REDEEM_OPEN_URL)
        setupViewModel()

        //when
        viewModel.onNavigateToWebClicked("url")

        //then
        verifyEvent(
                EarnRedeemPartnerEvents.NavigateToWeb(
                        ConfigModelKeys.KEY_STARBUCKS_REDEEM_OPEN_URL
                )
        )
    }

    @Test
    fun `given viewmodel is initialized with starbucks partner when user clicks on back then back event should be triggered`() {
        //given
        setupViewModel()

        //when
        viewModel.onBackClicked()

        //then
        verifyEvent(EarnRedeemPartnerEvents.NavigateBack)
    }

    @Test
    fun `given showEarnRedeemPartner called when partner is starbucks then verify partnerItems updated correctly`() {
        //given
        every { contentResolver.getString(any()) } returns "title"
        setupViewModel()

        //when
        viewModel.showEarnRedeemPartnerData(EarnRedeemPartnerTypes.STARBUCKS, EarnRedeemType.EARN_POINTS)

        //then
        val currentState = viewModel.viewState.value
        currentState?.partnerItems?.size isEqualTo 5
        currentState?.partnerItems?.filterIsInstance<EarnRedeemPartnerHeaderTile>()?.size isEqualTo 1
        currentState?.partnerItems?.filterIsInstance<EarnRedeemPartnerFooterTile>()?.size isEqualTo 1
        currentState?.partnerItems?.filterIsInstance<EarnRedeemPartnerTileItem>()?.size isEqualTo 3
    }

    @Test
    fun `given user is linked with uber when uber sheet is loaded verify correct items`() {
        // Given
        setupUserDataMocks(relationshipCode = "UBER")

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_DESCRIPTION_HEADER)
        } returns "Uber Header"

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_DESCRIPTION_BODY)
        } returns "Uber Body"

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_HEADER)
        } returns "Uber Eats Header"

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_BODY)
        } returns "Uber Eats Body"

        // When
        setupViewModel()
        viewModel.showEarnRedeemPartnerData(EarnRedeemPartnerTypes.UBER, EarnRedeemType.EARN_POINTS)

        // Then
        currentState.isUserLinked.isTrue()
        currentState.partnerItems.size isEqualTo 4

        val headerItem = (currentState.partnerItems[0] as EarnRedeemPartnerHeaderTile)
        headerItem.icon isEqualTo R.drawable.ic_uber_logo_10
        headerItem.title isEqualTo R.string.EARN_REDEEM_UBER_TITLE

        val firstBodyTile = (currentState.partnerItems[1] as EarnRedeemPartnerTileItem)
        firstBodyTile.icon isEqualTo R.drawable.ic_valet_10
        firstBodyTile.title isEqualTo "Uber Header"
        firstBodyTile.subtitle isEqualTo "Uber Body"

        val secondBodyTile = (currentState.partnerItems[2] as EarnRedeemPartnerTileItem)
        secondBodyTile.icon isEqualTo R.drawable.ic_shopping_bag_10
        secondBodyTile.title isEqualTo "Uber Eats Header"
        secondBodyTile.subtitle isEqualTo "Uber Eats Body"

        val footerTileItem = (currentState.partnerItems[3] as EarnRedeemPartnerFooterTile)
        footerTileItem.textRes isEqualTo R.string.EARN_REDEEM_OPEN_UBER
        footerTileItem.isUserLinked.isTrue()
        footerTileItem.programPartner isEqualTo EarnRedeemPartnerTypes.UBER
    }

    @Test
    fun `given user is not linked with uber when uber sheet is loaded verify correct items`() {
        // Given
        setupUserDataMocks(relationshipCode = "")

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_DESCRIPTION_HEADER)
        } returns "Uber Header"

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_DESCRIPTION_BODY)
        } returns "Uber Body"

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_HEADER)
        } returns "Uber Eats Header"

        every {
            contentResolver.getString(R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_BODY)
        } returns "Uber Eats Body"

        // When
        setupViewModel()
        viewModel.showEarnRedeemPartnerData(EarnRedeemPartnerTypes.UBER, EarnRedeemType.EARN_POINTS)

        // Then
        currentState.isUserLinked.isFalse()
        currentState.partnerItems.size isEqualTo 4

        val headerItem = (currentState.partnerItems[0] as EarnRedeemPartnerHeaderTile)
        headerItem.icon isEqualTo R.drawable.ic_uber_logo_10
        headerItem.title isEqualTo R.string.EARN_REDEEM_UBER_TITLE

        val firstBodyTile = (currentState.partnerItems[1] as EarnRedeemPartnerTileItem)
        firstBodyTile.icon isEqualTo R.drawable.ic_valet_10
        firstBodyTile.title isEqualTo "Uber Header"
        firstBodyTile.subtitle isEqualTo "Uber Body"

        val secondBodyTile = (currentState.partnerItems[2] as EarnRedeemPartnerTileItem)
        secondBodyTile.icon isEqualTo R.drawable.ic_shopping_bag_10
        secondBodyTile.title isEqualTo "Uber Eats Header"
        secondBodyTile.subtitle isEqualTo "Uber Eats Body"

        val footerTileItem = (currentState.partnerItems[3] as EarnRedeemPartnerFooterTile)
        footerTileItem.textRes isEqualTo R.string.BENEFITS_CTACOPY_LINK_ACCOUNT
        footerTileItem.isUserLinked.isFalse()
        footerTileItem.programPartner isEqualTo EarnRedeemPartnerTypes.UBER
    }

    private fun setupConfigModelMocks(key: String = "") {
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        val configModel = defaultData<ConfigModel>().copy(
                primaryKey = key
        )
        coEvery { configRepository.config() } returns flowOf(configModel)
        every { configModel.getGenericMobileNativeAppLink(any(), any()) } returns key
    }

    private fun setEarnRedeemPartnerData() {
        every { earnRedeemPartnerModel.getStarbucksPartnerData() } returns listOf(
                EarnRedeemPartnerData(
                        icon = R.drawable.ic_earn_points_tile_icon,
                        title = R.string.EARN_REDEEM_STARBUCKS_EARN_MARRIOTT_POINT_HEADER,
                        subtitle = R.string.EARN_REDEEM_STARBUCKS_EARN_MARRIOTT_POINT_SUBTITLE
                ),
                EarnRedeemPartnerData(
                        icon = R.drawable.ic_gift_points_10,
                        title = R.string.EARN_REDEEM_STARBUCKS_EARN_STARS_HEADER,
                        subtitle = R.string.EARN_REDEEM_STARBUCKS_EARN_STARS_SUBTITLE
                ),
                EarnRedeemPartnerData(
                        icon = R.drawable.ic_cobrand_transfer_points_10,
                        title = R.string.EARN_REDEEM_STARBUCKS_TRANSFER_MARRIOTT_POINTS_HEADERS,
                        subtitle = R.string.EARN_REDEEM_STARBUCKS_TRANSFER_MARRIOTT_POINTS_SUBTITLE
                )
        )

        every { earnRedeemPartnerModel.getUberPartnerData() } returns listOf(
                EarnRedeemPartnerData(
                        icon = R.drawable.ic_valet_10,
                        title = R.string.EARN_REDEEM_UBER_DESCRIPTION_HEADER,
                        subtitle = R.string.EARN_REDEEM_UBER_DESCRIPTION_BODY
                ),
                EarnRedeemPartnerData(
                        icon = R.drawable.ic_shopping_bag_10,
                        title = R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_HEADER,
                        subtitle = R.string.EARN_REDEEM_UBER_EATS_DESCRIPTION_BODY
                )
        )
    }

    private fun setupUserDataMocks(relationshipCode: String = "USSBUX") {
        val myProgramPartnersMockData = defaultData<MyProgramPartners>().copy(
                relationships = listOf(
                        defaultData<Relationship>().copy(
                                relationshipTypeCode = relationshipCode
                        )
                )
        )
        every { userRepository.programPartners.observeUser() } returns flowOf(
                LoadingState.Success(myProgramPartnersMockData)
        )

        every { userRepository.rewards } returns userRewardsModelState
        val userRewardsModelMock = defaultData<UserRewardsModel>()
        every { userRewardsModelState.observeUser() } returns flowOf(
                LoadingState.Success(userRewardsModelMock)
        )
    }
}
