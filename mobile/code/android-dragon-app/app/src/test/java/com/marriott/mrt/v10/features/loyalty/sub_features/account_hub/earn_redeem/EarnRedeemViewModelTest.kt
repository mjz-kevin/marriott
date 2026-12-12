package com.marriott.mrt.v10.features.loyalty.sub_features.account_hub.earn_redeem

import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.earn_redeem.EarnRedeemRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.HeaderTextStyleType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.EarnRedeemAnalytics
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.EarnRedeemEvents
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.EarnRedeemState
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.EarnRedeemViewModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import org.junit.Ignore
import java.util.Locale

@Ignore("Ignored for now due to refactoring of entire feature, will be addressed through APP-46465")
class EarnRedeemViewModelTest :
    MarriottBaseViewModelTest<EarnRedeemState, EarnRedeemEvents, EarnRedeemViewModel>() {

    private val userRepository: UserRepository = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val analytics: EarnRedeemAnalytics = mockk(relaxed = true)
    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val larRepository: LARRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val earnRedeemRepository: EarnRedeemRepository = mockk(relaxed = true)

//    private val earnRedeemModel = EarnRedeemModelDataWrapper()
    override fun viewModelProvider() = EarnRedeemViewModel(
            userRepository = userRepository,
            authManager = authManager,
            contentResolver = contentResolver,
            earnRedeemAnalytics = analytics,
            configRepository = configRepository,
            featureFlagRepository = featureFlagRepository,
            wishlistRepository = wishlistRepository,
            larRepository = larRepository,
            propertyRepository = propertyRepository,
            bookingRepository = bookingRepository,
            earnRedeemRepository = earnRedeemRepository
    )

    override fun setup() {
        super.setup()
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        mockkObject(LocaleManager)
        mockkObject(DateUtils)
        mockkStatic(HeaderTextStyleType::class)
        mockkStatic(CarouselBaseTileListItem.TileItemType::class)
        mockkStatic(EarnRedeemPointsModel::class)
        every { LocaleManager.INSTANCE } returns mockk(relaxed = true)
        every { LocaleManager.INSTANCE.getApplicationLocale() } returns Locale.US
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
//        setupConfigModelMocks()
//        mockkRewardsMoreSection()
//        mockkRewards()
//        mockUserInfoModel()
    }

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }
//
//    @Test
//    fun `Given earn redeem page is loaded When building initial state Then current state is correct`() {
//        //Given
//        mockDemContent(2)
//        setupViewModel()
//        //When
//        val viewState = viewModel.buildInitialState()
//        //Then
//        viewState isEqualTo EarnRedeemState(
//                earnRedeemPointsModel = null,
//                earnRedeemListItems = emptyList(),
//                earnRedeemButtons = emptyList(),
//                pointsText = "",
//                titleResId = Resources.ID_NULL
//        )
//    }
//
//    @Test
//    fun `Given viewmodel initialized When getTravelMboxDataPositionPair executed Then verify exactly one EarnRedeemMboxSectionData and Int is as-is`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.EarnPoints
//        val pair: Pair<EarnRedeemMboxSectionData, Int> = Pair(
//                EarnRedeemMboxSectionData(
//                        title = R.string.EARN_REDEEM_TRAVEL_LANE_TITLE,
//                        subtitle = R.string.EARN_TRAVEL_LANE_SUBTITLE,
//                        mboxKey = TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_TRAVEL.mbox
//                ),
//                EARN_TRAVEL_POSITION
//        )
//        mockDemContent(3)
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//
//        // Then
//        currentState.earnRedeemModelState.getTravelMboxDataPositionPair().first isEqualTo pair.first
//        currentState.earnRedeemModelState.getTravelMboxDataPositionPair().second isEqualTo pair.second
//    }
//
//    @Test
//    fun `Given viewmodel initialized When getDiningMboxDataPositionPair executed Then verify exactly one EarnRedeemMboxSectionData and Int is as-is`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.EarnPoints
//        mockDemContent(5, mBox = TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_DINING.mbox)
//        setupViewModel()
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//
//        val pair: Pair<EarnRedeemMboxSectionData, Int> = Pair(
//                EarnRedeemMboxSectionData(
//                        title = R.string.EARN_REDEEM_DINING_LANE_TITLE,
//                        subtitle = R.string.EARN_REDEEM_DINING_LANE_SUBTITLE,
//                        mboxKey = TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_DINING.mbox
//                ),
//                EARN_DINING_POSITION
//        )
//
//        // Then
//        (currentState.earnRedeemModelState as EarnRedeemPointsModel.EarnPoints).getDiningMboxDataPositionPair().first isEqualTo pair.first
//        (currentState.earnRedeemModelState as EarnRedeemPointsModel.EarnPoints).getDiningMboxDataPositionPair().second isEqualTo pair.second
//    }
//
//    @Test
//    fun `Given viewmodel initialized When n size of dem passed Then n size of VerticalStandardPartnerImageCardItem created`() {
//        mockDemContent(3, TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_TRAVEL.mbox)
//        setupViewModel()
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.loadEarnRedeem()
//        //Then
//        (currentState.earnRedeemListItems[0] as CarouselBaseTileListItem).carouselTileList?.size isEqualTo 3
//        (currentState.earnRedeemListItems[0] as CarouselBaseTileListItem).carouselTileList?.get(
//                0
//        ) isInstanceOf VerticalStandardPartnerImageCardItem::class.java
//    }
//
//    @Test
//    fun `Given viewmodel initialized with REDEEM page When n size of dem passed Then n size of LayeredStandardCardItem created`() {
//        //Given
//        mockDemContent(
//                3,
//                TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_FEATURED.mbox
//        )
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        (currentState.earnRedeemListItems[0] as CarouselBaseTileListItem).carouselTileList?.size isEqualTo 3
//        (currentState.earnRedeemListItems[0] as CarouselBaseTileListItem).carouselTileList?.get(
//                0
//        ) isInstanceOf LayeredStandardCardItem::class.java
//    }
//
//    @Test
//    fun `Given viewmodel initialized When n size of dem passed Then n size of LayeredStandardCardItem created`() {
//        mockDemContent(4, TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_FEATURED.mbox)
//        setupViewModel()
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.loadEarnRedeem()
//        //Then
//        (currentState.earnRedeemListItems[0] as CarouselBaseTileListItem).carouselTileList?.size isEqualTo 4
//        (currentState.earnRedeemListItems[0] as CarouselBaseTileListItem).carouselTileList?.get(
//                0
//        ) isInstanceOf LayeredStandardCardItem::class.java
//    }
//
//    @Test
//    fun `Given viewmodel is initialized When loadTransferPointsToEarn is called Then verify state is updated correctly`() {
//        // Given
//        mockDemContent(
//                4,
//                TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_TRANSFER.mbox
//        )
//        setupViewModel()
//        val expected: Pair<EarnRedeemMboxSectionData, Int> = Pair(
//                EarnRedeemMboxSectionData(
//                        title = null,
//                        subtitle = null,
//                        mboxKey = TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_TRANSFER.mbox
//                ),
//                TRANSFER_POINTS_TO_EARN_POSITION
//        )
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//
//        // Then
//        val transferTileItemList =
//                currentState.earnRedeemListItems.filterIsInstance<EarnRedeemTransferTileItem>()
//        transferTileItemList.size isEqualTo 1
//        currentState.earnRedeemListItems.filterIsInstance<EarnRedeemHeaderTileItem>().size isEqualTo 2
//        currentState.earnRedeemListItems.filterIsInstance<EarnRedeemTransferPointsFooterTileItem>().size isEqualTo 1
//        currentState.earnRedeemModelState.getTransferPointsMboxDataPositionPair().first isEqualTo expected.first
//        currentState.earnRedeemModelState.getTransferPointsMboxDataPositionPair().second isEqualTo expected.second
//    }
//
//    @Test
//    fun `Given viewmodel initialized with EARN When getMoreSectionDataPositionPair executed Then verify exactly one EarnRedeemBasicTileItemData and Int is as expected`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.EarnPoints
//        mockkRewardsMoreSection()
//        setupViewModel()
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//
//        // Then
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].title isEqualTo R.string.MENU_OPTION_MORE
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].iconResId isEqualTo R.drawable.ic_earn_redeem_share_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].subtitle isEqualTo R.string.EARN_REDEEM_SHARE_POINTS_TITLE
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].isHeaderDividerVisible isEqualTo true
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[1].iconResId isEqualTo R.drawable.ic_earn_redeem_donate_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[1].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[1].subtitle isEqualTo R.string.EARN_REDEEM_DONATE_POINTS_TITLE
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[2].iconResId isEqualTo R.drawable.ic_earn_redeem_buy_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[2].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[2].subtitle isEqualTo R.string.EARN_REDEEM_BUY_POINTS_TITLE
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[3].iconResId isEqualTo R.drawable.ic_earn_redeem_multiply_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[3].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[3].subtitle isEqualTo R.string.EARN_REDEEM_MULTIPLY_POINTS_TITLE
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].iconResId isEqualTo R.drawable.ic_earn_redeem_gift_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].subtitle isEqualTo R.string.EARN_REDEEM_GIFT_POINTS_TITLE
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].isDividerVisible isEqualTo false
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().second isEqualTo MORE_SECTION_POSITION
//
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with BUY POINTS URL When onMoreSectionMenuClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ContentResponse.KEY_LINK_REDEEM_POINTS_BUY_POINTS_URL)
//        setupViewModel()
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//        currentState.earnRedeemListItems.filterIsInstance<EarnRedeemMoreMenuTileItem>()[2]
//                .apply {
//                    action.invoke(this)
//                    //Then
//                    verifyEvents(
//                            EarnRedeemEvents.NavigateToWeb(
//                                    ContentResponse.KEY_LINK_REDEEM_POINTS_BUY_POINTS_URL
//                            )
//                    )
//                }
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with Gift Points URL When onMoreSectionMenuClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ContentResponse.KEY_LINK_REDEEM_POINTS_BUY_POINTS_URL)
//        setupViewModel()
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//        currentState.earnRedeemListItems.filterIsInstance<EarnRedeemMoreMenuTileItem>()[4]
//                .apply {
//                    action.invoke(this)
//                    //Then
//                    verifyEvents(
//                            EarnRedeemEvents.NavigateToWeb(
//                                    ContentResponse.KEY_LINK_REDEEM_POINTS_BUY_POINTS_URL
//                            )
//                    )
//                }
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with Share Points URL When onMoreSectionMenuClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ContentResponse.KEY_LINK_REDEEM_POINTS_TRANSFER_POINTS_URL)
//        setupViewModel()
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//        currentState.earnRedeemListItems.filterIsInstance<EarnRedeemMoreMenuTileItem>()[0]
//                .apply {
//                    action.invoke(this)
//                    //Then
//                    verifyEvents(
//                            EarnRedeemEvents.NavigateToWeb(
//                                    ContentResponse.KEY_LINK_REDEEM_POINTS_TRANSFER_POINTS_URL
//                            )
//                    )
//                }
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with Donate Points URL When onMoreSectionMenuClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ContentResponse.KEY_LINK_REDEEM_POINTS_SHARE_DONATE_URL)
//        setupViewModel()
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//        currentState.earnRedeemListItems.filterIsInstance<EarnRedeemMoreMenuTileItem>()[1]
//                .apply {
//                    action.invoke(this)
//                    //Then
//                    verifyEvents(
//                            EarnRedeemEvents.NavigateToWeb(
//                                    ContentResponse.KEY_LINK_REDEEM_POINTS_SHARE_DONATE_URL
//                            )
//                    )
//                }
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with Multiply Points URL When onMoreSectionMenuClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ContentResponse.KEY_LINK_REDEEM_POINTS_BUY_POINTS_URL)
//        setupViewModel()
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//        currentState.earnRedeemListItems.filterIsInstance<EarnRedeemMoreMenuTileItem>()[3]
//                .apply {
//                    action.invoke(this)
//                    //Then
//                    verifyEvents(
//                            EarnRedeemEvents.NavigateToWeb(
//                                    ContentResponse.KEY_LINK_REDEEM_POINTS_BUY_POINTS_URL
//                            )
//                    )
//                }
//    }
//
//    @Test
//    fun `Given viewmodel initialized with REDEEM When getMoreSectionDataPositionPair executed Then verify exactly one EarnRedeemBasicTileItemData and Int is as expected`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.EarnPoints
//        mockkRewardsMoreSection()
//        setupViewModel()
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.buildInitialState()
//
//        // Then
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].title isEqualTo R.string.MENU_OPTION_MORE
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].iconResId isEqualTo R.drawable.ic_earn_redeem_share_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].subtitle isEqualTo R.string.EARN_REDEEM_SHARE_POINTS_TITLE
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[0].isHeaderDividerVisible isEqualTo true
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[1].iconResId isEqualTo R.drawable.ic_earn_redeem_donate_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[1].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[1].subtitle isEqualTo R.string.EARN_REDEEM_DONATE_POINTS_TITLE
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[2].iconResId isEqualTo R.drawable.ic_earn_redeem_buy_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[2].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[2].subtitle isEqualTo R.string.EARN_REDEEM_BUY_POINTS_TITLE
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[3].iconResId isEqualTo R.drawable.ic_earn_redeem_multiply_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[3].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[3].subtitle isEqualTo R.string.EARN_REDEEM_MULTIPLY_POINTS_TITLE
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].iconResId isEqualTo R.drawable.ic_earn_redeem_gift_points_10
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].title isEqualTo 0
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].subtitle isEqualTo R.string.EARN_REDEEM_GIFT_POINTS_TITLE
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().first[4].isDividerVisible isEqualTo false
//
//        currentState.earnRedeemModelState.getMoreSectionDataPositionPair().second isEqualTo REDEEM_MORE_POSITION
//
//    }
//
//    @Test
//    fun `GIVEN viewmodel is initialized and page state is Earn WHEN Locale is US and building QuickEarnORedeemTileItems THEN verify QuickActionHorizontalGenericItem being added into the currentState list`() {
//        // Given
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().first.isInstanceOf(
//                QuickWaysToEarnOrRedeemRewardsInReachSectionData::class.java
//        )
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().second isEqualTo 1
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_FEATURED_QUICK_WAYS_TO_EARN_TITLE
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.size isEqualTo 5
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                0
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                1
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                2
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                3
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                4
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//    }
//
//    @Test
//    fun `GIVEN viewmodel is initialized and page state is Earn WHEN CountryCode is Non-US THEN verify QuickActionHorizontalGenericItem should be hidden and not being added into the currentState list specific position`() {
//        // Given
//        mockUserInfoModel(countryCode = "IN")
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().first.isInstanceOf(
//                QuickWaysToEarnOrRedeemRewardsInReachSectionData::class.java
//        )
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().second isEqualTo 1
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.headerText isNotEqualTo R.string.EARN_REDEEM_FEATURED_QUICK_WAYS_TO_EARN_TITLE
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                0
//        )
//        ).isNotInstanceOf(QuickActionHorizontalGenericItem::class.java)
//    }
//
//    @Test
//    fun `GIVEN viewmodel is initialized and page state is Redeem WHEN Locale is US and building QuickEarnORedeemTileItems THEN verify QuickActionHorizontalGenericItem being added into the currentState list`() {
//        // Given
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().first.isInstanceOf(
//                QuickWaysToEarnOrRedeemRewardsInReachSectionData::class.java
//        )
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().second isEqualTo 1
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_REWARDS_WITHIN_REACH_TITLE
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.size isEqualTo 5
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                0
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                1
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                2
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                3
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                4
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//    }
//
//    @Test
//    fun `GIVEN viewmodel is initialized and page state is Redeem WHEN CountryCode is Non-US and building QuickEarnORedeemTileItems THEN verify QuickActionHorizontalGenericItem being added into the currentState list`() {
//        // Given
//        mockUserInfoModel(countryCode = "IN")
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().first.isInstanceOf(
//                QuickWaysToEarnOrRedeemRewardsInReachSectionData::class.java
//        )
//        currentState.earnRedeemModelState.getQuickEarnRewardsInReachPositionPair().second isEqualTo 1
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_REWARDS_WITHIN_REACH_TITLE
//        (currentState.earnRedeemListItems[0] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.size isEqualTo 4
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                0
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                1
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                2
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//        (
//            (currentState.earnRedeemListItems[1] as CarouselBaseTileListItem).carouselTileList?.get(
//                3
//        )
//        ).isInstanceOf(QuickActionHorizontalGenericItem::class.java)
//    }
//
//    @Test
//    fun `GIVEN generic item is Reserve an Uber WHEN item is clicked THEN verify NavigateToReserveAnUberDialog event is triggered`() {
//        // Given
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_TITLE
//            )
//        } returns "Reserve an Uber"
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_SUB_TITLE
//            )
//        } returns "up to 3 point $1 USD"
//        setupViewModel()
//
//        // When
//        val items = buildQuickActionHorizontal(
//                tile = "Reserve an Uber",
//                subTitle = "up to 3 point $1 USD"
//        )
//        viewModel.onTileClicked(items)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToUberEatsDialog)
//    }
//
//    @Test
//    fun `GIVEN generic item is Book a Tour & Activity WHEN item is clicked THEN verify NavigateToWeb event is triggered`() {
//        // Given
//        setupConfigModelForGenericMobileAppLnkMocks(KEY_ACTIVITIES_URL)
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_TITLE
//            )
//        } returns "Book a Tour & Activity"
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_SUBTITLE
//            )
//        } returns "up to 3 point $1 USD"
//        setupViewModel()
//
//        // When
//        val items = buildQuickActionHorizontal(
//                tile = "Book a Tour & Activity",
//                subTitle = "up to 3 point $1 USD"
//        )
//        viewModel.onTileClicked(items)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToWeb(KEY_ACTIVITIES_URL))
//    }
//
//    @Test
//    fun `GIVEN generic item is Order Earn With Starbucks WHEN the item is clicked THEN verify NavigateToBuyStarbucksDialog event is triggered`() {
//        // Given
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_TITLE
//            )
//        } returns "Order & Earn With Starbucks"
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_SUBTITLE
//            )
//        } returns "up to 3 point $1 USD"
//        setupViewModel()
//
//        // When
//        val items = buildQuickActionHorizontal(
//                tile = "Order & Earn With Starbucks",
//                subTitle = "up to 3 point $1 USD"
//        )
//        viewModel.onTileClicked(items)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToBuyStarbucksDialog)
//    }
//
//    @Test
//    fun `GIVEN generic item is Order Food Delivery UberEats WHEN the item is clicked THEN verify NavigateToUberEatsDialog event is triggered`() {
//        // Given
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_TITLE
//            )
//        } returns "Order Food Delivery UberEats"
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_SUBTITLE
//            )
//        } returns "up to 3 point $1 USD"
//        setupViewModel()
//
//        // When
//        val items = buildQuickActionHorizontal(
//                tile = "Order Food Delivery UberEats",
//                subTitle = "up to 3 point $1 USD"
//        )
//        viewModel.onTileClicked(items)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToUberEatsDialog)
//    }
//
//    @Test
//    fun `GIVEN generic item is Dine Earn With Eat Around Town WHEN item is clicked THEN verify NavigateToWeb event is triggered`() {
//        // Given
//        setupConfigModelForGenericMobileAppLnkMocks(KEY_EAT_AROUND_TOWN_URL)
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_TITLE
//            )
//        } returns "Dine & Earn With Eat Around Town"
//        every {
//            contentResolver.getString(
//                    R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_SUBTITLE
//            )
//        } returns "up to 3 point $1 USD"
//        setupViewModel()
//
//        // When
//        val items = buildQuickActionHorizontal(
//                tile = "Dine & Earn With Eat Around Town",
//                subTitle = "up to 3 point $1 USD"
//        )
//        viewModel.onTileClicked(items)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToWeb(KEY_EAT_AROUND_TOWN_URL))
//    }
//
//    @Test
//    fun `GIVEN generic item is Transfer Points For Stars WHEN the item is clicked THEN verify NavigateToBuyStarbucksDialog event is triggered`() {
//        // Given
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_STARBUCKS_TITLE
//            )
//        } returns "Transfer Points For Stars"
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_STARBUCKS_SUB_TITLE
//            )
//        } returns "Redeem 1000 Points For 100 Stars"
//        setupViewModel()
//
//        // When
//        val items = buildQuickActionHorizontal(
//                tile = "Transfer Points For Stars",
//                subTitle = "Redeem 1000 Points For 100 Stars"
//        )
//        viewModel.onTileClicked(items)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToBuyStarbucksDialog)
//    }
//
//    @Test
//    fun `GIVEN generic item is Bring Home a Marriott Pillow WHEN item is clicked THEN verify NavigateToWeb event is triggered`() {
//        // Given
//        setupConfigModelForGenericMobileAppLnkMocks(KEY_REDEEM_MARRIOTT_PILLOW_URL)
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_TITLE
//            )
//        } returns "Bring Home a Marriott Pillow"
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_SUB_TITLE
//            )
//        } returns "Starting at 22,000 Points"
//        setupViewModel()
//
//        // When
//        val item = buildQuickActionHorizontal(
//                tile = "Bring Home a Marriott Pillow",
//                subTitle = "Starting at 22,000 Points"
//        )
//        viewModel.onTileClicked(item)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToWeb(KEY_REDEEM_MARRIOTT_PILLOW_URL))
//    }
//
//    @Test
//    fun `GIVEN generic item is Culinary Experiences WHEN item is clicked THEN verify NavigateToWeb event is triggered`() {
//        // Given
//        setupConfigModelForGenericMobileAppLnkMocks(KEY_REDEEM_CULINARY_EXPERIENCE_URL)
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_TITLE
//            )
//        } returns "Culinary Experiences"
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_SUB_TITLE
//            )
//        } returns "Starting at 5,000 Points"
//        setupViewModel()
//
//        // When
//        val item = buildQuickActionHorizontal(
//                tile = "Culinary Experiences",
//                subTitle = "Starting at 5,000 Points"
//        )
//        viewModel.onTileClicked(item)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToWeb(KEY_REDEEM_CULINARY_EXPERIENCE_URL))
//    }
//
//    @Test
//    fun `GIVEN generic item is Water Experiences WHEN item is clicked THEN verify NavigateToWeb event is triggered`() {
//        // Given
//        setupConfigModelForGenericMobileAppLnkMocks(KEY_REDEEM_WATER_EXPERIENCE_URL)
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_TITLE
//            )
//        } returns "Water Experiences"
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_SUB_TITLE
//            )
//        } returns "Starting at 5,000 Points"
//        setupViewModel()
//
//        // When
//        val item = buildQuickActionHorizontal(
//                tile = "Water Experiences",
//                subTitle = "Starting at 5,000 Points"
//        )
//        viewModel.onTileClicked(item)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToWeb(KEY_REDEEM_WATER_EXPERIENCE_URL))
//    }
//
//    @Test
//    fun `GIVEN generic item is Westin White Tea Body Lotion WHEN item is clicked THEN verify NavigateToWeb event is triggered`() {
//        // Given
//        setupConfigModelForGenericMobileAppLnkMocks(KEY_REDEEM_WESTIN_WHITE_TEA_BODY_LOTION_URL)
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_TITLE
//            )
//        } returns "Westin White Tea Body Lotion"
//        every {
//            contentResolver.getString(
//                    R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_SUB_TITLE
//            )
//        } returns "Redeem For 6,000 Points"
//        setupViewModel()
//
//        // When
//        val item = buildQuickActionHorizontal(
//                tile = "Westin White Tea Body Lotion",
//                subTitle = "Redeem For 6,000 Points"
//        )
//        viewModel.onTileClicked(item)
//
//        //Then
//        verifyEvent(EarnRedeemEvents.NavigateToWeb(KEY_REDEEM_WESTIN_WHITE_TEA_BODY_LOTION_URL))
//    }
//
//    @Test
//    fun `Given viewmodel initialized When getExperienceMboxDataPositionPair executed Then verify exactly one EarnRedeemMboxSectionData and Int is as-is`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.EarnPoints
//        val pair: Pair<EarnRedeemMboxSectionData, Int> = Pair(
//                EarnRedeemMboxSectionData(
//                        title = R.string.EARN_EXPERIENCES_LANE_TITLE,
//                        subtitle = R.string.EARN_EXPERIENCES_LANE_SUBTITLE,
//                        mboxKey = TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_EXPERIENCES.mbox
//                ),
//                EARN_EXPERIENCES_POSITION
//        )
//        mockDemContent(3)
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//
//        // Then
//        currentState.earnRedeemModelState.getExperienceMboxDataPositionPair().first isEqualTo pair.first
//        currentState.earnRedeemModelState.getExperienceMboxDataPositionPair().second isEqualTo pair.second
//    }
//
//    @Test
//    fun `Given viewmodel initialized When getShoppingMboxDataPositionPair executed Then verify exactly one EarnRedeemMboxSectionData and Int is as-is`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.EarnPoints
//        val pair: Pair<EarnRedeemMboxSectionData, Int> = Pair(
//                EarnRedeemMboxSectionData(
//                        title = R.string.EARN_REDEEM_SHOPPING_LANE_TITLE,
//                        subtitle = R.string.EARN_SHOPPING_LANE_SUBTITLE,
//                        mboxKey = TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_SHOPPING.mbox
//                ),
//                EARN_SHOPPING_POSITION
//        )
//        mockDemContent(3)
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//
//        // Then
//        currentState.earnRedeemModelState.getShoppingMboxDataPositionPair().first isEqualTo pair.first
//        currentState.earnRedeemModelState.getShoppingMboxDataPositionPair().second isEqualTo pair.second
//    }
//
//    @Test
//    fun `Given viewmodel initialized for REDEEM When getShoppingMboxDataPositionPair executed Then verify exactly one EarnRedeemMboxSectionData and Int is as-is`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.RedeemPoints
//        val pair: Pair<EarnRedeemMboxSectionData, Int> = Pair(
//                EarnRedeemMboxSectionData(
//                        title = R.string.EARN_REDEEM_SHOPPING_LANE_TITLE,
//                        subtitle = R.string.REDEEM_SHOPPING_LANE_SUBTITLE,
//                        mboxKey = TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_SHOPPING.mbox
//                ),
//                REDEEM_SHOPPING_POSITION
//        )
//        mockDemContent(3)
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.buildInitialState()
//
//        // Then
//        currentState.earnRedeemModelState.getShoppingMboxDataPositionPair().first isEqualTo pair.first
//        currentState.earnRedeemModelState.getShoppingMboxDataPositionPair().second isEqualTo pair.second
//    }
//
//    @Test
//    fun `Given viewmodel initialized for REDEEM  When getShoppingMboxDataPositionPair executed Then verify exactly one EarnRedeemMboxSectionData and Int is as-is`() {
//        // Given
//        every {
//            earnRedeemModelDataWrapper.earnRedeemModelState
//        } returns EarnRedeemPointsModel.RedeemPoints
//        val pair: Pair<EarnRedeemMboxSectionData, Int> = Pair(
//                EarnRedeemMboxSectionData(
//                        title = R.string.EARN_REDEEM_SHOPPING_LANE_TITLE,
//                        subtitle = R.string.REDEEM_SHOPPING_LANE_SUBTITLE,
//                        mboxKey = TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_SHOPPING.mbox
//                ),
//                REDEEM_SHOPPING_POSITION
//        )
//        mockDemContent(3)
//        setupViewModel()
//
//        // When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.buildInitialState()
//
//        // Then
//        currentState.earnRedeemModelState.getShoppingMboxDataPositionPair().first isEqualTo pair.first
//        currentState.earnRedeemModelState.getShoppingMboxDataPositionPair().second isEqualTo pair.second
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with earn Miles To Points Url When onEarnRedeemVerticalSmallCardItemClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ConfigModelKeys.KEY_EARN_MILES_TO_POINTS)
//        setupViewModel()
//        // When
//        val item = EarnRedeemVerticalSmallCardTileItem(
//                imageUrl = "",
//                title = contentResolver.getString(R.string.EARN_MILES_TO_POINTS_TITLE),
//                subTitle = contentResolver.getString(R.string.EARN_MILES_TO_POINTS_SUBTITLE),
//                itemIndex = 0,
//                tileDescription = contentResolver.getString(R.string.EARN_MILES_TO_POINTS_TITLE),
//                action = viewModel
//        )
//        viewModel.onEarnRedeemVerticalSmallCardItemClicked(item)
//        // Then
//        verifyEvent(
//                EarnRedeemEvents.NavigateToWeb(
//                        ConfigModelKeys.KEY_EARN_MILES_TO_POINTS
//                )
//        )
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with earn cruise with Points Url When onEarnRedeemVerticalSmallCardItemClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ConfigModelKeys.KEY_EARN_CRUISE_WITH_POINTS)
//        setupViewModel()
//        // When
//        val item = EarnRedeemVerticalSmallCardTileItem(
//                imageUrl = "",
//                title = contentResolver.getString(R.string.EARN_CRUISE_WITH_POINTS_TITLE),
//                subTitle = contentResolver.getString(R.string.EARN_CRUISE_WITH_POINTS_SUBTITLE),
//                itemIndex = 1,
//                tileDescription = contentResolver.getString(R.string.EARN_CRUISE_WITH_POINTS_TITLE),
//                action = viewModel
//        )
//        viewModel.onEarnRedeemVerticalSmallCardItemClicked(item)
//        // Then
//        verifyEvent(
//                EarnRedeemEvents.NavigateToWeb(
//                        ConfigModelKeys.KEY_EARN_CRUISE_WITH_POINTS
//                )
//        )
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with earn vacations by Points Url When onEarnRedeemVerticalSmallCardItemClicked called Then verify NavigateToWeb event`() {
//        // Given
//        setupConfigModelMocks(ConfigModelKeys.KEY_EARN_VACATIONS_BY_POINTS)
//        setupViewModel()
//        // When
//        val item = EarnRedeemVerticalSmallCardTileItem(
//                imageUrl = "",
//                title = contentResolver.getString(R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE),
//                subTitle = contentResolver.getString(R.string.EARN_VACATIONS_BY_MARRIOTT_SUBTITLE),
//                itemIndex = 2,
//                tileDescription = contentResolver.getString(
//                        R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE
//                ),
//                action = viewModel
//        )
//        viewModel.onEarnRedeemVerticalSmallCardItemClicked(item)
//        // Then
//        verifyEvent(
//                EarnRedeemEvents.NavigateToWeb(
//                        ConfigModelKeys.KEY_EARN_VACATIONS_BY_POINTS
//                )
//        )
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with earn When user clicks on back Then back event should be triggered`() {
//        //Given
//        setupConfigModelMocks()
//        setupViewModel()
//        //When
//        viewModel.onBackClicked()
//        //Then
//        verifyEvent(EarnRedeemEvents.OnBackClicked)
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with EARN When horizontal list is loaded Then size of the list should be correct`() {
//        //Given
//        mockDemContent(
//                3,
//                TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_FEATURED.mbox
//        )
//        mockkRewards(
//                defaultData<UserRewardsModel>().copy(
//                        availablePoints = 100
//                )
//        )
//        every {
//            contentResolver.getString(any())
//        } returns "Featured"
//
//        every {
//            contentResolver.getString(
//                    R.string.POINTS,
//                    "100"
//            )
//        } returns "100 Points"
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemButtons[0].title isEqualTo "Featured"
//        currentState.pointsText isEqualTo "100 Points"
//        currentState.earnRedeemButtons.size isEqualTo 9
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with REDEEM When horizontal list is loaded Then size of the list should be correct`() {
//        //Given
//        mockDemContent(
//                3,
//                TargetMbox.MyAccount.RedeemPoints.TARGET_KEY_REDEEM_POINTS_FEATURED.mbox
//        )
//        mockkRewards(
//                defaultData<UserRewardsModel>().copy(
//                        availablePoints = 100
//                )
//        )
//        every {
//            contentResolver.getString(any())
//        } returns "Featured"
//        every {
//            contentResolver.getString(
//                    R.string.POINTS,
//                    "100"
//            )
//        } returns "100 Points"
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemButtons[0].title isEqualTo "Featured"
//        currentState.pointsText isEqualTo "100 Points"
//        currentState.earnRedeemButtons.size isEqualTo 7
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with EARN When getTitleTabPosition is called Then position is returned correct`() {
//        //Given
//        mockDemContent(
//                3,
//                TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_FEATURED.mbox
//        )
//        mockkRewards(
//                defaultData<UserRewardsModel>().copy(
//                        availablePoints = 100
//                )
//        )
//        every {
//            contentResolver.getString(any())
//        } returns "Featured"
//
//        every {
//            contentResolver.getString(
//                    R.string.POINTS,
//                    "100"
//            )
//        } returns "100 Points"
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//        val position = viewModel.getTitleTabPosition(2, 2)
//
//        //Then
//        position.isEqualTo(0)
//    }
//
//    @Test
//    fun `Given viewmodel is initialized with EARN When getScrollPosition is called Then position is returned correct`() {
//        //Given
//        mockDemContent(
//                3,
//                TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_FEATURED.mbox
//        )
//        mockkRewards(
//                defaultData<UserRewardsModel>().copy(
//                        availablePoints = 100
//                )
//        )
//        every {
//            contentResolver.getString(any())
//        } returns "Featured"
//
//        every {
//            contentResolver.getString(
//                    R.string.POINTS,
//                    "100"
//            )
//        } returns "100 Points"
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//        val position = viewModel.getScrollPosition(1)
//
//        //Then
//        position.isEqualTo(3)
//    }
//
//    @Test
//    fun `GIVEN Wishlist properties mock data WHEN calling LowestRates LAR API and result returns success THEN verify Wishlist lane successfully created In Earn Page`() {
//        //Given
//        every {
//            contentResolver.getString(
//                    R.string.SEARCH_RATE_POINTS
//            )
//        } returns "Marriott Bonvoy Points"
//        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
//                defaultData<UserWishlistModel>().copy(
//                        wishlistList = defaultDataList<UserWishlist>(1) { _, obj ->
//                            obj.copy(
//                                    wishlistId = "wishlistId",
//                                    properties = listOf("marsha1", "marsha2", "marsha3")
//                            )
//                        }
//                )
//        )
//        every {
//            contentResolver.getString(
//                    R.string.EARN_REDEEM_WISHLIST_PROPERTY_POINTS_PER_STAY, any<String>()
//            )
//        } returns "1,40,000 Points / Stay"
//        coEvery { larRepository.findLowestRates(any()) } returns LoadingState.Success(
//                buildLARItems()
//        )
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getFromYourWishlistCarouselData() isEqualTo 3
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_WISHLIST_LANE_TITLE
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.HORIZONTAL_STANDARD_CARD
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha1"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.title isEqualTo "Property1"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.subTitle isEqualTo "1,40,000 Points / Stay"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha1.com"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha2"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.title isEqualTo "Property2"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.subTitle isEqualTo "1,40,000 Points / Stay"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha2.com"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha3"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.title isEqualTo "Property3"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.subTitle isEqualTo "1,40,000 Points / Stay"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha3.com"
//    }
//
//    @Test
//    fun `GIVEN Wishlist properties mock data WHEN calling LowestRates LAR API and result returns success with empty list THEN expect to call propertyInfo API and verify Wishlist lane successfully created In Earn Page`() {
//        //Given
//        every {
//            contentResolver.getString(
//                    R.string.SEARCH_RATE_POINTS
//            )
//        } returns "Marriott Bonvoy Points"
//        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
//                defaultData<UserWishlistModel>().copy(
//                        wishlistList = defaultDataList<UserWishlist>(1) { _, obj ->
//                            obj.copy(
//                                    wishlistId = "wishlistId",
//                                    properties = listOf("marsha1", "marsha2", "marsha3")
//                            )
//                        }
//                )
//        )
//        coEvery { larRepository.findLowestRates(any()) } returns LoadingState.Success(
//                emptyList()
//        )
//        every {
//            propertyRepository.getPropertyInformation(
//                    listOf("marsha1", "marsha2", "marsha3"), any(), any()
//            )
//        } returns mockModelStateSuccess(
//                buildPropertyItems()
//        )
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getFromYourWishlistCarouselData() isEqualTo 3
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_WISHLIST_LANE_TITLE
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.HORIZONTAL_STANDARD_CARD
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha1"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.title isEqualTo "Property1"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.subTitle isEqualTo ""
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha1.com"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha2"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.title isEqualTo "Property2"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.subTitle isEqualTo ""
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha2.com"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha3"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.title isEqualTo "Property3"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.subTitle isEqualTo ""
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha3.com"
//    }
//
//    @Test
//    fun `GIVEN more than 5 Wishlist properties mock data WHEN calling LowestRates LAR API and result returns success THEN verify Wishlist lane successfully created In Earn Page`() {
//        //Given
//        every {
//            contentResolver.getString(
//                    R.string.SEARCH_RATE_POINTS
//            )
//        } returns "Marriott Bonvoy Points"
//        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
//                defaultData<UserWishlistModel>().copy(
//                        wishlistList = defaultDataList<UserWishlist>(1) { _, obj ->
//                            obj.copy(
//                                    wishlistId = "wishlistId",
//                                    properties = listOf("marsha1", "marsha2", "marsha3", "marsha4", "marsha5", "marsha6")
//                            )
//                        }
//                )
//        )
//        every {
//            contentResolver.getString(
//                    R.string.EARN_REDEEM_WISHLIST_PROPERTY_POINTS_PER_STAY, any<String>()
//            )
//        } returns "1,40,000 Points / Stay"
//        coEvery { larRepository.findLowestRates(any()) } returns LoadingState.Success(
//                defaultDataList<LARItem>(size = 6) { _, obj ->
//                    obj.copy(
//                            property = defaultData<LARPropertyModel>().copy(
//                                    propertyCode = "marsha",
//                                    propertyName = "Property",
//                                    imageUrl = "https://marriott_cache&property_code=marsha.com"
//                            ),
//                            rates = defaultData<LARRateModel>().copy(
//                                    points = 120000
//                            ),
//                            distance = 6000.00
//                    )
//                }
//        )
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getFromYourWishlistCarouselData() isEqualTo 3
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_WISHLIST_LANE_TITLE
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.HORIZONTAL_STANDARD_CARD
//        (currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.size isEqualTo 5
//    }
//
//    @Test
//    fun `GIVEN Wishlist properties mock data WHEN calling LowestRates LAR API and result returns error THEN verify Wishlist lane successfully created In Earn Page`() {
//        //Given
//        every {
//            contentResolver.getString(
//                    R.string.SEARCH_RATE_POINTS
//            )
//        } returns "Marriott Bonvoy Points"
//        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
//                defaultData<UserWishlistModel>().copy(
//                        wishlistList = defaultDataList<UserWishlist>(1) { _, obj ->
//                            obj.copy(
//                                    wishlistId = "wishlistId",
//                                    properties = listOf("marsha1", "marsha2", "marsha3")
//                            )
//                        }
//                )
//        )
//        coEvery { larRepository.findLowestRates(any()) } returns LoadingState.Error()
//        every {
//            propertyRepository.getPropertyInformation(
//                    listOf("marsha1", "marsha2", "marsha3"), any(), any()
//            )
//        } returns mockModelStateSuccess(
//                buildPropertyItems()
//        )
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getFromYourWishlistCarouselData() isEqualTo 3
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_WISHLIST_LANE_TITLE
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.HORIZONTAL_STANDARD_CARD
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha1"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.title isEqualTo "Property1"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.subTitle isEqualTo ""
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(0) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha1.com"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha2"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.title isEqualTo "Property2"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.subTitle isEqualTo ""
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(1) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha2.com"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.propertyCode isEqualTo "marsha3"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.title isEqualTo "Property3"
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.subTitle isEqualTo ""
//        ((currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.get(2) as? HorizontalStandardCardItem)?.imageUrl isEqualTo "https://marriott_cache&property_code=marsha3.com"
//    }
//
//    @Test
//    fun `GIVEN more than 5 Wishlist properties mock data WHEN calling LowestRates LAR API and result returns error THEN verify Wishlist lane successfully created In Earn Page`() {
//        //Given
//        every {
//            contentResolver.getString(
//                    R.string.SEARCH_RATE_POINTS
//            )
//        } returns "Marriott Bonvoy Points"
//        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
//                defaultData<UserWishlistModel>().copy(
//                        wishlistList = defaultDataList<UserWishlist>(1) { _, obj ->
//                            obj.copy(
//                                    wishlistId = "wishlistId",
//                                    properties = listOf("marsha1", "marsha2", "marsha3", "marsha4", "marsha5", "marsha6")
//                            )
//                        }
//                )
//        )
//        coEvery { larRepository.findLowestRates(any()) } returns LoadingState.Error()
//        every {
//            propertyRepository.getPropertyInformation(
//                    listOf("marsha1", "marsha2", "marsha3", "marsha4", "marsha5", "marsha6"), any(), any()
//            )
//        } returns mockModelStateSuccess(
//                defaultDataList<PropertyInfoModel>(size = 6) { _, obj ->
//                    obj.copy(
//                            propertyCode = "marsha",
//                            localizedPropertyName = "",
//                            propertyName = "Property",
//                            primaryImageModel = buildImageUrl("marsha")
//                    )
//                }
//        )
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getFromYourWishlistCarouselData() isEqualTo 3
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.dividerVisibility isEqualTo false
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerText isEqualTo R.string.EARN_REDEEM_WISHLIST_LANE_TITLE
//        (currentState.earnRedeemListItems[2] as? EarnRedeemHeaderTileItem)?.headerTextStyleType isEqualTo HeaderTextStyleType.SUBTITLE_SMALL
//        (currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.tileItemType isEqualTo CarouselBaseTileListItem.TileItemType.HORIZONTAL_STANDARD_CARD
//        (currentState.earnRedeemListItems[3] as? CarouselBaseTileListItem)?.carouselTileList?.size isEqualTo 5
//    }
//
//    @Test
//    fun `GIVEN Wishlist properties mock data WHEN Wishlist propertyIds are empty THEN expect Wishlist lane not being added to current state and it should be hidden`() {
//        //Given
//        every {
//            contentResolver.getString(
//                    R.string.SEARCH_RATE_POINTS
//            )
//        } returns "Marriott Bonvoy Points"
//        every { wishlistRepository.userWishlist } returns mockCustomerModelStateSuccess(
//                defaultData<UserWishlistModel>().copy(
//                        wishlistList = defaultDataList<UserWishlist>(1) { _, obj ->
//                            obj.copy(
//                                    wishlistId = "wishlistId",
//                                    properties = emptyList()
//                            )
//                        }
//                )
//        )
//        setupViewModel()
//
//        //When
//        viewModel.updateEarnRedeemState(R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS)
//        viewModel.buildInitialState()
//        viewModel.loadEarnRedeem()
//
//        //Then
//        currentState.earnRedeemModelState.getFromYourWishlistCarouselData() isEqualTo 3
//        currentState.earnRedeemListItems[1] isNotInstanceOf EarnRedeemHeaderTileItem::class.java
//    }
//
//    private fun mockkRewardsMoreSection() {
//        mockkObject(MainApplication)
//        every { MainApplication.instance } returns mainApplication
//        coEvery {
//            demContentRepository.fetchDynamicContent(
//                    targetKey = any(),
//                    cachePolicy = any(),
//                    targetExpPolicy = any()
//            )
//        } returns flowOf(
//                LoadingState.Success(listOf(defaultData<DEMModel>()))
//        )
//        every { authManager.customerIdOrEmpty } returns "id"
//        every {
//            userRepository.rewards.observeUser()
//        } returns flowOf(LoadingState.Success(defaultData<UserRewardsModel>()))
//    }
//
//    private fun setupConfigModelMocks(key: String = "") {
//        val configModel = defaultData<ConfigModel>().copy(
//                primaryKey = key
//        )
//        coEvery { configRepository.config() } returns flowOf(configModel)
//        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns key
//    }
//
//    private fun mockkRewards(rewardsModel: UserRewardsModel? = null) {
//        every { authManager.customerIdOrEmpty } returns "id"
//        if (rewardsModel == null) {
//            every {
//                userRepository.rewards.observeUser()
//            } returns flowOf(LoadingState.Success(defaultData<UserRewardsModel>()))
//        } else {
//            every {
//                userRepository.rewards.observeUser()
//            } returns flowOf(LoadingState.Success(rewardsModel))
//        }
//    }
//
//    private fun mockDemContent(
//            size: Int,
//            mBox: String = TargetMbox.MyAccount.EarnPoints.TARGET_KEY_EARN_POINTS_FEATURED.mbox
//    ) {
//        coEvery {
//            demContentRepository.fetchDynamicContent(
//                    targetKey = any()
//            )
//        } returns flowOf(
//                LoadingState.Success(
//                        ArrayList<DEMModel>(
//                                listOf(
//                                        defaultData<DEMModel>().copy(
//                                                adobeTargetKey = mBox,
//                                                demContentList = defaultDataList<DEMContent>(
//                                                        size
//                                                ) { _, model ->
//                                                    model.copy(
//                                                            headLineText = "headlineText",
//                                                            destinationUrl = "destinationUrl",
//                                                            adobeTargetKey = mBox
//                                                    )
//
//                                                }.toMutableList()
//                                        )
//                                )
//                        )
//                )
//        )
//    }
//
//    private fun setupConfigModelForGenericMobileAppLnkMocks(key: String = "") {
//        val configModel = defaultData<ConfigModel>().copy(
//                primaryKey = key
//        )
//        coEvery { configRepository.config() } returns flowOf(configModel)
//        every { configModel.getGenericMobileNativeAppLink(any(), any()) } returns key
//    }
//
//    private fun mockUserInfoModel(countryCode: String = "US") {
//        every { userRepository.userInfo } returns mockCustomerModelStateSuccess(
//                defaultData<UserInfoModel>().copy(
//                        addresses = defaultDataList<UserAddressModel>(1) { _, obj ->
//                            obj.copy(
//                                    city = "Test",
//                                    countryCode = countryCode,
//                                    country = "Test"
//                            )
//                        }
//                )
//        )
//    }
//
//    private fun buildQuickActionHorizontal(tile: String, subTitle: String) =
//            QuickActionHorizontalGenericItem(
//                    title = tile,
//                    subTitle = subTitle,
//                    imageUrl = "https://cache.marriott.com/content/dam/marriott-renditions/PBHPR/pbhpr-room-3749-hor-clsc.jpg?fit=around%7C1500%3A1000",
//                    actions = viewModel
//            )
//
//    private fun buildLARItems() = listOf(
//            defaultData<LARItem>().copy(
//                    property = defaultData<LARPropertyModel>().copy(
//                            propertyCode = "marsha1",
//                            propertyName = "Property1",
//                            imageUrl = "https://marriott_cache&property_code=marsha1.com"
//                    ),
//                    rates = defaultData<LARRateModel>().copy(
//                            points = 120000
//                    ),
//                    distance = 6000.00
//            ),
//            defaultData<LARItem>().copy(
//                    property = defaultData<LARPropertyModel>().copy(
//                            propertyCode = "marsha2",
//                            propertyName = "Property2",
//                            imageUrl = "https://marriott_cache&property_code=marsha2.com"
//                    ),
//                    rates = defaultData<LARRateModel>().copy(
//                            points = 140000
//                    ),
//                    distance = 7000.00
//            ),
//            defaultData<LARItem>().copy(
//                    property = defaultData<LARPropertyModel>().copy(
//                            propertyCode = "marsha3",
//                            propertyName = "Property3",
//                            imageUrl = "https://marriott_cache&property_code=marsha3.com"
//                    ),
//                    rates = defaultData<LARRateModel>().copy(
//                            points = 160000
//                    ),
//                    distance = 8000.00
//            ),
//    )
//
//    private fun buildPropertyItems() = listOf(
//            defaultData<PropertyInfoModel>().copy(
//                    propertyCode = "marsha1",
//                    localizedPropertyName = "",
//                    propertyName = "Property1",
//                    primaryImageModel = buildImageUrl("marsha1")
//            ),
//            defaultData<PropertyInfoModel>().copy(
//                    propertyCode = "marsha2",
//                    localizedPropertyName = "",
//                    propertyName = "Property2",
//                    primaryImageModel = buildImageUrl("marsha2")
//            ),
//            defaultData<PropertyInfoModel>().copy(
//                    propertyCode = "marsha3",
//                    localizedPropertyName = "",
//                    propertyName = "Property3",
//                    primaryImageModel = buildImageUrl("marsha3")
//            )
//    )
//
//    private fun buildImageUrl(marshaCode: String) =
//            defaultData<ImageModel>().copy(
//                    imageUrl = "https://marriott_cache&property_code=$marshaCode.com"
//            )
}
