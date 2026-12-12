package com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.earn_redeem_partners.view_model

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemPartnerTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.model.EarnRedeemType
import com.marriott.mrt.v10.features.loyalty.account_hub.earn_redeem_pages.view_model.EarnRedeemAnalytics
import javax.inject.Inject

class EarnRedeemPartnerAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val ANALYTICS_ACTION = "action"
        private const val ANALYTICS_URI_PAGE_NAME = "uriPageName"
        private const val ANALYTICS_LOCATION = "location"
        private const val ANALYTICS_LINK_DESCRIPTION = "linkDescription"

        private const val UBER_SHEET_PAGE_NAME = "UberSheet"
        private const val STARBUCKS_SHEET_PAGE_NAME = "StarbucksSheet"

        private const val STARBUCKS_LOC = "StarbucksModal"
    }

    private var partnerType: EarnRedeemPartnerTypes? = null
    private var earnRedeemType: EarnRedeemType? = null

    override fun pageName(): String {
        return when (partnerType) {
            EarnRedeemPartnerTypes.UBER -> UBER_SHEET_PAGE_NAME
            EarnRedeemPartnerTypes.STARBUCKS ->
                if (earnRedeemType == EarnRedeemType.EARN_POINTS) {
                    EarnRedeemAnalytics.PAGE_NAME_EARN
                } else {
                    EarnRedeemAnalytics.PAGE_NAME_REDEEM
                }

            else -> {
                "EarnRedeemPartner"
            }
        }
    }

    fun setPartnerAndPageType(partnerType: EarnRedeemPartnerTypes, pageType: EarnRedeemType) {
        this.partnerType = partnerType
        this.earnRedeemType = pageType
        trackPageViewed()
    }

    /**
     * To track which page is viewed
     */
    private fun trackPageViewed() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(
                        if (partnerType == EarnRedeemPartnerTypes.STARBUCKS) {
                            STARBUCKS_SHEET_PAGE_NAME
                        } else {
                            pageName()
                        }
                )
        )
    }

    /**
     * Tracks analytics events when the user interacts with the Partner sheet's CTA buttons
     *
     * @param isLinkAccount `false` if the user tapped the "Link Your Account" button, `true` if they tapped the "Open" button
     */
    fun trackPartnerCTA(isLinkAccount: Boolean) {
        val values = getPartnerCTAAnalyticsData(isLinkAccount)
        if (values.isNotEmpty()) {
            marriottAnalytics.trackAction(
                    AnalyticsEvent.Action(
                            pageName = pageName(),
                            action = values[ANALYTICS_ACTION].getOrDefault()
                    ).apply {
                        contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                                MarriottAnalyticsConstants.Common.Value.uri(
                                        pageName = values[ANALYTICS_URI_PAGE_NAME].getOrDefault(),
                                        location = values[ANALYTICS_LOCATION].getOrDefault(),
                                        linkDescription = values[ANALYTICS_LINK_DESCRIPTION].getOrDefault()
                                )
                        contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                                MarriottAnalyticsConstants.Common.Value.VAL_1
                    }
            )
        }
    }

    /**
     * Returns analytics data for the given partnerType and user interaction type.
     *
     * This includes action, URI page name, location and link description,
     * which are used to track CTA interactions on the Partner sheet.
     *
     * @param isLinkAccount `false` if the action is for "Link Your Account", `true` if it's "Open" or "Transfer"
     **/
    private fun getPartnerCTAAnalyticsData(isLinkAccount: Boolean): Map<String, String> {
        return when (partnerType) {
            EarnRedeemPartnerTypes.UBER -> {
                getUberAnalyticsData(isLinkAccount)
            }

            EarnRedeemPartnerTypes.STARBUCKS -> {
                getStarbucksAnalyticsData(
                        isLinkAccount = isLinkAccount,
                        earnRedeemType = earnRedeemType
                )
            }

            else -> emptyMap()
        }
    }

    private fun getUberAnalyticsData(isLinkAccount: Boolean): Map<String, String> {
        return if (!isLinkAccount) {
            mapOf(
                    ANALYTICS_ACTION to "Link Accounts CTA",
                    ANALYTICS_URI_PAGE_NAME to "UberLinkAccountClick",
                    ANALYTICS_LOCATION to pageName(),
                    ANALYTICS_LINK_DESCRIPTION to "Link Your Account Click"
            )

        } else {
            mapOf(
                    ANALYTICS_ACTION to "Open Uber",
                    ANALYTICS_URI_PAGE_NAME to "UberOpenAppClick",
                    ANALYTICS_LOCATION to pageName(),
                    ANALYTICS_LINK_DESCRIPTION to "Open Uber"
            )
        }
    }

    private fun getStarbucksAnalyticsData(
            isLinkAccount: Boolean,
            earnRedeemType: EarnRedeemType?
    ): Map<String, String> {
        return when {
            !isLinkAccount -> {
                when (earnRedeemType) {
                    EarnRedeemType.EARN_POINTS -> {
                        mapOf(
                                ANALYTICS_ACTION to "Link Accounts Click",
                                ANALYTICS_URI_PAGE_NAME to EarnRedeemAnalytics.PAGE_NAME_EARN,
                                ANALYTICS_LOCATION to STARBUCKS_LOC,
                                ANALYTICS_LINK_DESCRIPTION to "Link Starbucks Account Click"
                        )
                    }

                    else -> {
                        mapOf(
                                ANALYTICS_ACTION to "Link Accounts Click",
                                ANALYTICS_URI_PAGE_NAME to EarnRedeemAnalytics.PAGE_NAME_REDEEM,
                                ANALYTICS_LOCATION to STARBUCKS_LOC,
                                ANALYTICS_LINK_DESCRIPTION to "Link Starbucks Account Click"
                        )
                    }
                }
            }

            else -> {
                when (earnRedeemType) {
                    EarnRedeemType.EARN_POINTS -> {
                        mapOf(
                                ANALYTICS_ACTION to "Open Starbucks Click",
                                ANALYTICS_URI_PAGE_NAME to EarnRedeemAnalytics.PAGE_NAME_EARN,
                                ANALYTICS_LOCATION to STARBUCKS_LOC,
                                ANALYTICS_LINK_DESCRIPTION to "Open Starbucks Click"
                        )
                    }

                    else -> {
                        mapOf(
                                ANALYTICS_ACTION to "Transfer Starbucks Stars Click",
                                ANALYTICS_URI_PAGE_NAME to EarnRedeemAnalytics.PAGE_NAME_REDEEM,
                                ANALYTICS_LOCATION to STARBUCKS_LOC,
                                ANALYTICS_LINK_DESCRIPTION to "Transfer Starbucks Stars Click"
                        )
                    }
                }
            }
        }
    }

}
