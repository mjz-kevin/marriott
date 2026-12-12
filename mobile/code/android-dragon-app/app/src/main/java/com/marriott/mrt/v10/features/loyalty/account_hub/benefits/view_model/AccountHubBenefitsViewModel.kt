package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.benefits.AccountHubBenefitsRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.LocaleUtils.isCNLocale
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCoBrandLoyaltyOfferColor
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.toAccountHubBenefitsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.parseDate
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.toCoBrandLoyaltyOfferItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class AccountHubBenefitsViewModel @Inject constructor(
        userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val contentResolver: MRTContentResolver,
        private val benefitsRepository: AccountHubBenefitsRepository,
        private val coBrandRepository: CoBrandRepository,
        private val mrtDateResolver: MRTDateResolver,
        private val authManager: AuthManager,
        private val analytics: AccountHubBenefitsAnalytics,
) : MarriottBaseViewModel<AccountHubBenefitsState, AccountHubBenefitsEvent>(analytics) {

    companion object {
        const val MEMBER_RANKING = 0
        const val SILVER_RANKING = 1
        const val GOLD_RANKING = 2
        const val PLATINUM_RANKING = 3
        const val TITANIUM_RANKING = 4
        const val AMBASSADOR_RANKING = 5

        val userLevelRankings = mapOf(
                Pair(RewardsLevels.BASIC, MEMBER_RANKING),
                Pair(RewardsLevels.SILVER, SILVER_RANKING),
                Pair(RewardsLevels.GOLD, GOLD_RANKING),
                Pair(RewardsLevels.PLATINUM, PLATINUM_RANKING),
                Pair(RewardsLevels.TITANIUM, TITANIUM_RANKING),
                Pair(RewardsLevels.AMBASSADOR, AMBASSADOR_RANKING),
        )

        private const val BENEFITS_ITEM_LOAD_DELAY = 50L
    }

    private var mboxItems: List<CoBrandLoyaltyOfferItem> = emptyList()
    private val userRewardsModelFlow = userRepository.rewards.observeUser().filterTerminalValues()
    private var benefitsCurrentEliteTierPosition: Int = Int.MIN_VALUE

    init {
        loadUserInfo()
        observeSignedInStatus()
    }

    override fun buildInitialState() = AccountHubBenefitsState()

    fun onBenefitsCardClicked(benefit: AccountHubBenefitsTileItem) {
        sendEvent(AccountHubBenefitsEvent.NavigateToPartnerBenefitsBottomSheet(benefit))
    }

    fun trackBenefitsPageViewed(item: AccountHubBenefitsCarouselListItem) {
        analytics.trackBenefitsPageViewed(
                contentResolver.getString(item.memberLevelText, Locale.US)
        )
    }

    /**
     *  This method fetches benefits account_hub_benefits_list.json file
     *  based on the carousel position index.
     *
     *  The carousel position is coupled to the member level
     *
     *  @param position the carousel position index
     */
    fun buildBenefitsForCarouselPosition(
            position: Int
    ) {
        updateBenefits(benefits = emptyList())
        updateMboxes(emptyList())
        benefitsCurrentEliteTierPosition = position
        val benefits = when (position) {
            SILVER_RANKING -> {
                displaySilverBenefitsMbox()
                benefitsRepository.getBenefits(
                        RewardLevelTypes.LevelDescription.SILVER
                )
            }

            GOLD_RANKING -> benefitsRepository.getBenefits(
                    RewardLevelTypes.LevelDescription.GOLD
            )

            PLATINUM_RANKING -> benefitsRepository.getBenefits(
                    RewardLevelTypes.LevelDescription.PLATINUM
            )

            TITANIUM_RANKING -> benefitsRepository.getBenefits(
                    RewardLevelTypes.LevelDescription.TITANIUM
            )

            AMBASSADOR_RANKING -> benefitsRepository.getBenefits(
                    RewardLevelTypes.LevelDescription.AMBASSADOR
            )

            else -> benefitsRepository.getBenefits(
                    RewardLevelTypes.LevelDescription.BASIC
            )
        }

        viewModelScope.launch {
            val eliteLevel = userRewardsModelFlow.first()
                    .value()?.currentLevelType.getRewardLevelDescription()
            delay(BENEFITS_ITEM_LOAD_DELAY)
            updateBenefits(
                    benefits = benefits,
                    eliteLevel = eliteLevel
            )
        }
    }

    fun onBackClicked() {
        sendEvent(
                AccountHubBenefitsEvent.OnBackClicked
        )
    }

    /**
     * Method to show user correct benefits tile
     * If coming from a deeplink we are sending the level description,
     * so we want to check against that first
     *
     * If the level description check returns null we can assume a level code
     * has been sent and check that accordingly
     */
    fun handleBenefitArgRedirection(memberLevel: String) {
        val rewardLevel = getRewardsLevel(memberLevel)
                ?: RewardLevelTypes.getRewardsLevel(memberLevel)
        updateState {
            copy(
                    startPos = userLevelRankings[
                            rewardLevel
                    ] ?: 0
            )
        }
    }

    /**
     * Function to check the deeplink arguments that send a level description instead of level code
     * We want to use this instead of RewardsLevelTypes.getRewardsLevel because it will default to null
     * When null is returned we can assume the navarg passed is a level code and do our normal check
     */
    private fun getRewardsLevel(currentLevel: String): RewardsLevels? {
        return when (currentLevel.lowercase()) {
            RewardLevelTypes.LevelDescription.BASIC.lowercase() -> RewardsLevels.BASIC
            RewardLevelTypes.LevelDescription.SILVER.lowercase() -> RewardsLevels.SILVER
            RewardLevelTypes.LevelDescription.GOLD.lowercase() -> RewardsLevels.GOLD
            RewardLevelTypes.LevelDescription.PLATINUM.lowercase() -> RewardsLevels.PLATINUM
            RewardLevelTypes.LevelDescription.TITANIUM.lowercase() -> RewardsLevels.TITANIUM
            RewardLevelTypes.LevelDescription.AMBASSADOR.lowercase() -> RewardsLevels.AMBASSADOR
            else -> null
        }
    }

    private fun loadUserInfo() = viewModelScope.launch {
        val userRewardsModel = userRewardsModelFlow.first().value()
        val configModel = configRepository.config().first()

        buildHeaderCarousel(userRewardsModel, configModel)
    }

    private fun buildHeaderCarousel(userRewardsModel: UserRewardsModel?, configModel: ConfigModel) {
        updateState {
            copy(
                    headerItems = buildHeaderCarouselListItems(userRewardsModel, configModel)
            )
        }
    }

    private fun buildHeaderCarouselListItems(
            userRewardsModel: UserRewardsModel?,
            configModel: ConfigModel
    ): List<AccountHubBenefitsCarouselListItem> {
        val rewardsLevel = RewardLevelTypes.getRewardsLevel(userRewardsModel?.currentLevelType)
        val rewardsRanking = userLevelRankings[rewardsLevel] ?: MEMBER_RANKING

        val ambassadorQualifyingSpend = RewardLevelTypes.getTotalQualifiedSpendAmount(
                configModel.rewardsAccountRequiredLevelRevenue,
                RewardsLevels.AMBASSADOR
        ).toString()

        return listOf(
                buildMemberCarouselTile(userRewardsModel),
                buildSilverCarouselTile(rewardsRanking),
                buildGoldCarouselTile(rewardsRanking),
                buildPlatinumCarouselTile(rewardsRanking),
                buildTitaniumCarouselTile(rewardsRanking),
                buildAmbassadorCarouselTile(rewardsRanking, ambassadorQualifyingSpend)
        )
    }

    private fun buildMemberCarouselTile(
            userRewards: UserRewardsModel?
    ): AccountHubBenefitsCarouselListItem {
        val subTitle = if (userRewards != null) {
            if (isCNLocale()) {
                val enrollmentYear = parseDate(userRewards.enrollmentDate, mrtDateResolver)?.let { date ->
                    mrtDateResolver.dateToString(
                        date,
                        R.string.DATE_YEAR
                    )
                }.getOrDefault("")
                val enrollmentMonth = parseDate(userRewards.enrollmentDate, mrtDateResolver)?.let { date ->
                    mrtDateResolver.dateToString(
                        date,
                        R.string.DATE_MONTH
                    )
                }.getOrDefault("")
                String.format(
                    contentResolver.getString(
                        R.string.PROFILE_HUB_ENROLLED_SINCE_JOINING,
                        enrollmentYear,
                        enrollmentMonth
                    )
                )
            } else {
                val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
                val formattedDateJoined = try {
                    val date = formatter.parse(userRewards.enrollmentDate)
                    DateTimeFormatter.ofPattern("MMMM yyyy").format(date)
                } catch (e: DateTimeParseException) {
                    // this will not print a pretty value because the datetime pattern is not retained
                    // if an error appears in Embrace, we will need to reconstruct the pattern
                    val dateTimeFormatterString = formatter.toString()
                    val errorMessage = "enrollmentDate#$dateTimeFormatterString"

                    CrashReporter.logWarning(
                        title = "DTPE enrollmentDate Error",
                        properties = mapOf(
                            "EventName" to "dateTimeParseException#buildMemberCarouselTile",
                            "errorMessage" to errorMessage
                        )
                    )
                    ""
                }
                contentResolver.getString(
                    R.string.BENEFITS_MEMBER_DATE_JOINED,
                    formattedDateJoined
                )
            }
        } else {
            contentResolver.getString(R.string.SIGNED_OUT_ACCOUNT_MEMBER_TIER_BASIC_REQUIREMENT)
        }
        return AccountHubBenefitsCarouselListItem(
                memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI,
                subTitle = subTitle,
                memberIcon = R.drawable.ic_ico_elitestatus_10,
                memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_member_10,
                memberLevelRanking = MEMBER_RANKING
        )
    }

    private fun buildSilverCarouselTile(
            rewardsRanking: Int
    ): AccountHubBenefitsCarouselListItem {
        return AccountHubBenefitsCarouselListItem(
                memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI,
                subTitle = if (rewardsRanking > SILVER_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_ACHIEVED_THIS_YEAR)
                } else if (rewardsRanking == SILVER_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_YOUR_CURRENT_LEVEL)
                } else {
                    contentResolver.getString(
                            R.string.BENEFITS_NEXT_TIER_UNLOCK,
                            RewardLevelTypes.getMaximumLNights(
                                    RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
                            )
                    )
                },
                memberIcon = if (rewardsRanking >= SILVER_RANKING) {
                    R.drawable.ic_ico_elitestatus_10
                } else {
                    R.drawable.ic_lock_10
                },
                memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_silver_10,
                memberLevelRanking = SILVER_RANKING
        )
    }

    private fun buildGoldCarouselTile(
            rewardsRanking: Int
    ): AccountHubBenefitsCarouselListItem {
        return AccountHubBenefitsCarouselListItem(
                memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                subTitle = if (rewardsRanking > GOLD_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_ACHIEVED_THIS_YEAR)
                } else if (rewardsRanking == GOLD_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_YOUR_CURRENT_LEVEL)
                } else {
                    contentResolver.getString(
                            R.string.BENEFITS_NEXT_TIER_UNLOCK,
                            RewardLevelTypes.getMaximumLNights(
                                    RewardLevelTypes.LevelType.SILVER_ACHIEVER_MEMBER
                            )
                    )
                },
                memberIcon = if (rewardsRanking >= GOLD_RANKING) {
                    R.drawable.ic_ico_elitestatus_10
                } else {
                    R.drawable.ic_lock_10
                },
                memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_gold_10,
                memberLevelRanking = GOLD_RANKING
        )
    }

    private fun buildPlatinumCarouselTile(
            rewardsRanking: Int
    ): AccountHubBenefitsCarouselListItem {
        return AccountHubBenefitsCarouselListItem(
                memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                subTitle = if (rewardsRanking > PLATINUM_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_ACHIEVED_THIS_YEAR)
                } else if (rewardsRanking == PLATINUM_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_YOUR_CURRENT_LEVEL)
                } else {
                    contentResolver.getString(
                            R.string.BENEFITS_NEXT_TIER_UNLOCK,
                            RewardLevelTypes.getMaximumLNights(
                                    RewardLevelTypes.LevelType.GOLD_ACHIEVER_MEMBER
                            )
                    )
                },
                memberIcon = if (rewardsRanking >= PLATINUM_RANKING) {
                    R.drawable.ic_ico_elitestatus_10
                } else {
                    R.drawable.ic_lock_10
                },
                memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_platinum_10,
                memberLevelRanking = PLATINUM_RANKING
        )
    }

    private fun buildTitaniumCarouselTile(
            rewardsRanking: Int
    ): AccountHubBenefitsCarouselListItem {
        return AccountHubBenefitsCarouselListItem(
                memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI,
                subTitle = if (rewardsRanking > TITANIUM_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_ACHIEVED_THIS_YEAR)
                } else if (rewardsRanking == TITANIUM_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_YOUR_CURRENT_LEVEL)
                } else {
                    contentResolver.getString(
                            R.string.BENEFITS_NEXT_TIER_UNLOCK,
                            RewardLevelTypes.getMaximumLNights(
                                    RewardLevelTypes.LevelType.PLATINUM_ACHIEVER_MEMBER
                            )
                    )
                },
                memberIcon = if (rewardsRanking >= TITANIUM_RANKING) {
                    R.drawable.ic_ico_elitestatus_10
                } else {
                    R.drawable.ic_lock_10
                },
                memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_titanium_10,
                memberLevelRanking = TITANIUM_RANKING
        )
    }

    private fun buildAmbassadorCarouselTile(
            rewardsRanking: Int,
            ambassadorQualifyingSpend: String
    ): AccountHubBenefitsCarouselListItem {
        return AccountHubBenefitsCarouselListItem(
                memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI,
                subTitle = if (rewardsRanking > AMBASSADOR_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_ACHIEVED_THIS_YEAR)
                } else if (rewardsRanking == AMBASSADOR_RANKING) {
                    contentResolver.getString(R.string.BENEFITS_YOUR_CURRENT_LEVEL)
                } else {
                    contentResolver.getString(
                            R.string.BENEFITS_NEXT_TIER_UNLOCK_AMBASSADOR,
                            RewardLevelTypes.getMaximumLNights(
                                    RewardLevelTypes.LevelType.TITANIUM_ACHIEVER_MEMBER
                            ),
                            NumberFormat.getInstance(Locale.getDefault())
                                    .format(ambassadorQualifyingSpend.toLongOrNull())
                    )
                },
                memberIcon = if (rewardsRanking >= AMBASSADOR_RANKING) {
                    R.drawable.ic_ico_elitestatus_10
                } else {
                    R.drawable.ic_lock_10
                },
                memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_ambassador_10,
                memberLevelRanking = AMBASSADOR_RANKING
        )
    }

    private fun updateBenefits(
            benefits: List<FilteredBenefitItem>,
            eliteLevel: String? = null
    ) {
        updateState {
            copy(
                    benefitsItems = benefits.map {
                        it.toAccountHubBenefitsTileItem(
                                contentResolver,
                                benefitsRepository,
                                eliteLevel
                        )
                    }
            )
        }
    }

    private fun displaySilverBenefitsMbox() {
        updateMboxes(null)
        // Make DEM call only if Mbox data is not available else display the mbox with existing data
        if (mboxItems.isEmpty()) {
            fetchSilverBenefitsMbox()
        } else {
            updateMboxes(mboxItems)
        }
    }

    private fun fetchSilverBenefitsMbox() {
        viewModelScope.launch {
            val userRewardsModel = userRewardsModelFlow.first().value()
            val coBrandResponse = coBrandRepository.loadCoBrandContent(
                    TargetMbox.Benefits.ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND
            )

            when {
                coBrandResponse.isSuccess -> {
                    coBrandResponse.value()?.let { coBrandModel ->
                        mboxItems = buildDEMItems(coBrandModel, userRewardsModel)
                        if (benefitsCurrentEliteTierPosition == SILVER_RANKING) {
                            updateMboxes(mboxItems)
                        }
                    } ?: updateMboxes(emptyList())
                }

                coBrandResponse.isError -> {
                    updateMboxes(emptyList())
                }
            }
        }
    }

    private fun updateMboxes(items: List<CoBrandLoyaltyOfferItem>?) {
        updateState {
            copy(
                    benefitsMboxItems = items
            )
        }
    }

    private fun buildDEMItems(
            model: DEMModel,
            userRewardsModel: UserRewardsModel?
    ): List<CoBrandLoyaltyOfferItem> {
        return when (model.adobeTargetKey) {
            TargetMbox.Benefits.ACCOUNT_LOYALTY_SILVER_BENEFITS_COBRAND.mbox -> {
                model.demContentList.map { demContent ->
                    demContent.toCoBrandLoyaltyOfferItem(
                            formattedUrl = demContent.destinationUrl,
                            analytics = analytics,
                            ribbonColorResourceId = userRewardsModel?.currentLevelType.getCoBrandLoyaltyOfferColor(),
                            memberLevel = userRewardsModel?.currentLevelType
                    ) {}
                }
            }

            else -> emptyList()
        }
    }

    fun navigateToCoBrandWeb(destinationUrl: String?) =
        destinationUrl.nullIfEmpty()?.let {
            sendEvent(AccountHubBenefitsEvent.NavigateToCoBrandWebView(it))
        }

    private fun observeSignedInStatus() {
        viewModelScope.launch {
            authManager.customerIdFlow.collect { customerId ->
                updateState {
                    copy(isUserSignedIn = customerId.isEmpty().not())
                }
            }
        }
    }
}
