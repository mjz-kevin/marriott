package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model

import android.content.Context
import android.content.res.Resources
import com.marriott.mrt.R
import com.marriott.mrt.core.config.AppConfig
import com.marriott.mrt.v10.core.util.ResourceUtils
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsLevel
import com.marriott.mrt.v10.core.util.RewardLevelTypes.isGreaterThanOrEqualTo
import com.marriott.mrt.v10.core.util.RewardLevelTypes.toNextLevel
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.utils.BenefitKeys
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountHubBenefitsBuilder @Inject constructor(
        @ApplicationContext private val context: Context
) {

    /**
     * Returns a list of [FilteredBenefitItem].
     *
     * @return the list of [FilteredBenefitItem].
     */
    fun getBenefits(): List<FilteredBenefitItem> =
            ResourceUtils.readJsonResourceFile(
                    context,
                    R.raw.loyalty_account_hub_benefits_list,
                    AccountHubBenefitsModel::class.java
            )?.accountHubBenefits
                    ?.map {
                        val benefit = BenefitKeys.byTitle(it.title)
                        FilteredBenefitItem(
                                order = it.order,
                                tier = it.tier,
                                active = it.active,
                                title = it.title,
                                titleKey = benefit.titleKey,
                                fullTextKey = benefit.fullTextKey,
                                iconId = benefit.iconId,
                                ctaCopy = it.ctaCopy,
                                ctaKey = benefit.ctaKey,
                                ctaLink = it.ctaLink,
                                isSecondaryIconVisible = benefit.isSecondaryIconVisible
                        )
                    } ?: emptyList()

}

