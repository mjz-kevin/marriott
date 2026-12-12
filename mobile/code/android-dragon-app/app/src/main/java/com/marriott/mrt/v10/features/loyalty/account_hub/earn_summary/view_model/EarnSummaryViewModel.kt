package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.EarnSummaryEncLimitedBrand
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.toDate
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findEarnSummaryMemberLevelTypeDrawableResId
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCoBrandLoyaltyOfferColor
import com.marriott.mrt.v10.core.util.diffUtil
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.common.StretchMessageUtils.getStretchMessagingType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarnSummaryTileItemType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarnSummaryWhatYouEarnedTileItemActions
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryPromotionDisclaimerTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryViewAllCtaAction
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryViewAllCtaTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryWhatYouEarnedHeaderTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.adapter_model.EarningSummaryWhatYouEarnedTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils.EarnSummaryBrandShops
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.utils.EarnSummaryUtils
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandEarnSummaryItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.toCoBrandEarnSummaryItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class EarnSummaryViewModel @Inject constructor(
        private val propertyRepository: PropertyRepository,
        private val userRepository: UserRepository,
        private val coBrandRepository: CoBrandRepository,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val mrtContentResolver: MRTContentResolver,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val sharedPrefs: SharedPreferences,
        private val authManager: AuthManager,
        private val brandInfo: BrandInfo,
        private val analytics: EarnSummaryAnalytics
) :
    MarriottBaseViewModel<EarnSummaryViewState, EarnSummaryEvents>(analytics),
    EarnSummaryWhatYouEarnedTileItemActions,
    EarningSummaryViewAllCtaAction {

    private val displayMap: MutableMap<Int, List<GenericItem>> = LinkedHashMap()

    private lateinit var propertyCode: String
    private lateinit var brandCode: String
    private var currentTier: String? = null
    private var nextTier: String? = null
    private var iconTint: Int = 0
    private var userRewardsModel: UserRewardsModel? = null
    private var isStretchMessageEnabled: Boolean =
            FeatureFlagEntry.MRT_STRETCH_MESSAGE_FEATURE.defaultValueAsBoolean

    override fun buildInitialState() = EarnSummaryViewState()

    fun init(propertyCode: String, brandCode: String) {
        buildWhatYouEarnedSkeletonLoaders()
        this.propertyCode = propertyCode
        this.brandCode = brandCode
        viewModelScope.launch {
            isStretchMessageEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_STRETCH_MESSAGE_FEATURE
            )
            loadUserInfo(configRepository.config().first().eliteNightCreditsLimitedBrands)
        }
        viewModelScope.launch {
            loadPropertyInfo()
        }
    }

    private suspend fun loadEarningSummaryBrandShops(propertyInfoModel: PropertyInfoModel?) {
        configRepository.config().collect { configModel ->
            // Attempt to find the brand details by brand code
            val selectedShopBrandDetails = configModel.earningSummaryBrandShops.find {
                it.brandCode == propertyInfoModel?.brandCode
            } ?: configModel.earningSummaryBrandShops.find {
                it.brandCode == EarnSummaryBrandShops.OTHER.brandCode
            } // Fallback to "OTHER" brand if no match found

            updateState {
                copy(
                        shopBrandImgUrl = selectedShopBrandDetails?.imageUrl.getOrDefault(),
                        shopBrandCtaUrl = selectedShopBrandDetails?.shopUrl.getOrDefault(),
                        shopBrandHeader = mrtContentResolver.getString(
                                EarnSummaryBrandShops.getHeaderByBrandCode(
                                        propertyInfoModel?.brandCode
                                                ?: EarnSummaryBrandShops.OTHER.brandCode
                                ).getOrDefault()
                        ),
                        shopBrandDescription = mrtContentResolver.getString(
                                EarnSummaryBrandShops.getDescriptionByBrandCode(
                                        propertyInfoModel?.brandCode
                                                ?: EarnSummaryBrandShops.OTHER.brandCode
                                ).getOrDefault()
                        )
                )
            }
        }

    }

    fun onShopBrandClicked() {
        analytics.trackEarnSummaryShopClicked()
        if (currentState.shopBrandCtaUrl.isNotEmpty()) {
            sendEvent(EarnSummaryEvents.NavigateToWebView(currentState.shopBrandCtaUrl))
        }
    }

    fun onCloseClicked() {
        sendEvent(EarnSummaryEvents.NavigateBackEvent)
    }

    override fun onAccountActivityClicked() {
        sendEvent(EarnSummaryEvents.NavigateToAccountActivity)
    }

    override fun onWhatYouEarningTileItemClicked(earnSummaryTileItemType: EarnSummaryTileItemType) {
        userRewardsModel?.let {
            when (earnSummaryTileItemType) {
                EarnSummaryTileItemType.STATUS_SUMMARY -> {
                    sendEvent(EarnSummaryEvents.NavigateToBenefits(it.currentLevelType))
                }

                EarnSummaryTileItemType.ENC_SUMMARY -> {
                    sendEvent(EarnSummaryEvents.NavigateToBenefits(getStretchMessageNavigation(it)))
                }

                else -> {
                    // no-op
                }
            }
        }
    }

    private suspend fun loadUserInfo(
            limitedBrands: List<EarnSummaryEncLimitedBrand>
    ) {
        val rewardsFlow = userRepository.rewards.observeUser().filterTerminalValues()
        val accountActivityFlow =
                userRepository.accountActivity.observeUser().filterTerminalValues()

        combine(
                rewardsFlow,
                accountActivityFlow
        ) { rewardsLoadingState, accountActivityLoadingState ->

            val rewardsModel = rewardsLoadingState.successValue()
            val accountActivityModel = accountActivityLoadingState.successValue()
            EarnSummaryData(rewardsModel, accountActivityModel)
        }.collectLatest { summaryData ->
            val userRewardsModel = summaryData.rewardsModel
            val userAccountActivityModel = summaryData.accountActivityModel

            if (userRewardsModel != null && userAccountActivityModel != null) {
                this.userRewardsModel = userRewardsModel
                val accountActivityDetails = userAccountActivityModel.pastTripDetails.first()

                currentTier = userRewardsModel.currentLevelType
                nextTier = userRewardsModel.nextLevelTypeCode

                iconTint = userRewardsModel.currentLevelType.findRewardLevelColorByCode()
                buildWhatYouEarnedMemberRibbon()
                buildWhatYouEarnedListItems(
                        userRewardsModel,
                        accountActivityDetails,
                        startDate = accountActivityDetails.startDate.time.getOrDefault(),
                        endDate = accountActivityDetails.endDate?.time.getOrDefault(),
                        limitedBrands = limitedBrands
                )
            }
        }
    }

    private fun buildWhatYouEarnedMemberRibbon() {
        updateState {
            copy(
                    memberRibbonImageResourceId = userRewardsModel?.currentLevelType.findEarnSummaryMemberLevelTypeDrawableResId()
            )
        }
    }

    /**
     * Build all of the earnings breakdown generic items
     *
     * Each generic item will be built by a separate function and if
     * null is returned by that function, we do not add it to the list
     */
    private fun buildWhatYouEarnedListItems(
            userRewards: UserRewardsModel,
            accountActivityDetails: AccountActivityDetails,
            startDate: Long,
            endDate: Long,
            limitedBrands: List<EarnSummaryEncLimitedBrand>
    ) {
        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_WHAT_YOU_EARNED_HEADER,
                getWhatYouEarnedHeader()
        )

        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_EXPLORE_NEW_BENEFITS_ITEM,
                getWhatYouEarnedEliteStatus(
                        userRewards
                )
        )

        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_ENC_ITEM,
                getWhatYouEarnedEncItem(
                        userRewards = userRewards,
                        startDate = startDate,
                        endDate = endDate,
                        limitedBrands = limitedBrands
                )
        )

        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_POINTS_ITEM,
                getWhatYouEarnedPointsItems(
                        levelDescription = userRewards.currentLevelTypeDescription,
                        accountActivityDetails = accountActivityDetails
                )
        )

        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_PROMOTION_MESSAGE_ITEM,
                getPromotionDisclaimerItem(userRewards.currentLevelType)
        )

        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_VIEW_ACTIVITY_CTA_ITEM,
                EarningSummaryViewAllCtaTileItem(this@EarnSummaryViewModel)
        )

        updateTiles()
    }

    private fun buildWhatYouEarnedSkeletonLoaders() {
        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_WHAT_YOU_EARNED_HEADER,
                EarningSummaryWhatYouEarnedHeaderTileItem(R.string.EARN_SUMMARY_WHAT_YOU_EARNED)
        )

        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_ENC_ITEM,
                SkeletonLoaderItem(
                        R.layout.loyalty_list_item_earn_summary_what_you_earned_skeleton_10
                )
        )
        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_POINTS_ITEM,
                SkeletonLoaderItem(
                        R.layout.loyalty_list_item_earn_summary_what_you_earned_skeleton_10
                )
        )
        stageItemForDisplay(
                TargetMbox.EARNING_SUMMARY_VIEW_ACTIVITY_CTA_ITEM,
                EarningSummaryViewAllCtaTileItem(this@EarnSummaryViewModel)
        )
        updateTiles()
    }

    private fun getWhatYouEarnedHeader(): GenericItem =
            EarningSummaryWhatYouEarnedHeaderTileItem(
                    headerText = R.string.EARN_SUMMARY_WHAT_YOU_EARNED
            )

    private fun getWhatYouEarnedEliteStatus(
            userRewardsModel: UserRewardsModel,
    ): GenericItem? {
        return if (shouldShowTierStatus()) {
            EarningSummaryWhatYouEarnedTileItem(
                    tileIcon = R.drawable.ic_ico_elitestatus_10,
                    tileIconTint = iconTint,
                    whatYouEarnedHeader = mrtContentResolver.getString(
                            R.string.EARN_SUMMARY_ELITE_STATUS,
                            userRewardsModel.currentLevelTypeDescription
                    ),
                    levelType = userRewardsModel.currentLevelType,
                    whatYouEarnedCta = mrtContentResolver.getString(
                            R.string.EARN_SUMMARY_EXPLORE_BENEFITS
                    ),
                    tileItemType = EarnSummaryTileItemType.STATUS_SUMMARY,
                    actions = this@EarnSummaryViewModel
            )
        } else {
            null
        }
    }

    private fun getWhatYouEarnedEncItem(
            userRewards: UserRewardsModel,
            startDate: Long,
            endDate: Long,
            limitedBrands: List<EarnSummaryEncLimitedBrand>
    ): GenericItem? {
        val numOfEliteNightCredits = EarnSummaryUtils.getNumberOfEliteNightCredits(
                startDate = startDate.toDate(),
                endDate = endDate.toDate(),
                brandCode = this.brandCode,
                limitedBrands = limitedBrands
        )

        return if (numOfEliteNightCredits > 0) {
            EarningSummaryWhatYouEarnedTileItem(
                    tileIcon = R.drawable.ic_enc_10,
                    tileIconTint = iconTint,
                    whatYouEarnedHeader = mrtContentResolver.getString(
                            R.string.EARN_SUMMARY_ENC,
                            numOfEliteNightCredits
                    ),
                    whatYouEarnedCta = getNightsAwayStretchMessage(userRewards),
                    levelType = userRewards.currentLevelType,
                    tileItemType = EarnSummaryTileItemType.ENC_SUMMARY,
                    actions = this@EarnSummaryViewModel
            )
        } else {
            null
        }
    }

    private fun getWhatYouEarnedPointsItems(
            levelDescription: String,
            accountActivityDetails: AccountActivityDetails
    ): GenericItem? {
        return if (accountActivityDetails.pointsEarned > 0) {
            accountActivityDetails.activity?.let { accountActivity ->
                EarningSummaryWhatYouEarnedTileItem(
                        tileIcon = R.drawable.ic_earn_points_tile_icon,
                        tileIconTint = iconTint,
                        whatYouEarnedHeader = mrtContentResolver.getString(
                                R.string.EARN_SUMMARY_POINTS,
                                accountActivityDetails.pointsEarned
                        ),
                        basePointsText = mrtContentResolver.getString(
                                R.string.EARN_SUMMARY_BASE_POINTS,
                                accountActivity.baseEarning
                        ),
                        bonusPointsText = if (accountActivity.eliteEarning > 0) {
                            mrtContentResolver.getString(
                                    R.string.EARN_SUMMARY_ELITE_POINTS,
                                    accountActivity.eliteEarning,
                                    levelDescription
                            )
                        } else {
                            ""
                        },
                        extraPointsText = if (accountActivity.extraEarning > 0) {
                            mrtContentResolver.getString(
                                    R.string.POINTS_EXTRA,
                                    "+" + accountActivity.extraEarning
                            )
                        } else {
                            ""
                        },
                        isDividerVisible = false,
                        tileItemType = EarnSummaryTileItemType.POINTS_SUMMARY,
                        actions = this@EarnSummaryViewModel
                )
            }
        } else {
            null
        }
    }

    private fun getPromotionDisclaimerItem(
            currentLevelType: String
    ): GenericItem? {
        val promotionId = sharedPrefs.getString(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                null
        )
        val promotionCardColorPair =
                currentLevelType.getPromotionDisclaimerBackgroundAndStrokeColor()
        return if (promotionId != null) {
            EarningSummaryPromotionDisclaimerTileItem(
                    tileIcon = R.drawable.ic_sparkle_trophy_10,
                    tileIconTint = iconTint,
                    cardTint = promotionCardColorPair.first, // We want the dark mode assets only
                    cardStrokeColor = promotionCardColorPair.second,
                    promotionDisclaimerText = R.string.EARN_SUMMARY_PROMOTION_DISCLAIMER
            )
        } else {
            null
        }
    }

    private suspend fun loadPropertyInfo() {
        val propertyInfoLoadingState = propertyRepository.getPropertyInformation(propertyCode)
                .observeProperty().filterTerminalValues().first()

        val propertyInfoModel = propertyInfoLoadingState.successValue()

        propertyInfoModel?.let {
            showStayPropertyInfo(it)
        } ?: updateState {
            copy(
                    isPropertyLoading = true
            )
        }
        loadEarningSummaryBrandShops(propertyInfoModel)
    }

    private fun getNightsAwayStretchMessage(
            userRewardsModel: UserRewardsModel
    ): String {
        val messagingType = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = userRewardsModel.eliteNightsToAchieveNext.getOrDefault(),
                eliteNightsToRenewCurrentLevel = userRewardsModel.eliteNightsToRenewCurrent.getOrDefault(),
                currentLevel = userRewardsModel.currentLevelType,
                eliteLifetimeLevel = userRewardsModel.eliteLifeTimeLevel.getOrDefault(),
                isStretchMessageEnabled = isStretchMessageEnabled
        )

        return when (messagingType) {
            StretchMessageUtils.StretchMessageType.RENEWAL ->
                mrtContentResolver.getString(
                        R.string.EARN_SUMMARY_STRETCH_MESSAGE_RENEWAL,
                        userRewardsModel.eliteNightsToRenewCurrent
                )

            StretchMessageUtils.StretchMessageType.NEXT_LEVEL ->
                mrtContentResolver.getString(
                        R.string.EARN_SUMMARY_STRETCH_MESSAGE_ACHIEVER,
                        userRewardsModel.eliteNightsToAchieveNext,
                        RewardLevelTypes.getNameForCurrentRewardsLevel(
                                mrtContentResolver,
                                userRewardsModel.nextLevelTypeCode
                        )
                )

            StretchMessageUtils.StretchMessageType.NONE -> ""
        }
    }

    private fun getStretchMessageNavigation(userRewards: UserRewardsModel): String {
        val messagingType = getStretchMessagingType(
                eliteNightsToAchieveNextLevel = userRewards.eliteNightsToAchieveNext.getOrDefault(),
                eliteNightsToRenewCurrentLevel = userRewards.eliteNightsToRenewCurrent.getOrDefault(),
                currentLevel = userRewards.currentLevelType,
                eliteLifetimeLevel = userRewards.eliteLifeTimeLevel.getOrDefault(),
                isStretchMessageEnabled = isStretchMessageEnabled
        )

        return when (messagingType) {
            StretchMessageUtils.StretchMessageType.RENEWAL -> userRewards.currentLevelType
            StretchMessageUtils.StretchMessageType.NEXT_LEVEL -> userRewards.nextLevelTypeCode
            else -> RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
        }
    }

    private fun shouldShowTierStatus(): Boolean {
        val shouldShowTierStatusKey = SharedPreferenceConstants
                .LoyaltyPrefs.Keys
                .getEarnSummaryShouldShowStatusUpgradeKey(
                        customerId = authManager.customerId
                )
        val shouldShowTierStatus = sharedPrefs.getBoolean(
                shouldShowTierStatusKey,
                false
        )

        // Update to false before returning
        sharedPrefs.edit().putBoolean(
                shouldShowTierStatusKey,
                false
        ).apply()

        return shouldShowTierStatus
    }

    private fun showStayPropertyInfo(propertyInfo: PropertyInfoModel) {
        val brandLogo = brandInfo.getBrandLogo(
                propertyInfo.brandCode,
                propertyInfo.propertyCode,
                propertyInfo.hasUniqueLogo
        ).getOrDefault()

        updateState {
            copy(
                    propertyName = propertyInfo.propertyName,
                    propertyImageUrl = propertyInfo.getPrimaryImage()?.imageUrl,
                    propertyBrandCode = propertyInfo.brandCode.getOrDefault(),
                    hotelLogoResId = brandLogo,
                    isPropertyLoading = false
            )
        }
    }

    private suspend fun buildLoyaltyEarningsMboxTileItems(
            userRewards: UserRewardsModel,
            coBrandDEMModel: DEMModel
    ): List<CoBrandEarnSummaryItem> {
        val loyaltyEarningsMboxList: MutableList<CoBrandEarnSummaryItem> = mutableListOf()
        val mBoxContentItems = coBrandDEMModel.demContentList.map {
            it.toCoBrandEarnSummaryItem(
                    formattedUrl = it.destinationUrl,
                    ribbonColorResourceId = userRewards.currentLevelType.getCoBrandLoyaltyOfferColor(),
                    analytics = analytics,
                    event = { baseDEMTileItem ->
                        navigateToCoBrandWebView(baseDEMTileItem)
                    }
            )
        }
        loyaltyEarningsMboxList.addAll(mBoxContentItems)
        return loyaltyEarningsMboxList
    }

    /**
     * This function is responsible for navigating to CoBrand WebView
     *
     * @param baseDEMTileItem
     */
    private fun navigateToCoBrandWebView(baseDEMTileItem: BaseDEMTileItem) =
        sendEvent(
                EarnSummaryEvents.NavigateToCoBrandWebView(
                        baseDEMTileItem.destinationUrl.getOrDefault()
                )
        )

    private fun shouldDisplaySkeletonLoader(shouldDisplay: Boolean = true) {
        if (shouldDisplay) {
            stageItemForDisplay(
                    TargetMbox.EARNING_SUMMARY_COBRAND_ITEM,
                    CoBrandEarnSummaryItem(isLoading = true, event = {}),
                    updateTiles = true
            )
        } else {
            // Remove item from display map
            stageItemForDisplay(
                    key = TargetMbox.EARNING_SUMMARY_COBRAND_ITEM,
                    item = null,
                    updateTiles = true
            )
        }
    }

    private fun stageItemForDisplay(key: Int, item: GenericItem?, updateTiles: Boolean = false) {
        stageItemForDisplay(key, item?.let { listOf(it) }, updateTiles)
    }

    private fun stageItemForDisplay(
            key: Int,
            items: List<GenericItem>?,
            updateTiles: Boolean = false
    ) {
        if (!items.isNullOrEmpty()) {
            displayMap[key] = items
        } else {
            displayMap.remove(key)
        }

        if (updateTiles) {
            updateTiles()
        }
    }

    private fun updateTiles() {
        updateState {
            copy(
                    loyaltyEarningsListItems = currentState.loyaltyEarningsListItems diffUtil displayMap.toSortedMap(
                            compareBy<Int> {
                                it
                            }.thenBy { // Ascending the key's order of LinkedHashMap
                                it
                            }
                    ).values.flatten().toList(),
            )
        }
    }

    /**
     * Get the promotion disclaimer card background color and stroke color
     * These colors are ties to the userRewards.currentLevelType value
     *
     * @return Pair(Background Color, Stroke Color)
     */
    private fun String?.getPromotionDisclaimerBackgroundAndStrokeColor() =
            when (this) {
                LevelType.BASIC_MRD_MEMBER,
                LevelType.BASIC_MGD_MEMBER -> Pair(R.color.member_light, R.color.member_solid)

                LevelType.SILVER_LIFETIME_MEMBER,
                LevelType.SILVER_ACHIEVER_MEMBER,
                LevelType.SILVER_REFERRAL_MEMBER -> Pair(R.color.silver_light, R.color.silver_solid)

                LevelType.GOLD_LIFETIME_MEMBER,
                LevelType.GOLD_ACHIEVER_MEMBER,
                LevelType.GOLD_REFERRAL_MEMBER -> Pair(R.color.gold_light, R.color.gold_solid)

                LevelType.PLATINUM_LIFETIME_MEMBER,
                LevelType.PLATINUM_ACHIEVER_MEMBER,
                LevelType.PLATINUM_REFERRAL_MEMBER -> Pair(
                        R.color.platinum_light,
                        R.color.platinum_solid
                )

                LevelType.TITANIUM_ACHIEVER_MEMBER,
                LevelType.TITANIUM_REFERRAL_MEMBER -> Pair(
                        R.color.titanium_light,
                        R.color.titanium_solid
                )

                LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                LevelType.AMBASSADOR_REFERRAL_MEMBER,
                LevelType.TITANIUM_LIFETIME_ELITE_MEMBER -> Pair(
                        R.color.ambassador_light,
                        R.color.ambassador_solid
                )

                else -> Pair(0, 0)
            }
}

private data class EarnSummaryData(
        val rewardsModel: UserRewardsModel? = null,
        val accountActivityModel: UserAccountActivityModel? = null
)
