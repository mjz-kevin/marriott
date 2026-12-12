package com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view_model

import androidx.annotation.StringRes

data class HotelBillUnavailableState(
        @StringRes val subtitleRes: Int? = null,
        val propertyName: String = "",
        val phoneNumber: String = "",
        val brandCode: String = ""
)
