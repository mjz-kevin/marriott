package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.education.key_sharing.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

/**
 * Analytics for the MobileKeySharingEducation page
 */
class MobileKeySharingEducationAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Mobile Key|Shared Keys|Terms of Use"

}
