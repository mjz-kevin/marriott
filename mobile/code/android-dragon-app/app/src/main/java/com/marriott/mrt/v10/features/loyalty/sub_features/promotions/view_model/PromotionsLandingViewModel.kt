package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_ONE_WEEK
import com.marriott.mrt.v10.core.repositories.CACHE_EXP_TEN_MINUTES
import com.marriott.mrt.v10.core.repositories.ExpiryPolicy
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.expiryCheckCachePolicy
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperties
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.repositories.wishlist.observeUserWishlist
import com.marriott.mrt.v10.core.util.MbopUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getPromotionsProgressDrawable
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.tracker.RegisteredPromotionDetailsMarketingTracker
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.parseDate
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PastPromotionItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.PromotionLandingCategoryHeaderItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionInProgressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.RegisteredPromotionNotInProgressItem
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItemActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.WishlistPropertyTileAction
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.WishlistPropertyTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toStandardCardItems
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

/** View model for the promotion landing fragment */
@HiltViewModel
class PromotionsLandingViewModel @Inject constructor(
        userRepository: UserRepository,
        wishlistRepository: WishlistRepository,
        private val dateResolver: MRTDateResolver,
        private val mrtContentResolver: MRTContentResolver,
        private val analytics: PromotionsLandingAnalytics,
        private val marketingTracker: RegisteredPromotionDetailsMarketingTracker,
        private val actionableShareAnalytics: ActionableShareAnalytics,
        private val featureFlagRepository: FeatureFlagRepository,
        private val demRepository: DEMContentRepository,
        private val propertyRepository: PropertyRepository,
        private val recentViewedRepository: RecentViewedRepository,
        private val mbopUtils: MbopUtils,
        authManager: AuthManager,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val sharedPrefs: SharedPreferences
) : MarriottBaseViewModel<PromotionsState, PromotionEvents>(analytics),
        WishlistPropertyTileAction,
        RecentlyViewedTileItemActions,
        WishListInfoActions by WishListInfoActionImpl(
                wishlistRepository,
                userRepository,
                mrtContentResolver,
                featureFlagRepository
        ) {

    companion object {
        private const val PROPERTIES_MAX_LENGTH = 7
    }

    private var shouldShowContextMenu: Boolean = true
    private var isMGPLocationSearchRedesignEnabled: Boolean = FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN.defaultValueAsBoolean
    private var wishListFeatureFlag: Boolean = FeatureFlagEntry.MRT_WISHLIST_FEATURE.defaultValueAsBoolean
    private var isBypassInterruptEnabled: Boolean = FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE.defaultValueAsBoolean
    private var isContextMenuVisible: Boolean = FeatureFlagEntry.CONTEXT_MENU_GLOBAL.defaultValueAsBoolean
    private var showBannerUIFeatureFlag: Boolean = FeatureFlagEntry.MARRIOTT_PLATFORM_BANNER_UI.defaultValueAsBoolean

    //Items to be displayed to
    private val displayMap: MutableMap<Int, GenericItem> = LinkedHashMap()

    private val rewards = userRepository.rewards.observe().filterTerminalValues().filterSignedIn(authManager)

    private val promotions = userRepository.getPromotionFlow().filterSignedIn(
            authManager
    )

    private val userInfo = userRepository.userInfo.observeUser().filterTerminalValues().filterSignedIn(
            authManager
    )

    private val wishlistFlow =
            wishlistRepository.userWishlist.observeUserWishlist().filterTerminalValues()
                    .filterSignedIn(authManager)

    init {
        loadPromotionLandingFeatureFlags()

        viewModelScope.launch {
            combine(rewards, promotions, userInfo) { rewards, promotions, userInfoModel ->
                Triple(rewards.value(), promotions.value(), userInfoModel.value())
            }.collect { triple ->
                setupPromotions(triple.first, triple.second, triple.third)
            }
        }
    }

    override fun buildInitialState(): PromotionsState {
        return PromotionsState(emptyList())
    }

    fun onNewPromotionDetailsButtonClicked(promotionId: String) {
        sendEvent(PromotionEvents.NavigateToNewPromotion(promotionId))
    }

    fun onRegisterButtonClicked(promotionId: String) {
        marketingTracker.trackRegisterButtonClick()
        sendEvent(PromotionEvents.NavigateToRegisteredPromotion(promotionId, true))
    }

    fun onPromotionClicked(promotionId: String) {
        sendEvent(PromotionEvents.NavigateToNewPromotion(promotionId))
    }

    fun onPastPromotionClicked(promotionId: String) {
        sendEvent(PromotionEvents.NavigateToPastPromotion(promotionId))
    }

    fun onRegisteredPromotionButtonDetailCLicked(promotionId: String) {
        sendEvent(PromotionEvents.NavigateToRegisteredPromotion(promotionId, false))
    }

    fun onBookStayClicked() {
        sendEvent(PromotionEvents.NavigateToBookAStay(isMGPLocationSearchRedesignEnabled))
    }

    fun onPromotionNotInProgressButtonDetailCLicked(promotionId: String) {
        sendEvent(PromotionEvents.NavigateToRegisteredNotInProgressPromotion(promotionId))
    }

    /**
     * Handles selection of a recently viewed item.  If the item is a property, we navigate to hotel details.
     * If the item is a group event, we navigate to the group reservation landing page.
     */
    override fun onRecentlyViewedItemClicked(
        type: RecentViewedRepository.RecentlyViewedType,
        itemCode: String,
        itemTypeCode: String?
    ) {
        analytics.mbopRecentlyViewedActionEvent()
        when (type) {
            RecentViewedRepository.RecentlyViewedType.PROPERTY -> {
                sendEvent(PromotionEvents.NavigateToHotelDetails(itemCode))
            }
            RecentViewedRepository.RecentlyViewedType.EVENT -> {
                sendEvent(PromotionEvents.NavigateToEventDetails(itemCode, itemTypeCode.orEmpty()))
            }
        }
    }

    /**
     * This function is responsible to track the analytics on click of Wishlist property
     */
    override fun onWishlistPropertyClicked(propertyCode: String) {
        analytics.mbopWishlistActionEvent()
        sendEvent(PromotionEvents.NavigateToHotelDetails(propertyCode))
    }

    fun onBackClicked() {
        sendEvent(PromotionEvents.OnBackClicked)
    }

    /**
     * This function is responsible to track the analytics on click of Actionable sharing popup menu items
     */
    fun onPopupMenuItemClickAnalytics(linkDescription: String) {
        actionableShareAnalytics.trackActionPopupMenu(analytics.pageName(), linkDescription = linkDescription)
    }

    /**
     * This function redirect to Promotion Details screen based on
     * @param promotionId
     * whether it's available or not
     * If the @promotionId is available then it should redirect to Promotion Details screen from Landing Screen
     * Else it should stay in Promotion Landing screen with showing error message
     */
    fun deeplinkPromotionDetailsRedirection(promotionId: String, registerNewPromotion: Boolean) {
        viewModelScope.launch {
            promotions.first().value()?.let { promotionsModel ->
                val promotionList = promotionsModel.promotions.filter {
                    it.promotionId.equals(
                            promotionId,
                            ignoreCase = true
                    )
                }
                if (promotionList.isNotEmpty()) {
                    promotionList.forEach { promotion ->
                        when (promotion.promotionType) {
                            UserPromotionsModel.NEW_PROMOTION -> {
                                sendEvent(
                                        PromotionEvents.NavigateToNewPromotion(
                                                promotion.promotionId,
                                                registerNewPromotion
                                        )
                                )
                            }

                            UserPromotionsModel.REGISTERED_PROMOTIONS -> {
                                sendEvent(PromotionEvents.NavigateToRegisteredPromotion(promotion.promotionId, false))
                            }

                            UserPromotionsModel.REGISTERED_PROMOTIONS_NOT_IN_PROGRESS -> {
                                sendEvent(
                                        PromotionEvents.NavigateToRegisteredNotInProgressPromotion(
                                                promotion.promotionId
                                        )
                                )
                            }

                            UserPromotionsModel.PAST_PROMOTION -> {
                                sendEvent(PromotionEvents.NavigateToPastPromotion(promotion.promotionId))
                            }
                        }
                    }
                } else {
                    sendEvent(PromotionEvents.PromotionNotAvailableError)
                }
            }
        }
    }

    /**
     * Method send event to share property card to different share channels
     * @param headlineText Message for header
     * @param destinationUrl URL uri for deeplink
     */
    fun shareCard(headlineText: String?, destinationUrl: String?) {
        sendEvent(
                PromotionEvents.NavigateToShare(
                        "${headlineText.orEmpty()}\n${destinationUrl.orEmpty()}",
                        analyticsPageName = analytics.pageName()
                )
        )
    }

    /**
     * Load feature flags needed for various promotion landing viewModel items.
     *  shouldShowContextMenu  is false then the pop up menu is disable
     */
    private fun loadPromotionLandingFeatureFlags() = viewModelScope.launch {
        shouldShowContextMenu = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.CONTEXT_MENU_GLOBAL)
        isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN)
        isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE)
        wishListFeatureFlag = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
        showBannerUIFeatureFlag = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MARRIOTT_PLATFORM_BANNER_UI)
    }

    private fun setupPromotions(
            rewards: UserRewardsModel?,
            promotion: UserPromotionsModel?,
            userInfo: UserInfoModel?
    ) {
        val allPromotions = promotion?.promotions?.distinct()

        val registeredInProgressPromotions = getRegisteredInProgressPromotions(allPromotions)
        val registeredNotInProgressPromotions = getRegisteredNotInProgressPromotions(allPromotions)
        val pastPromotions = getPastPromotions(allPromotions)

        getPromotions(
                rewards,
                userInfo,
                promotion,
                allPromotions,
                registeredInProgressPromotions,
                registeredNotInProgressPromotions,
                pastPromotions
        )
    }

    private fun getPromotions(
            rewards: UserRewardsModel?,
            userInfo: UserInfoModel?,
            promotions: UserPromotionsModel?,
            allPromotions: List<PromotionsModel>?,
            registeredInProgressPromotions: List<PromotionsModel>?,
            registeredNotInProgressPromotions: List<PromotionsModel>?,
            pastPromotionsList: List<PromotionsModel>?
    ) {
        val newPromotions: MutableList<PromotionTileItem> = ArrayList()
        val inProgressPromotions: MutableList<RegisteredPromotionInProgressItem> = ArrayList()
        val notInProgressPromotions: MutableList<RegisteredPromotionNotInProgressItem> = ArrayList()
        val pastPromotions: MutableList<PastPromotionItem> = ArrayList()

        var registeredPromotionsInProgressIndex = 0
        var registeredPromotionsNotInProgressIndex = 0
        var pastPromotionsIndex = 0
        var newPromotionsIndex = 0

        allPromotions?.forEach { promotionModel ->
            when (promotionModel.promotionType) {
                UserPromotionsModel.NEW_PROMOTION -> {
                    newPromotions.add(
                            getNewPromotionTileItem(
                                    promotion = promotionModel,
                                    index = ++newPromotionsIndex,
                                    totalCardsSize = getNewPromotionsSize(allPromotions)
                            )
                    )
                }

                UserPromotionsModel.REGISTERED_PROMOTIONS -> {
                    val isLastItem = registeredInProgressPromotions?.isNotEmpty().getOrDefault() &&
                            registeredNotInProgressPromotions?.isEmpty().getOrDefault() &&
                            registeredPromotionsInProgressIndex == registeredInProgressPromotions?.size?.minus(1)
                    inProgressPromotions.add(
                            getRegisteredInProgressPromotionItem(
                                    promotion = promotionModel,
                                    rewards = rewards,
                                    isLastItem = isLastItem
                            )
                    )
                    if (registeredPromotionsInProgressIndex != registeredInProgressPromotions?.size?.minus(1)) {
                        registeredPromotionsInProgressIndex++
                    }
                }

                UserPromotionsModel.REGISTERED_PROMOTIONS_NOT_IN_PROGRESS -> {
                    val isLastItem = registeredNotInProgressPromotions?.isNotEmpty().getOrDefault() &&
                            registeredPromotionsNotInProgressIndex == registeredNotInProgressPromotions?.size?.minus(1)
                    notInProgressPromotions.add(getRegisteredNotInProgressItem(promotionModel, isLastItem))
                    if (registeredPromotionsNotInProgressIndex != registeredInProgressPromotions?.size?.minus(1)) {
                        registeredPromotionsNotInProgressIndex++
                    }
                }

                UserPromotionsModel.PAST_PROMOTION -> {
                    val isLastItem = pastPromotionsList?.isNotEmpty().getOrDefault() && pastPromotionsIndex == pastPromotionsList?.size?.minus(1)
                    pastPromotions.add(getPastPromotionItem(promotionModel, isLastItem))
                    if (pastPromotionsIndex != pastPromotionsList?.size?.minus(1)) {
                        pastPromotionsIndex++
                    }
                }
            }
        }

        buildPromotionTile(
                rewards = rewards,
                userInfo = userInfo,
                promotions= promotions,
                newPromotions = newPromotions,
                registeredInProgressPromotions = inProgressPromotions,
                registeredNotInProgressPromotions = notInProgressPromotions,
                pastPromotions = pastPromotions
        )
    }

    private fun getRegisteredInProgressPromotions(promotions: List<PromotionsModel>?) =
            promotions?.filter { promotion ->
                promotion.promotionType == UserPromotionsModel.REGISTERED_PROMOTIONS
            }

    private fun getRegisteredNotInProgressPromotions(promotions: List<PromotionsModel>?) =
            promotions?.filter { promotion ->
                promotion.promotionType == UserPromotionsModel.REGISTERED_PROMOTIONS_NOT_IN_PROGRESS
            }

    private fun getPastPromotions(promotions: List<PromotionsModel>?) =
            promotions?.filter { promotion ->
                promotion.promotionType == UserPromotionsModel.PAST_PROMOTION
            }

    private fun getNewPromotionsSize(promotions: List<PromotionsModel>?) =
            promotions?.filter { promotion ->
                promotion.promotionType == UserPromotionsModel.NEW_PROMOTION
            }?.size.getOrDefault()

    private fun getNewPromotionTileItem(promotion: PromotionsModel, index: Int, totalCardsSize: Int): PromotionTileItem {
        return PromotionTileItem(
                promotionId = promotion.promotionId,
                title = promotion.titleText,
                body = promotion.shortDescription.toString(),
                itemIndex = index,
                totalCards = totalCardsSize,
                tileDescription = listOf(
                        promotion.titleText.orEmpty(),
                        promotion.shortDescription.orEmpty()
                ).joinToString(),
                imageUrl = promotion.imageUrl,
                imageUrlADA = promotion.imageAlternateText
        )
    }

    private fun getRegisteredInProgressPromotionItem(
            promotion: PromotionsModel,
            rewards: UserRewardsModel?,
            isLastItem: Boolean
    ): RegisteredPromotionInProgressItem {
        val endDate = parseDate(promotion.endDate, dateResolver)?.let { date ->
            dateResolver.dateToString(
                    date,
                    R.string.MONTH_DATE_YEAR
            )
        }
        val promotionNoOfStay = if (PromotionUtils.isNightsPromotion(promotion)) {
            mrtContentResolver.getString(
                    R.string.PROMOTIONS_NIGHTS_MAXIMUM,
                    promotion.maxHurdle
            )
        } else {
            mrtContentResolver.getString(
                    R.string.NUM_OF_STAYS,
                    promotion.maxHurdle,
                    promotion.hurdleAchieved
            )
        }

        val promotionTitle = PromotionUtils.getPromotionTitleText(promotion, mrtContentResolver) ?: ""
        return RegisteredPromotionInProgressItem(
                promotionId = promotion.promotionId,
                promotionImageUrl = promotion.imageUrl,
                promotionHeader = promotionTitle,
                promotionBody = promotion.description,
                promotionPointsEarned = PromotionUtils.formatPointsEarned(promotion.pointsEarned),
                maxHurdle = promotion.maxHurdle.toInt(),
                hurdleAchieved = promotion.hurdleAchieved,
                promotionNoOfStay = promotionNoOfStay,
                promotionButtonDetail = mrtContentResolver.getString(R.string.BOOK_A_STAY),
                endDate = "${mrtContentResolver.getString(R.string.EARN_UNTIL)} $endDate",
                hurdleProgress = promotion.hurdleAchieved,
                progressDrawable = rewards?.currentLevelType?.getPromotionsProgressDrawable().getOrDefault(),
                rewardLevelType = rewards?.currentLevelType,
                hurdleAchievedString = promotion.hurdleAchieved.toString(),
                isNightsPromotion = PromotionUtils.isNightsPromotion(promotion),
                isTasteOfGoldPromotion = PromotionUtils.shouldHideBonusPoints(promotion.promotionId),
                promotionPointsEarnedTitle = R.string.BONUS_POINTS_EARNED,
                isGlobalPromotion = PromotionUtils.shouldShowBonusEliteNightCredits(
                        promotion.promotionId
                ),
                isLastItem = isLastItem
        )
    }

    private fun getRegisteredNotInProgressItem(
            promotion: PromotionsModel,
            isLastItem: Boolean
    ): RegisteredPromotionNotInProgressItem {
        val endDate = parseDate(promotion.endDate, dateResolver)?.let { date ->
            dateResolver.dateToString(
                    date,
                    R.string.MONTH_DATE_YEAR_SHORT
            )
        }
        val promotionTitle = PromotionUtils.getPromotionTitleText(promotion, mrtContentResolver) ?: ""
        return RegisteredPromotionNotInProgressItem(
                promotionId = promotion.promotionId,
                promotionImageUrl = promotion.imageUrl,
                promotionHeader = promotionTitle,
                promotionPointsEarned = PromotionUtils.formatPointsEarned(promotion.pointsEarned),
                endDate = "${mrtContentResolver.getString(R.string.EARN_UNTIL)} $endDate",
                isTasteOfGoldPromotion = PromotionUtils.shouldHideBonusPoints(promotion.promotionId),
                promotionPointsEarnedTitle = R.string.BONUS_POINTS_EARNED,
                hurdleAchievedString = promotion.hurdleAchieved.toString(),
                isGlobalPromotion = PromotionUtils.shouldShowBonusEliteNightCredits(
                        promotion.promotionId
                ),
                isLastItem = isLastItem
        )
    }

    private fun getPastPromotionItem(promotion: PromotionsModel, isLastItem: Boolean): PastPromotionItem {
        val pointsEarned = promotion.pointsEarned.toString()
                .plus(' ')
                .plus(mrtContentResolver.getString(R.string.BONUS_POINTS_EARNED))
        return PastPromotionItem(
                promotionId = promotion.promotionId,
                promotionHeader = PromotionUtils.getPromotionTitleText(promotion, mrtContentResolver),
                promotionBody = pointsEarned,
                promotionImageUrl = promotion.imageUrl,
                isLastItem = isLastItem
        )
    }

    private fun buildPromotionTile(
            rewards: UserRewardsModel?,
            userInfo: UserInfoModel?,
            promotions: UserPromotionsModel?,
            newPromotions: List<PromotionTileItem>,
            registeredInProgressPromotions: MutableList<RegisteredPromotionInProgressItem>,
            registeredNotInProgressPromotions: MutableList<RegisteredPromotionNotInProgressItem>,
            pastPromotions: MutableList<PastPromotionItem>
    ) {
        if (newPromotions.isEmpty() && registeredInProgressPromotions.isEmpty() && registeredNotInProgressPromotions.isEmpty()) {
            buildEmptyNewPromotionsAndEmptyRegisteredPromotions(rewards, userInfo, promotions, pastPromotions)
        } else if (newPromotions.isNotEmpty() && registeredInProgressPromotions.isEmpty() && registeredNotInProgressPromotions.isEmpty()) {
            buildNewPromotionsAndEmptyRegisteredPromotions(rewards, userInfo, promotions, newPromotions, pastPromotions)
        } else if (newPromotions.isEmpty()) {
            buildEmptyNewPromotionsAndRegisteredPromotions(rewards, userInfo, promotions, registeredInProgressPromotions, registeredNotInProgressPromotions, pastPromotions)
        } else {
            buildNewPromotionsAndRegisteredPromotions(
                    rewards,
                    userInfo,
                    promotions,
                    newPromotions,
                    registeredInProgressPromotions,
                    registeredNotInProgressPromotions,
                    pastPromotions
            )
        }
    }

    private fun buildPastPromotions(position: Int, pastPromotions: MutableList<PastPromotionItem>) {
        stageItemForDisplay(
                position,
                PromotionLandingCategoryHeaderItem(
                        mrtContentResolver.getString(R.string.OLD_PROMOTIONS_TITLE)
                )
        )

        pastPromotions.forEachIndexed { i, item ->
            stageItemForDisplay(position.plus(i + 1), item)
        }
    }

    private fun buildEmptyNewPromotionsAndEmptyRegisteredPromotions(
            rewards: UserRewardsModel?,
            userInfo: UserInfoModel?,
            promotions: UserPromotionsModel?,
            pastPromotions: MutableList<PastPromotionItem>
    ) {
        viewModelScope.launch {
            loadTrendingOffers(rewards = rewards, userInfo = userInfo, promotions = promotions, position = 0)
        }
        viewModelScope.launch {
            loadRecentlyViewedOffers(position = 1)
        }
        viewModelScope.launch {
            loadWishlistOffers(position = 2)
        }
        if (pastPromotions.isNotEmpty()) {
            buildPastPromotions(position = 3, pastPromotions = pastPromotions)
        }
    }

    private fun buildNewPromotionsAndEmptyRegisteredPromotions(
            rewards: UserRewardsModel?,
            userInfo: UserInfoModel?,
            promotions: UserPromotionsModel?,
            newPromotions: List<PromotionTileItem>,
            pastPromotions: MutableList<PastPromotionItem>
    ) {
        stageItemForDisplay(
                key = 0,
                item = CarouselBaseTileListItem(
                        tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                        carouselTileList = newPromotions,
                        contentResolver = mrtContentResolver
                )
        )

        viewModelScope.launch {
            loadTrendingOffers(rewards = rewards, userInfo = userInfo, promotions = promotions, position = 1)
        }
        viewModelScope.launch {
            loadRecentlyViewedOffers(position = 2)
        }
        viewModelScope.launch {
            loadWishlistOffers(position = 3)
        }
        if (pastPromotions.isNotEmpty()) {
            buildPastPromotions(position = 4, pastPromotions = pastPromotions)
        }
    }

    private fun buildEmptyNewPromotionsAndRegisteredPromotions(
            rewards: UserRewardsModel?,
            userInfo: UserInfoModel?,
            promotions: UserPromotionsModel?,
            registeredInProgressPromotions: MutableList<RegisteredPromotionInProgressItem>,
            registeredNotInProgressPromotions: MutableList<RegisteredPromotionNotInProgressItem>,
            pastPromotions: MutableList<PastPromotionItem>
    ) {
        stageItemForDisplay(
                key = 0,
                item = PromotionLandingCategoryHeaderItem(mrtContentResolver.getString(R.string.REG_PROMOTIONS_TITLE))
        )
        var position = 1
        registeredInProgressPromotions.forEach { item ->
            stageItemForDisplay(key = position++, item = item)
        }
        registeredNotInProgressPromotions.forEach { item ->
            stageItemForDisplay(key = position++, item = item)
        }

        viewModelScope.launch {
            loadTrendingOffers(
                    rewards = rewards,
                    userInfo = userInfo,
                    promotions = promotions,
                    position = position.plus(1)
            )
        }
        viewModelScope.launch {
            loadRecentlyViewedOffers(position = position.plus(2))
        }
        viewModelScope.launch {
            loadWishlistOffers(position = position.plus(3))
        }
        if (pastPromotions.isNotEmpty()) {
            buildPastPromotions(position = position.plus(4), pastPromotions = pastPromotions)
        }
    }

    private fun buildNewPromotionsAndRegisteredPromotions(
            rewards: UserRewardsModel?,
            userInfo: UserInfoModel?,
            promotionsModel: UserPromotionsModel?,
            newPromotions: List<PromotionTileItem>,
            registeredInProgressPromotions: MutableList<RegisteredPromotionInProgressItem>,
            registeredNotInProgressPromotions: MutableList<RegisteredPromotionNotInProgressItem>,
            pastPromotions: MutableList<PastPromotionItem>
    ) {
        stageItemForDisplay(
                key = 0,
                item = CarouselBaseTileListItem(
                        tileItemType = CarouselBaseTileListItem.TileItemType.NEW_PROMOTIONS,
                        carouselTileList = newPromotions,
                        contentResolver = mrtContentResolver
                )
        )
        stageItemForDisplay(
                key = 1,
                item = PromotionLandingCategoryHeaderItem(mrtContentResolver.getString(R.string.REG_PROMOTIONS_TITLE))
        )
        var position = 2
        registeredInProgressPromotions.forEach { item ->
            stageItemForDisplay(key = position++, item = item)
        }
        registeredNotInProgressPromotions.forEach { item ->
            stageItemForDisplay(key = position++, item = item)
        }
        viewModelScope.launch {
            loadTrendingOffers(
                    rewards = rewards,
                    userInfo = userInfo,
                    promotions = promotionsModel,
                    position = position.plus(1)
            )
        }
        viewModelScope.launch {
            loadRecentlyViewedOffers(position = position.plus(2))
        }
        viewModelScope.launch {
            loadWishlistOffers(position = position.plus(3))
        }
        if (pastPromotions.isNotEmpty()) {
            buildPastPromotions(position = position.plus(4), pastPromotions = pastPromotions)
        }
    }

    private fun getPrimaryOffersMBoxList() =
            listOf(
                    TargetMbox.Home.TARGET_KEY_HOME_RECOMMEND_FOR_YOU,
            )

    /**
     * function to get DEM Primary Offers Params based on the current data in the DataWrapper.
     * This includes info needed for all 12 primary offers mboxes calls. It uses demPosition
     * as a sort order
     */
    private fun getPrimaryOffersTargetNamesWithParams(
            rewards: UserRewardsModel?,
            userInfo: UserInfoModel?,
            promotions: UserPromotionsModel?,
            daysSinceJoining: Int?,
            promotionId: String?
    ): List<DEMParameter> {
        val primaryOffersMboxList = getPrimaryOffersMBoxList()
        val demParamList: MutableList<DEMParameter> = mutableListOf()
        primaryOffersMboxList.forEach { targetMbox ->
            demParamList.add(
                    DEMParameter.Builder()
                            .setMbox(targetMbox)
                            .addTargetParams(
                                    daysSinceJoining = daysSinceJoining,
                                    userRewards = rewards,
                                    promotionId = promotionId
                            )
                            .addPromotionsParams(
                                    userPromotionsModel = promotions
                            )
                            .addParams(userInfo)
                            .build()
            )
        }
        return demParamList.toList()
    }

    private fun DEMParameter.Builder.addParams(
            userInfo: UserInfoModel?
    ): DEMParameter.Builder = apply {
        userInfo?.addresses?.firstOrNull()?.let {
            addTargetProperty(
                    DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_CITY,
                    it.city
            )
            addTargetProperty(
                    DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY,
                    it.country
            )
        }
    }

    /**
     * Generic Policies for Promotion MBOP offers caching and expiration
     */
    private fun promotionDEMExpirePolicy(): ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_ONE_WEEK) }

    private fun promotionDEMRefreshPolicy(): ExpiryPolicy<List<BaseModel>> =
            { models -> expiryCheckCachePolicy(models, CACHE_EXP_TEN_MINUTES) }

    /**
     * Function to build Generic Standard Carousel
     */
    private fun buildStandardCardCarousel(
            model: List<DEMContent>
    ): GenericItem = CarouselBaseTileListItem(
            tileItemType = CarouselBaseTileListItem.TileItemType.PROMOTIONS_TRENDING_OFFERS,
            carouselTileList = model.toStandardCardItems(
                    isCompact = true,
                    analytics = analytics
            ) {
                viewModelScope.launch {
                    it.destinationUrl?.let { url ->
                        mbopUtils.handleMBOPOffer(
                                url = url,
                                displayFullProgressLoaderEvent = ::sendDisplayFullProgressLoaderEvent,
                                navigateToOfferDetailsEvent = ::sendNavigateToOfferDetailsEvent
                        )
                    } ?: run {
                        it.navigateToWeb()
                    }
                }
            },
            contentResolver = mrtContentResolver
    )

    private fun sendDisplayFullProgressLoaderEvent(isVisible: Boolean) {
        sendEvent(PromotionEvents.DisplayFullScreenProgressLoader(isVisible))
    }

    /**
     * Function to navigate to the offer details screen.
     * If the url is a deep link, navigate via web controller.
     * If the url is a web url with params, convert it to a deep link and navigate via web controller.
     * Otherwise, navigate to the offer details screen with the offer id.
     */
    private fun sendNavigateToOfferDetailsEvent(url: String, offerId: String) {
        viewModelScope.launch {
            val isMbopLocationFlagEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MBOP_LOCATION_DEEPLINK_FEATURE
            )
            when {
                isMbopLocationFlagEnabled && DeepLinkUtils.isDeepLink(url) -> {
                    sendEvent(PromotionEvents.NavigateToWeb(url))
                }

                isMbopLocationFlagEnabled && DeepLinkUtils.hasParams(url) -> {
                    sendEvent(PromotionEvents.NavigateToWeb(mbopUtils.convertWebUrlToDeepLink(url)))
                }

                else -> sendEvent(PromotionEvents.NavigateToOfferDetails(offerId, analytics.pageName()))
            }
        }
    }

    private fun BaseDEMTileItem.navigateToWeb() =
            destinationUrl?.let {
                if (it.isNotEmpty()) {
                    processUrl(it, headlineText.orEmpty())
                }
            }

    private fun processUrl(url: String, title: String = "") {
        sendEvent(PromotionEvents.NavigateToWeb(url, title))
    }

    /**
     * Utility for taking the map of items staged for display and converting it to a list to give
     * to the ViewState.
     *
     */
    private fun updateTiles() {
        updateState {
            copy(promotionList = currentState.promotionList diffUtil displayMap.toSortedMap().values.toList())
        }
    }

    /**
     * Utility to add item to display map and then optionally update ViewState
     *
     * pass null item for generic item when you wish to delete an already visible cell
     */
    private fun stageItemForDisplay(key: Int, item: GenericItem?) {
        if (item != null) {
            displayMap[key] = item
        } else {
            displayMap.remove(key)
        }
        updateTiles()
    }

    /**
     * Load Trending offers from MBOX Key mapping
     * @param rewards
     * @param userInfo
     * @param position
     */
    private suspend fun loadTrendingOffers(
        rewards: UserRewardsModel?,
        userInfo: UserInfoModel?,
        promotions: UserPromotionsModel?,
        position: Int
    ) {
        val validPrimaryOffersList: MutableList<DEMContent> = mutableListOf()
        val daysSinceJoining = rewards?.daysSinceJoining(dateResolver).getOrDefault()
        val promotionId = sharedPrefs.getString(SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION, null)

        demRepository.fetchDynamicContent(
                demList = getPrimaryOffersTargetNamesWithParams(
                    rewards,
                    userInfo,
                    promotions,
                    daysSinceJoining,
                    promotionId
                ),
                cachePolicy = promotionDEMRefreshPolicy(),
                targetExpPolicy = promotionDEMExpirePolicy()
        ).collect { response ->
            response.takeIf { it.isSuccess }?.value()?.let {
                it.sortedBy { primaryOffersList -> primaryOffersList.position }.filterNotNull().forEach { demModel ->
                    val validPrimaryOffer = demModel.demContentList.filter { primaryOfferDemContent ->
                        primaryOfferDemContent.destinationUrl.isNotEmpty() &&
                                primaryOfferDemContent.headLineText.isNotEmpty() &&
                                primaryOfferDemContent.imageUrl.isNotEmpty()
                    }
                    if (validPrimaryOffer.isNotEmpty()) {
                        validPrimaryOffersList.addAll(validPrimaryOffer)
                    }
                }
                if (validPrimaryOffersList.isNotEmpty()) {
                    stageItemForDisplay(
                            key = position,
                            item = buildStandardCardCarousel(validPrimaryOffersList)
                    )
                }
            }
        }
    }

    /**
     * Load Wishlist properties Tile with hardcoded offers count showing
     * @param position
     */
    private suspend fun loadWishlistOffers(position: Int) {
        wishlistFlow.collectLatest { wishlistLoadingState ->
            val wishLists = wishlistLoadingState.value()?.wishlistList
            val wishListPropertyIds = mutableListOf<String>()
            if (wishlistLoadingState.isSuccess) {
                //loop through each wish list and build the item and add to list

                wishLists?.forEach { userWishList ->
                    wishListPropertyIds.addAll(userWishList.properties.orEmpty())
                }

                // add logs to analyze APP-57873
                CrashReporter.leaveBreadcrumbMessageForPropertyList(
                    this.javaClass.simpleName,
                    "loadWishlistOffers>wishListPropertyIds",
                    wishListPropertyIds
                )
                val wishlistProperties =
                        propertyRepository.getPropertyInformation(wishListPropertyIds)
                                .observeProperties(wishListPropertyIds.size)
                                .filterSuccessfulValues().first()

                val maxWishlistProperties = wishlistProperties.let { list ->
                    if (list.size >= PROPERTIES_MAX_LENGTH) {
                        // Randomize the list if properties length greater than 7
                        list.shuffled().take(PROPERTIES_MAX_LENGTH).toList()
                    } else {
                        list
                    }
                }

                if (maxWishlistProperties.isNotEmpty()) {
                    val wishlistPropertyTile = CarouselBaseTileListItem(
                            tileItemType = CarouselBaseTileListItem.TileItemType.PROMOTIONS_WISHLIST_OFFERS,
                            carouselTileList = maxWishlistProperties.mapIndexed { index, property ->
                                val title = property.getLocalizedPropertyName()

                                WishlistPropertyTileItem(
                                        title = title,
                                        itemIndex = index + 1,
                                        totalCards = maxWishlistProperties.size,
                                        tileDescription = title,
                                        imageUrl = property.getPrimaryImage()?.imageUrl,
                                        propertyCode = property.propertyCode,
                                        //If showBannerUIFF is on then we are displaying maximum 3 offers count tag on Wishlist property tile item
                                        offerCount = if (showBannerUIFeatureFlag) 3 else 0,
                                        action = this@PromotionsLandingViewModel
                                )
                            },
                            contentResolver = mrtContentResolver
                    )
                    stageItemForDisplay(position, wishlistPropertyTile)
                }
            }
        }
    }

    /**
     * Load Recently Viewed Tile with hardcoded offers count showing
     * @param position
     */
    private suspend fun loadRecentlyViewedOffers(position: Int) {
        recentViewedRepository.buildRecentlyViewedCarousel(
                tileItemType = CarouselBaseTileListItem.TileItemType.PROMOTIONS_RECOMMENDED_FOR_YOU,
                includesEvents = false,
                maxTotalItems = PROPERTIES_MAX_LENGTH,
                shuffled = true,
                actions = this@PromotionsLandingViewModel
        ).collectLatest {
            stageItemForDisplay(position, it)
        }
    }
}
