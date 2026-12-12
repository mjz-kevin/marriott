package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view.RateVerificationFragmentArgs
import javax.inject.Inject

class RateVerificationAnalytics @Inject constructor(
    private val args: RateVerificationFragmentArgs,
    marriottAnalytics: MarriottAnalytics,
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path|${args.pageSource}|${args.rateType.toPageName()}"
}

private fun HotelRoomRateRestrictedType.toPageName() =
    when (this) {
        HotelRoomRateRestrictedType.EXPLORE -> "QRV Explore Verification"
        HotelRoomRateRestrictedType.CORPORATE -> "QRV Corporate Verification"
        else -> ""
    }
