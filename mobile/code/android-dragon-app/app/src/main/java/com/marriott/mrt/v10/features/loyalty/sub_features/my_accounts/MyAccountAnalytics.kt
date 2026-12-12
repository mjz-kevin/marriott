package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

private const val ACCOUNT_HUB_HEADER_CLICK = "Header Click"

class MyAccountAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Account Hub"

    override fun allowBatching() = false

    fun trackAmbassadorSupport(isAmbassadorSupport: Boolean, isEmail: Boolean) {
        val loc = if (isAmbassadorSupport) "Ambassador Support" else "Personal Ambassador"
        val linkDescription = if (isEmail) "Email" else "Call"
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), pageName()).apply {
                    uri(loc = loc, linkDescription)
                }
        )
    }

    /**
     * Tracks action of opening the Welcome Video on the Account Screen.
     *
     * @param analyticsName the value to send videoplay. If empty, default to "programWelcomeVideo"
     */
    fun trackWelcomeToTheProgramVideo(analyticsName: String) {
        val actionName = "Account Welcome Video Play"
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = actionName
                ).apply {
                    contextData["mhr.videoplay"] = analyticsName.ifBlank { "programWelcomeVideo" }
                }
        )
    }

    /**
     * Send click events when user click on member header
     */
    fun trackMemberHeaderClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = ACCOUNT_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            "$pageName:MemberHeader:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackMemberCardClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "QR Code CTA"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName|Account Header|QR Code CTA"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    /**
     * Send click events when user click on Your Level Section
     */
    fun trackYourLevelClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "Member Benefits CTA"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            "$pageName|Member Info|Member Benefits CTA"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    /**
     * Send click events when user click on "NightsThisYear"
     */
    fun trackNightsThisYearClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = ACCOUNT_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            "Account Hub:NightsThisYear:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    /**
     * Send click events when user click on "PromotionAndOffersViewAll
     */
    fun trackPromotionAndOffersViewAllClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = ACCOUNT_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            "Account Hub:PromotionAndOffersViewAll:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackEarningsTileImpression() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName().getOrDefault()).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "LastStayPill"
                }
        )
    }

    fun onShowLevelLabels() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "Show Member Tier"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            "$pageName|Night Arc|Member Tier"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun onQuickAccessCustomerSupportClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "Customer Support CTA"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            "$pageName|Account Quick Action|Customer Support CTA"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun onShowMemberTierMessage() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "Renew and Upgrade Tooltip"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            "$pageName|Night Arc|Renew and Upgrade Tooltip"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackViewWalletClick() = trackWallet("View Wallet CTA")

    fun trackAccountActivityClick() = trackWallet("Account Activity CTA")

    fun trackWalletAwardsClick() = trackWallet("Awards CTA")

    fun trackWalletEarnPointsClick() = trackWallet("Earn Points CTA")

    fun trackWalletRedeemPointsClick() = trackWallet("Redeem Points CTA")

    fun trackWalletBuyPointsClick() = trackWallet("Buy Points CTA")

    fun trackWalletBuyAndGiftPointsClick() = trackWallet("Buy and Gift Points CTA")

    private fun trackWallet(action: String) {
        trackClick(
            section = "Wallet",
            action = action
        )
    }

    fun trackViewWishlistClick() = trackWishlist("View Wishlist CTA")

    fun trackStartBrowseClick() = trackWishlist("Start Browse CTA")

    fun trackViewWishlistItemClick(index: Int) =
        trackWishlist(
            action = "Hotel Card CTA",
            customData = mapOf("index" to (index + 1).toString()),
        )

    private fun trackWishlist(
        action: String,
        customData: Map<String, String>? = null,
    ) {
        trackClick(
            section = "Wishlist",
            action = action,
            customData = customData,
        )
    }
}
