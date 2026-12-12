package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model

import android.content.res.Resources
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.network.services.config.response.ContentResponse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.LARItem
import com.marriott.mrt.v10.core.persistence.models.lowest_available_rate.toLARPropertyModel
import com.marriott.mrt.v10.core.persistence.models.search.AreaModel
import com.marriott.mrt.v10.core.persistence.models.search.CategoryModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.persistence.models.user.MyProgramPartners
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserWishlistModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.DINING_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.EARN_CREDIT_CARD_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.EARN_EXPERIENCE_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.EARN_MORE_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.EARN_SHOPPING_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.EARN_STAYS_EXPERIENCES_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.EARN_TRAVEL_MORE_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.EARN_TRAVEL_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.FEATURED_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.QUICK_WAY_TO_EARN_REWARDS_IN_REACH_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_EXPERIENCE_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_MORE_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_SHOPPING_MORE_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_SHOPPING_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_STAYS_EXPERIENCES_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_STAYS_WISHLIST_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_TRANSFER_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_TRAVEL_MORE_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.REDEEM_TRAVEL_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.STAYS_HERO_CAROUSEL_POSITION
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox.Companion.TRANSFER_POINTS_TO_EARN_POSITION
import com.marriott.mrt.v10.core.repositories.earn_redeem.EarnRedeemRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.lowest_available_rate.LARRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.EarnRedeemUtils
import com.marriott.mrt.v10.core.util.EarnRedeemUtils.getBannerText
import com.marriott.mrt.v10.core.util.EarnRedeemUtils.getLocalizedTextWithJsonKey
import com.marriott.mrt.v10.core.util.EarnRedeemUtils.mapJsonStringToResId
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getEarnStaysTileItemBannerBackgroundResId
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_POINTS
import com.marriott.mrt.v10.features.common.quick_action_horizontal_item.QuickActionHorizontalAction
import com.marriott.mrt.v10.features.common.quick_action_horizontal_item.QuickActionHorizontalGenericItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.EarnRedeemHeaderTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.EarnRedeemQuickWaysToEarnRewardsInReachTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.EarnRedeemStaysTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.EarnRedeemTransferPointsFooterTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.EarnRedeemTransferPointsFooterTileItemActions
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.EarnRedeemTransferTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.HeaderTextStyleType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.adapter.RedeemShoppingMoreTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_stay.model.EarnRedeemInfoType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemBasicTileItemData
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemHeaderData
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemStaysHeroItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.RedeemMoreShoppingItemData
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.RedeemPointsModel
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.adapter_model.EarnRedeemMoreMenuTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.adapter_model.EarnRedeemVerticalSmallCardTileAction
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.adapter_model.EarnRedeemVerticalSmallCardTileItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.CircularHorizontalActionItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.HorizontalStandardCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.HorizontalStandardCardItemActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.LayeredStandardCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem.TileItemType
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.NativePlacementInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toCircularHorizontalActionItems
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toLayeredStandardCardItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toLayeredStandardCardItems
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toVerticalStandardPartnerImageCardItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject

