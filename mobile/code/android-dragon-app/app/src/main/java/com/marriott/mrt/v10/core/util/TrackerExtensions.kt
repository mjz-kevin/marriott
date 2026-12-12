package com.marriott.mrt.v10.core.util

import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.features.booking.common.RateTypeCode

fun BaseTracker.formatSpecialRate(searchModel: SearchModel): String {
    fun getSpecialRateDescription(rateCode: String): String {
        return when (rateCode) {
            RateTypeCode.CODE_SENIOR -> "Senior Discount"
            RateTypeCode.CODE_POINTS -> "Redeem Bonvoy Points"
            RateTypeCode.CODE_STANDARD -> "Regular Discount Rat"
            else -> rateCode
        }
    }
    return searchModel.rateNameCodes.joinToString(",") { getSpecialRateDescription(it.second) }
}
