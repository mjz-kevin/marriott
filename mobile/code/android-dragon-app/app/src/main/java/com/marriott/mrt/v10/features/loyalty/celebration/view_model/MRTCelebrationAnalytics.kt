package com.marriott.mrt.v10.features.loyalty.celebration.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.features.common.main.MainViewModel
import javax.inject.Inject

class MRTCelebrationAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val BaseName = "Account|Celebration"
        private const val PAGE_BIRTHDAY = "Account|Birthday"
        private const val PAGE_LIFETIME = "Account|Lifetime"
        private const val PAGE_NEXT_LEVEL = "$BaseName|NextLevel"
        private const val PAGE_RENEWED_LEVEL = "Account|Renewer"
        private const val PAGE_NEW_LEVEL = "Account|Achiever"
        private const val EXPLORE_HOTELS_ACTION = "ExploreHotelsClick"
        private const val EXPLORE_HOTELS_LINK_DESC = "Explore Hotels"
        private const val ACCOUNT_DETAILS_ACTION = "AccountDetailsClick"
        private const val ACCOUNT_DETAILS_LINK_DESC = "Account Details"

    }

    override fun pageName(): String = BaseName

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    fun trackState(celebrationType: String?) {
        marriottAnalytics.trackState(AnalyticsEvent.State(getPageName(celebrationType)))
    }

    private fun getPageName(celebrationType: String?) =
            when (celebrationType) {
                MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name -> PAGE_BIRTHDAY
                MainViewModel.CelebrationTypes.LIFETIME_ACHIEVEMENT_CELEBRATION.name -> PAGE_LIFETIME
                MainViewModel.CelebrationTypes.WELCOME_ELITE_LEVEL.name -> PAGE_NEXT_LEVEL
                MainViewModel.CelebrationTypes.WELCOME_RENEWED_LEVEL.name -> PAGE_RENEWED_LEVEL
                MainViewModel.CelebrationTypes.WELCOME_JOIN.name -> BaseName
                else -> ""
            }

    fun trackExploreHotelsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), EXPLORE_HOTELS_ACTION).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, EXPLORE_HOTELS_LINK_DESC)
                }
        )
    }

    fun trackAccountDetailsNavigation() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), ACCOUNT_DETAILS_ACTION).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, ACCOUNT_DETAILS_LINK_DESC)
                }
        )
    }

    fun trackUpdatedLevel() {
        marriottAnalytics.trackState(AnalyticsEvent.State(PAGE_NEW_LEVEL))
    }
}
