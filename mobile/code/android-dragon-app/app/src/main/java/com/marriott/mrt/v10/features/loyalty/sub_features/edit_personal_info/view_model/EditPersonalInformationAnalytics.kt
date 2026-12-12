package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class EditPersonalInformationAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {

    override fun pageName(): String = "Settings|Account Profile|Edit Personal Info"

}
