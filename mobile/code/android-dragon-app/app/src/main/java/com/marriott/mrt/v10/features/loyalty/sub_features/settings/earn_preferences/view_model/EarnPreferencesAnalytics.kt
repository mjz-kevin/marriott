package com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class EarnPreferencesAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {

    override fun pageName(): String = "Settings|Earn Preferences"

}
