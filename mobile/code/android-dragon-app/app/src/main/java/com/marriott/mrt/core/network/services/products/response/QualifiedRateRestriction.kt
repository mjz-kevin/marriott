package com.marriott.mrt.core.network.services.products.response

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class QualifiedRateRestriction(
    @SerializedName("qrvRefId") val qrvRefId: Int = 0,
    @SerializedName("startDate") val startDate: String? = null,
    @SerializedName("rateRestrictedInd") val rateRestrictedInd: Boolean? = null,
    @SerializedName("guestAuthorizedInd") val guestAuthorizedInd: Boolean? = null,
    @SerializedName("guestAltCustIdPresentInd") val guestAltCustIdPresentedInd: Boolean? = null,
    @SerializedName("restrictedRateType") val restrictedRateType: String? = null,
    @SerializedName("rrvServiceAvailable") val rrvServiceAvailableInd: Boolean? = null,
    @SerializedName("ratePlanCategory") val ratePlanCategory: String? = null,
    @SerializedName("ratePlanCode") val ratePlanCode: String? = null,
) : Parcelable