data class FilteredBenefitItem(
        val order: Int,
        val tier: String,
        val active: String,
        val title: String,
        val titleKey: Int,
        val fullTextKey: Int,
        val iconId: Int,
        val ctaCopy: String,
        val ctaKey: Int,
        val ctaLink: String,
        val isSecondaryIconVisible: Boolean
) {
    companion object {
        const val ACTIVE_YES = "Yes"
    }

    /**
     * Returns true if the tooltip should be shown.
     *
     * @return true if tooltip should be shown
     */
    fun shouldShowTooltip(): Boolean = (active != ACTIVE_YES) &&
            (RewardLevelTypes.LevelDescription.getRewardsLevel(tier).toNextLevel() != null) &&
            (getBenefitDetails(tier).isEmpty())

    /**
     * Returns the benefit details.
     *
     * By default, benefits do not have additional details.
     *
     * For specific benefits, additional details are returned and will be shown.
     * These benefits are filtered by the value from [fullTextKey].
     *
     * @return the benefit details of current elite level
     */
    fun getBenefitDetails(eliteLevel: String?): List<BenefitDetail> {
        val rewardLevel = RewardLevelTypes.LevelDescription.getRewardsLevel(eliteLevel.orEmpty())
        return when (fullTextKey) {
            R.string.BENEFITS_FULLTEXT_BONUS_POINTS -> {
                getBonusPointsBenefitDetails(rewardLevel)
            }

            R.string.BENEFITS_FULLTEXT_EMIRATES -> {
                getEmiratesBenefitDetails(rewardLevel)
            }

            R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT -> {
                getLateCheckoutBenefitDetails(rewardLevel)
            }

            R.string.BENEFITS_FULLTEXT_ROOM_UPGRADE -> {
                getRoomUpgradeBenefitDetails(rewardLevel)
            }

            R.string.BENEFITS_FULLTEXT_WELCOME_GIFT -> {
                getWelcomeGiftBenefitDetails(rewardLevel)
            }

            R.string.BENEFITS_FULLTEXT_HERTZ_PRESIDENTS_CIRCLE,
            R.string.BENEFITS_FULLTEXT_HERTZ_FAST_TRACK,
            R.string.BENEFITS_FULLTEXT_HERTZ_FIVE_STAR -> {
                getHertzBenefitDetails(rewardLevel)
            }

            R.string.BENEFITS_FULLTEXT_SIXT_STATUS_MATCH -> {
                getSixtBenefitDetails(rewardLevel)
            }

            else -> emptyList()
        }
    }

    /**
     * This function checks condition against [fullTextkey] if partner are
     * Emirates, Hertz, SIXT, United Partner then return BENEFITS_MARRIOTT_BONVOY_PARTNER
     * string and for rest of benefits nothing
     *
     * @return BENEFITS_MARRIOTT_BONVOY_PARTNER or empty string
     */
    fun getPartnerPlusTitle(): Int? =
        when (fullTextKey) {
            R.string.BENEFITS_FULLTEXT_HERTZ_PRESIDENTS_CIRCLE,
            R.string.BENEFITS_FULLTEXT_HERTZ_FAST_TRACK,
            R.string.BENEFITS_FULLTEXT_HERTZ_FIVE_STAR,
            R.string.BENEFITS_FULLTEXT_EMIRATES,
            R.string.BENEFITS_FULLTEXT_UNITED_MILEAGEPLUS,
            R.string.BENEFITS_FULLTEXT_SIXT_STATUS_MATCH -> {
                R.string.BENEFITS_MARRIOTT_BONVOY_PARTNER
            }

            else -> null
        }

    /**
     * This function checks condition and returns the ResId for the disclaimer to be displayed or
     * returns Resources.ID_NULL otherwise.
     *
     * @return Int String ResourceId or Resources.ID_NULL
     */
    fun getDisclaimerTextResId(): Int =
            when {
                fullTextKey == R.string.BENEFITS_FULLTEXT_LATE_CHECKOUT ->
                    R.string.BENEFITS_LATE_CHECKOUT_DISCLAIMER_TITLE

                titleKey == R.string.BENEFITS_TITLE_ROOM_UPGRADE ->
                    R.string.BENEFITS_ROOM_UPGRADE_DISCLAIMER_TITLE

                titleKey == R.string.BENEFITS_TITLE_YOUR24 ->
                    R.string.BENEFITS_YOUR24_DISCLAIMER_TITLE

                titleKey == R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH ||
                    titleKey == R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH_GOLD ||
                    titleKey == R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH_PLATINUM ||
                    titleKey == R.string.BENEFITS_TITLE_SIXT_STATUS_MATCH_DIAMOND ->
                    R.string.BENEFITS_SIXT_DISCLAIMER_TITLE

                else ->
                    Resources.ID_NULL
            }

    private fun getBonusPointsBenefitDetails(
            rewardLevel: RewardLevelTypes.RewardsLevels
    ): List<BenefitDetail> {
        return listOf(
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_TITLE_10BONUS_POINTS,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.SILVER
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_TITLE_25BONUS_POINTS,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.GOLD
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_TITLE_50BONUS_POINTS,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.PLATINUM
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_TITLE_75BONUS_POINTS,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.TITANIUM
                        )
                )
        )
    }

    private fun getEmiratesBenefitDetails(
            rewardLevel: RewardLevelTypes.RewardsLevels
    ): List<BenefitDetail> {
        return listOf(
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_EMIRATES_GOLD_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.GOLD
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_EMIRATES_PLAT_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.PLATINUM
                        )
                )
        )
    }

    private fun getLateCheckoutBenefitDetails(
            rewardLevel: RewardLevelTypes.RewardsLevels
    ): List<BenefitDetail> {
        return listOf(
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_LATE_CHECKOUT_SILVER_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.SILVER
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_LATE_CHECKOUT_GOLD_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.GOLD
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_LATE_CHECKOUT_PLAT_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.PLATINUM
                        )
                )
        )
    }

    private fun getRoomUpgradeBenefitDetails(
            rewardLevel: RewardLevelTypes.RewardsLevels
    ): List<BenefitDetail> {
        return listOf(
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_ROOM_UPGRADE_GOLD_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.GOLD
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_ROOM_UPGRADE_PLAT_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.PLATINUM
                        )
                )
        )
    }

    private fun getWelcomeGiftBenefitDetails(
            rewardLevel: RewardLevelTypes.RewardsLevels
    ): List<BenefitDetail> {
        return listOf(
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.REWARDS_POINTS,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.GOLD
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_WELCOME_GIFT_PLAT_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.PLATINUM
                        )
                )
        )
    }

    private fun getHertzBenefitDetails(
            rewardLevel: RewardLevelTypes.RewardsLevels
    ): List<BenefitDetail> {
        return listOf(
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_HERTZ_PLAT_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.PLATINUM
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_HERTZ_TITAN_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.TITANIUM
                        )
                ),
                BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_HERTZ_AMB_TIER_DESC,
                        isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                                RewardLevelTypes.RewardsLevels.AMBASSADOR
                        )
                )
        )
    }

    fun getCtaLink(eliteLevel: String?): String {
        return if (this.fullTextKey == R.string.BENEFITS_FULLTEXT_SIXT_STATUS_MATCH) {
            when (eliteLevel?.lowercase()) {
                RewardLevelTypes.LevelDescription.BASIC.lowercase() -> "https://www.sixt.com/funnel/#/b2bregistration?b2b_token=4b11c5e4-4394-0597-5e8a-02c2763f5d00"
                RewardLevelTypes.LevelDescription.SILVER.lowercase() -> "https://www.sixt.com/funnel/#/b2bregistration?b2b_token=266301a9-2118-26ed-52e1-ef822ae7ae66"
                RewardLevelTypes.LevelDescription.GOLD.lowercase(), RewardLevelTypes.LevelDescription.PLATINUM.lowercase() -> "https://www.sixt.com/funnel/#/b2bregistration?b2b_token=49dffcdf-1b7f-9cc1-3af5-7b1e394109de"
                RewardLevelTypes.LevelDescription.TITANIUM.lowercase(), RewardLevelTypes.LevelDescription.AMBASSADOR.lowercase() -> "https://www.sixt.com/services/#/b2bregistration?b2b_token=9a9a89ed-2404-6036-2b1c-c1d0c3debed1"
                else -> this.ctaLink
            }
        } else if (this.fullTextKey == R.string.BENEFITS_FULLTEXT_DIDI) {
            "https://${AppConfig.MIDIDI_DOMAIN}/didi?utm_source=app_adrd&utm_medium=memberbenefit&utm_campaign=didi2026"
        } else {
            this.ctaLink
        }
    }

    private fun getSixtBenefitDetails(
        rewardLevel: RewardLevelTypes.RewardsLevels
    ): List<BenefitDetail> {
        return listOf(
            BenefitDetail(
                title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI,
                subtitle = R.string.BENEFITS_SIXT_MEMBER_TIER_DESC,
                isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                    RewardLevelTypes.RewardsLevels.BASIC
                )
            ),
            BenefitDetail(
                title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI,
                subtitle = R.string.BENEFITS_SIXT_SILVER_TIER_DESC,
                isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                    RewardLevelTypes.RewardsLevels.SILVER
                )
            ),
            BenefitDetail(
                title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_PLATINUM_ELITE_MEMBER_TITLE_MI,
                subtitle = R.string.BENEFITS_SIXT_GOLD_PLATINUM_TIER_DESC,
                isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                    RewardLevelTypes.RewardsLevels.GOLD
                )
            ),
            BenefitDetail(
                title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_TITANIUM_AMBASSADOR_ELITE_MEMBER_TITLE_MI,
                subtitle = R.string.BENEFITS_SIXT_TITANIUM_AMBASSADOR_TIER_DESC,
                isCompleted = rewardLevel.isGreaterThanOrEqualTo(
                    RewardLevelTypes.RewardsLevels.TITANIUM
                )
            )
        )
    }

}
