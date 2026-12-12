package com.marriott.mrt.v10.core.repositories.benefits

import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsLevel
import com.marriott.mrt.v10.core.util.RewardLevelTypes.toLevelType
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsBuilder
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.FilteredBenefitItem.Companion.ACTIVE_YES
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class AccountHubBenefitsRepository @Inject constructor(
        private val builder: AccountHubBenefitsBuilder,
        private val featureFlagRepository: FeatureFlagRepository,
        applicationScope: CoroutineScope,
) {
    companion object {
        const val BASIC_LEVEL_BENEFIT_COUNT = 5
        const val MAX_BENEFIT_COUNT = 6
    }

    private val allBenefits = builder.getBenefits()

    private var isDidiFeatureEnabled =
        FeatureFlagEntry.MRT_LOYALTY_DIDI_FEATURE_ENABLED.defaultValueAsBoolean

    init {
        applicationScope.launch {
            isDidiFeatureEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_LOYALTY_DIDI_FEATURE_ENABLED
            )
        }
    }

    private fun List<FilteredBenefitItem>.withDidiFeatureFilter(): List<FilteredBenefitItem> =
        if (isDidiFeatureEnabled) {
            this
        } else {
            filter { it.fullTextKey != R.string.BENEFITS_FULLTEXT_DIDI }
        }

    /**
     * Returns the List of [FilteredBenefitItem] for the given [eliteLevel].
     *
     * @param eliteLevel the elite level to filter
     * @return the List of [FilteredBenefitItem]
     */
    fun getBenefits(eliteLevel: String): List<FilteredBenefitItem> = getBenefitsForEliteLevel(
            eliteLevel
    )

    /**
     * Returns the [FilteredBenefitItem] for the given [eliteLevel]
     * and a maximum of [MAX_BENEFIT_COUNT] is set.
     *
     * @param eliteLevel the elite level to filter
     * @return the [FilteredBenefitItem]
     */
    fun getBenefitsForLanding(eliteLevel: String): List<FilteredBenefitItem> {
        val benefits = getBenefitsForEliteLevel(eliteLevel).toMutableList()
        return benefits.filter { item ->
            item.active == ACTIVE_YES
        }.take(
            if (eliteLevel == RewardLevelTypes.LevelDescription.BASIC) {
                BASIC_LEVEL_BENEFIT_COUNT
            } else {
                MAX_BENEFIT_COUNT
            }
        )
    }

    /**
     * Returns the tooltip for the given [filteredBenefitItem]
     *
     * @return nothing when benefits is active
     * @return tooltip indicating the lowest tier at which a benefit is active
     */
    fun getBenefitsTooltip(filteredBenefitItem: FilteredBenefitItem, contentResolver: MRTContentResolver): String {
        if (filteredBenefitItem.active == ACTIVE_YES) {
            return ""
        }

        val unlockTier = allBenefits.withDidiFeatureFilter().filter {
            it.fullTextKey == filteredBenefitItem.fullTextKey &&
                    it.active == ACTIVE_YES
        }.compareTier()

        val memberLevel = RewardLevelTypes.getNameForCurrentRewardsLevel(
                contentResolver,
                RewardLevelTypes.LevelDescription.getRewardsLevel(unlockTier).toLevelType()
        )

        return contentResolver.getString(R.string.BENEFITS_MEMBER_LEVEL_AND_ABOVE, memberLevel)
    }

    private fun getBenefitsForEliteLevel(eliteLevel: String) =
            with(allBenefits) {
                filter {
                    it.tier.equals(eliteLevel, true) || eliteLevel.contains(it.tier, true)
                }.sortedBy { sortingItems ->
                    sortingItems.order
                }
            }.withDidiFeatureFilter()

    /**
     * Finds the lowest tier where a benefits is active
     *
     * @return Tier name for lowest ranked instance where a benefits is active
     */
    private fun List<FilteredBenefitItem>.compareTier(): String {
        var lowestTier = RewardLevelTypes.LevelDescription.AMBASSADOR
        val tierRankingMap = AccountHubBenefitsViewModel.userLevelRankings
        this.forEach { benefitItem ->

            val currentItemTierRanking = tierRankingMap[RewardLevelTypes.LevelDescription.getRewardsLevel(benefitItem.tier)] ?: AccountHubBenefitsViewModel.AMBASSADOR_RANKING
            val lowestTierRanking = tierRankingMap[RewardLevelTypes.LevelDescription.getRewardsLevel(lowestTier)] ?: AccountHubBenefitsViewModel.AMBASSADOR_RANKING
            if (currentItemTierRanking < lowestTierRanking) {
                lowestTier = benefitItem.tier
            }
        }
        return lowestTier
    }
}
