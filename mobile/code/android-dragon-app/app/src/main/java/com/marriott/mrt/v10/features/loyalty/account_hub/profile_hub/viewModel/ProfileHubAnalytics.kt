package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class ProfileHubAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Member Profile"

    companion object {
        const val PROFILE_HUB_HEADER_CLICK = "Header Click"
    }

    fun trackWalletClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = "Wallet CTA"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "Account Hub|$pageName|Wallet CTA"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackPersonalInfoClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:EditProfile:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackLifetimeStatusClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:Lifetime:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackPaymentMethodsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:PaymentMethods:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackPreferencesClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:Preferences:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackSecurityClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:Security:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackMemberSupportClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:Support:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }

        )
    }

    fun trackSignOutClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:SignOut:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackPrivacyClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = PROFILE_HUB_HEADER_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName:Privacy:Click"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }
}
