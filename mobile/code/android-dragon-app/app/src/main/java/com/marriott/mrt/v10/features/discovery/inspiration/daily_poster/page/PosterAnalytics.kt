package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class PosterAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Discover Tab|Daily Poster"
}