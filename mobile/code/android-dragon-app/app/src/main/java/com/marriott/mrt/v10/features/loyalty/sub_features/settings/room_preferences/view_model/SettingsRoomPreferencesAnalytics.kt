package com.marriott.mrt.v10.features.loyalty.sub_features.settings.room_preferences.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class SettingsRoomPreferencesAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {

    override fun pageName(): String = "Settings|Room Preferences"

}