@Deprecated(
        "As Earn and Redeem points are Global app feature, not applicable for China APP, " +
                "so all earn/redeem points relevant mbox are removed in CN adobe workspace. " +
                "seems all classes under earn_redeem_pages could be deleted , mark as Deprecated firstly"
)
@HiltViewModel
class EarnRedeemViewModel @Inject constructor(
        private val userRepository: UserRepository,
        wishlistRepository: WishlistRepository,
        private val larRepository: LARRepository,
        private val propertyRepository: PropertyRepository,
        private val authManager: AuthManager,
        private val contentResolver: MRTContentResolver,
        private val earnRedeemAnalytics: EarnRedeemAnalytics,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val bookingRepository: BookingRepository,
        private val earnRedeemRepository: EarnRedeemRepository
) : MarriottBaseViewModel<EarnRedeemState, EarnRedeemEvents>(
        baseAnalytics = earnRedeemAnalytics
),
    CarouselBaseTileActions,
    QuickActionHorizontalAction,
    EarnRedeemVerticalSmallCardTileAction,
    HorizontalStandardCardItemActions,
    EarnRedeemTransferPointsFooterTileItemActions,
    WishListInfoActions by WishListInfoActionImpl(
            wishlistRepository,
            userRepository,
            contentResolver,
            featureFlagRepository
    ) {

    private val displayMap: MutableMap<Int, List<GenericItem>> = LinkedHashMap()
    private val earnRedeemHeaderItems: MutableList<EarnRedeemHeaderData> = ArrayList()
    private var userRewardsModel: UserRewardsModel? = null
    private var userInfoModel: UserInfoModel? = null
    private val configData = configRepository.config()
    private var configModel: ConfigModel? = null
    private var programPartner: MyProgramPartners? = null
    private var titlePositionMap: MutableMap<Int, Int> =
            mutableMapOf() // This map as recyclerview index as key and title tab index as value
    private var isMGPLocationSearchRedesignEnabled: Boolean =
            FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN.defaultValueAsBoolean
    private var showBannerUIFeatureFlag: Boolean =
            FeatureFlagEntry.MARRIOTT_PLATFORM_BANNER_UI.defaultValueAsBoolean
    private var isWishlistFeatureFlagOn: Boolean =
            FeatureFlagEntry.MRT_WISHLIST_FEATURE.defaultValueAsBoolean
    private val wishlistInfoActions: WishListInfoActions by lazy {
        this@EarnRedeemViewModel
    }
    private var pageType = EarnRedeemType.NONE

    companion object {
        private const val TEN_PERCENT_OPACITY_ALPHA_VALUE = 26 //Decimal value of 1A
        private const val TOTAL_HOTEL_BRANDS = 30
        private const val TOTAL_GLOBAL_PROPERTIES = 10000
        private const val PROPERTIES_MAX_LENGTH = 5
        private const val WISHLIST_OFFER_COUNT = 3
        private const val NUM_OF_DAYS = 1
    }

    init {
        viewModelScope.launch {
            configModel = configData.firstOrNull()
        }

        viewModelScope.launch {
            // Subject to change just wanted to please detekt for now
            userRewardsModel = userRepository.rewards
                    .observeUser()
                    .filterSignedIn(authManager)
                    .filterSuccessfulValues().firstOrNull()
            updateState {
                copy(
                        pointsText = contentResolver.getString(
                                R.string.POINTS,
                                NumberFormat.getInstance(Locale.getDefault())
                                        .format(userRewardsModel?.availablePoints?.toLong())
                        )
                )
            }
        }

        viewModelScope.launch {
            programPartner = userRepository.programPartners
                    .observeUser()
                    .filterSignedIn(authManager)
                    .firstOrNull()?.value()
        }

        viewModelScope.launch {
            userInfoModel = userRepository.userInfo
                    .observeUser()
                    .filterSignedIn(authManager)
                    .firstOrNull()?.value()
        }

        viewModelScope.launch {
            isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
            )
            showBannerUIFeatureFlag = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MARRIOTT_PLATFORM_BANNER_UI
            )
            isWishlistFeatureFlagOn = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_FEATURE
            )
        }
    }

    override fun buildInitialState() = EarnRedeemState()

    override fun onViewAllClicked(tileItemType: TileItemType) {
        //not used in EarnRedeemViewModel
    }

    override fun onTileClicked(item: GenericItem) {
        val quickWaysToEarnItem = item as? QuickActionHorizontalGenericItem
        quickWaysToEarnItem?.let {
            if (currentState.earnRedeemPointsModel is EarnPointsModel) {
                handleQuickWaysToEarnItems(it.title)
            } else {
                handleRewardsWithInReachItems(it.title)
            }
        }
    }

    override fun onEarnRedeemVerticalSmallCardItemClicked(item: GenericItem) {
        val cardItem = item as EarnRedeemVerticalSmallCardTileItem
        when (cardItem.title) {
            contentResolver.getString(R.string.EARN_MILES_TO_POINTS_TITLE) -> {
                earnRedeemAnalytics.trackMoreTravelItemClick(R.string.EARN_MILES_TO_POINTS_TITLE)
                sendToWebEvent(ConfigModelKeys.KEY_EARN_MILES_TO_POINTS)
            }

            contentResolver.getString(R.string.EARN_CRUISE_WITH_POINTS_TITLE) -> {
                earnRedeemAnalytics.trackMoreTravelItemClick(
                        title = R.string.EARN_CRUISE_WITH_POINTS_TITLE,
                        isEarnPage = currentState.earnRedeemPointsModel == EarnPointsModel
                )
                if (currentState.earnRedeemPointsModel == EarnPointsModel) {
                    ConfigModelKeys.KEY_EARN_CRUISE_WITH_POINTS.processUrl()
                } else {
                    ConfigModelKeys.KEY_REDEEM_CRUISE_WITH_POINTS.processUrl()
                }
            }

            contentResolver.getString(R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE) -> {
                earnRedeemAnalytics.trackMoreTravelItemClick(
                        R.string.EARN_VACATIONS_BY_MARRIOTT_TITLE
                )
                ConfigModelKeys.KEY_EARN_VACATIONS_BY_POINTS.processUrl()
            }

            contentResolver.getString(R.string.REDEEM_TRAVEL_MORE_TSA_TITLE) -> {
                earnRedeemAnalytics.trackMoreTravelItemClick(
                        title = R.string.REDEEM_TRAVEL_MORE_TSA_TITLE
                )
                ConfigModelKeys.KEY_REDEEM_TSA_PRE_CHECK.processUrl()
            }
        }
    }

    override fun onHorizontalStandardCardItemClicked(propertyCode: String) {
        earnRedeemAnalytics.trackWishlistPropertyCardClick(marshaCode = propertyCode)
        sendEvent(EarnRedeemEvents.NavigateToHotelDetails(propertyCode))
    }

    override fun onHorizontalStandardCardItemHeartIconClicked(
            propertyCode: String,
            imageUrl: String
    ) {
        viewModelScope.launch {
            earnRedeemAnalytics.trackWishlistPropertyHeartClick(marshaCode = propertyCode)
            when (val result = addPropertyToWishlist(propertyCode)) {
                is WishListActionResult.LaunchBottomSheet -> sendEvent(
                        EarnRedeemEvents.NavigateToCreateWishList(
                                propertyCode,
                                result.viewMode,
                                false
                        )
                )

                is WishListActionResult.Complete -> sendEvent(
                        EarnRedeemEvents.DisplayConfirmationMessage(
                                result.message,
                                propertyCode,
                                imageUrl.getOrDefault()
                        )
                )
            }
        }
    }

    override fun onAirlineTransferPartnersItemClicked() {
        when (currentState.earnRedeemPointsModel) {
            is EarnPointsModel -> handleEarnAirlineTransferPartnerAnalytics()

            is RedeemPointsModel -> sendToWebEvent(
                    ConfigModelKeys.KEY_REDEEM_POINTS_TO_MILES_URL
            )

            else -> {
                //no-op
            }
        }
    }

    /**
     *  This function sets/updates EarnRedeemState in the ViewModel
     *  @param pageType is an enum of type EarnRedeemType
     */
    fun updateEarnRedeemState(pageType: EarnRedeemType) {
        this.pageType = pageType
        setUpAnalytics(pageType)
        val earnRedeemPointsModel = if (pageType == EarnRedeemType.EARN_POINTS) {
            EarnPointsModel
        } else {
            RedeemPointsModel
        }

        val titleResId = if (pageType == EarnRedeemType.EARN_POINTS) {
            R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS
        } else {
            R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS
        }

        updateState {
            copy(
                    titleResId = titleResId,
                    earnRedeemPointsModel = earnRedeemPointsModel,
                    earnRedeemListItems = inflateSkeletonLoader()
            )
        }
    }

    /**
     *  Function to handle back button click on EarnRedeemPage
     */
    fun onBackClicked() {
        sendEvent(EarnRedeemEvents.OnBackClicked)
    }

    /**
     *  This function is the main entry point for loading both DME and non DME lanes.
     */
    fun loadEarnRedeem() {
        earnRedeemHeaderItems.clear()
        viewModelScope.launch {
            currentState.earnRedeemPointsModel?.let {
                earnRedeemRepository.getTargetMBoxData(it)
                        .filterTerminalValues()
                        .first()
                        .let { response ->
                            if (response.isSuccess) {
                                if (response.value().isNullOrEmpty().not()) {
                                    onFetchDemContentSuccess(
                                            response.value()
                                    )
                                } else {
                                    // MBox response is successful but value is invalid
                                    loadNativeLanesWithRemoteData()
                                }
                            } else if (response.isError) {
                                /* Featured Quick Ways to Earn (for Earn)
                                 * Featured Rewards Within Reach (for Redeem)
                                 * More Travel section (for both Earn and Redeem)
                                 * More Shopping lane (only for Redeem)
                                 */
                                loadNativeLanesWithRemoteData()
                            }
                        }
                /* Stays Hero Section (for both Earn and Redeem)
                 * Stays Experiences Section (only for Earn)
                 * Wishlist lane (only for Redeem)
                 * More section (both for Earn and Redeem)
                 */
                loadNativeLanesWithStaticData()
            }
        }
    }

    /**
     *  This function returns position/index of title tab
     *
     *  @param firstVisibleItemPosition first item visible in RV
     *  @param lastVisibleItemPosition last item visible in RV
     *  @return title position to set as selected
     */
    fun getTitleTabPosition(firstVisibleItemPosition: Int, lastVisibleItemPosition: Int): Int {
        var titlePosition = titlePositionMap[firstVisibleItemPosition]

        if (lastVisibleItemPosition == currentState.earnRedeemListItems.size - 1) {
            titlePosition = titlePositionMap[lastVisibleItemPosition]
        }
        return titlePosition ?: 0
    }

    /**
     *  This function returns recyclerview item position/index when title tab is clicked
     *
     *  @param position title tab position
     *  @return recyclerview item position
     */
    fun getScrollPosition(position: Int): Int {
        return titlePositionMap.filter { it.value == position }.keys.firstOrNull() ?: 0
    }

    private fun setUpAnalytics(pageType: EarnRedeemType) {
        when (pageType) {
            EarnRedeemType.EARN_POINTS -> {
                earnRedeemAnalytics.setPageName(EarnRedeemAnalytics.PAGE_NAME_EARN)
            }

            EarnRedeemType.REDEEM_POINTS -> {
                earnRedeemAnalytics.setPageName(EarnRedeemAnalytics.PAGE_NAME_REDEEM)
            }

            else -> {
                // Make Detekt happy
            }
        }
    }

    private fun loadNativeLanesWithStaticData() {
        buildStaysHeroSection()
        buildStaysExperiencesSection()
        if (currentState.earnRedeemPointsModel is RedeemPointsModel) {
            loadWishlistLane()
        }
        loadMoreSection()
    }

    /**
     * Will continue with build calls (e.g. List<DEMContent>.buildFeaturedLane() for lanes that
     * have both static and MBox content, to have the header portion displayed if MBox
     * response is invalid. CarouselBaseTileListItem includes header layout,which will be shown
     * as usual either with both MBox and static content or only static content
     */
    private fun loadNativeLanesWithRemoteData(validMBoxResponse: Boolean = false) {
        if (!validMBoxResponse) {
            if (currentState.earnRedeemPointsModel is EarnPointsModel) {
                loadEarnFeaturedLane()
                loadEarnTravelLane()
            } else {
                loadRedeemFeaturedLane()
                loadRedeemTravelLane()
                loadRedeemShoppingLane()
            }
        }
        loadNativeMoreTravelLane()
        if (currentState.earnRedeemPointsModel is RedeemPointsModel) {
            loadNativeRedeemMoreShoppingLane()
        }
    }

    /**
     *  Load Quick Ways to EarnPoints or Rewards Within Reach content.
     *  @param validMBoxResponse - true if featured MBox response is received and valid otherwise false
     */
    private fun loadNativeQuickWaysToEarnOrRewardsWithinReachLane(
            validMBoxResponse: Boolean = true
    ) {
        viewModelScope.launch {
            val earnRedeemConfigModel = configData.first().earnRedeemConfigModel
            currentState.earnRedeemPointsModel?.let { earnRedeemPointsModel ->
                val earnRedeemData = earnRedeemRepository.getQuickEarnOrRewardsInReachData(
                        earnRedeemPointsModel,
                        earnRedeemConfigModel,
                        isUSMember()
                )
                val earnRedeemWithPartnerPointsData = EarnRedeemUtils.getUpdatedQuickWaysToEarnOrRewardsWithInReachData(
                        contentResolver,
                        earnRedeemData
                )
                earnRedeemWithPartnerPointsData.takeIf { it.isNotEmpty() }?.let {
                    val laneTitle = if (currentState.earnRedeemPointsModel is EarnPointsModel) {
                        contentResolver.getString(
                                R.string.EARN_REDEEM_FEATURED_QUICK_WAYS_TO_EARN_TITLE
                        )
                    } else {
                        contentResolver.getString(R.string.EARN_REDEEM_REWARDS_WITHIN_REACH_TITLE)
                    }
                    var headerItem: EarnRedeemHeaderTileItem? = null
                    // if MBox response is successful, use EarnRedeemHeaderTileItem to set title
                    // to Featured lane's sub sections that show static content "Quick Ways to Earn"
                    // or "Rewards Within Reach"
                    if (validMBoxResponse) {
                        headerItem = EarnRedeemHeaderTileItem(
                                headerTextStyleType = HeaderTextStyleType.SUBTITLE_SMALL,
                                title = laneTitle,
                                position = FEATURED_POSITION
                        )
                    }

                    val carouselItem = EarnRedeemQuickWaysToEarnRewardsInReachTileItem(
                            tileItems = getShuffledQuickActionHorizontalItems(
                                    quickActionItems = it
                            )
                    )
                    val itemsToStage = mutableListOf<GenericItem>()
                    headerItem?.let { item ->
                        itemsToStage.add(item)
                    }
                    itemsToStage.add(carouselItem)
                    stageItemForDisplay(
                            key = QUICK_WAY_TO_EARN_REWARDS_IN_REACH_POSITION,
                            items = itemsToStage.toList()
                    )
                }
            }
        }
    }

    /**
     *All items in the content lane will be randomly shuffled on initiation of the viewmodel.
     */
    private fun getShuffledQuickActionHorizontalItems(
            quickActionItems: List<EarnRedeemBasicTileItemData>
    ) = quickActionItems.map { tileItemData ->
        QuickActionHorizontalGenericItem(
                title = tileItemData.title ?: "",
                subTitle = tileItemData.subTitle ?: "",
                imageUrl = tileItemData.imageUrl.getOrDefault(),
                actions = this@EarnRedeemViewModel
        )
    }.shuffled()

    private fun loadNativeMoreTravelLane() = viewModelScope.launch {
        // Redeem Travel more should be shown to only US members
        if (currentState.earnRedeemPointsModel is RedeemPointsModel) {
            if (!isUSMember()) {
                return@launch
            }
        }

        var moreTravelData =
                currentState.earnRedeemPointsModel?.let {
                    earnRedeemRepository.getMoreTravelData(
                            it
                    )
                }

        // "Cruise with Points" item must be shown to US member only
        if (!isUSMember() && currentState.earnRedeemPointsModel is EarnPointsModel) {
            moreTravelData =
                    moreTravelData?.filterNot { it.title == R.string.EARN_CRUISE_WITH_POINTS_TITLE }
        }

        moreTravelData?.takeIf { it.isNotEmpty() }?.let { data ->
            val laneItemPosition = if (currentState.earnRedeemPointsModel is EarnPointsModel) {
                EARN_TRAVEL_MORE_POSITION
            } else {
                REDEEM_TRAVEL_MORE_POSITION
            }

            val headerPosition = if (currentState.earnRedeemPointsModel is EarnPointsModel) {
                EARN_TRAVEL_POSITION
            } else {
                REDEEM_TRAVEL_POSITION
            }

            val carouselItem = CarouselBaseTileListItem(
                    position = headerPosition,
                    tileItemType = TileItemType.VERTICAL_SMALL_CARD,
                    carouselTileList = data.mapIndexed { index, moreTravelItem ->
                        EarnRedeemVerticalSmallCardTileItem(
                                title = contentResolver.getString(moreTravelItem.title),
                                subTitle = contentResolver.getString(moreTravelItem.subtitle),
                                itemIndex = index,
                                imageUrl = moreTravelItem.imageUrl,
                                tileDescription = contentResolver.getString(moreTravelItem.title),
                                action = this@EarnRedeemViewModel
                        )
                    },
                    isViewAllCarouselHeader = false,
                    contentResolver = contentResolver
            )

            stageItemForDisplay(
                    key = laneItemPosition,
                    items = listOf(carouselItem)
            )
        }
    }

    private fun loadNativeRedeemMoreShoppingLane() = viewModelScope.launch {
        val rewardLevelColorCode = userRewardsModel?.currentLevelType.findRewardLevelColorByCode()
        val moreShoppingData =
                currentState.earnRedeemPointsModel?.let {
                    earnRedeemRepository.getMoreShoppingData(
                            it,
                            rewardLevelColorCode,
                            isUSMember()
                    )
                }
        moreShoppingData?.takeIf { it.isNotEmpty() }?.let { data ->
            val redeemShoppingMoreTileItem = RedeemShoppingMoreTileItem(
                    position = REDEEM_SHOPPING_POSITION,
                    redeemShoppingMoreTiles = data.toRedeemShoppingMoreCircularHorizontalActionItems(
                            contentResolver
                    ) { baseDEMTileItem ->
                        handleShoppingMoreAnalytics(baseDEMTileItem.headlineText)
                        baseDEMTileItem.navigateToWeb()
                    }
            )
            stageItemForDisplay(
                    key = REDEEM_SHOPPING_MORE_POSITION,
                    items = listOf(redeemShoppingMoreTileItem)
            )
        }
    }

    private fun handleShoppingMoreAnalytics(headlineText: String?) {
        if (headlineText == contentResolver.getString(
                    R.string.REDEEM_SHOPPING_SHOP_WITH_POINTS_TITLE
            )
        ) {
            earnRedeemAnalytics.trackRedeemPageShopWithPointsClick()
        } else if (headlineText == contentResolver.getString(
                    R.string.REDEEM_SHOPPING_GIFT_CARDS_TITLE
            )
        ) {
            earnRedeemAnalytics.trackRedeemPageGiftCardsClick()
        }
    }

    private fun loadMoreSection() = viewModelScope.launch {
        val moreSectionData =
                currentState.earnRedeemPointsModel?.let {
                    earnRedeemRepository.getMoreSectionData(
                            it
                    )
                }
        val position = if (currentState.earnRedeemPointsModel is EarnPointsModel) {
            EARN_MORE_POSITION
        } else {
            REDEEM_MORE_POSITION
        }

        val moreItems = moreSectionData?.map { item ->
            EarnRedeemMoreMenuTileItem(
                    position = position,
                    category = contentResolver.getString(R.string.EARN_REDEEM_MORE_LANE_TITLE),
                    categoryTitle = item.titleResId.getOrDefault(),
                    menuTitle = item.subTitleResId.getOrDefault(),
                    menuStartIcon = item.iconResId.getOrDefault(),
                    isDividerVisible = item.isDividerVisible.getOrDefault(),
                    isHeaderDividerVisible = item.isHeaderDividerVisible.getOrDefault(),
            ) {
                earnRedeemAnalytics.trackEarnPageMoreSectionMenuItemClick(it.menuTitle)

                when (it.menuTitle) {
                    R.string.EARN_REDEEM_BUY_POINTS_TITLE -> {
                        sendToWebEvent(ContentResponse.KEY_LINK_POINTS_PROGRAM_BUY_POINTS)
                    }

                    R.string.EARN_REDEEM_GIFT_POINTS_TITLE -> {
                        sendToWebEvent(ContentResponse.KEY_LINK_POINTS_PROGRAM_GIFT_POINTS)
                    }

                    R.string.EARN_REDEEM_MULTIPLY_POINTS_TITLE -> {
                        sendToWebEvent(ContentResponse.KEY_LINK_POINTS_PROGRAM_MULTIPLY_POINTS)
                    }

                    R.string.EARN_REDEEM_SHARE_POINTS_TITLE -> {
                        sendToWebEvent(ContentResponse.KEY_LINK_REDEEM_POINTS_TRANSFER_POINTS_URL)
                    }

                    R.string.EARN_REDEEM_DONATE_POINTS_TITLE -> {
                        sendToWebEvent(ContentResponse.KEY_LINK_REDEEM_POINTS_SHARE_DONATE_URL)
                    }
                }
            }
        }
        moreItems?.let {
            addItemToHeader(
                    position,
                    contentResolver.getString(R.string.EARN_REDEEM_MORE_LANE_TITLE)
            )
            stageItemForDisplay(position, it)
        }
    }

    private fun loadWishlistLane() = viewModelScope.launch {
        earnRedeemRepository.getWishListData().filterTerminalValues()
                .filterSignedIn(authManager).collectLatest { wishlistLoadingState ->

                    if (wishlistLoadingState.isSuccess) {
                        onLoadWishlistSuccess(wishlistLoadingState)
                    }
                }
    }

    private suspend fun loadWishlistLaneHelper(position: Int, propertyIds: List<String>) {
        when (val response = getLARForPropertyIds(propertyIds)) {
            is LoadingState.Success -> {
                onLARSuccess(position = position, propertyIds = propertyIds, response = response)
            }

            is LoadingState.Error -> {
                onLARError(position = position, propertyIds = propertyIds)
            }

            else -> {
                // no-op
            }
        }
    }

    private suspend fun getLARForPropertyIds(
            propertyIds: List<String>
    ): LoadingState<List<LARItem>> {
        val searchModel = SearchModel(
                area = AreaModel(
                        category = CategoryModel(
                                propertyIds = propertyIds
                        )
                ),
                startDate = DateUtils.getTodayCalendar().timeInMillis,
                endDate = DateUtils.getDayFromToday(NUM_OF_DAYS).timeInMillis,
                rateNameCodes = listOf(
                        Pair(
                                contentResolver.getString(
                                        R.string.SEARCH_RATE_POINTS
                                ),
                                CODE_POINTS
                        )
                )
        )

        /**
         * To show the points redemption value for the property on the card
         * by making a LAR call for points/1 nights stay
         * payload [SearchModel]
         */
        return larRepository.findLowestRates(searchModel)
    }

    private suspend fun onLARSuccess(
            position: Int,
            propertyIds: List<String>,
            response: LoadingState<List<LARItem>>
    ) {
        /**
         * If the LAR API call returns empty array then in else part calling
         * PropertyInfo API call to show the wishlist lane.
         */
        val larItems = if (response.successValue()?.isNotEmpty() == true) {
            response.successValue()
        } else {
            buildWishlistLARItems(propertyIds)
        }
        buildWishlistLane(
                position = position,
                larItems = larItems
        )
    }

    private suspend fun onLARError(position: Int, propertyIds: List<String>) {
        val larItems = buildWishlistLARItems(propertyIds)
        buildWishlistLane(
                position = position,
                larItems = larItems
        )
    }

    private suspend fun onLoadWishlistSuccess(
            wishlistLoadingState: LoadingState<UserWishlistModel>
    ) {
        val wishListPropertyIds = mutableListOf<String>()

        wishlistLoadingState.value()?.wishlistList?.forEach { userWishList ->
            wishListPropertyIds.addAll(userWishList.properties.orEmpty())
        }

        val distinctWishlistPropertyIds =
                wishListPropertyIds.distinct().let { propertyIds ->
                    if (propertyIds.size >= PROPERTIES_MAX_LENGTH) {
                        // Randomize the list if properties length greater than 5
                        propertyIds.shuffled().take(PROPERTIES_MAX_LENGTH)
                    } else {
                        propertyIds
                    }
                }

        if (distinctWishlistPropertyIds.isNotEmpty()) {
            loadWishlistLaneHelper(
                    REDEEM_STAYS_WISHLIST_POSITION,
                    distinctWishlistPropertyIds
            )
        } else {
            displayMap.remove(REDEEM_STAYS_WISHLIST_POSITION)
            updateTiles()
        }
    }

    private fun buildStaysHeroSection() {
        val staysHeroDetails =
                currentState.earnRedeemPointsModel?.let {
                    earnRedeemRepository.getStaysHeroItemsData(
                            it
                    )
                }
        val staysSubTitleRes =
                if (currentState.earnRedeemPointsModel is EarnPointsModel) {
                    R.string.EARN_STAYS_LANE_SUBTITLE
                } else {
                    R.string.REDEEM_STAYS_LANE_SUBTITLE
                }
        staysHeroDetails?.let { heroItems ->
            val staysCarousel = CarouselBaseTileListItem(
                    position = STAYS_HERO_CAROUSEL_POSITION,
                    tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_BANNER,
                    carouselTileList = heroItems.toLayeredStandardCardItems(
                            tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_BANNER,
                            analytics = earnRedeemAnalytics
                    ),
                    isViewAllCarouselHeader = false,
                    isContentCarouselHeader = true,
                    showHeaderDivider = true,
                    laneTitle = contentResolver.getString(
                            R.string.EARN_STAYS_LANE_TITLE
                    ),
                    // TODO: brands (3) and global destinations (10,000)
                    // to be read dynamically.
                    laneSubTitle = contentResolver.getString(
                            staysSubTitleRes,
                            NumberFormat.getInstance(Locale.getDefault())
                                    .format(TOTAL_HOTEL_BRANDS),
                            NumberFormat.getInstance(Locale.getDefault()).format(
                                    TOTAL_GLOBAL_PROPERTIES
                            )
                    ),
                    laneDrawableRes = R.drawable.ic_resort_10,
                    contentResolver = contentResolver
            )

            addItemToHeader(
                    STAYS_HERO_CAROUSEL_POSITION,
                    contentResolver.getString(R.string.EARN_STAYS_LANE_TITLE)
            )

            stageItemForDisplay(
                    key = STAYS_HERO_CAROUSEL_POSITION,
                    item = staysCarousel
            )
        }
    }

    private fun buildStaysExperiencesSection() {
        val rewardLevelColorCode = userRewardsModel?.currentLevelType.findRewardLevelColorByCode()
        val staysExperiencesDetails =
                currentState.earnRedeemPointsModel?.let {
                    earnRedeemRepository.getStaysExperiencesData(
                            it,
                            rewardLevelColorCode
                    )
                }
        val showMessageInlineView = currentState.earnRedeemPointsModel is EarnPointsModel
        staysExperiencesDetails?.let { experiences ->
            val earnRedeemStaysTileItem = EarnRedeemStaysTileItem(
                    position = STAYS_HERO_CAROUSEL_POSITION,
                    earnRedeemStaysTiles = experiences.toCircularHorizontalActionItems(
                            contentResolver
                    ) { baseDEMTileItem ->
                        onCircularHorizontalItemClick(baseDEMTileItem)
                    },
                    showMessageInlineView = showMessageInlineView,
                    messageInlineViewBgColorRes = userRewardsModel?.currentLevelType.getOrDefault()
                            .findRewardLevelColorByCode(),
                    messageInlineViewAlpha = TEN_PERCENT_OPACITY_ALPHA_VALUE,
                    messageInlineViewIconTintRes = userRewardsModel?.currentLevelType.findRewardLevelColorByCode()
            ) {
                earnRedeemAnalytics.trackEarnPageEarnWithoutStayClick()
                ConfigModelKeys.KEY_EARN_WITHOUT_A_STAY_URL.processUrl()
            }
            val staysExperiencesPosition =
                    if (currentState.earnRedeemPointsModel is EarnPointsModel) {
                        EARN_STAYS_EXPERIENCES_POSITION
                    } else {
                        REDEEM_STAYS_EXPERIENCES_POSITION
                    }
            stageItemForDisplay(
                    key = staysExperiencesPosition,
                    items = listOf(earnRedeemStaysTileItem)
            )
        }
    }

    private fun onCircularHorizontalItemClick(baseDEMTileItem: BaseDEMTileItem) {
        if (currentState.earnRedeemPointsModel is EarnPointsModel) {
            handleEarnPageStayExperienceItemClick(baseDEMTileItem)
        } else {
            handleRedeemPageStayExperienceItemClick(baseDEMTileItem)
        }
    }

    private fun handleEarnPageStayExperienceItemClick(
            baseDEMTileItem: BaseDEMTileItem
    ) {
        when (baseDEMTileItem.headlineText) {
            contentResolver.getString(R.string.EARN_STAYS_EXPERIENCES_DINING) -> {
                earnRedeemAnalytics.trackEarnPageDineAtHotelsClick()
            }

            contentResolver.getString(R.string.EARN_STAYS_EXPERIENCES_SPA) -> {
                earnRedeemAnalytics.trackEarnPageSpaWellnessClick()
            }

            contentResolver.getString(
                    R.string.EARN_STAYS_EXPERIENCES_GOLF_COURSES
            ) -> {
                earnRedeemAnalytics.trackEarnPageGolfClick()
            }

            contentResolver.getString(
                    R.string.EARN_STAYS_EXPERIENCES_HOST_MEETING
            ) -> {
                earnRedeemAnalytics.trackEarnPageMeetingsEventsClick()
            }
        }
        baseDEMTileItem.navigateToWeb()
    }

    private fun handleRedeemPageStayExperienceItemClick(baseDEMTileItem: BaseDEMTileItem) {
        val earnRedeemInfoType = when (baseDEMTileItem.headlineText) {
            contentResolver.getString(R.string.EARN_STAY_CASH_POINTS_TITLE) ->
                EarnRedeemInfoType.CASH_POINTS

            contentResolver.getString(
                    R.string.EARN_STAY_POINT_SAVERS_TITLE
            ) -> EarnRedeemInfoType.POINT_SAVERS

            contentResolver.getString(
                    R.string.EARN_STAY_STAY_MORE_PAY_LESS_TITLE
            ) -> EarnRedeemInfoType.STAY_MORE_PAY_LESS

            else -> null
        }

        earnRedeemInfoType?.let {
            earnRedeemAnalytics.trackRedeemPageStayExperienceItem(earnRedeemInfoType)
            EarnRedeemInfoType.typeByOfferTag(earnRedeemInfoType.offerTag)
                    ?.let { earnRedeemInfoType ->
                        sendEvent(
                                EarnRedeemEvents.NavigateToEarnRedeemInfoBottomSheetFragment(
                                        offerTag = earnRedeemInfoType.offerTag
                                )
                        )
                    }
        }
    }

    private fun handleEarnAirlineTransferPartnerAnalytics() {
        earnRedeemAnalytics.trackEarnPageAirlineTransferPartnerClick()
        sendToWebEvent(
                ConfigModelKeys.KEY_EARN_MILES_TO_POINTS
        )
    }

    private fun List<DEMContent>.buildEarnTravelLane(
            position: Int,
            title: Int,
            subTitle: Int
    ) {
        addItemToHeader(
                position,
                contentResolver.getString(
                        title
                )
        )
        stageItemForDisplay(
                key = position,
                item = CarouselBaseTileListItem(
                        position = EARN_TRAVEL_POSITION,
                        tileItemType = TileItemType.VERTICAL_STANDARD_SQUARE_DEFAULT,
                        carouselTileList = this.toVerticalStandardPartnerImageCardItems(
                                analytics = earnRedeemAnalytics
                        ) { baseDemTileItem ->
                            baseDemTileItem.navigateToWeb()
                        },
                        isViewAllCarouselHeader = false,
                        isContentCarouselHeader = true,
                        showHeaderDivider = true,
                        laneTitle = contentResolver.getString(title),
                        laneSubTitle = contentResolver.getString(subTitle),
                        laneDrawableRes = R.drawable.ic_airport_medium_10,
                        contentResolver = contentResolver
                )
        )
    }

    private fun List<DEMContent>.buildRedeemTravelLane(
            position: Int,
            title: Int,
            subTitle: Int
    ) {
        addItemToHeader(
                position,
                contentResolver.getString(
                        title
                )
        )
        stageItemForDisplay(
                key = position,
                item = CarouselBaseTileListItem(
                        position = REDEEM_TRAVEL_POSITION,
                        tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                        carouselTileList = this.toLayeredStandardCardItems(
                                tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                                analytics = earnRedeemAnalytics
                        ) { baseDemTileItem ->
                            baseDemTileItem.navigateToWeb()
                        },
                        isViewAllCarouselHeader = false,
                        isContentCarouselHeader = true,
                        showHeaderDivider = true,
                        laneTitle = contentResolver.getString(title),
                        laneSubTitle = contentResolver.getString(subTitle),
                        laneDrawableRes = R.drawable.ic_airport_medium_10,
                        contentResolver = contentResolver
                )
        )
    }

    private fun getNativePlacementInfo(
            userRewardsModel: UserRewardsModel?,
            programPartner: MyProgramPartners?,
    ) = NativePlacementInfo(
            isNativePlacementHeader = programPartner?.hasCoBrandPartners().getOrFalse(),
            nativePlacementIconRes = R.drawable.ic_key_station_medium_10,
            nativePlacementIconTintRes = userRewardsModel?.currentLevelType.findRewardLevelColorByCode(),
            nativePlacementBackgroundColorRes = userRewardsModel?.currentLevelType.getOrDefault()
                    .findRewardLevelColorByCode(),
            nativePlacementAlpha = TEN_PERCENT_OPACITY_ALPHA_VALUE,
            nativePlacementBodyRes = R.string.EARN_REDEEM_CREDIT_CARD_NATIVE_BODY
    )

    private fun buildWishlistLane(position: Int, larItems: List<LARItem>?) {
        if (larItems?.isNotEmpty() == true) {
            val wishlistCarouselItem = CarouselBaseTileListItem(
                    position = STAYS_HERO_CAROUSEL_POSITION,
                    tileItemType = TileItemType.HORIZONTAL_STANDARD_CARD,
                    carouselTileList = getCarouselTilesForWishlistLAR(larItems),
                    isViewAllCarouselHeader = false,
                    contentResolver = contentResolver
            )
            stageItemForDisplay(
                    key = position,
                    items = listOf(
                            EarnRedeemHeaderTileItem(
                                    headerTextStyleType = HeaderTextStyleType.SUBTITLE_SMALL,
                                    title = contentResolver.getString(
                                            R.string.EARN_REDEEM_WISHLIST_LANE_TITLE
                                    ),
                                    position = STAYS_HERO_CAROUSEL_POSITION
                            ),
                            wishlistCarouselItem,
                    ),
                    updateTiles = true
            )
        }
    }

    private fun getCarouselTilesForWishlistLAR(larItems: List<LARItem>): List<GenericItem> {
        return larItems.mapIndexed { index, larItem ->
            HorizontalStandardCardItem(
                    title = larItem.property.propertyName,
                    subTitle = getWishlistTileSubTitle(larItem.points),
                    itemIndex = index + 1,
                    totalCards = larItems.size,
                    tileDescription = larItem.property.propertyName,
                    imageUrl = larItem.property.imageUrl,
                    propertyCode = larItem.property.propertyCode,
                    /**
                     * If showBannerUIFF is on then we are displaying
                     * maximum 3 offers count tag on Wishlist property tile item
                     */
                    offerCount = if (showBannerUIFeatureFlag) WISHLIST_OFFER_COUNT else 0,
                    wishlistInfoActions = wishlistInfoActions,
                    actions = this@EarnRedeemViewModel
            )
        }
    }

    private fun getWishlistTileSubTitle(points: Int?): String {
        val formattedPoints = NumberFormat.getInstance(Locale.getDefault())
                .format(points?.toLong().getOrDefault())
        return if (formattedPoints != "0") {
            contentResolver.getString(
                    R.string.EARN_REDEEM_WISHLIST_PROPERTY_POINTS_PER_STAY,
                    formattedPoints
            )
        } else {
            ""
        }
    }

    private suspend fun buildWishlistLARItems(wishlistIds: List<String>): List<LARItem> {
        // add logs to analyze APP-57873
        CrashReporter.leaveBreadcrumbMessageForPropertyList(
            this.javaClass.simpleName,
            "buildWishlistLARItems>wishlistIds",
            wishlistIds
        )
        return propertyRepository.getPropertyInformation(
                wishlistIds
        )
                .observeProperties(wishlistIds.size)
                .filterSuccessfulValues().firstOrNull()
                ?.map { propertyInfoModel ->
                    LARItem(
                            property = propertyInfoModel.toLARPropertyModel(),
                            rates = null,
                            distance = null
                    )
                } ?: emptyList()
    }

    @Deprecated(
            "As Earn and Redeem points are Global app feature, not applicable for China APP, " +
                    "so all earn/redeem points relevant mbox are removed in CN adobe workspace. "
    )
    private fun onFetchDemContentSuccess(dmeResponses: List<DEMModel>?) {

    }

    private fun loadEarnFeaturedLane(content: List<DEMContent> = listOf()) {
        content.buildFeaturedLane(
                position = FEATURED_POSITION,
                titleRes = R.string.EARN_REDEEM_FEATURED_LANE_TITLE,
                subTitleRes = R.string.EARN_REDEEM_FEATURE_LANE_SUBTITLE
        )
        loadNativeQuickWaysToEarnOrRewardsWithinReachLane(content.isEmpty().not())
    }

    private fun loadEarnDiningLane(content: List<DEMContent>) {
        if (content.isEmpty()) {
            return
        }
        content.buildDiningLane(
                position = DINING_POSITION,
                titleRes = R.string.EARN_REDEEM_DINING_LANE_TITLE,
                subTitleRes = R.string.EARN_REDEEM_DINING_LANE_SUBTITLE
        )
    }

    private fun loadEarnExperiencesLane(content: List<DEMContent>) {
        if (content.isEmpty()) {
            return
        }
        content.buildExperiencesLane(
                position = EARN_EXPERIENCE_POSITION,
                titleRes = R.string.EARN_EXPERIENCES_LANE_TITLE,
                subTitleRes = R.string.EARN_EXPERIENCES_LANE_SUBTITLE
        )
    }

    /* Travel lane has MBox section and native "More Travel" content
     *  @param content - list of DEMContent, when empty, buildEarnTravelLane
     *  will just create the header item title.
     */
    private fun loadEarnTravelLane(content: List<DEMContent> = listOf()) {
        content.buildEarnTravelLane(
                position = EARN_TRAVEL_POSITION,
                title = R.string.EARN_REDEEM_TRAVEL_LANE_TITLE,
                subTitle = R.string.EARN_TRAVEL_LANE_SUBTITLE
        )
        loadNativeMoreTravelLane()
    }

    private fun loadEarnShoppingLane(content: List<DEMContent>) {
        if (content.isEmpty()) {
            return
        }
        content.buildShoppingLane(
                position = EARN_SHOPPING_POSITION,
                titleRes = R.string.EARN_REDEEM_SHOPPING_LANE_TITLE,
                subTitleRes = R.string.EARN_SHOPPING_LANE_SUBTITLE
        )
    }

    private fun loadEarnCreditCardLane(content: List<DEMContent>) {
        if (content.isEmpty()) {
            return
        }
        content.buildCreditCardLane(
                position = EARN_CREDIT_CARD_POSITION,
                titleRes = R.string.PROFILE_HEADER_CREDIT_CARDS,
                subTitleRes = R.string.EARN_REDEEM_CREDIT_CARD_LANE_SUBTITLE
        )
    }

    private fun loadEarnTransferLane(content: List<DEMContent>) {
        if (content.isEmpty()) {
            return
        }
        content.buildTransferPointsItems(TRANSFER_POINTS_TO_EARN_POSITION)
    }

    private fun loadRedeemFeaturedLane(content: List<DEMContent> = listOf()) {
        content.buildFeaturedLane(
                position = FEATURED_POSITION,
                titleRes = R.string.EARN_REDEEM_FEATURED_LANE_TITLE,
                subTitleRes = R.string.EARN_REDEEM_FEATURE_LANE_SUBTITLE
        )
        loadNativeQuickWaysToEarnOrRewardsWithinReachLane(content.isEmpty().not())
    }

    private fun loadRedeemExperiencesLane(content: List<DEMContent>) {
        if (content.isEmpty()) {
            return
        }
        content.buildExperiencesLane(
                position = REDEEM_EXPERIENCE_POSITION,
                titleRes = R.string.EARN_EXPERIENCES_LANE_TITLE,
                subTitleRes = R.string.REDEEM_EXPERIENCES_LANE_SUBTITLE
        )
    }

    private fun loadRedeemTravelLane(content: List<DEMContent> = listOf()) {
        content.buildRedeemTravelLane(
                position = REDEEM_TRAVEL_POSITION,
                title = R.string.EARN_REDEEM_TRAVEL_LANE_TITLE,
                subTitle = R.string.REDEEM_TRAVEL_LANE_SUBTITLE
        )
        loadNativeMoreTravelLane()
    }

    /* Shopping lane has MBox section for both Earn and Redeem and native "More Shopping" content
     * for Redeem page.
     * @param content - list of DEMContent, when empty, buildEarnTravelLane
     * will just create the header item title.
     */
    private fun loadRedeemShoppingLane(content: List<DEMContent> = listOf()) {
        content.buildShoppingLane(
                position = REDEEM_SHOPPING_POSITION,
                titleRes = R.string.EARN_REDEEM_SHOPPING_LANE_TITLE,
                subTitleRes = R.string.REDEEM_SHOPPING_LANE_SUBTITLE
        )
        loadNativeRedeemMoreShoppingLane()
    }

    private fun loadRedeemTransferLane(content: List<DEMContent>) {
        if (content.isEmpty()) {
            return
        }
        content.buildTransferPointsItems(REDEEM_TRANSFER_POSITION)
    }

    private fun addItemToHeader(position: Int, headerLabel: String) {
        earnRedeemHeaderItems.add(
                EarnRedeemHeaderData(
                        title = headerLabel,
                        position = position
                )
        )
        sendEvent(EarnRedeemEvents.UpdateHeader)
    }

    private fun List<DEMContent>.buildDiningLane(
            position: Int,
            titleRes: Int,
            subTitleRes: Int
    ) {
        addItemToHeader(
                position,
                contentResolver.getString(
                        titleRes
                )
        )

        stageItemForDisplay(
                key = position,
                item = CarouselBaseTileListItem(
                        position = DINING_POSITION,
                        tileItemType = TileItemType.VERTICAL_STANDARD_SQUARE_DEFAULT,
                        carouselTileList = this.toVerticalStandardPartnerImageCardItems(
                                analytics = null
                        ) { baseDemTileItem ->
                            baseDemTileItem.navigateToWeb()
                        },
                        isViewAllCarouselHeader = false,
                        isContentCarouselHeader = true,
                        showHeaderDivider = true,
                        laneTitle = contentResolver.getString(titleRes),
                        laneSubTitle = contentResolver.getString(subTitleRes),
                        laneDrawableRes = R.drawable.ic_ramen_10,
                        contentResolver = contentResolver
                )
        )
    }

    private fun List<DEMContent>.buildFeaturedLane(
            position: Int,
            titleRes: Int,
            subTitleRes: Int
    ) {
        addItemToHeader(
                position,
                contentResolver.getString(titleRes)
        )
        stageItemForDisplay(
                key = position,
                item = CarouselBaseTileListItem(
                        position = FEATURED_POSITION,
                        tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                        carouselTileList = this.toLayeredStandardCardItems(
                                tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                                analytics = earnRedeemAnalytics
                        ) { baseDemTileItem ->
                            baseDemTileItem.navigateToWeb()
                        },
                        isViewAllCarouselHeader = false,
                        isContentCarouselHeader = true,
                        laneTitle = contentResolver.getString(titleRes),
                        laneSubTitle = contentResolver.getString(subTitleRes),
                        laneDrawableRes = R.drawable.ic_new_10,
                        contentResolver = contentResolver
                )
        )
    }

    private fun List<DEMContent>.buildCreditCardLane(
            position: Int,
            titleRes: Int,
            subTitleRes: Int
    ) {
        addItemToHeader(
                position,
                contentResolver.getString(titleRes)
        )
        stageItemForDisplay(
                key = position,
                item = CarouselBaseTileListItem(
                        position = EARN_CREDIT_CARD_POSITION,
                        tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                        carouselTileList = this.toLayeredStandardCardItems(
                                tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                                analytics = earnRedeemAnalytics
                        ) { baseDemTileItem ->
                            baseDemTileItem.navigateToWeb()
                        },
                        isViewAllCarouselHeader = false,
                        isContentCarouselHeader = true,
                        showHeaderDivider = true,
                        laneTitle = contentResolver.getString(titleRes),
                        laneSubTitle = contentResolver.getString(subTitleRes),
                        laneDrawableRes = R.drawable.ic_key_station_medium_10,
                        contentResolver = contentResolver,
                        nativePlacementInfo = getNativePlacementInfo(
                                userRewardsModel,
                                programPartner
                        )
                )
        )
    }

    private fun List<DEMContent>.buildTransferPointsItems(position: Int) {
        val title = if (currentState.earnRedeemPointsModel is EarnPointsModel) {
            R.string.EARN_TRANSFER_LANE_HEADER_TITLE
        } else {
            R.string.REDEEM_TRANSFER_LANE_HEADER_TITLE
        }

        addItemToHeader(
                position,
                contentResolver.getString(R.string.EARN_REDEEM_TRANSFER_LANE_TITLE)
        )

        stageItemForDisplay(
                key = position,
                items = listOf(
                        EarnRedeemHeaderTileItem(
                                position = position,
                                title = contentResolver.getString(title),
                                dividerVisibility = true
                        ),
                        EarnRedeemTransferTileItem(
                                position = position,
                                earnRedeemTransferTileList = this.toCircularHorizontalActionItems(
                                        analytics = earnRedeemAnalytics,
                                        displayWithCardImageView = true
                                ) {
                                }
                        ),
                        EarnRedeemTransferPointsFooterTileItem(
                                position = position,
                                actions = this@EarnRedeemViewModel
                        )
                )
        )
    }

    private fun List<DEMContent>.buildExperiencesLane(
            position: Int,
            titleRes: Int,
            subTitleRes: Int
    ) {
        addItemToHeader(
                position,
                contentResolver.getString(titleRes)
        )
        stageItemForDisplay(
                key = position,
                item = CarouselBaseTileListItem(
                        position = position,
                        tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                        carouselTileList = this.toLayeredStandardCardItems(
                                tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                                analytics = earnRedeemAnalytics
                        ) { baseDemTileItem ->
                            baseDemTileItem.navigateToWeb()
                        },
                        isViewAllCarouselHeader = false,
                        isContentCarouselHeader = true,
                        showHeaderDivider = true,
                        laneTitle = contentResolver.getString(titleRes),
                        laneSubTitle = contentResolver.getString(subTitleRes),
                        laneDrawableRes = R.drawable.ic_wine_tasting_10,
                        contentResolver = contentResolver
                )
        )
    }

    private fun List<DEMContent>.buildShoppingLane(
            position: Int,
            titleRes: Int,
            subTitleRes: Int
    ) {
        addItemToHeader(
                position,
                contentResolver.getString(
                        titleRes
                )
        )

        stageItemForDisplay(
                key = position,
                item = CarouselBaseTileListItem(
                        tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                        position = position,
                        carouselTileList = this.toLayeredStandardCardItems(
                                tileItemType = TileItemType.LAYERED_STANDARD_SQUARE_DEFAULT,
                                analytics = earnRedeemAnalytics
                        ) { baseDemTileItem ->
                            baseDemTileItem.navigateToWeb()
                        },
                        isViewAllCarouselHeader = false,
                        isContentCarouselHeader = true,
                        showHeaderDivider = true,
                        laneTitle = contentResolver.getString(titleRes),
                        laneSubTitle = contentResolver.getString(subTitleRes),
                        laneDrawableRes = R.drawable.ic_earn_redeem_shopping_bag_10,
                        contentResolver = contentResolver
                )
        )
    }

    // This function will also handle deep links that the dem team has setup
    private fun BaseDEMTileItem.navigateToWeb() =
            destinationUrl?.let {
                if (it.isNullOrEmpty().not()) {
                    sendEvent(EarnRedeemEvents.NavigateToWeb(it))
                }
            }

    private fun sendToWebEvent(url: String) {
        viewModelScope.launch {
            val webURL = configModel?.getFullMobileNativeAppLink(
                    key = url,
                    contentResolver = contentResolver
            ).orEmpty()
            if (webURL.isNotBlank()) {
                sendEvent(EarnRedeemEvents.NavigateToWeb(webURL))
            }
        }
    }

    private fun stageItemForDisplay(
            key: Int,
            item: GenericItem,
            updateTiles: Boolean = true
    ) {
        stageItemForDisplay(key, listOf(item), updateTiles)
    }

    private fun stageItemForDisplay(
            key: Int,
            items: List<GenericItem>,
            updateTiles: Boolean = true
    ) {
        if (items.isNotEmpty()) {
            displayMap[key] = items
        } else {
            displayMap.remove(key)
        }

        if (updateTiles) {
            updateTiles()
        }
    }

    private fun updateTiles() {
        val earnRedeemItems = currentState.earnRedeemListItems diffUtil displayMap.toSortedMap(
                compareBy<Int> {
                    it
                }.thenBy { // Ascending the key's order of LinkedHashMap
                    it
                }
        ).values.flatten().toList()

        val headerItems = earnRedeemHeaderItems.sortedBy {
            it.position
        }

        earnRedeemItems.forEachIndexed { index, genericItem ->
            titlePositionMap[index] = headerItems.indexOfFirst {
                genericItem.itemPosition == it.position
            }
        }

        updateState {
            copy(
                    earnRedeemListItems = earnRedeemItems,
                    earnRedeemButtons = headerItems
            )
        }
    }

    private fun List<EarnRedeemStaysHeroItem>.toLayeredStandardCardItems(
            tileItemType: TileItemType,
            analytics: BaseAnalytics?
    ) = mapIndexed { _, staysHero ->
        val bgImageRes = staysHero.imageRes?.let { imageRes ->
            mapJsonStringToResId(imageRes)
        }

        val bannerBgResId =
                userRewardsModel?.currentLevelType?.let {
                    getEarnStaysTileItemBannerBackgroundResId(
                            it
                    )
                }
        val bannerText = if (staysHero.bannerTextRes.isNullOrEmpty().not()) {
            userRewardsModel?.currentLevelType?.let {
                currentState.earnRedeemPointsModel?.let { earnRedeemPointsModel ->
                    getBannerText(
                            contentResolver,
                            it,
                            earnRedeemPointsModel
                    )
                }
            }
        } else {
            null
        }

        staysHero.toLayeredStandardCardItem(
                tileItemType = tileItemType,
                imageUrl = staysHero.imageURL,
                imageResId = bgImageRes,
                headlineText = getLocalizedTextWithJsonKey(
                        contentResolver,
                        staysHero.headlineTextRes.orEmpty()
                ),
                bodyText = getLocalizedTextWithJsonKey(
                        contentResolver,
                        staysHero.bodyTextRes.orEmpty()
                ),
                fillBtnTextResId = mapJsonStringToResId(
                        staysHero.staysHeroActions?.primaryActionRes.orEmpty()
                ),
                fillButtonClickHandler = fillButtonClickHandler(),
                outlineButtonTextResId = mapJsonStringToResId(
                        staysHero.staysHeroActions?.secondaryActionRes.orEmpty()
                ),
                outlineButtonClickHandler = outlineButtonClickHandler(),
                bannerText = bannerText,
                bannerBgResId = bannerBgResId ?: Resources.ID_NULL,
                bannerClickHandler = { },
                analytics = analytics,
                event = { item ->
                    // if destination URL is a HVMB site, navigate to it on item click
                    if (item.destinationUrl?.isNotEmpty() == true) {
                        trackStaysHeroClick(staysHero.headlineTextRes.orEmpty())
                        item.navigateToWeb()
                    } else {
                        navigateToBookWithAwards()
                    }
                }
        )
    }

    private fun trackStaysHeroClick(key: String) {
        val stayTitleKey = getLocalizedTextWithJsonKey(
                contentResolver,
                key
        ).orEmpty()

        when (stayTitleKey) {
            contentResolver.getString(R.string.REDEEM_POINTS_ON_VACATION_RENTALS_TITLE) -> {
                earnRedeemAnalytics.trackRedeemPageStayHVMBCardClick()
            }

            contentResolver.getString(R.string.EARN_STAYS_PRIVATE_HOME_RENTALS_TITLE) -> {
                earnRedeemAnalytics.trackEarnPageStayHVMBCardClick()
            }

            contentResolver.getString(
                    R.string.EARN_STAYS_MORE_WAYS_TO_EARN_WITH_ALL_INCLUSIVE_TITLE
            ) -> {
                earnRedeemAnalytics.trackEarnPageAllInclusiveCardClick()
            }

            else -> {
                earnRedeemAnalytics.trackRedeemPageStayAllInclusiveCardClick()
            }
        }
    }

    private fun fillButtonClickHandler(): (LayeredStandardCardItem) -> Unit = { item ->
        // navigate to destination url if json has it, otherwise Search Location page.
        earnRedeemAnalytics.trackEarnPageHotelCardBookNowClick()
        if (item.destinationUrl?.isNotEmpty() == true) {
            item.navigateToWeb()
        } else {
            sendEvent(
                    EarnRedeemEvents.NavigateToBookTab(
                            isSearchRedesignEnabled = isMGPLocationSearchRedesignEnabled
                    )
            )
        }
    }

    private fun outlineButtonClickHandler(): (LayeredStandardCardItem) -> Unit = { item ->
        earnRedeemAnalytics.trackEarnPageHotelCardViewDetailsClick()
        item.navigateToWeb()
    }

    private fun String.processUrl() =
            viewModelScope.launch {
                val configModel = configData.first()
                val url = configModel.getGenericMobileNativeAppLink(
                        key = this@processUrl,
                        contentResolver = contentResolver
                )
                sendEvent(EarnRedeemEvents.NavigateToWeb(url))
            }

    private fun isUSMember(): Boolean =
            (userInfoModel?.addresses?.primaryOrFirst()?.countryCode == Locale.US.country)

    private fun List<RedeemMoreShoppingItemData>.toRedeemShoppingMoreCircularHorizontalActionItems(
            contentResolver: MRTContentResolver,
            action: (BaseDEMTileItem) -> Unit
    ): List<CircularHorizontalActionItem> {
        return mapIndexed { index, itemData ->
            CircularHorizontalActionItem(
                    itemIndex = index,
                    itemIconResId = itemData.iconResId,
                    itemIconTint = itemData.iconTint,
                    destinationUrl = configModel?.getFullMobileNativeAppLink(
                            key = itemData.destinationUrl.orEmpty(),
                            contentResolver = contentResolver
                    ).orEmpty(),
                    headlineText = itemData.titleResId?.let { contentResolver.getString(it) },
                    bodyText = itemData.subTitleResId?.let {
                        contentResolver.getString(
                                it
                        )
                    },
                    event = action
            )
        }
    }

    // Navigate to SearchOptions page with "Book with Points" toggle on
    private fun navigateToBookWithAwards() = viewModelScope.launch {
        earnRedeemAnalytics.trackEarnRedeemPageStayHotelCardClick()
        bookingRepository.createDeepLinkBookingModelWithPointsRates()
        sendEvent(EarnRedeemEvents.NavigateToBookTab(isMGPLocationSearchRedesignEnabled))
    }

    private fun inflateSkeletonLoader() =
            listOf(
                    SkeletonLoaderItem(
                            R.layout.loyalty_earn_redeem_standard_card_skeleton_loader_item_10
                    ),
                    SkeletonLoaderItem(
                            R.layout.loyalty_earn_redeem_standard_card_skeleton_loader_item_10
                    ),
                    SkeletonLoaderItem(
                            R.layout.loyalty_earn_redeem_standard_card_skeleton_loader_item_10
                    ),
                    SkeletonLoaderItem(
                            R.layout.loyalty_earn_redeem_standard_card_skeleton_loader_item_10
                    ),
                    SkeletonLoaderItem(
                            R.layout.loyalty_earn_redeem_standard_card_skeleton_loader_item_10
                    )
            )

    private fun handleQuickWaysToEarnItems(title: String) {
        when (title) {
            contentResolver.getString(R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_TITLE) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_TITLE,
                        null
                )
            }

            contentResolver.getString(R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_TITLE) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.QUICK_WAYS_TO_EARN_BOOK_A_TOUR_ACTIVITY_TITLE,
                        ConfigModelKeys.KEY_ACTIVITIES_URL
                )
            }

            contentResolver.getString(R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_TITLE) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_TITLE,
                        null
                )
            }

            contentResolver.getString(
                    R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_TITLE
            ) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_TITLE,
                        null
                )
            }

            contentResolver.getString(
                    R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_TITLE
            ) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.QUICK_WAYS_TO_EARN_DINE_EAT_AROUND_TOWN_TITLE,
                        ConfigModelKeys.KEY_EAT_AROUND_TOWN_URL
                )
            }
        }
    }

    private fun handleRewardsWithInReachItems(title: String) {
        when (title) {
            contentResolver.getString(R.string.REWARDS_WITHIN_REACH_STARBUCKS_TITLE) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.REWARDS_WITHIN_REACH_STARBUCKS_TITLE,
                        null
                )
            }

            contentResolver.getString(R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_TITLE) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.REWARDS_WITHIN_REACH_MARRIOTT_PILLOW_TITLE,
                        ConfigModelKeys.KEY_REDEEM_MARRIOTT_PILLOW_URL
                )
            }

            contentResolver.getString(R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_TITLE) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.REWARDS_WITHIN_REACH_CULINARY_EXPERIENCE_TITLE,
                        ConfigModelKeys.KEY_REDEEM_CULINARY_EXPERIENCE_URL
                )
            }

            contentResolver.getString(R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_TITLE) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.REWARDS_WITHIN_REACH_WATER_EXPERIENCES_TITLE,
                        ConfigModelKeys.KEY_REDEEM_WATER_EXPERIENCE_URL
                )
            }

            contentResolver.getString(
                    R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_TITLE
            ) -> {
                handleQuickWaysToEarnRewardsWithInReachItemClick(
                        R.string.REWARDS_WITHIN_REACH_WESTIN_WHITE_TEA_BODY_LOTION_TITLE,
                        ConfigModelKeys.KEY_REDEEM_WESTIN_WHITE_TEA_BODY_LOTION_URL
                )
            }
        }
    }

    private fun handleQuickWaysToEarnRewardsWithInReachItemClick(menuItemResId: Int, url: String?) {
        if (currentState.earnRedeemPointsModel is EarnPointsModel) {
            earnRedeemAnalytics.trackQuickWaysToEarnItemClick(menuItemResId)
        } else {
            earnRedeemAnalytics.trackRewardsWithInReachItemClick(menuItemResId)
        }
        url?.processUrl()
        when (menuItemResId) {
            R.string.QUICK_WAYS_TO_EARN_ORDER_STAR_BUCKS_TITLE,
            R.string.REWARDS_WITHIN_REACH_STARBUCKS_TITLE ->
                sendEvent(EarnRedeemEvents.NavigateToBuyStarbucksDialog(pageType = pageType))

            R.string.QUICK_WAYS_TO_EARN_RESERVE_AN_UBER_TITLE,
            R.string.QUICK_WAYS_TO_EARN_ORDER_FOOD_DELIVERY_UBER_EATS_TITLE ->
                sendEvent(EarnRedeemEvents.NavigateToUberEatsDialog(pageType = pageType))
        }
    }
}
