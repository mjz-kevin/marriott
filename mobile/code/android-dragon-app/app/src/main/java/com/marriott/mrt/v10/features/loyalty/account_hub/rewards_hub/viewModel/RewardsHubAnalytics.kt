package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore
import javax.inject.Inject

class RewardsHubAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Rewards Page"

    fun trackLearnMoreClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "Learn More CTA Click"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "RewardsPage:LearnMoreCTA:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackViewPromotionAndOffersClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "View Promotions & Offers CTA Click"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "RewardsPage:ViewPromotions&OffersCTA:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    /**
     * To track clicks of Rewards Explore Tile item
     */
    fun trackRewardsExploreItemClicks(rewardTypeToExplore: RewardTypeToExplore) {
        val (action, uri) = when (rewardTypeToExplore) {
            RewardTypeToExplore.FREE_NIGHT_AWARDS -> "FNA Explore Click" to "RewardsPage:FNAExploreCTA:Click"
            RewardTypeToExplore.NIGHTLY_UPGRADE_AWARDS -> "NUA Explore Click" to "RewardsPage:NUAExploreCTA:Click"
            RewardTypeToExplore.ANNUAL_CHOICE_BENEFIT -> "ACB Explore Click" to "RewardsPage:ACBExploreCTA:Click"
            RewardTypeToExplore.MARRIOTT_GIFT_CARDS -> "Gift Card Explore Click" to "RewardsPage:GiftCardExploreCTA:Click"
        }

        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = action
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = uri
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackFNACertificateClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "FNA Certificate Click"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "RewardsPage:FNACertificateCTA:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackNUACertificateClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "NUA Certificate Click"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "RewardsPage:NUACertificateCTA:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }
}
